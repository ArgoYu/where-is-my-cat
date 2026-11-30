package cat;

import java.util.*;
import cat.House.Cell;

public final class Search {
    public enum Algorithm { BFS, DFS, DIJKSTRA }
    public enum Phase { REMOVE, INSPECT, ADD, RELAX, HEAP, SKIP, FOUND }
    public record HeapNode(Cell cell,int cost) {}
    public record Event(Phase phase,int codeLine,String message,List<String> frontier,List<HeapNode> heap,int first,int second) {}
    public record Step(Cell cell,List<String> frontier,int inspected,List<Event> events) {}
    public record Result(Algorithm algorithm,List<Step> steps,List<Cell> path,int cost,long nanos,int expanded,int inspected) {
        public boolean found(){return !path.isEmpty();}
    }
    public static Result run(House h,Cell start,Cell target,Algorithm algorithm){return execute(h,start,target,algorithm,true);}
    /** Same algorithms without snapshots, strings or animation events (also used for walking routes). */
    public static Result solve(House h,Cell start,Cell target,Algorithm algorithm){return execute(h,start,target,algorithm,false);}
    private static List<HeapNode> nodes(MinHeap<Cell> heap){return heap.snapshot().stream().map(e->new HeapNode(e.value(),e.priority())).toList();}
    private static List<String> frontier(Algorithm a,ArrayDeque<Cell> deque,MinHeap<Cell> heap){
        if(a==Algorithm.DIJKSTRA)return heap.snapshot().stream().map(e->"("+e.value()+") : "+e.priority()).toList();
        var copy=new ArrayList<>(deque);if(a==Algorithm.DFS)Collections.reverse(copy);
        return copy.stream().map(c->"("+c+")").toList();
    }
    private static Result execute(House house,Cell start,Cell target,Algorithm algorithm,boolean traced){
        long begin=System.nanoTime();
        var deque=new ArrayDeque<Cell>();var heap=new MinHeap<Cell>();
        var distance=new HashMap<Cell,Integer>();var parent=new HashMap<Cell,Cell>();
        var discovered=new HashSet<Cell>();var settled=new HashSet<Cell>();var steps=new ArrayList<Step>();
        deque.add(start);heap.add(start,0);distance.put(start,0);discovered.add(start);
        int inspected=0;boolean found=false;
        // Heap mutation callbacks are enabled only for teaching traces, never pure computation.
        List<Event> events=new ArrayList<>(),skipped=new ArrayList<>();int[] heapLine={0};
        if(traced && algorithm==Algorithm.DIJKSTRA)heap.setListener(change->{
            var snapshot=change.entries().stream().map(e->new HeapNode(e.value(),e.priority())).toList();
            events.add(new Event(Phase.HEAP,heapLine[0],change.operation(),
                change.entries().stream().map(e->"("+e.value()+") : "+e.priority()).toList(),snapshot,change.first(),change.second()));
        });
        while(algorithm==Algorithm.DIJKSTRA?!heap.isEmpty():!deque.isEmpty()){
            events.clear();heapLine[0]=0;Cell current;
            if(algorithm==Algorithm.DIJKSTRA){
                var entry=heap.remove();current=entry.value();
                if(settled.contains(current) || entry.priority()!=distance.get(current)){
                    // Carry skipped-entry events into the next expansion so the lesson does not hide work.
                    // Snapshots from this removal are attached below to the next real vertex.
                    if(traced){skipped.addAll(events);skipped.add(event(Phase.SKIP,0,"Skip the outdated record for ("+current+"); a better route is already saved.",algorithm,deque,heap));}
                    continue;
                }
            }else current=algorithm==Algorithm.BFS?deque.removeFirst():deque.removeLast();
            if(traced && !skipped.isEmpty()){events.addAll(0,skipped);skipped.clear();}
            settled.add(current);
            if(traced)events.add(event(Phase.REMOVE,0,"Remove ("+current+") from the "+switch(algorithm){case BFS->"front of the waiting line (queue)";case DFS->"newest end of the waiting list (stack)";case DIJKSTRA->"lowest-cost waiting list";}+".",algorithm,deque,heap));
            if(house.hidingPlaces.contains(current))inspected++;
            if(traced)events.add(event(Phase.INSPECT,1,"Inspect ("+current+")"+(house.hidingPlaces.contains(current)?" and check this hiding spot.":"; this is an ordinary floor cell."),algorithm,deque,heap));
            found=current.equals(target);
            if(found){if(traced)events.add(event(Phase.FOUND,2,"Cat found! Stop and use the saved previous squares to show the route.",algorithm,deque,heap));}
            else{
                var neighbors=house.neighbors(current);if(algorithm==Algorithm.DFS)Collections.reverse(neighbors);
                for(Cell next:neighbors){
                    int candidate=distance.get(current)+house.cost(next);
                    if(algorithm==Algorithm.DIJKSTRA){
                        if(!settled.contains(next) && candidate<distance.getOrDefault(next,Integer.MAX_VALUE)){
                            int previous=distance.getOrDefault(next,Integer.MAX_VALUE);
                            distance.put(next,candidate);parent.put(next,current);heapLine[0]=3;
                            if(traced)events.add(event(Phase.RELAX,3,"Update cost for ("+next+"): "+(previous==Integer.MAX_VALUE?"not reached yet":previous)+" -> "+candidate+" = "+distance.get(current)+" + entry cost "+house.cost(next)+". Remember the previous square.",algorithm,deque,heap));
                            heap.add(next,candidate);
                        }
                    }else if(discovered.add(next)){
                        distance.put(next,candidate);parent.put(next,current);deque.addLast(next);
                        if(traced)events.add(event(Phase.ADD,3,(algorithm==Algorithm.BFS?"Add to the queue":"Add to the stack")+" a new nearby square ("+next+"). Remember that we reached it from ("+current+").",algorithm,deque,heap));
                    }
                }
            }
            if(traced)steps.add(new Step(current,frontier(algorithm,deque,heap),inspected,List.copyOf(events)));
            if(found)break;
        }
        var path=new ArrayList<Cell>();
        if(found){Cell c=target;while(c!=null){path.add(c);c=parent.get(c);}Collections.reverse(path);}
        return new Result(algorithm,List.copyOf(steps),List.copyOf(path),house.pathCost(path),System.nanoTime()-begin,settled.size(),inspected);
    }
    private static Event event(Phase phase,int line,String message,Algorithm a,ArrayDeque<Cell> q,MinHeap<Cell> heap){
        return new Event(phase,line,message,frontier(a,q,heap),a==Algorithm.DIJKSTRA?nodes(heap):List.of(),-1,-1);
    }
}
