package cat;

import java.util.*;
import cat.House.Cell;

public final class Search {
    public enum Algorithm { BFS, DFS, DIJKSTRA }
    public record Step(Cell cell, List<String> frontier, int inspected) {}
    public record Result(Algorithm algorithm, List<Step> steps, List<Cell> path, int cost, long nanos) {
        public boolean found() { return !path.isEmpty(); }
    }
    /** The target is checked only after a vertex is removed for inspection; no heuristic uses it. */
    public static Result run(House house, Cell start, Cell target, Algorithm algorithm) {
        long begin=System.nanoTime();
        var deque=new ArrayDeque<Cell>(); var heap=new MinHeap<Cell>();
        var distance=new HashMap<Cell,Integer>(); var parent=new HashMap<Cell,Cell>();
        var discovered=new HashSet<Cell>(); var settled=new HashSet<Cell>();
        var steps=new ArrayList<Step>();
        deque.add(start); heap.add(start,0); distance.put(start,0); discovered.add(start);
        int inspected=0; boolean found=false;
        while(algorithm==Algorithm.DIJKSTRA ? !heap.isEmpty() : !deque.isEmpty()) {
            Cell current;
            if(algorithm==Algorithm.DIJKSTRA) {
                var entry=heap.remove(); current=entry.value();
                if(settled.contains(current) || entry.priority()!=distance.get(current)) continue;
            } else current=algorithm==Algorithm.BFS ? deque.removeFirst() : deque.removeLast();
            settled.add(current);
            if(house.hidingPlaces.contains(current)) inspected++;
            found=current.equals(target);
            if(!found) {
                var neighbors=house.neighbors(current);
                // Reverse push order makes DFS visit north first, like BFS.
                if(algorithm==Algorithm.DFS) Collections.reverse(neighbors);
                for(Cell next:neighbors) {
                    int candidate=distance.get(current)+house.cost(next);
                    if(algorithm==Algorithm.DIJKSTRA) {
                        if(!settled.contains(next) && candidate<distance.getOrDefault(next,Integer.MAX_VALUE)) {
                            distance.put(next,candidate); parent.put(next,current); heap.add(next,candidate);
                        }
                    } else if(discovered.add(next)) {
                        distance.put(next,candidate); parent.put(next,current); deque.addLast(next);
                    }
                }
            }
            List<String> frontier;
            if(algorithm==Algorithm.DIJKSTRA) frontier=heap.snapshot().stream()
                .map(e->"("+e.value()+") : "+e.priority()).toList();
            else {
                var copy=new ArrayList<>(deque); if(algorithm==Algorithm.DFS) Collections.reverse(copy);
                frontier=copy.stream().map(c->"("+c+")").toList();
            }
            steps.add(new Step(current,frontier,inspected));
            if(found) break;
        }
        var path=new ArrayList<Cell>();
        if(found) { Cell c=target; while(c!=null) { path.add(c); c=parent.get(c); } Collections.reverse(path); }
        return new Result(algorithm,List.copyOf(steps),List.copyOf(path),house.pathCost(path),System.nanoTime()-begin);
    }
}
