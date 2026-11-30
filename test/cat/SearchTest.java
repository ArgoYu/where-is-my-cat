package cat;

import java.util.*;
import cat.House.Cell;
import cat.Search.*;

/** Dependency-free executable regression suite with independent shortest-path oracles. */
public final class SearchTest {
    private static int checks;
    private static void check(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    public static void main(String[] args){
        House house=new House();
        var vertices=new ArrayList<Cell>();
        for(int y=0;y<House.HEIGHT;y++)for(int x=0;x<House.WIDTH;x++)if(house.cost(new Cell(x,y))>0)vertices.add(new Cell(x,y));
        // Bellman-Ford reference, independent of the production heap and search loop.
        Map<Cell,Integer> weighted=new HashMap<>(),hops=new HashMap<>();
        weighted.put(house.entrance,0);hops.put(house.entrance,0);
        for(int i=1;i<vertices.size();i++){
            boolean changed=false;
            for(Cell v:vertices)for(Cell n:house.neighbors(v)){
                int d=weighted.getOrDefault(v,100000)+house.cost(n);
                if(d<weighted.getOrDefault(n,100000)){weighted.put(n,d);changed=true;}
                int h=hops.getOrDefault(v,100000)+1;
                if(h<hops.getOrDefault(n,100000)){hops.put(n,h);changed=true;}
            }
            if(!changed)break;
        }
        check(weighted.size()==vertices.size(),"All walkable vertices reachable");
        boolean weightedDifference=false;
        for(Cell target:house.hidingPlaces) {
            check(house.cost(target)>0,"Hiding spot walkable");
            for(Algorithm a:Algorithm.values()){
                Result r=Search.run(house,house.entrance,target,a);
                check(r.found(),a+" finds "+target);
                check(r.path().getFirst().equals(house.entrance),"Path starts at entrance");
                check(r.path().getLast().equals(target),"Path reaches target");
                check(r.cost()==house.pathCost(r.path()),"Path cost matches");
                for(int i=1;i<r.path().size();i++)check(house.neighbors(r.path().get(i-1)).contains(r.path().get(i)),"Legal movement");
                Set<Cell> visited=new HashSet<>();
                int inspections=0;
                for(Step step:r.steps()){
                    check(visited.add(step.cell()),"No repeated expansions");
                    if(house.hidingPlaces.contains(step.cell()))inspections++;
                    check(step.inspected()==inspections,"Inspection count");
                }
                check(r.steps().getLast().cell().equals(target),"Stops exactly at target");
                if(a==Algorithm.BFS)check(r.path().size()-1==hops.get(target),"BFS minimum hops");
                if(a==Algorithm.DIJKSTRA)check(r.cost()==weighted.get(target),"Dijkstra minimum cost");
            }
            Result bfs=Search.run(house,house.entrance,target,Algorithm.BFS);
            Result dij=Search.run(house,house.entrance,target,Algorithm.DIJKSTRA);
            weightedDifference|=bfs.cost()>dij.cost();
            check(bfs.steps().equals(Search.run(house,house.entrance,target,Algorithm.BFS).steps()),"Repeat scenario deterministic");
        }
        check(weightedDifference,"Map demonstrates weighted route difference");
        for(Algorithm a:Algorithm.values()){
            check(Search.run(house,house.entrance,house.entrance,a).path().size()==1,"Start equals target");
            check(!Search.run(house,house.entrance,new Cell(0,0),a).found(),"Unreachable target terminates");
        }
        MinHeap<Integer> heap=new MinHeap<>();Random random=new Random(13);List<Integer> expected=new ArrayList<>();
        for(int i=0;i<1000;i++){int n=random.nextInt(100);heap.add(n,n);expected.add(n);}
        Collections.sort(expected);for(int n:expected)check(heap.remove().value()==n,"Heap sorted order");
        check(heap.isEmpty(),"Heap drained");heap.add(5,1);heap.add(6,1);check(heap.remove().value()==5,"Stable equal priorities");
        System.out.println("PASS: "+checks+" checks, all 12 hiding spots, three algorithms, independent shortest-path oracles.");
    }
}
