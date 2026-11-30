package cat;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** A 40x40 original pixel cat with short ears, a seated body, paws and a separately animated tail. */
public final class CatSprite {
    private static final Color OUTLINE=new Color(145,94,54), FUR=new Color(238,164,76),
        LIGHT=new Color(253,193,107), CREAM=new Color(255,229,178), STRIPE=new Color(192,115,53),
        PINK=new Color(217,135,128), EYE=new Color(63,75,54);
    private CatSprite() {}
    public static void draw(Graphics2D original,int x,int y,long frame,double scale){
        Graphics2D g=(Graphics2D)original.create();g.translate(x,y);g.scale(scale,scale);
        int breath=Math.sin(frame*.075)>.35?1:0;
        int tail=(int)Math.round(Math.sin(frame*.11)*2);
        boolean grooming=frame%270>=190 && frame%270<232;
        boolean blink=frame%142<5 || grooming;
        // Shadow and curled tail sit behind the body; tail tip moves independently.
        rect(g,new Color(91,70,48,45),6,33,30,3);
        int[][] segments={{27,28},{31,27},{34,24},{34+tail/2,20},{33+tail,16},{31+tail,14}};
        for(int[] segment:segments)rect(g,OUTLINE,segment[0],segment[1],5,5);
        for(int[] segment:segments)rect(g,FUR,segment[0]+1,segment[1],3,4);
        rect(g,CREAM,32+tail,14,3,3);
        // Seated haunch, shoulders and a pale chest patch.
        rect(g,OUTLINE,12,20-breath,16,14+breath);rect(g,OUTLINE,9,24-breath,22,9+breath);
        rect(g,FUR,11,24-breath,18,8+breath);rect(g,FUR,14,21-breath,12,12+breath);
        rect(g,LIGHT,12,24-breath,6,7);rect(g,CREAM,15,23-breath,8,8);
        rect(g,STRIPE,26,24-breath,3,2);rect(g,STRIPE,25,28-breath,4,2);
        // Short, stepped triangular ears, deliberately distinct from long rabbit ears.
        Graphics2D head=(Graphics2D)g.create();head.translate(0,-breath);
        rect(head,OUTLINE,7,2,3,7);rect(head,OUTLINE,10,4,3,5);
        rect(head,OUTLINE,23,2,3,7);rect(head,OUTLINE,20,4,3,5);
        rect(head,LIGHT,8,3,2,6);rect(head,LIGHT,10,5,2,4);
        rect(head,LIGHT,23,3,2,6);rect(head,LIGHT,21,5,2,4);
        rect(head,PINK,9,5,2,3);rect(head,PINK,22,5,2,3);
        rect(head,OUTLINE,7,8,19,13);rect(head,OUTLINE,5,11,23,8);rect(head,OUTLINE,9,20,15,3);
        rect(head,LIGHT,8,8,17,13);rect(head,LIGHT,6,11,21,7);rect(head,LIGHT,10,20,13,2);
        rect(head,STRIPE,13,8,2,3);rect(head,STRIPE,17,8,2,4);rect(head,STRIPE,21,8,2,3);
        rect(head,STRIPE,6,15,3,2);rect(head,STRIPE,24,15,3,2);
        if(blink){rect(head,EYE,10,14,4,1);rect(head,EYE,20,14,4,1);}
        else {
            rect(head,EYE,10,12,4,4);rect(head,EYE,20,12,4,4);
            rect(head,new Color(228,240,180),10,12,1,2);rect(head,new Color(228,240,180),20,12,1,2);
        }
        rect(head,CREAM,12,17,10,3);rect(head,PINK,15,16,4,2);
        rect(head,OUTLINE,16,18,1,2);rect(head,OUTLINE,14,20,2,1);rect(head,OUTLINE,17,20,2,1);
        rect(head,new Color(137,104,69),2,16,5,1);rect(head,new Color(137,104,69),3,19,5,1);
        rect(head,new Color(137,104,69),26,16,5,1);rect(head,new Color(137,104,69),25,19,5,1);
        head.dispose();
        // Two front paws and a hind paw keep the cat grounded while it breathes.
        rect(g,OUTLINE,10,31,6,4);rect(g,OUTLINE,19,31,6,4);rect(g,OUTLINE,26,31,6,3);
        rect(g,CREAM,11,31,4,3);rect(g,CREAM,20,31,4,3);rect(g,LIGHT,27,31,4,2);
        rect(g,STRIPE,13,33,1,1);rect(g,STRIPE,22,33,1,1);
        if(grooming){
            int lift=(int)(frame/6%2);
            rect(g,OUTLINE,7,19-lift,6,9);rect(g,CREAM,8,19-lift,4,8);
            if(frame%12<6)rect(g,PINK,12,20-lift,2,2);
        }
        g.dispose();
    }
    private static void rect(Graphics2D g,Color c,int x,int y,int w,int h){g.setColor(c);g.fillRect(x,y,w,h);}
    /** Export an exact sprite frame for previews; animation uses the same drawing code as the game. */
    public static void main(String[] args)throws Exception{
        BufferedImage image=new BufferedImage(440,440,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=image.createGraphics();g.setColor(new Color(249,244,231));g.fillRect(0,0,440,440);
        draw(g,20,20,args.length>1?Long.parseLong(args[1]):32,10);g.dispose();ImageIO.write(image,"png",new File(args[0]));
    }
}
