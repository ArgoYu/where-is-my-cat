package cat;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.*;
import java.util.List;
import cat.House.Cell;
import cat.Search.*;

/** Local Swing game. All mutable presentation state belongs to the EDT. */
public final class Game extends JPanel {
    private static final Color INK=new Color(72,63,58), CREAM=new Color(249,244,231),
        GREEN=new Color(91,122,95), MUTED=new Color(139,125,108);
    private final House house=new House();
    private final Random random=new Random();
    private Cell cat, owner=house.entrance;
    private final Set<Cell> visited=new HashSet<>();
    private final Map<Algorithm,Result> comparisons=new EnumMap<>(Algorithm.class);
    private Result result;
    private int cursor, hearts;
    private boolean found, navigating;
    private List<Cell> navigationPath=List.of();
    private final ArrayDeque<Cell> movement=new ArrayDeque<>();
    private final JComboBox<Algorithm> algorithm=new JComboBox<>(Algorithm.values());
    private final JButton play=button("Start searching",true), step=button("One step",false),
        reset=button("Replay same cat",false), hide=button("Hide somewhere new",false),
        navigate=button("Find cheapest route",false);
    private final JLabel status=new JLabel("A quiet house. One missing friend."),
        stats=new JLabel(), theory=new JLabel();
    private final JTextArea frontier=new JTextArea(), history=new JTextArea();
    private final JSlider speed=new JSlider(1,10,7);
    private final JLabel audioStatus=new JLabel("Little Paws · 8-bit");
    private final JCheckBox musicToggle=new JCheckBox("Music",true), effectsToggle=new JCheckBox("SFX",true);
    private final JSlider volume=new JSlider(0,100,50);
    private final AudioEngine audio=new AudioEngine(message->SwingUtilities.invokeLater(()->{
        audioStatus.setText(message.startsWith("Audio unavailable")?"Audio unavailable":"Little Paws · 8-bit");
        audioStatus.setToolTipText(message);
    }));
    private final MapView map=new MapView();
    private final javax.swing.Timer timer=new javax.swing.Timer(50,e->tick());
    private final javax.swing.Timer pulse=new javax.swing.Timer(33,e->{if(found){ hearts++; map.repaint(); }});

