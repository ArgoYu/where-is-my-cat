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
        style(explanation);explanation.setText("Enable Explain each action, then use Next action. The highlighted pseudocode and live frontier follow real algorithm events.");
        lesson.add(new JScrollPane(explanation),BorderLayout.CENTER);addTab("Explain",lesson);
        JPanel structure=new JPanel(new BorderLayout(0,5)){
            // Text carets must not scroll the outer viewport past the heap tree on macOS.
            @Override public void scrollRectToVisible(Rectangle rectangle) { }
        };structure.setBackground(new Color(249,244,231));
        tree.setPreferredSize(new Dimension(340,208));structure.add(tree,BorderLayout.NORTH);
        style(frontier);frontier.setFont(new Font("Monospaced",Font.PLAIN,11));structure.add(new JScrollPane(frontier),BorderLayout.CENTER);
        style(heapCaption);heapCaption.setFont(new Font("SansSerif",Font.PLAIN,10));heapCaption.setRows(3);heapCaption.setPreferredSize(new Dimension(340,52));heapCaption.setText("BFS: front first. DFS: top first. Dijkstra: actual heap array; intermediate sift states may temporarily violate heap order.");
        structure.add(heapCaption,BorderLayout.SOUTH);structure.setPreferredSize(new Dimension(350,390));addTab("Frontier",new JScrollPane(structure));
        JPanel results=new JPanel(new BorderLayout(0,8));results.setBackground(new Color(249,244,231));results.setBorder(new EmptyBorder(8,8,8,8));
        results.add(stats,BorderLayout.NORTH);style(history);history.setFont(new Font("Monospaced",Font.PLAIN,11));results.add(new JScrollPane(history),BorderLayout.CENTER);addTab("Results",results);
        JTextArea about=new JTextArea("THE HOUSE IS A GRAPH\nEach walkable cell is a vertex. Four-way neighbors are edges. Entering a cell costs 1, 2, 3, or 5. Walls and furniture are blocked.\n\nIMPLEMENTED HERE\nBFS, DFS, Dijkstra; stable binary min-heap, insertion, removal, sift-up and sift-down.\n\nJAVA COLLECTIONS\nArrayDeque implements the queue/stack. HashMap stores distance and predecessor. HashSet tracks discovered/expanded cells.\n\nWHY THE FRONTIER MATTERS\nBFS: FIFO gives nondecreasing hop distance. DFS: LIFO follows a branch deeply. Dijkstra: remove the smallest cumulative cost; nonnegative edge costs are required.\n\nPATH VERSUS WALK\nThe gold path follows predecessors from entrance to cat. The owner may walk extra edges between inspections. Walking through a cell does not inspect it.\n\nTIMING\nTrace build includes teaching snapshots. Pure compute is measured separately, with no snapshots or animation. Single-run JVM timings are illustrative, not a benchmark.");
        style(about);addTab("About",new JScrollPane(about));setSelectedIndex(1);
    }
    private static void style(JTextArea text){text.setEditable(false);text.setLineWrap(true);text.setWrapStyleWord(true);text.setFont(new Font("SansSerif",Font.PLAIN,12));text.setBackground(new Color(241,235,221));text.setForeground(new Color(72,63,58));text.setBorder(new EmptyBorder(8,8,8,8));}
    void reset(Algorithm algorithm){
        code.setListData(switch(algorithm){
            case BFS->new String[]{"1  Dequeue vertex from front","2  Mark expanded; inspect location","3  If cat found: stop, reconstruct path","4  Enqueue unseen neighbors; save parents"};
            case DFS->new String[]{"1  Pop vertex from stack top","2  Mark expanded; inspect location","3  If cat found: stop, reconstruct path","4  Push unseen neighbors; save parents"};
            case DIJKSTRA->new String[]{"1  Remove min; sift down; skip stale","2  Settle vertex; inspect location","3  If cat found: stop, reconstruct path","4  Relax edges; insert and sift up"};
        });code.clearSelection();tree.algorithm=algorithm;tree.event=null;tree.repaint();
        heapCaption.setText("BFS: front first. DFS: top first. Dijkstra: actual heap array; intermediate sift states may temporarily violate heap order.");
        explanation.setText("Initialize the frontier with the entrance. The hidden cat is only checked when a vertex is inspected; it never guides the search.");
    }
    void showEvent(Algorithm algorithm,Event event){
        code.setSelectedIndex(event.codeLine());explanation.setText(event.message());explanation.setCaretPosition(0);
        tree.algorithm=algorithm;tree.event=event;tree.repaint();
        heapCaption.setText(event.message()+"\n"+(algorithm==Algorithm.DIJKSTRA?"Orange nodes mark changed indices. Sift snapshots may be temporarily unordered.":"First 5 entries shown above; full frontier array in the text panel."));
    }
    private static final class HeapView extends JPanel {
        Algorithm algorithm=Algorithm.BFS;Event event;
        HeapView(){setBackground(new Color(241,235,221));}
        @Override protected void paintComponent(Graphics raw){
            super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();g.setColor(new Color(72,63,58));g.setFont(new Font("SansSerif",Font.BOLD,12));
            if(algorithm!=Algorithm.DIJKSTRA){
                g.drawString(algorithm==Algorithm.BFS?"FIFO QUEUE":"LIFO STACK",12,22);
                g.setFont(new Font("SansSerif",Font.PLAIN,12));g.drawString(algorithm==Algorithm.BFS?"Remove oldest entry from the front.":"Remove newest entry from the top.",12,46);
                if(event!=null){
                    var items=event.frontier();int n=Math.min(5,items.size());
                    for(int i=0;i<n;i++){int x=14+i*65;g.setColor(new Color(i==0?0xd2e2c5:0xe6dbc3));g.fillRect(x,75,60,34);g.setColor(new Color(72,63,58));g.drawRect(x,75,60,34);g.drawString(items.get(i),x+3,96);}
                    g.drawString(items.isEmpty()?"Frontier is empty.":"Next out ↑       "+items.size()+" entries",14,138);
                    if(items.size()>5)g.drawString("First 5 shown; full contents below.",14,161);
                }g.dispose();return;
            }
            g.drawString("BINARY MIN-HEAP · priority = route cost",12,20);
            if(event==null || event.heap().isEmpty()){g.drawString("Heap is empty.",12,50);g.dispose();return;}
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
            g.setFont(new Font("SansSerif",Font.PLAIN,10));g.setColor(new Color(72,63,58));g.drawString(nodes.size()>15?"Top 15 of "+nodes.size()+" nodes; full array below.":nodes.size()+" nodes · orange = changed positions",12,202);g.dispose();
        }
        private Point position(int index,int width){int depth=31-Integer.numberOfLeadingZeros(index+1),first=(1<<depth)-1;return new Point((int)((index-first+.5)*width/(1<<depth)),48+depth*41);}
    }
}
