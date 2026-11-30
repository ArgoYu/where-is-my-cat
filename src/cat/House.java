package cat;

import java.util.*;

/** Immutable house graph. Edge weight is the cost of entering the destination. */
public final class House {
    public record Cell(int x, int y) {
        @Override public String toString() { return x + "," + y; }
    }
    public record Furniture(int x, int y, int w, int h, String kind) {}
    public static final int WIDTH = 25, HEIGHT = 19;
    private final int[][] costs = new int[HEIGHT][WIDTH];
    public final Cell entrance = new Cell(12, 9);
    public final List<Furniture> furniture = List.of(
        new Furniture(2,2,3,2,"SOFA"), new Furniture(6,5,1,1,"BOX"),
        new Furniture(10,2,3,3,"BED"), new Furniture(14,5,1,2,"CLOSET"),
        new Furniture(19,2,3,1,"WORKBENCH"), new Furniture(22,5,1,1,"TOOLBOX"),
        new Furniture(18,4,3,2,"CAR"),
        new Furniture(1,12,3,1,"COUNTER"), new Furniture(5,15,2,2,"TABLE"),
        new Furniture(9,12,3,2,"TUB"), new Furniture(14,16,1,1,"SINK"),
        new Furniture(18,12,2,2,"CHAIR"), new Furniture(22,16,1,1,"BOX"),
        new Furniture(1,5,2,1,"TV"), new Furniture(4,5,1,1,"COFFEE_TABLE"),
        new Furniture(6,2,1,1,"LAMP"), new Furniture(6,3,1,1,"PLANT"),
        new Furniture(9,2,1,1,"NIGHTSTAND"), new Furniture(14,2,1,1,"PLANT"),
        new Furniture(6,12,1,2,"FRIDGE"), new Furniture(1,15,2,2,"STOVE"),
        new Furniture(14,12,1,2,"TOILET"), new Furniture(9,16,2,1,"TOWELS"),
        new Furniture(21,12,2,2,"BOOKCASE"), new Furniture(17,12,1,1,"LAMP"),
        new Furniture(20,15,1,1,"COFFEE_TABLE"), new Furniture(17,16,1,1,"PLANT"));
    public final List<Cell> hidingPlaces = List.of(new Cell(3,4), new Cell(6,6),
        new Cell(11,5), new Cell(13,6), new Cell(20,3), new Cell(21,5),
        new Cell(3,13), new Cell(5,14), new Cell(11,14), new Cell(13,16),
        new Cell(19,14), new Cell(22,15));

    public House() {
        for (int y=1;y<HEIGHT-1;y++) for(int x=1;x<WIDTH-1;x++) {
            boolean wall = (x==8 || x==16) && y!=9 && y!=8;
            wall |= (y==7 || y==11) && x!=4 && x!=12 && x!=20;
            costs[y][x] = wall ? 0 : 1;
            if(!wall && y>=3 && y<=6 && x>=2 && x<=6) costs[y][x]=2;
            if(!wall && y>=13 && y<=15 && x>=11 && x<=12) costs[y][x]=5;
            if(!wall && x>=18 && y>=4 && y<=6) costs[y][x]=3;
        }
        for(Furniture f:furniture) for(int y=f.y;y<f.y+f.h;y++)
            for(int x=f.x;x<f.x+f.w;x++) costs[y][x]=0;
    }
    public int cost(Cell c) {
        return c.x<0 || c.y<0 || c.x>=WIDTH || c.y>=HEIGHT ? 0 : costs[c.y][c.x];
    }
    public List<Cell> neighbors(Cell c) {
        var out = new ArrayList<Cell>();
        for(int[] d:new int[][]{{0,-1},{1,0},{0,1},{-1,0}}) {
            Cell n=new Cell(c.x+d[0], c.y+d[1]); if(cost(n)>0) out.add(n);
        }
        return out;
    }
    public int pathCost(List<Cell> path) {
        int sum=0; for(int i=1;i<path.size();i++) sum+=cost(path.get(i)); return sum;
    }
}
