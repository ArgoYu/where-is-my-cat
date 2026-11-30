package cat;

import java.nio.file.*;
import java.util.*;
import javax.sound.sampled.*;

/** Verify generated audio, loop seams, PCM export and fail-soft mixer behavior without a sound device. */
public final class SoundtrackTest {
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        float[][] sounds={Soundtrack.music(),Soundtrack.search(0),Soundtrack.celebration(),Soundtrack.meow(),Soundtrack.purr()};
        for(float[] sound:sounds){
            double power=0;float peak=0;
            for(float sample:sound){check(Float.isFinite(sample),"Finite samples");peak=Math.max(peak,Math.abs(sample));power+=sample*sample;}
            check(peak<.99,"No clipping");check(power/sound.length>.00001,"Audible signal");
            check(Math.abs(sound[0])<.001 && Math.abs(sound[sound.length-1])<.01,"Soft attack and release / loop seam");
        }
        check(sounds[0].length>Soundtrack.RATE*18,"Full eight-bar music loop");
        check(Arrays.equals(sounds[0],Soundtrack.music()),"Deterministic soundtrack");
        for(float sample:sounds[0])check(Math.abs(sample*127-Math.round(sample*127))<.0001,"8-bit music quantization");
        Path file=Files.createTempFile("cat-audio-",".wav");
        try{
            Soundtrack.writeWav(file,sounds[3]);
            try(AudioInputStream stream=AudioSystem.getAudioInputStream(file.toFile())){
                check(stream.getFormat().getSampleRate()==Soundtrack.RATE,"WAV sample rate");
                check(stream.getFormat().getSampleSizeInBits()==16,"PCM output resolution");
                check(stream.getFrameLength()==sounds[3].length,"WAV duration");
            }
        }finally{Files.deleteIfExists(file);}
        // A disposed engine must never acquire hardware if start is called later.
        AudioEngine engine=new AudioEngine(message->{throw new AssertionError("Disposed engine starts no audio");});
        engine.setVolume(-1);engine.setVolume(2);engine.setMusic(false);engine.setEffects(false);
        engine.searched(1);engine.found();engine.reset();engine.close();engine.start();engine.close();
        System.out.println("PASS: five synthesized sounds, quantization, signal levels, loop seams, deterministic composition, WAV export and audio lifecycle.");
    }
}
