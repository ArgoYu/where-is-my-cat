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
import cat.Search.Event;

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
    private int cursor, hearts, eventCursor, inspectedCount, walkedEdges, walkedCost;
    private Result pureResult;
    private boolean changingScenario;
    private boolean found, navigating;
    private List<Cell> navigationPath=List.of();
    private final ArrayDeque<Cell> movement=new ArrayDeque<>();
    private final JComboBox<Algorithm> algorithm=new JComboBox<>(Algorithm.values());
    private final JComboBox<Scenario> scenario=new JComboBox<>(Scenario.values());
    private final JLabel scenarioHint=new JLabel();
    private final JCheckBox lessonMode=new JCheckBox("Explain each action",false);
    private final JButton play=button("Start searching",true), step=button("One step",false),
        reset=button("Replay same cat",false), hide=button("Hide somewhere new",false),
        navigate=button("Find cheapest route",false);
    private final JLabel status=new JLabel("A quiet house. One missing friend."),
        stats=new JLabel(), theory=new JLabel(), progress=new JLabel();
    private final JTextArea frontier=new JTextArea(), history=new JTextArea();
    private final LearningPanel notebook=new LearningPanel(frontier,stats,history);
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
        status.setFont(new Font("Serif",Font.ITALIC,19));status.setForeground(INK);
        JPanel narrative=new JPanel(new BorderLayout(0,6));narrative.setOpaque(false);narrative.add(status,BorderLayout.NORTH);
        progress.setFont(new Font("Monospaced",Font.PLAIN,11));progress.setForeground(MUTED);narrative.add(progress,BorderLayout.SOUTH);center.add(narrative,BorderLayout.NORTH);
        center.add(map,BorderLayout.CENTER);
        JLabel legend=new JLabel("Floor 1    •    Carpet 2    •    Clutter 3    •    Wet floor 5    |    ? hiding spot    •    mint = visited");
        legend.setForeground(MUTED); legend.setFont(new Font("SansSerif",Font.PLAIN,11)); center.add(legend,BorderLayout.SOUTH);
        add(center,BorderLayout.CENTER);
        JPanel side=new JPanel(new BorderLayout(0,12));side.setOpaque(false);side.setPreferredSize(new Dimension(380,730));
        JPanel controls=new JPanel();controls.setLayout(new BoxLayout(controls,BoxLayout.Y_AXIS));controls.setOpaque(false);
        controls.add(label("01  YOUR SEARCH DIARY",GREEN,12));
        scenario.setFont(new Font("SansSerif",Font.PLAIN,12));scenario.setMaximumSize(new Dimension(500,30));controls.add(scenario);
        scenarioHint.setForeground(MUTED);scenarioHint.setFont(new Font("SansSerif",Font.PLAIN,11));scenarioHint.setPreferredSize(new Dimension(375,54));scenarioHint.setMaximumSize(new Dimension(500,54));controls.add(scenarioHint);
        algorithm.setMaximumSize(new Dimension(500,30));algorithm.setFont(new Font("SansSerif",Font.BOLD,14));controls.add(algorithm);
        theory.setForeground(MUTED);theory.setMaximumSize(new Dimension(500,30));controls.add(theory);
        JPanel actions=new JPanel(new GridLayout(0,2,8,8));actions.setOpaque(false);actions.add(play);actions.add(step);actions.add(reset);actions.add(hide);
        actions.setMaximumSize(new Dimension(500,84));controls.add(actions);
        controls.add(label("Animation speed · slow to fast",MUTED,11));speed.setOpaque(false);speed.setMaximumSize(new Dimension(500,24));controls.add(speed);
        lessonMode.setOpaque(false);lessonMode.setForeground(GREEN);lessonMode.setFont(new Font("SansSerif",Font.BOLD,12));
        lessonMode.setToolTipText("Pause on every real queue/stack/heap operation; Next action advances highlighted pseudocode.");controls.add(lessonMode);
        navigate.setMaximumSize(new Dimension(500,32));controls.add(navigate);
        for(Component c:controls.getComponents())if(c instanceof JComponent jc)jc.setAlignmentX(LEFT_ALIGNMENT);
        side.add(controls,BorderLayout.NORTH);side.add(notebook,BorderLayout.CENTER);add(side,BorderLayout.EAST);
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
            while(!movement.isEmpty()) moveOwner(movement.removeFirst()); advance();});
        reset.addActionListener(e->reset(false));
        hide.addActionListener(e->{changingScenario=true;scenario.setSelectedItem(Scenario.RANDOM);changingScenario=false;reset(true);});
        scenario.addActionListener(e->{if(changingScenario)return;Scenario chosen=(Scenario)scenario.getSelectedItem();comparisons.clear();
            if(chosen.target==null)reset(true);else{cat=chosen.target;reset(false);}});
        lessonMode.addActionListener(e->{reset(false);if(lessonMode.isSelected())notebook.setSelectedIndex(0);});
        algorithm.addActionListener(e->reset(false));
        speed.addChangeListener(e->timer.setDelay(15+(10-speed.getValue())*18));
        navigate.addActionListener(e->{if(!found || navigating)return;
            Result route=Search.solve(house,house.entrance,cat,Algorithm.DIJKSTRA);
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
    private void prepare() {
        if(result==null){result=Search.run(house,house.entrance,cat,selected());pureResult=Search.solve(house,house.entrance,cat,selected());}
    }
    private void reset(boolean newCat) {
        timer.stop(); audio.reset(); movement.clear(); navigating=false;navigationPath=List.of();
        if(newCat) { Cell previous=cat; do{cat=house.hidingPlaces.get(random.nextInt(house.hidingPlaces.size()));}while(cat.equals(previous));comparisons.clear(); }
        found=false;cursor=0;eventCursor=0;inspectedCount=0;walkedEdges=0;walkedCost=0;hearts=0;visited.clear();owner=house.entrance;result=null;pureResult=null;
        play.setText("Start searching");play.setEnabled(true);step.setEnabled(true);step.setText(lessonMode.isSelected()?"Next action":"One step");navigate.setEnabled(false);
        Scenario chosen=(Scenario)scenario.getSelectedItem();scenarioHint.setText("<html>"+chosen.explanation+"</html>");notebook.reset(selected());
        frontier.setText("Waiting at the entrance.\nCoordinates are (x,y), zero based.");
        status.setText("You are home. But where is your little cat?");
        theory.setText("<html>"+switch(selected()) {case BFS->"Queue · O(V + E) · fewest edges";case DFS->"Stack · O(V + E) · deep exploration";case DIJKSTRA->"Binary heap · O((V + E) log V)";}+"</html>");
        updateStats();updateHistory();map.repaint();
    }
    private void tick() {
        if(!movement.isEmpty()) {moveOwner(movement.removeFirst());map.repaint();return;}
        if(navigating) {navigating=false;timer.stop();navigate.setEnabled(true);return;}
        advance();
    }
    private void advance() {
        if(result==null || found)return;
        if(cursor>=result.steps().size()) {timer.stop();status.setText("No reachable cat in this scenario.");return;}
        Step next=result.steps().get(cursor);
        // Search expansion order can jump across branches. Walk a legal route between inspections.
        if(!owner.equals(next.cell())) {
            List<Cell> walk=Search.solve(house,owner,next.cell(),Algorithm.BFS).path();
            movement.addAll(walk.subList(1,walk.size()));
            while(!timer.isRunning() && !movement.isEmpty())moveOwner(movement.removeFirst());
            if(timer.isRunning())return;
        }
        owner=next.cell();
        if(lessonMode.isSelected()){
            Event event=next.events().get(eventCursor++);showEvent(event);
            if(event.phase()==Phase.INSPECT)inspect(next);
            if(eventCursor<next.events().size()){updateStats();map.repaint();return;}
            eventCursor=0;
        }else{
            inspect(next);showEvent(next.events().getLast());
        }
        cursor++;
        if(owner.equals(cat)){
            found=true;audio.found();timer.stop();play.setText("Cat found!");play.setEnabled(false);step.setEnabled(false);navigate.setEnabled(true);
            comparisons.put(selected(),result);updateHistory();status.setText("There you are! A tiny meow, a very happy home.");
        }else status.setText("Searching the "+room(owner)+"…  "+inspectedCount+" hiding spots checked.");
        updateStats();map.repaint();
    }
    private void inspect(Step step){
        if(visited.add(step.cell()))audio.searched(visited.size());inspectedCount=step.inspected();
    }
    private void showEvent(Event event){
        notebook.showEvent(selected(),event);
        String type=selected()==Algorithm.BFS?"QUEUE · front first":selected()==Algorithm.DFS?"STACK · top first":"HEAP ARRAY · (x,y) : cost";
        frontier.setText(type+"\n"+String.join("  ",event.frontier()));frontier.setCaretPosition(0);
        status.setText(event.phase()==Phase.FOUND?"A familiar little meow!":"Inspecting ("+owner+") in the "+room(owner)+".");
    }
    private void moveOwner(Cell next){
        if(!owner.equals(next) && !navigating){walkedEdges++;walkedCost+=house.cost(next);}owner=next;updateStats();
    }
    private String room(Cell c) {
        if(c.y()>=7 && c.y()<=11)return "hallway";
        return (c.y()<7?new String[]{"living room","bedroom","garage"}:new String[]{"kitchen","bathroom","reading room"})[Math.min(2,c.x()/8)];
    }
    private void updateStats(){
        progress.setText("EXPANDED "+visited.size()+"   |   CHECKED "+inspectedCount+"/12   |   OWNER WALK "+walkedEdges+" edges · cost "+walkedCost);
        stats.setFont(new Font("Monospaced",Font.PLAIN,12));stats.setForeground(INK);
        stats.setText("<html><pre>Expanded vertices   "+visited.size()+"<br>Hiding spots        "+inspectedCount+" / "+house.hidingPlaces.size()
            +"<br>Owner walk / cost   "+walkedEdges+" / "+walkedCost
            +"<br>Final path moves    "+(found?result.path().size()-1:"—")+"<br>Final path cost     "+(found?result.cost():"—")
            +"<br>Pure compute        "+(found?String.format(java.util.Locale.ROOT,"%.3f ms",pureResult.nanos()/1e6):"—")
            +"<br>Trace build         "+(found?String.format(java.util.Locale.ROOT,"%.3f ms",result.nanos()/1e6):"—")+"</pre></html>");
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
                if(cost==1 && y>11 && x<8)floor=(x+y)%2==0?new Color(222,226,204):new Color(236,233,212);
                if(cost==1 && y>11 && x>8 && x<16)floor=(x+y)%2==0?new Color(207,225,216):new Color(224,233,219);
                g.setColor(floor);g.fillRect(px,py,s,s);g.setColor(new Color(0,0,0,14));g.drawRect(px,py,s,s);
                if(cost==1 && y<12 && !(x>16 && y>0 && y<7)){g.drawLine(px+3,py+17,px+29,py+17);}
                if(cost==2){
                    g.setColor(new Color(246,208,176,95));
                    g.drawLine(px+4,py+5,px+27,py+5);g.drawLine(px+4,py+26,px+27,py+26);
                    g.fillRect(px+5,py+13,2,3);g.fillRect(px+25,py+13,2,3);
                }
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
            RoomArt.drawWalls(g,ox,oy,s);
            for(House.Furniture f:house.furniture)RoomArt.drawFurniture(g,f,ox,oy,s);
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
            CatSprite.draw(g,x,y-1,hearts,.8);
        }
    }
    public static void main(String[] args) throws Exception {
        System.setProperty("apple.awt.application.name","Where Is My Cat?");
        if(args.length>0 && args[0].equals("--render")) {
            SwingUtilities.invokeAndWait(()->{try{
                Game game=new Game();game.setSize(1400,960);layoutTree(game);
                if(args.length>2 && args[2].equals("lesson")){
                    game.scenario.setSelectedItem(Scenario.WEIGHTED);game.algorithm.setSelectedItem(Algorithm.DIJKSTRA);game.lessonMode.doClick(0);game.prepare();
                    for(int i=0;i<50;i++)game.advance();game.notebook.setSelectedIndex(1);
                }
                if(args.length>2 && args[2].equals("explain")){
                    game.scenario.setSelectedItem(Scenario.WEIGHTED);game.algorithm.setSelectedItem(Algorithm.DIJKSTRA);game.lessonMode.doClick(0);game.prepare();
                    for(int i=0;i<12;i++)game.advance();game.notebook.setSelectedIndex(0);
                }
                if(args.length>2 && args[2].equals("results")){
                    game.scenario.setSelectedItem(Scenario.WEIGHTED);game.prepare();while(!game.found)game.advance();
                    game.algorithm.setSelectedItem(Algorithm.DIJKSTRA);game.prepare();while(!game.found)game.advance();game.notebook.setSelectedIndex(2);game.hearts=24;
                }
                if(args.length>2 && args[2].equals("found")){game.prepare();while(!game.found)game.advance();game.hearts=24;}
                BufferedImage image=new BufferedImage(1400,960,BufferedImage.TYPE_INT_RGB);
                Graphics2D g=image.createGraphics();game.paint(g);g.dispose();ImageIO.write(image,"png",new File(args[1]));
                game.disposeGame();
            }catch(Exception e){throw new RuntimeException(e);}});return;
        }
        SwingUtilities.invokeLater(()->{JFrame frame=new JFrame("Where Is My Cat? · A Little Adventure");
            AppIcon.install(frame);
            Game game=new Game();frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setContentPane(game);frame.setSize(1400,960);
            frame.addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent e){game.disposeGame();}});
            Rectangle usable=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            frame.setMinimumSize(new Dimension(Math.min(1080,usable.width),Math.min(780,usable.height)));
            frame.setSize(Math.min(1400,usable.width),Math.min(960,usable.height));frame.setLocationRelativeTo(null);frame.setVisible(true);});
    }
    private static void layoutTree(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container nested)layoutTree(nested);}
}
