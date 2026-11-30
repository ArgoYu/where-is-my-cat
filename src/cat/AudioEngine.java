package cat;

import java.util.function.Consumer;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.*;

/** One daemon mixer owns the audio device. GUI commands never wait on playback or device I/O. */
public final class AudioEngine implements AutoCloseable {
    private volatile boolean musicEnabled=true,effectsEnabled=true,running,closed;
    private volatile boolean found;
    private volatile long generation,discovery;
    private final AtomicInteger pendingTick=new AtomicInteger(-1);
    private volatile float volume=.5f;
    private volatile SourceDataLine line;
    private final Consumer<String> status;
    private Thread worker;
    public AudioEngine(Consumer<String> status){this.status=status;}
    public void setMusic(boolean enabled){musicEnabled=enabled;}
    public void setEffects(boolean enabled){effectsEnabled=enabled;generation++;pendingTick.set(-1);}
    public void setVolume(float value){volume=Math.max(0,Math.min(1,value));}
    public void searched(int vertex){pendingTick.set(vertex);}
    public void found(){found=true;discovery++;}
    public void reset(){found=false;generation++;pendingTick.set(-1);}
    public synchronized void start(){
        if(worker!=null || closed)return;
        running=true;worker=new Thread(this::mix,"cat-audio");worker.setDaemon(true);worker.start();
    }
    private void mix(){
        try{
            float[] music=Soundtrack.music(),meow=Soundtrack.meow(),purr=Soundtrack.purr(),win=Soundtrack.celebration();
            float[][] ticks=new float[4][];for(int i=0;i<4;i++)ticks[i]=Soundtrack.search(i);
            if(!running)return;
            SourceDataLine device=AudioSystem.getSourceDataLine(Soundtrack.FORMAT);line=device;
            // About 46 ms hardware buffer and 12 ms blocks keep controls responsive.
            device.open(Soundtrack.FORMAT,2048);if(!running)return;device.start();status.accept("Audio ready · original chip tune + synthesized cat sounds");
            long seenGeneration=0,seenDiscovery=0;
            int musicAt=0,tickAt=0,winAt=0,meowAt=0,purrAt=0;boolean celebrating=false;
            float[] tick=new float[0];byte[] block=new byte[512];float gain=0;
            while(running){
                if(seenGeneration!=generation){seenGeneration=generation;tick=new float[0];celebrating=false;purrAt=0;}
                if(seenDiscovery!=discovery){seenDiscovery=discovery;winAt=0;meowAt=0;purrAt=0;celebrating=true;tick=new float[0];}
                int requested=pendingTick.getAndSet(-1);
                if(requested>=0 && effectsEnabled && !found){tick=ticks[requested%4];tickAt=0;}
                for(int b=0;b<block.length;b+=2){
                    // Smooth toggles and volume changes over a few milliseconds to avoid clicks.
                    float desired=musicEnabled ? volume*(found?.23f:.42f) : 0;
                    gain+=(desired-gain)*.008f;
                    double value=music[musicAt]*gain;musicAt=(musicAt+1)%music.length;
                    if(effectsEnabled){
                        if(tickAt<tick.length)value+=tick[tickAt++]*volume*.55;
                        if(celebrating && found){
                            if(winAt<win.length)value+=win[winAt++]*volume*.65;
                            else if(meowAt<meow.length)value+=meow[meowAt++]*volume;
                            else {value+=purr[purrAt]*volume*.8;purrAt=(purrAt+1)%purr.length;}
                        }else if(found){value+=purr[purrAt]*volume*.8;purrAt=(purrAt+1)%purr.length;}
                    }
                    int pcm=(int)(Math.max(-1,Math.min(1,value))*32767);
                    block[b]=(byte)pcm;block[b+1]=(byte)(pcm>>8);
                }
                device.write(block,0,block.length);
            }
        }catch(Exception ex){if(running)status.accept("Audio unavailable · game remains playable ("+ex.getClass().getSimpleName()+")");}
        finally{SourceDataLine device=line;if(device!=null){device.stop();device.close();}running=false;}
    }
    @Override public synchronized void close(){
        closed=true;running=false;SourceDataLine device=line;
        if(device!=null)device.close(); // Unblocks a pending device.write; never joins on the EDT.
    }
}
