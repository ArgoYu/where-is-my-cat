package cat;

import cat.House.Cell;

/** Fixed targets verified by tests; selecting an algorithm never changes the scenario. */
public enum Scenario {
    RANDOM("Free play · random cat",null,"Explore freely. Replay keeps the same hiding place."),
    BREADTH("Demo 1 · BFS layers",new Cell(13,6),"Compare hop-by-hop exploration with DFS. BFS guarantees a path with the fewest edges."),
    DEPTH("Demo 2 · DFS detour",new Cell(3,13),"DFS follows its first branch deeply before exploring elsewhere. Watch the stack and the extra exploration."),
    WEIGHTED("Demo 3 · Cost versus steps",new Cell(11,14),"A short route crosses wet floor. Compare BFS's fewest moves with Dijkstra's minimum entry cost.");
    public final Cell target;
    public final String explanation;
    private final String title;
    Scenario(String title,Cell target,String explanation){this.title=title;this.target=target;this.explanation=explanation;}
    @Override public String toString(){return title;}
}
