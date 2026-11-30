package cat;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;
import java.util.*;

/** Headless EDT integration: buttons, replay, timed walking, discovery and navigation. */
public final class GameTest {
    static Object field(Game g,String name)throws Exception{Field f=Game.class.getDeclaredField(name);f.setAccessible(true);return f.get(g);}
    static void require(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{
            Game game=new Game();javax.swing.Timer timer=(javax.swing.Timer)field(game,"timer");
            javax.swing.Timer pulse=(javax.swing.Timer)field(game,"pulse");
            try{
                JButton play=(JButton)field(game,"play"),step=(JButton)field(game,"step"),reset=(JButton)field(game,"reset"),hide=(JButton)field(game,"hide"),navigate=(JButton)field(game,"navigate");
                JComboBox<?> algorithms=(JComboBox<?>)field(game,"algorithm");Object target=field(game,"cat");
                for(Search.Algorithm a:Search.Algorithm.values()){
                    algorithms.setSelectedItem(a);require(target.equals(field(game,"cat")),"Switch preserves scenario");
                    step.doClick(0);require((int)field(game,"cursor")==1,"One step expands one vertex");
                    play.doClick(0);require(timer.isRunning(),"Start resumes");
                    play.doClick(0);require(!timer.isRunning(),"Pause stops timer");
                    play.doClick(0);
                    int ticks=0;
                    while(!(boolean)field(game,"found") && ticks++<30000)for(var listener:timer.getActionListeners())listener.actionPerformed(null);
                    require((boolean)field(game,"found"),"Animated search finds cat");require(!timer.isRunning(),"Found stops animation");
                    require(!play.isEnabled() && navigate.isEnabled(),"Found enables navigation");
                    navigate.doClick(0);ticks=0;
                    while(timer.isRunning() && ticks++<1000)for(var listener:timer.getActionListeners())listener.actionPerformed(null);
                    require(field(game,"owner").equals(target),"Navigation reaches cat");
                    reset.doClick(0);require(target.equals(field(game,"cat")),"Replay preserves cat");require(!(boolean)field(game,"found"),"Replay hides cat");
                }
                require(((Map<?,?>)field(game,"comparisons")).size()==3,"All three comparison rows retained");
                hide.doClick(0);require(!target.equals(field(game,"cat")),"New scenario changes cat");
                require(((Map<?,?>)field(game,"comparisons")).isEmpty(),"New scenario clears comparisons");
                System.out.println("PASS: EDT integration for all algorithms, step, pause, resume, replay, navigation and randomization.");
            }finally{timer.stop();pulse.stop();}
        }catch(Exception e){throw new RuntimeException(e);}});
    }
}
