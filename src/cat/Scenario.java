package cat;

import cat.House.Cell;

/** Fixed targets verified by tests; selecting an algorithm never changes the scenario. */
public enum Scenario {
    RANDOM("Free play · random cat",null,"Explore freely. Replay keeps the same hiding place."),
    BREADTH("Demo 1 · Search nearby first",new Cell(13,6),"Watch BFS check nearby squares before distant ones. Its final route uses the fewest steps."),
    DEPTH("Demo 2 · Explore one branch",new Cell(3,13),"Watch DFS follow one branch before trying another. It may check extra squares and take a longer route."),
    WEIGHTED("Demo 3 · Steps versus effort",new Cell(11,14),"Wet floor takes more effort. Compare BFS's fewest steps with Dijkstra's lowest total cost.");
    public final Cell target;
    public final String explanation;
    private final String title;
    Scenario(String title,Cell target,String explanation){this.title=title;this.target=target;this.explanation=explanation;}
    @Override public String toString(){return title;}
}
