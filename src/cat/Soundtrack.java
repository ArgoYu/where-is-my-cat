package cat;

import java.io.*;
import java.nio.file.*;
import java.util.Random;
import javax.sound.sampled.*;

/** Original AI-composed chip tune and synthesized cat voices. No recordings or downloads. */
public final class Soundtrack {
    public static final int RATE=22050;
    public static final AudioFormat FORMAT=new AudioFormat(RATE,16,1,true,false);
    private static final double TAU=2*Math.PI;
    private Soundtrack() {}
    private static double hz(int midi){return 440*Math.pow(2,(midi-69)/12.0);}
    private static double pulse(double phase,double duty){return phase%1<duty ? 1 : -1;}
    private static double triangle(double phase){return 1-4*Math.abs(phase%1-.5);}
    private static double envelope(double t,double duration){
        return Math.max(0,Math.min(1,t/.006)*Math.min(1,(duration-t)/.025));
    }
    private static float chip(double value){return Math.round(Math.max(-1,Math.min(1,value))*127)/127f;}
    /** Eight bars, C-Am-F-G twice, 104 BPM; pulse lead, arpeggio, triangle bass, soft noise percussion. */
    public static float[] music(){
        int[][] melody={
            {76,79,81,79,76,74,72,74}, {76,0,79,84,83,79,76,0},
            {76,81,84,83,81,79,76,74}, {72,76,81,79,76,0,74,0},
            {77,81,84,81,79,77,76,74}, {72,0,77,79,81,79,77,0},
            {74,79,83,86,84,83,79,74}, {76,79,74,71,72,0,0,0}};
        int[][] chords={{60,64,67},{57,60,64},{53,57,60},{55,59,62}};
        double beat=60.0/104,bar=beat*4;
        float[] samples=new float[(int)Math.round(8*bar*RATE)]; Random noise=new Random(350);
        for(int i=0;i<samples.length;i++){
            double t=i/(double)RATE;int b=Math.min(7,(int)(t/bar));double within=t-b*bar;
            int slot=Math.min(7,(int)(within/(beat/2)));double local=within-slot*beat/2;
            int note=melody[b][slot];int[] chord=chords[b/2];
            double lead=note==0?0:.22*pulse(local*hz(note),.25)*envelope(local,beat/2)*Math.exp(-2*local);
            double eighth=within%(beat/2);
            double arp=.075*pulse(eighth*hz(chord[slot%3]+12),.5)*envelope(eighth,beat/2)*Math.exp(-5*eighth);
            double bassTime=within%beat;int bassNote=chord[0]-12+( ((int)(within/beat)%2==1)?7:0 );
            double bass=.17*triangle(bassTime*hz(bassNote))*envelope(bassTime,beat)*Math.exp(-2*bassTime);
            double hat=.035*(noise.nextDouble()*2-1)*Math.exp(-90*eighth)*envelope(eighth,beat/2);
            samples[i]=chip(lead+arp+bass+hat);
        }
        return samples;
    }
    public static float[] search(int variant){
        float[] out=new float[(int)(RATE*.055)];double phase=0;
        for(int i=0;i<out.length;i++){
            double t=i/(double)RATE;phase+=(610+variant%4*85+850*t)/RATE;
            out[i]=chip(.23*triangle(phase)*envelope(t,.055)*Math.exp(-35*t));
        }return out;
    }
    public static float[] celebration(){
        float[] out=new float[(int)(RATE*.66)];int[] notes={72,76,79,84};
        for(int i=0;i<out.length;i++){
            double t=i/(double)RATE;double v=0;
            for(int n=0;n<4;n++){
                double local=t-n*.095;if(local>=0 && local<.32)
                    v+=.16*pulse(local*hz(notes[n]),.25)*envelope(local,.32)*Math.exp(-6*local);
            }out[i]=chip(v);
        }return out;
    }
    /** Voiced rising/falling pitch plus three moving formants: a playful synthetic 'me-ow'. */
    public static float[] meow(){
        double duration=1.05,phase=0;float[] out=new float[(int)(RATE*duration)];
        Random noise=new Random(19);
        for(int i=0;i<out.length;i++){
            double t=i/(double)RATE,u=t/duration;
            double pitch=440+240*Math.sin(Math.PI*Math.pow(u,.7))-190*u+9*Math.sin(TAU*7*t);
            phase+=pitch/RATE;double voice=0;
            double vowel=1/(1+Math.exp(-(u-.45)*15));
            double f1=850-350*vowel,f2=1900-950*vowel;
            for(int harmonic=1;harmonic<=12;harmonic++){
                double f=pitch*harmonic;
                double weight=.15/harmonic+Math.exp(-Math.pow((f-f1)/260,2))*.34
                    +Math.exp(-Math.pow((f-f2)/380,2))*.22;
                voice+=weight*Math.sin(TAU*phase*harmonic);
            }
            double env=envelope(t,duration)*Math.pow(Math.sin(Math.PI*u),.65);
            out[i]=(float)(.42*env*(voice+.025*(noise.nextDouble()*2-1)));
        }return out;
    }
    /** 3.2-second breathing loop, 25 Hz rough voiced rumble, with soft attack/release at the seam. */
    public static float[] purr(){
        double duration=3.2;float[] out=new float[(int)(RATE*duration)];Random noise=new Random(73);double smooth=0;
        for(int i=0;i<out.length;i++){
            double t=i/(double)RATE;smooth=.91*smooth+.09*(noise.nextDouble()*2-1);
            double breath=.6+.4*Math.sin(TAU*t/duration-Math.PI/2);
            double rumble=Math.sin(TAU*25*t)+.38*Math.sin(TAU*50*t)+.18*Math.sin(TAU*100*t);
            out[i]=(float)(.22*breath*envelope(t,duration)*(rumble+smooth*2.2));
        }return out;
    }
    public static void writeWav(Path path,float[] samples)throws IOException{
        byte[] pcm=new byte[samples.length*2];
        for(int i=0;i<samples.length;i++){
            int value=(int)(Math.max(-1,Math.min(1,samples[i]))*32767);
            pcm[2*i]=(byte)value;pcm[2*i+1]=(byte)(value>>8);
        }
        try(var stream=new AudioInputStream(new ByteArrayInputStream(pcm),FORMAT,samples.length)){
            AudioSystem.write(stream,AudioFileFormat.Type.WAVE,path.toFile());
        }
    }
    /** A short listening sample: music, three inspections, discovery, meow, then purr. */
    public static float[] preview(){
        float[] out=new float[RATE*10],music=music(),win=celebration(),meow=meow(),purr=purr();
        for(int i=0;i<out.length;i++)out[i]=music[i%music.length]*(i<3*RATE?.35f:.16f);
        for(int n=0;n<3;n++)overlay(out,search(n),(int)((1+n*.45)*RATE),.5f);
        int at=3*RATE;overlay(out,win,at,.7f);at+=win.length;overlay(out,meow,at,1);at+=meow.length;
        for(int i=at;i<out.length;i++)out[i]+=purr[(i-at)%purr.length]*.8f;
        for(int i=out.length-RATE/3;i<out.length;i++)out[i]*=(out.length-i)/(float)(RATE/3);
        return out;
    }
    private static void overlay(float[] out,float[] sound,int at,float gain){
        for(int i=0;i<sound.length && at+i<out.length;i++)out[at+i]+=sound[i]*gain;
    }
    public static void main(String[] args)throws IOException{
        Path directory=Path.of(args.length==0?"build/audio":args[0]);Files.createDirectories(directory);
        writeWav(directory.resolve("little-paws-8bit.wav"),music());
        writeWav(directory.resolve("search.wav"),search(0));writeWav(directory.resolve("found.wav"),celebration());
        writeWav(directory.resolve("meow.wav"),meow());writeWav(directory.resolve("purr.wav"),purr());
        writeWav(directory.resolve("sound-preview.wav"),preview());
        System.out.println("Exported original soundtrack and synthesized effects to "+directory);
    }
}
