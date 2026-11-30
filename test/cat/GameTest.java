package cat;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;
import java.util.*;

/** Headless EDT integration: buttons, replay, timed walking, discovery and navigation. */
public final class GameTest {
    static Object field(Object g,String name)throws Exception{Field f=g.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(g);}
    static void require(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{
            Game game=new Game();javax.swing.Timer timer=(javax.swing.Timer)field(game,"timer");
            try{
                JButton play=(JButton)field(game,"play"),step=(JButton)field(game,"step"),reset=(JButton)field(game,"reset"),hide=(JButton)field(game,"hide"),navigate=(JButton)field(game,"navigate");
                AudioEngine audio=(AudioEngine)field(game,"audio");
                JCheckBox musicToggle=(JCheckBox)field(game,"musicToggle"),effectsToggle=(JCheckBox)field(game,"effectsToggle");
                musicToggle.doClick(0);require(!(boolean)field(audio,"musicEnabled"),"Music can be muted independently");
                musicToggle.doClick(0);effectsToggle.doClick(0);require(!(boolean)field(audio,"effectsEnabled"),"SFX can be muted independently");
                effectsToggle.doClick(0);((JSlider)field(game,"volume")).setValue(23);require(Math.abs((float)field(audio,"volume")-.23f)<.001,"Master volume connected");
                JComboBox<?> algorithms=(JComboBox<?>)field(game,"algorithm");Object target=field(game,"cat");
                for(Search.Algorithm a:Search.Algorithm.values()){
                    algorithms.setSelectedItem(a);require(target.equals(field(game,"cat")),"Switch preserves scenario");
                    step.doClick(0);require((int)field(game,"cursor")==1,"One step expands one vertex");
                    require(((java.util.concurrent.atomic.AtomicInteger)field(audio,"pendingTick")).get()==1,"Inspection emits one audio cue");
                    play.doClick(0);require(timer.isRunning(),"Start resumes");
                    play.doClick(0);require(!timer.isRunning(),"Pause stops timer");
                    play.doClick(0);
                    int ticks=0;
                    while(!(boolean)field(game,"found") && ticks++<30000)for(var listener:timer.getActionListeners())listener.actionPerformed(null);
                    require((boolean)field(game,"found"),"Animated search finds cat");require(!timer.isRunning(),"Found stops animation");
                    require((boolean)field(audio,"found"),"Discovery triggers cat audio");
                    require(!play.isEnabled() && navigate.isEnabled(),"Found enables navigation");
                    navigate.doClick(0);ticks=0;
                    while(timer.isRunning() && ticks++<1000)for(var listener:timer.getActionListeners())listener.actionPerformed(null);
                    require(field(game,"owner").equals(target),"Navigation reaches cat");
                    reset.doClick(0);require(target.equals(field(game,"cat")),"Replay preserves cat");require(!(boolean)field(game,"found"),"Replay hides cat");
                    require(!(boolean)field(audio,"found") && ((java.util.concurrent.atomic.AtomicInteger)field(audio,"pendingTick")).get()==-1,"Replay cancels discovery audio");
                }
                require(((Map<?,?>)field(game,"comparisons")).size()==3,"All three comparison rows retained");
                hide.doClick(0);require(!target.equals(field(game,"cat")),"New scenario changes cat");
                require(((Map<?,?>)field(game,"comparisons")).isEmpty(),"New scenario clears comparisons");
                System.out.println("PASS: EDT integration for all algorithms, step, pause, resume, replay, navigation and randomization.");
            }finally{game.disposeGame();}
        }catch(Exception e){throw new RuntimeException(e);}});
    }
}
