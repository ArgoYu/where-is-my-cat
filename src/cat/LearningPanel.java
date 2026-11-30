package cat;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import cat.Search.*;
import cat.Search.Event;

/** Notebook tabs keep classroom explanations separate from the cozy house map. */
final class LearningPanel extends JTabbedPane {
    private final JList<String> code=new JList<>();
    private final JTextArea explanation=new JTextArea(),heapCaption=new JTextArea();
    private final HeapView tree=new HeapView();
    LearningPanel(JTextArea frontier,JLabel stats,JTextArea history){
        setFont(new Font("SansSerif",Font.PLAIN,12));
        JPanel lesson=new JPanel(new BorderLayout(0,10));lesson.setBackground(new Color(249,244,231));lesson.setBorder(new EmptyBorder(10,10,10,10));
        code.setFont(new Font("Monospaced",Font.PLAIN,11));code.setBackground(new Color(241,235,221));code.setSelectionBackground(new Color(210,226,197));code.setSelectionForeground(new Color(54,78,56));
        code.setFixedCellHeight(32);lesson.add(code,BorderLayout.NORTH);
        style(explanation);explanation.setText("Turn on Explain step by step, then click Next step. Follow the highlighted instruction to see what the search does.");
        lesson.add(new JScrollPane(explanation),BorderLayout.CENTER);addTab("Step guide",lesson);
        JPanel structure=new JPanel(new BorderLayout(0,5)){
            // Text carets must not scroll the outer viewport past the heap tree on macOS.
            @Override public void scrollRectToVisible(Rectangle rectangle) { }
        };structure.setBackground(new Color(249,244,231));
        tree.setPreferredSize(new Dimension(340,208));structure.add(tree,BorderLayout.NORTH);
        style(frontier);frontier.setFont(new Font("Monospaced",Font.PLAIN,11));structure.add(new JScrollPane(frontier),BorderLayout.CENTER);
        style(heapCaption);heapCaption.setFont(new Font("SansSerif",Font.PLAIN,10));heapCaption.setRows(3);heapCaption.setPreferredSize(new Dimension(340,52));heapCaption.setText("BFS takes the first waiting square. DFS takes the newest. Dijkstra takes the cheapest. The heap briefly changes shape while items swap.");
        structure.add(heapCaption,BorderLayout.SOUTH);structure.setPreferredSize(new Dimension(350,390));addTab("Up next",new JScrollPane(structure));
        JPanel results=new JPanel(new BorderLayout(0,8));results.setBackground(new Color(249,244,231));results.setBorder(new EmptyBorder(8,8,8,8));
        results.add(stats,BorderLayout.NORTH);style(history);history.setFont(new Font("Monospaced",Font.PLAIN,11));results.add(new JScrollPane(history),BorderLayout.CENTER);addTab("Results",results);
        JTextArea about=new JTextArea("THE MAP\nThe house is made of connected squares. In class, this is called a graph: a square is a vertex, and a connection is an edge. Walls and furniture block the way.\n\nTHREE WAYS TO SEARCH\nBFS checks nearby squares first, using a waiting line (queue). DFS explores one branch deeply, taking the newest waiting square first (stack). Dijkstra checks the square with the lowest total cost from the entrance (priority queue).\n\nWHAT DOES COST MEAN?\nEntering normal floor costs 1, carpet 2, clutter 3, and wet floor 5. These are pretend effort points. A longer dry route can cost less than a short wet one.\n\nTHE HEAP TREE\nThe priority queue uses our own binary min-heap. Its top item has the lowest cost. New items may move up (sift-up). After removing the top, another item may move down (sift-down). The whole tree does not need to be sorted.\n\nTHE GOLD ROUTE\nWe remember which square led to each new square (its predecessor). After finding the cat, we follow those records backward to draw the route. The owner's walking between checks can be longer than this final route. Walking through a square does not check it.\n\nTHE CODE\nWe implemented BFS, DFS, Dijkstra, and the binary heap. Java's ArrayDeque supplies the queue/stack. HashMap stores costs and previous squares; HashSet helps avoid repeated checks.\n\nTHE TWO TIMES\nSearch time measures the search without teaching records or animation. Replay setup time includes saving the teaching records. One run can vary as Java warms up; compare squares, steps and cost as the main results.\n\nCOURSE REFERENCE\nV = walkable squares (vertices); E = connections (edges). BFS and DFS take O(V + E) time. Dijkstra takes O((V + E) log V) time on this grid. Heap insertion and removal take O(log n).");
        style(about);addTab("How it works",new JScrollPane(about));setSelectedIndex(1);
    }
    private static void style(JTextArea text){text.setEditable(false);text.setLineWrap(true);text.setWrapStyleWord(true);text.setFont(new Font("SansSerif",Font.PLAIN,12));text.setBackground(new Color(241,235,221));text.setForeground(new Color(72,63,58));text.setBorder(new EmptyBorder(8,8,8,8));}
    void reset(Algorithm algorithm){
        code.setListData(switch(algorithm){
            case BFS->new String[]{"1  Take the first waiting square","2  Check this square for the cat","3  Found the cat? Stop and show route","4  Add new nearby squares to the queue"};
            case DFS->new String[]{"1  Take the newest waiting square","2  Check this square for the cat","3  Found the cat? Stop and show route","4  Add new nearby squares to the stack"};
            case DIJKSTRA->new String[]{"1  Take the lowest-cost square","2  Check this square for the cat","3  Found the cat? Stop and show route","4  Update costs and reorder the heap"};
        });code.clearSelection();tree.algorithm=algorithm;tree.event=null;tree.repaint();
        heapCaption.setText("BFS takes the first waiting square. DFS takes the newest. Dijkstra takes the cheapest. The heap briefly changes shape while items swap.");
        explanation.setText("Start with the entrance on the waiting list. The search checks for the cat at each square. It does not know where the cat is hiding.");
    }
    void showEvent(Algorithm algorithm,Event event){
        code.setSelectedIndex(event.codeLine());explanation.setText(event.message());explanation.setCaretPosition(0);
        tree.algorithm=algorithm;tree.event=event;tree.repaint();
        heapCaption.setText(event.message()+"\n"+(algorithm==Algorithm.DIJKSTRA?"Orange circles show the items that just moved. The heap is being rearranged one swap at a time.":"The next 5 waiting squares appear above. The full waiting list appears below them."));
    }
    private static final class HeapView extends JPanel {
        Algorithm algorithm=Algorithm.BFS;Event event;
        HeapView(){setBackground(new Color(241,235,221));}
        @Override protected void paintComponent(Graphics raw){
            super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();g.setColor(new Color(72,63,58));g.setFont(new Font("SansSerif",Font.BOLD,12));
            if(algorithm!=Algorithm.DIJKSTRA){
                g.drawString(algorithm==Algorithm.BFS?"FIRST IN LINE · Queue":"NEWEST FIRST · Stack",12,22);
                g.setFont(new Font("SansSerif",Font.PLAIN,12));g.drawString(algorithm==Algorithm.BFS?"Check the square that joined first.":"Check the square that joined last.",12,46);
                if(event!=null){
                    var items=event.frontier();int n=Math.min(5,items.size());
                    for(int i=0;i<n;i++){int x=14+i*65;g.setColor(new Color(i==0?0xd2e2c5:0xe6dbc3));g.fillRect(x,75,60,34);g.setColor(new Color(72,63,58));g.drawRect(x,75,60,34);g.drawString(items.get(i),x+3,96);}
                    g.drawString(items.isEmpty()?"No squares are waiting.":"Next square ↑       "+items.size()+" squares",14,138);
                    if(items.size()>5)g.drawString("First 5 shown; full contents below.",14,161);
                }g.dispose();return;
            }
            g.drawString("CHEAPEST FIRST · Binary min-heap",12,20);
            if(event==null || event.heap().isEmpty()){g.drawString("No squares are waiting.",12,50);g.dispose();return;}
            var nodes=event.heap();int count=Math.min(nodes.size(),15),width=getWidth();
            for(int i=1;i<count;i++){
                Point a=position((i-1)/2,width),b=position(i,width);g.setColor(new Color(165,161,137));g.drawLine(a.x,a.y,b.x,b.y);
            }
            for(int i=0;i<count;i++){
                Point p=position(i,width);boolean active=i==event.first() || i==event.second();
                g.setColor(new Color(active?0xf1c882:0xd2e2c5));g.fillOval(p.x-17,p.y-15,34,30);g.setColor(new Color(80,94,70));g.drawOval(p.x-17,p.y-15,34,30);
                g.setFont(new Font("Monospaced",Font.BOLD,11));String cost=""+nodes.get(i).cost();g.drawString(cost,p.x-g.getFontMetrics().stringWidth(cost)/2,p.y+3);
                g.setFont(new Font("SansSerif",Font.PLAIN,8));String cell=""+nodes.get(i).cell();g.drawString(cell,p.x-g.getFontMetrics().stringWidth(cell)/2,p.y+23);
            }
            g.setFont(new Font("SansSerif",Font.PLAIN,10));g.setColor(new Color(72,63,58));g.drawString(nodes.size()>15?"Top 15 of "+nodes.size()+" circles shown; full list below.":nodes.size()+" items · orange = just moved",12,202);g.dispose();
        }
        private Point position(int index,int width){int depth=31-Integer.numberOfLeadingZeros(index+1),first=(1<<depth)-1;return new Point((int)((index-first+.5)*width/(1<<depth)),48+depth*41);}
    }
}
