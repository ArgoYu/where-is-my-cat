package cat;

import java.util.*;
import java.lang.reflect.Field;
import javax.swing.*;
import cat.Search.*;

/** Scenario guarantees, trace semantics, heap mutations, and action-by-action GUI integration. */
public class TeachingTest {
    private static int checks;
    private static void check(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    private static Object field(Object object,String name)throws Exception{Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}
    public static void main(String[] args)throws Exception{
        House house=new House();
        for(var target:house.hidingPlaces)for(Algorithm a:Algorithm.values()){
            Result traced=Search.run(house,house.entrance,target,a),plain=Search.solve(house,house.entrance,target,a);
            check(plain.steps().isEmpty(),"Pure calculation stores no animation snapshots");
            check(plain.path().equals(traced.path()) && plain.cost()==traced.cost(),"Pure and traced routes identical");
            check(plain.expanded()==traced.steps().size() && plain.inspected()==traced.inspected(),"Pure counts match replay");
            for(Step step:traced.steps()){
                check(step.events().stream().filter(e->e.phase()==Phase.INSPECT).count()==1,"One inspection per expansion");
                check(step.events().getLast().frontier().equals(step.frontier()),"Final event is actual frontier");
                for(Event event:step.events()){
                    check(event.codeLine()>=0 && event.codeLine()<4,"Valid pseudocode highlight");
                    if(a==Algorithm.DIJKSTRA)check(event.frontier().size()==event.heap().size(),"Tree and array describe same heap");
                }
            }
        }
        var breadth=Search.solve(house,house.entrance,Scenario.BREADTH.target,Algorithm.BFS);
        check(breadth.path().size()-1==4,"Nearby BFS scene has four-edge route");
        var detourBfs=Search.solve(house,house.entrance,Scenario.DEPTH.target,Algorithm.BFS);
        var detourDfs=Search.solve(house,house.entrance,Scenario.DEPTH.target,Algorithm.DFS);
        check(detourDfs.expanded()>detourBfs.expanded() && detourDfs.path().size()>detourBfs.path().size(),"DFS demonstration takes a deeper detour");
        var wetBfs=Search.solve(house,house.entrance,Scenario.WEIGHTED.target,Algorithm.BFS);
        var wetDij=Search.solve(house,house.entrance,Scenario.WEIGHTED.target,Algorithm.DIJKSTRA);
        check(wetBfs.path().size()<wetDij.path().size() && wetBfs.cost()>wetDij.cost(),"Weighted demo: fewer moves versus lower cost");
        MinHeap<Integer> heap=new MinHeap<>();var changes=new ArrayList<MinHeap.Change<Integer>>();heap.setListener(changes::add);
        for(int n:new int[]{9,4,8,2,7,1,6,3,5})heap.add(n,n);
        while(!heap.isEmpty())heap.remove();
        check(changes.stream().anyMatch(c->c.operation().startsWith("Sift up")),"Real sift-up events");
        check(changes.stream().anyMatch(c->c.operation().startsWith("Sift down")),"Real sift-down events");
        check(changes.getFirst().entries().size()==1 && changes.getFirst().entries().getFirst().value()==9,"Mutation snapshots remain immutable");
        SwingUtilities.invokeAndWait(()->{
            Game game=new Game();
            try{
                @SuppressWarnings("unchecked") JComboBox<Scenario> scenes=(JComboBox<Scenario>)field(game,"scenario");
                @SuppressWarnings("unchecked") JComboBox<Algorithm> algorithms=(JComboBox<Algorithm>)field(game,"algorithm");
                JCheckBox lesson=(JCheckBox)field(game,"lessonMode");JButton step=(JButton)field(game,"step"),replay=(JButton)field(game,"reset");
                scenes.setSelectedItem(Scenario.BREADTH);Object fixed=field(game,"cat");lesson.doClick(0);
                step.doClick(0);check((int)field(game,"cursor")==0 && ((Set<?>)field(game,"visited")).isEmpty(),"First action removes without inspecting");
                step.doClick(0);check(((Set<?>)field(game,"visited")).size()==1,"Second action inspects exactly one vertex");
                replay.doClick(0);check((int)field(game,"eventCursor")==0 && (int)field(game,"walkedEdges")==0,"Replay clears action and walking counters");
                for(Scenario scene:new Scenario[]{Scenario.BREADTH,Scenario.DEPTH,Scenario.WEIGHTED}){
                    scenes.setSelectedItem(scene);
                    for(Algorithm a:Algorithm.values()){
                        algorithms.setSelectedItem(a);check(scene.target.equals(field(game,"cat")),"Algorithm switch preserves fixed scenario");
                        int actions=0;while(!(boolean)field(game,"found") && actions++<10000)step.doClick(0);
                        check((boolean)field(game,"found"),"Action-by-action search terminates");
                        Result result=(Result)field(game,"result");
                        check(((Set<?>)field(game,"visited")).size()==result.expanded(),"Action replay expands same vertices");
                        check((int)field(game,"walkedEdges")>=result.path().size()-1,"Owner walking counted separately from final path");
                        check((int)field(game,"walkedCost")>=(int)field(game,"walkedEdges"),"Walking entry cost tracked");
                        replay.doClick(0);
                    }
                }
                JButton randomize=(JButton)field(game,"hide");randomize.doClick(0);
                check(scenes.getSelectedItem()==Scenario.RANDOM,"Hide new returns to free play");
            }catch(Exception ex){throw new RuntimeException(ex);}finally{game.disposeGame();}
        });
        System.out.println("PASS: "+checks+" teaching checks: pure/traced equivalence, fixed scene guarantees, heap swaps and all nine classroom runs.");
    }
}