    public Game() {
        setBackground(CREAM); setLayout(new BorderLayout(24,16)); setBorder(new EmptyBorder(24,28,20,28));
        JPanel header=new JPanel(new BorderLayout()); header.setOpaque(false);
        JLabel title=new JLabel("Where Is My Cat?"); title.setFont(new Font("Serif",Font.BOLD,36)); title.setForeground(INK);
        JLabel subtitle=new JLabel("A LITTLE ADVENTURE IN DATA STRUCTURES & ALGORITHMS");
        subtitle.setFont(new Font("SansSerif",Font.PLAIN,11)); subtitle.setForeground(MUTED);
        JPanel brand=new JPanel(new GridLayout(2,1)); brand.setOpaque(false); brand.add(title); brand.add(subtitle);
        header.add(brand,BorderLayout.WEST);
        JLabel badge=new JLabel("6 ROOMS   /   1 LITTLE CAT   /   3 ALGORITHMS"); badge.setForeground(GREEN);
        badge.setFont(new Font("Monospaced",Font.BOLD,12)); header.add(badge,BorderLayout.EAST); add(header,BorderLayout.NORTH);
        JPanel center=new JPanel(new BorderLayout(0,12)); center.setOpaque(false);
        status.setFont(new Font("Serif",Font.ITALIC,19)); status.setForeground(INK); center.add(status,BorderLayout.NORTH);
        center.add(map,BorderLayout.CENTER);
        JLabel legend=new JLabel("Floor 1    •    Carpet 2    •    Clutter 3    •    Wet floor 5    |    ? hiding spot    •    mint = visited");
        legend.setForeground(MUTED); legend.setFont(new Font("SansSerif",Font.PLAIN,11)); center.add(legend,BorderLayout.SOUTH);
        add(center,BorderLayout.CENTER);
        JPanel side=new JPanel(); side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS)); side.setOpaque(false);
        side.setPreferredSize(new Dimension(320,640));
        side.add(label("01  THE SEARCH",GREEN,12)); side.add(Box.createVerticalStrut(10));
        algorithm.setMaximumSize(new Dimension(400,34)); algorithm.setFont(new Font("SansSerif",Font.BOLD,14)); side.add(algorithm);
        side.add(Box.createVerticalStrut(8)); theory.setForeground(MUTED); theory.setAlignmentX(LEFT_ALIGNMENT); theory.setMaximumSize(new Dimension(400,44)); side.add(theory); side.add(Box.createVerticalStrut(12));
        JPanel actions=new JPanel(new GridLayout(0,2,8,8)); actions.setOpaque(false); actions.add(play);actions.add(step);
        actions.add(reset);actions.add(hide); actions.setMaximumSize(new Dimension(400,86));side.add(actions);
        side.add(Box.createVerticalStrut(10)); side.add(label("Animation speed · slow to fast",MUTED,11));
        speed.setOpaque(false); speed.setMaximumSize(new Dimension(400,30));side.add(speed);
        side.add(Box.createVerticalStrut(12)); side.add(label("02  FIELD NOTES",GREEN,12));
        stats.setFont(new Font("Monospaced",Font.PLAIN,12)); stats.setForeground(INK);stats.setAlignmentX(LEFT_ALIGNMENT);side.add(stats);
        side.add(Box.createVerticalStrut(10)); navigate.setAlignmentX(LEFT_ALIGNMENT); side.add(navigate);
        side.add(Box.createVerticalStrut(18));side.add(label("03  LIVE FRONTIER",GREEN,12));
        frontier.setLineWrap(true); frontier.setWrapStyleWord(true);
        JScrollPane queue=area(frontier);queue.setPreferredSize(new Dimension(280,100));side.add(queue);
        side.add(Box.createVerticalStrut(12));side.add(label("SAME SCENARIO · COMPLETED RUNS",GREEN,11));
        JScrollPane runs=area(history);runs.setPreferredSize(new Dimension(280,100));side.add(runs);
        for(Component c:side.getComponents()) if(c instanceof JComponent jc) jc.setAlignmentX(LEFT_ALIGNMENT);
        add(side,BorderLayout.EAST);
        JLabel footer=new JLabel("A little cat. A big house. Three algorithms.");
        footer.setForeground(MUTED); footer.setFont(new Font("Serif",Font.ITALIC,13));
        JPanel bottom=new JPanel(new BorderLayout(12,0));bottom.setOpaque(false);bottom.add(footer,BorderLayout.WEST);
        JPanel soundControls=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));soundControls.setOpaque(false);
        audioStatus.setForeground(MUTED);audioStatus.setFont(new Font("SansSerif",Font.PLAIN,11));soundControls.add(audioStatus);
        for(JCheckBox toggle:new JCheckBox[]{musicToggle,effectsToggle}){
            toggle.setOpaque(false);toggle.setForeground(INK);toggle.setFont(new Font("SansSerif",Font.PLAIN,12));soundControls.add(toggle);
        }
        volume.setOpaque(false);volume.setPreferredSize(new Dimension(100,22));
        volume.setToolTipText("Master volume");volume.getAccessibleContext().setAccessibleName("Master volume");soundControls.add(volume);
        musicToggle.setToolTipText("Loop the original 8-bit soundtrack");effectsToggle.setToolTipText("Search notes, discovery melody, meow and purring");
        bottom.add(soundControls,BorderLayout.EAST);add(bottom,BorderLayout.SOUTH);
        musicToggle.addActionListener(e->audio.setMusic(musicToggle.isSelected()));
        effectsToggle.addActionListener(e->audio.setEffects(effectsToggle.isSelected()));
        volume.addChangeListener(e->audio.setVolume(volume.getValue()/100f));
        play.addActionListener(e->{ if(found || navigating) return;
            if(timer.isRunning()) {timer.stop();play.setText("Resume search");}
            else {prepare();timer.start();play.setText("Pause search");} });
        step.addActionListener(e->{if(found || navigating)return;timer.stop();play.setText("Resume search");prepare();
            while(!movement.isEmpty()) owner=movement.removeFirst(); advance();});
        reset.addActionListener(e->reset(false));hide.addActionListener(e->reset(true));
        algorithm.addActionListener(e->reset(false));
        speed.addChangeListener(e->timer.setDelay(15+(10-speed.getValue())*18));
        navigate.addActionListener(e->{if(!found || navigating)return;
            Result route=Search.run(house,house.entrance,cat,Algorithm.DIJKSTRA);
            navigationPath=route.path(); owner=house.entrance;movement.clear();movement.addAll(route.path().subList(1,route.path().size()));
            navigating=true;status.setText("A familiar meow! Cheapest route: "+route.cost()+" cost, "+(route.path().size()-1)+" moves.");
            timer.start();navigate.setEnabled(false);map.repaint();});
        reset(true); pulse.start();
    }
    @Override public void addNotify(){
        super.addNotify();if(!GraphicsEnvironment.isHeadless())audio.start();
    }
    public void disposeGame(){timer.stop();pulse.stop();audio.close();}
    private static JLabel label(String text,Color color,int size) {
        JLabel l=new JLabel(text);l.setForeground(color);l.setFont(new Font("SansSerif",Font.BOLD,size));
        l.setBorder(new EmptyBorder(6,0,6,0));l.setMaximumSize(new Dimension(400,32)); return l;
    }
    private static JButton button(String text,boolean primary) {
        JButton b=new JButton(text);b.setFont(new Font("SansSerif",Font.BOLD,11)); b.setFocusPainted(false);
        b.setBackground(primary?GREEN:new Color(235,226,207));b.setForeground(primary?Color.WHITE:INK);
        b.setOpaque(true);b.setBorder(new CompoundBorder(new LineBorder(new Color(213,203,184)),new EmptyBorder(10,8,10,8)));return b;
    }
    private static JScrollPane area(JTextArea area) {
        area.setEditable(false);area.setFont(new Font("Monospaced",Font.PLAIN,11));area.setForeground(INK);
        area.setBackground(new Color(241,235,221));area.setBorder(new EmptyBorder(8,8,8,8));
        JScrollPane s=new JScrollPane(area);s.setBorder(new LineBorder(new Color(221,211,193)));return s;
    }
    private Algorithm selected() { return (Algorithm)algorithm.getSelectedItem(); }
    private void prepare() { if(result==null) result=Search.run(house,house.entrance,cat,selected()); }
    private void reset(boolean newCat) {
        timer.stop(); audio.reset(); movement.clear(); navigating=false;navigationPath=List.of();
        if(newCat) { Cell previous=cat; do{cat=house.hidingPlaces.get(random.nextInt(house.hidingPlaces.size()));}while(cat.equals(previous));comparisons.clear(); }
        found=false;cursor=0;hearts=0;visited.clear();owner=house.entrance;result=null;
        play.setText("Start searching");play.setEnabled(true);step.setEnabled(true);navigate.setEnabled(false);
        frontier.setText("Waiting at the entrance.\nCoordinates are (x,y), zero based.");
        status.setText("You are home. But where is your little cat?");
        theory.setText("<html>"+switch(selected()) {case BFS->"Queue · O(V + E) · fewest edges";case DFS->"Stack · O(V + E) · deep exploration";case DIJKSTRA->"Binary heap · O((V + E) log V)";}+"</html>");
        updateStats();updateHistory();map.repaint();
    }
    private void tick() {
        if(!movement.isEmpty()) {owner=movement.removeFirst();map.repaint();return;}
        if(navigating) {navigating=false;timer.stop();navigate.setEnabled(true);return;}
        advance();
    }
    private void advance() {
        if(result==null || found)return;
        if(cursor>=result.steps().size()) {timer.stop();status.setText("No reachable cat in this scenario.");return;}
        Step next=result.steps().get(cursor);
        // Search expansion order can jump across branches. Walk a legal route between inspections.
        if(!owner.equals(next.cell())) {
            List<Cell> walk=Search.run(house,owner,next.cell(),Algorithm.BFS).path();
            movement.addAll(walk.subList(1,walk.size()));
            while(!timer.isRunning() && !movement.isEmpty())owner=movement.removeFirst();
            if(timer.isRunning())return;
        }
        owner=next.cell();visited.add(owner);cursor++;audio.searched(cursor);
        String type=selected()==Algorithm.BFS?"QUEUE · front first":selected()==Algorithm.DFS?"STACK · top first":"HEAP ARRAY · (x,y) : cost";
        frontier.setText(type+"\n"+String.join("  ",next.frontier()));frontier.setCaretPosition(0);
        if(owner.equals(cat)) {
            found=true;audio.found();timer.stop();play.setText("Cat found!");play.setEnabled(false);step.setEnabled(false);navigate.setEnabled(true);
            comparisons.put(selected(),result);updateHistory();status.setText("There you are! A tiny meow, a very happy home.");
        } else status.setText("Searching the "+room(owner)+"…  "+next.inspected()+" hiding spots checked.");
        updateStats();map.repaint();
    }
    private String room(Cell c) {
        if(c.y()>=7 && c.y()<=11)return "hallway";
        return (c.y()<7?new String[]{"living room","bedroom","garage"}:new String[]{"kitchen","bathroom","reading room"})[Math.min(2,c.x()/8)];
    }
    private void updateStats() {
        int inspected=cursor==0?0:result.steps().get(cursor-1).inspected();
        stats.setText("<html><pre>Visited vertices   "+visited.size()+"<br>Hiding spots       "+inspected+" / "+house.hidingPlaces.size()
            +"<br>Final path moves   "+(found?result.path().size()-1:"—")+"<br>Final path cost    "+(found?result.cost():"—")
            +"<br>Compute + trace    "+(found?String.format(java.util.Locale.ROOT,"%.3f ms",result.nanos()/1e6):"—")+"</pre></html>");
    }
    private void updateHistory() {
        StringBuilder b=new StringBuilder("Algorithm  Visits Moves Cost  ms\n");
        comparisons.forEach((a,r)->b.append(String.format(java.util.Locale.ROOT,"%-9s %4d %4d %4d %.2f%n",a,r.steps().size(),r.path().size()-1,r.cost(),r.nanos()/1e6)));
        history.setText(b.toString());
    }
    private final class MapView extends JPanel {
        MapView(){setPreferredSize(new Dimension(850,640));setBackground(new Color(226,212,189));
            setToolTipText("Question marks are places to inspect. The cat stays hidden until found.");}
        @Override protected void paintComponent(Graphics raw) {
            super.paintComponent(raw); Graphics2D g=(Graphics2D)raw.create();
            double scale=Math.min(getWidth()/850.0,getHeight()/646.0);
            g.translate((getWidth()-850*scale)/2,(getHeight()-646*scale)/2);g.scale(scale,scale);
            int s=32,ox=25,oy=18;
            for(int y=0;y<House.HEIGHT;y++) for(int x=0;x<House.WIDTH;x++) {
                Cell c=new Cell(x,y);int cost=house.cost(c);int px=ox+x*s,py=oy+y*s;
                Color floor=switch(cost){case 1->new Color(222,192,151);case 2->new Color(218,164,146);case 3->new Color(197,191,157);case 5->new Color(168,201,203);default->new Color(109,91,78);};
                if(cost==1 && x>16 && y>0 && y<7)floor=new Color(194,195,181);
                g.setColor(floor);g.fillRect(px,py,s,s);g.setColor(new Color(0,0,0,14));g.drawRect(px,py,s,s);
                if(cost==1 && !(x>16 && y>0 && y<7)){g.drawLine(px+3,py+17,px+29,py+17);}
                if(cost==3){g.setColor(new Color(130,126,103));g.fillRect(px+8,py+12,7,5);g.fillRect(px+21,py+22,5,4);}
                if(cost==5){g.setColor(new Color(221,236,232));g.drawLine(px+9,py+21,px+20,py+21);}
                if(visited.contains(c)){g.setColor(new Color(137,185,143,135));g.fillRect(px+2,py+2,28,28);g.setColor(GREEN);g.fillOval(px+14,py+14,4,4);}
            }
            if(found) {g.setStroke(new BasicStroke(4));g.setColor(new Color(248,224,140));
                List<Cell> route=!navigationPath.isEmpty()?navigationPath:result.path();
                for(int i=1;i<route.size();i++)g.drawLine(ox+route.get(i-1).x()*s+16,oy+route.get(i-1).y()*s+16,ox+route.get(i).x()*s+16,oy+route.get(i).y()*s+16);g.setStroke(new BasicStroke(1));}
            // Roller shutter on the garage's exterior wall.
            g.setColor(new Color(154,161,151));g.fillRect(ox+18*s,oy+4,5*s,22);
            g.setColor(new Color(101,112,106));
            for(int row=0;row<4;row++)g.drawLine(ox+18*s,oy+7+row*5,ox+23*s-1,oy+7+row*5);
            for(House.Furniture f:house.furniture)drawFurniture(g,f,ox,oy,s);
            for(Cell c:house.hidingPlaces){int px=ox+c.x()*s,py=oy+c.y()*s;
                g.setColor(visited.contains(c)?new Color(96,135,100):new Color(248,237,208));g.fillRoundRect(px+8,py+7,17,19,4,4);
                g.setColor(INK);g.setFont(new Font("Monospaced",Font.BOLD,14));g.drawString(visited.contains(c)?"·":"?",px+12,py+22);}
            String[] names={"LIVING ROOM","BEDROOM","GARAGE","KITCHEN","BATHROOM","READING ROOM"};
            for(int i=0;i<6;i++){int px=ox+(i%3)*8*s+35,py=oy+(i<3?1:17)*s+20;
                g.setColor(new Color(247,239,218,225));g.fillRoundRect(px-8,py-15,190,23,7,7);g.setColor(INK);
                g.setFont(new Font("Monospaced",Font.BOLD,12));g.drawString(names[i],px,py);}
            g.setFont(new Font("Monospaced",Font.PLAIN,11));g.setColor(INK);g.drawString("ENTRANCE",ox+10*s,oy+10*s+20);
            if(found)drawCat(g,ox+cat.x()*s+10,oy+cat.y()*s);
            drawOwner(g,ox+owner.x()*s+(found && owner.equals(cat)?-10:0),oy+owner.y()*s);
            if(found)drawReunionHearts(g,ox+cat.x()*s+16,oy+cat.y()*s);
            g.dispose();
        }
        private void drawFurniture(Graphics2D g,House.Furniture f,int ox,int oy,int s) {
            int x=ox+f.x()*s,y=oy+f.y()*s,w=f.w()*s,h=f.h()*s;
            g.setColor(new Color(73,58,44,60));g.fillRect(x+4,y+6,w,h);
            Color fill=switch(f.kind()){case "SOFA","CHAIR"->new Color(133,158,120);case "BED"->new Color(184,153,171);case "TUB","SINK"->new Color(234,238,219);case "BOX"->new Color(187,137,84);case "CAR"->new Color(128,162,173);case "TOOLBOX"->new Color(184,100,82);default->new Color(165,116,79);};
            g.setColor(fill);g.fillRect(x+2,y+2,w-4,h-4);g.setColor(new Color(94,73,58));g.drawRect(x+2,y+2,w-4,h-4);
            if(f.kind().equals("CAR")){
                g.setColor(new Color(64,67,65));g.fillRect(x+7,y-2,18,7);g.fillRect(x+w-25,y-2,18,7);
                g.fillRect(x+7,y+h-5,18,7);g.fillRect(x+w-25,y+h-5,18,7);
                g.setColor(new Color(173,201,204));g.fillRect(x+29,y+7,37,h-14);
                g.setColor(new Color(70,101,113));g.fillRect(x+23,y+10,10,h-20);g.fillRect(x+66,y+10,10,h-20);
                g.setColor(new Color(246,227,169));g.fillRect(x+w-10,y+10,6,10);g.fillRect(x+w-10,y+h-20,6,10);
                g.setColor(new Color(180,96,81));g.fillRect(x+4,y+12,4,8);g.fillRect(x+4,y+h-20,4,8);
            }
            if(f.kind().equals("WORKBENCH")){
                g.setColor(new Color(216,181,131));g.fillRect(x+5,y+5,w-10,7);
                g.setColor(new Color(102,111,108));g.fillRect(x+17,y+17,25,4);g.fillRect(x+19,y+14,4,10);
                g.setColor(new Color(178,89,68));g.fillRect(x+62,y+14,5,13);
                g.setColor(new Color(193,200,186));g.fillRect(x+57,y+13,15,5);
            }
            if(f.kind().equals("TOOLBOX")){
                g.setColor(new Color(87,72,61));g.drawRect(x+11,y-3,10,6);
                g.setColor(new Color(230,201,160));g.fillRect(x+5,y+11,w-10,3);g.fillRect(x+5,y+21,w-10,3);
            }
            if(f.kind().equals("BED")){g.setColor(new Color(248,236,207));g.fillRect(x+9,y+9,w-18,19);g.setColor(new Color(203,175,191));g.fillRect(x+9,y+36,w-18,h-44);}
            if(f.kind().equals("SOFA")){g.setColor(new Color(168,185,142));for(int i=0;i<3;i++)g.fillRect(x+9+i*28,y+12,22,h-24);}
            if(f.kind().equals("BOX")){g.drawLine(x+3,y+3,x+w-3,y+h-3);g.drawLine(x+w-3,y+3,x+3,y+h-3);}
            if(f.kind().equals("TUB")){g.setColor(new Color(164,202,204));g.fillRoundRect(x+10,y+10,w-20,h-20,12,12);}
        }
        private void drawReunionHearts(Graphics2D g,int x,int y){
            // Pixel particles rise, drift and fade; steady pulse stays above the reunited pair.
            Graphics2D heartsGraphics=(Graphics2D)g.create();
            for(int i=0;i<7;i++){
                int age=(hearts+i*10)%70;
                float opacity=(float)(Math.min(1,age/5.0)*(1-age/70.0));
                heartsGraphics.setComposite(AlphaComposite.SrcOver.derive(opacity));
                int dx=(i-3)*11+(int)(Math.sin(age*.10+i)*6);
                pixelHeart(heartsGraphics,x+dx-7,y-10-(int)(age*.85),i%3==0?3:2,
                    i%2==0?new Color(208,105,119):new Color(234,154,157));
            }
            heartsGraphics.setComposite(AlphaComposite.SrcOver);
            pixelHeart(heartsGraphics,x-7,y-21-(int)(Math.sin(hearts*.12)*3),2,new Color(193,79,101));
            heartsGraphics.dispose();
        }
        private void pixelHeart(Graphics2D g,int x,int y,int pixel,Color color){
            String[] shape={"0110110","1111111","1111111","0111110","0011100","0001000"};
            g.setColor(color);
            for(int row=0;row<shape.length;row++)for(int col=0;col<shape[row].length();col++)
                if(shape[row].charAt(col)=='1')g.fillRect(x+col*pixel,y+row*pixel,pixel,pixel);
            g.setColor(new Color(255,224,214));g.fillRect(x+pixel,y+pixel,pixel,pixel);
        }
        private void drawOwner(Graphics2D g,int x,int y){
            g.setColor(new Color(0,0,0,45));g.fillOval(x+7,y+25,20,6);
            g.setColor(new Color(75,88,107));g.fillRect(x+10,y+23,5,8);g.fillRect(x+19,y+23,5,8);
            g.setColor(new Color(199,120,82));g.fillRect(x+8,y+13,18,12);
            g.setColor(new Color(247,207,164));g.fillRect(x+10,y+4,14,12);
            g.setColor(new Color(82,60,50));g.fillRect(x+9,y+1,16,6);g.fillRect(x+21,y+5,4,6);
        }
        private void drawCat(Graphics2D g,int x,int y){
            g.setColor(new Color(248,183,96));g.fillRect(x+5,y+12,23,16);g.fillRect(x+5,y+4,6,10);g.fillRect(x+22,y+4,6,10);
            g.setColor(new Color(83,67,54));g.fillRect(x+10,y+16,3,3);g.fillRect(x+21,y+16,3,3);
            g.setColor(new Color(195,118,107));g.fillRect(x+16,y+22,3,3);
        }
    }
    public static void main(String[] args) throws Exception {
        if(args.length>0 && args[0].equals("--render")) {
            SwingUtilities.invokeAndWait(()->{try{
                Game game=new Game();game.setSize(1260,850);layoutTree(game);
                if(args.length>2 && args[2].equals("found")){game.prepare();while(!game.found)game.advance();game.hearts=24;}
                BufferedImage image=new BufferedImage(1260,850,BufferedImage.TYPE_INT_RGB);
                Graphics2D g=image.createGraphics();game.paint(g);g.dispose();ImageIO.write(image,"png",new File(args[1]));
                game.disposeGame();
            }catch(Exception e){throw new RuntimeException(e);}});return;
        }
        SwingUtilities.invokeLater(()->{JFrame frame=new JFrame("Where Is My Cat? · A Little Adventure");
            Game game=new Game();frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setContentPane(game);frame.setSize(1260,850);
            frame.addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent e){game.disposeGame();}});
            frame.setMinimumSize(new Dimension(1080,780));frame.setLocationRelativeTo(null);frame.setVisible(true);});
    }
    private static void layoutTree(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container nested)layoutTree(nested);}
}
