package cat;

import java.awt.*;

/** Pixel furniture and wall decorations; every floor-standing item has a blocked graph footprint. */
final class RoomArt {
        static void drawFurniture(Graphics2D g,House.Furniture f,int ox,int oy,int s) {
            int x=ox+f.x()*s,y=oy+f.y()*s,w=f.w()*s,h=f.h()*s;
            g.setColor(new Color(73,58,44,60));g.fillRect(x+4,y+6,w,h);
            Color fill=switch(f.kind()){case "SOFA","CHAIR"->new Color(133,158,120);case "BED"->new Color(184,153,171);case "TUB","SINK"->new Color(234,238,219);case "BOX"->new Color(187,137,84);case "CAR"->new Color(128,162,173);case "FRIDGE"->new Color(219,229,213);case "STOVE"->new Color(102,111,105);case "TOILET"->new Color(234,238,219);case "PLANT","LAMP"->new Color(216,194,153);case "TOOLBOX"->new Color(184,100,82);default->new Color(165,116,79);};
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
            if(f.kind().equals("BED")){
                g.setColor(new Color(119,88,73));g.fillRect(x+4,y+3,w-8,8);
                g.setColor(new Color(248,236,207));g.fillRect(x+10,y+14,30,19);g.fillRect(x+48,y+14,30,19);
                g.setColor(new Color(203,175,191));g.fillRect(x+9,y+38,w-18,h-45);
                g.setColor(new Color(226,200,208));g.fillRect(x+9,y+38,w-18,9);
                for(int row=0;row<3;row++)for(int col=0;col<4;col++){
                    g.setColor(new Color((row+col)%2==0?0xe5c5ca:0xb997ad));g.fillRect(x+12+col*18,y+51+row*11,14,7);
                }
            }
            if(f.kind().equals("SOFA")){
                g.setColor(new Color(94,125,94));g.fillRect(x+5,y+5,w-10,10);
                g.setColor(new Color(168,185,142));for(int i=0;i<3;i++)g.fillRect(x+9+i*28,y+19,22,h-28);
                g.setColor(new Color(202,163,126));g.fillRect(x+13,y+23,16,16);
                g.setColor(new Color(232,204,163));g.fillRect(x+15,y+26,12,3);
                g.setColor(new Color(219,185,161));g.fillRect(x+65,y+25,17,15);
                g.setColor(new Color(106,138,106));g.fillRect(x+3,y+14,6,h-20);g.fillRect(x+w-9,y+14,6,h-20);
            }
            if(f.kind().equals("BOX")){g.drawLine(x+3,y+3,x+w-3,y+h-3);g.drawLine(x+w-3,y+3,x+3,y+h-3);}
            if(f.kind().equals("TUB")){
                g.setColor(new Color(164,202,204));g.fillRoundRect(x+10,y+10,w-20,h-20,12,12);
                g.setColor(new Color(227,241,226));for(int i=0;i<5;i++)g.fillOval(x+18+i*12,y+16+(i%2)*13,8,6);
                g.setColor(new Color(116,137,131));g.fillRect(x+w-17,y+4,4,14);g.fillRect(x+w-23,y+13,9,4);
                g.setColor(new Color(234,191,99));g.fillRect(x+24,y+32,12,8);g.fillRect(x+31,y+27,7,7);
            }
            details(g,f.kind(),x,y,w,h);
        }
    private static void details(Graphics2D g,String kind,int x,int y,int w,int h){
        switch(kind){
            case "TV" -> {
                g.setColor(new Color(83,71,59));g.fillRect(x+3,y+22,w-6,7);
                g.setColor(new Color(61,76,74));g.fillRect(x+9,y+3,w-18,20);
                g.setColor(new Color(146,183,163));g.fillRect(x+13,y+6,w-26,14);
                g.setColor(new Color(211,224,183));g.fillRect(x+18,y+10,14,3);
                g.setColor(new Color(93,100,89));g.fillRect(x+28,y+22,8,4);
            }
            case "COFFEE_TABLE" -> {
                g.setColor(new Color(206,164,115));g.fillRect(x+5,y+4,w-10,h-8);
                g.setColor(new Color(233,218,184));g.fillRect(x+7,y+8,10,14);
                g.setColor(new Color(119,153,143));g.fillRect(x+7,y+8,4,14);
                mug(g,x+20,y+12);
            }
            case "LAMP" -> {
                g.setColor(new Color(106,91,69));g.fillRect(x+14,y+12,4,13);g.fillRect(x+8,y+25,16,4);
                g.setColor(new Color(244,216,147));g.fillRect(x+8,y+4,16,6);g.fillRect(x+5,y+10,22,8);
                g.setColor(new Color(255,236,180));g.fillRect(x+10,y+6,4,8);
            }
            case "PLANT" -> {
                g.setColor(new Color(187,120,86));g.fillRect(x+9,y+20,15,9);g.fillRect(x+7,y+18,19,4);
                g.setColor(new Color(81,124,88));g.fillRect(x+14,y+6,4,14);g.fillRect(x+7,y+9,10,6);g.fillRect(x+17,y+6,9,6);
                g.setColor(new Color(138,167,106));g.fillRect(x+9,y+8,5,3);g.fillRect(x+18,y+5,5,3);
            }
            case "NIGHTSTAND" -> {
                g.setColor(new Color(118,83,62));g.drawRect(x+6,y+17,20,9);
                g.setColor(new Color(230,197,132));g.fillRect(x+14,y+20,4,3);
                g.setColor(new Color(102,135,125));g.fillRect(x+7,y+5,17,10);
                g.setColor(new Color(243,227,186));g.fillRect(x+10,y+7,11,5);
            }
            case "CLOSET" -> {
                g.setColor(new Color(204,160,110));g.fillRect(x+5,y+6,w-10,h-12);
                g.setColor(new Color(123,87,61));g.drawLine(x+w/2,y+5,x+w/2,y+h-6);
                g.setColor(new Color(239,211,149));g.fillRect(x+10,y+29,3,6);g.fillRect(x+19,y+29,3,6);
            }
            case "COUNTER" -> {
                g.setColor(new Color(225,220,192));g.fillRect(x+4,y+4,w-8,23);
                g.setColor(new Color(119,146,141));g.fillRect(x+11,y+8,27,15);
                g.setColor(new Color(179,200,185));g.fillRect(x+14,y+11,21,9);
                g.setColor(new Color(100,119,111));g.fillRect(x+28,y+5,4,10);
                g.setColor(new Color(194,143,88));g.fillRect(x+48,y+9,23,14);
                g.setColor(new Color(239,201,139));g.fillRect(x+51,y+10,16,9);
                g.setColor(new Color(98,139,93));g.fillRect(x+79,y+8,7,12);
                g.setColor(new Color(176,118,79));g.fillRect(x+76,y+21,13,5);
            }
            case "FRIDGE" -> {
                g.setColor(new Color(247,242,217));g.fillRect(x+5,y+5,w-10,h-10);
                g.setColor(new Color(146,166,151));g.drawLine(x+4,y+22,x+w-5,y+22);
                g.fillRect(x+23,y+10,3,8);g.fillRect(x+23,y+29,3,16);
                g.setColor(new Color(210,147,111));g.fillRect(x+9,y+29,9,10);
                g.setColor(new Color(247,218,165));g.fillRect(x+10,y+31,7,5);
            }
            case "STOVE" -> {
                g.setColor(new Color(200,207,184));g.fillRect(x+5,y+5,w-10,35);
                for(int row=0;row<2;row++)for(int col=0;col<2;col++){
                    g.setColor(new Color(75,88,80));g.fillOval(x+11+col*25,y+9+row*15,14,11);
                    g.setColor(new Color(147,159,139));g.fillOval(x+15+col*25,y+12+row*15,6,5);
                }
                g.setColor(new Color(63,76,72));g.fillRect(x+9,y+45,w-18,12);
                g.setColor(new Color(217,202,164));g.fillRect(x+13,y+44,w-26,3);
            }
            case "TABLE" -> {
                g.setColor(new Color(233,221,188));g.fillRect(x+6,y+7,w-12,h-14);
                g.setColor(new Color(183,152,128));g.fillRect(x+w/2-4,y+7,8,h-14);
                g.setColor(new Color(248,241,210));g.fillOval(x+9,y+12,20,20);g.fillOval(x+w-29,y+h-32,20,20);
                g.setColor(new Color(136,166,139));g.fillOval(x+14,y+17,10,10);g.fillOval(x+w-24,y+h-27,10,10);
                mug(g,x+w-23,y+13);mug(g,x+11,y+h-22);
            }
            case "TOILET" -> {
                g.setColor(new Color(248,244,223));g.fillRect(x+6,y+5,w-12,19);g.fillOval(x+6,y+26,w-12,26);
                g.setColor(new Color(166,193,184));g.fillOval(x+10,y+31,w-20,15);
                g.setColor(new Color(139,158,145));g.fillRect(x+21,y+10,4,3);
            }
            case "TOWELS" -> {
                g.setColor(new Color(156,182,167));g.fillRect(x+7,y+14,w-14,12);
                g.setColor(new Color(224,195,164));g.fillRect(x+10,y+7,w-20,10);
                g.setColor(new Color(245,225,191));g.fillRect(x+12,y+7,4,10);
            }
            case "SINK" -> {
                g.setColor(new Color(171,199,188));g.fillOval(x+7,y+10,18,14);
                g.setColor(new Color(99,131,122));g.fillRect(x+14,y+5,4,9);
                g.setColor(new Color(216,173,130));g.fillRect(x+24,y+5,4,8);
            }
            case "CHAIR" -> {
                g.setColor(new Color(101,132,105));g.fillRect(x+7,y+5,w-14,16);
                g.setColor(new Color(168,188,141));g.fillRect(x+10,y+25,w-20,h-34);
                g.setColor(new Color(218,180,140));g.fillRect(x+16,y+27,22,17);
                g.setColor(new Color(228,206,165));g.fillRect(x+31,y+39,17,16);
                g.setColor(new Color(191,162,130));for(int i=0;i<3;i++)g.drawLine(x+34+i*4,y+41,x+34+i*4,y+53);
            }
            case "BOOKCASE" -> {
                Color[] colors={new Color(139,163,136),new Color(190,130,109),new Color(215,183,126),new Color(135,161,166),new Color(174,143,157)};
                for(int row=0;row<3;row++){
                    for(int book=0;book<6;book++){
                        int bh=9+(book*3+row)%5;g.setColor(colors[(row+book)%colors.length]);
                        g.fillRect(x+7+book*8,y+7+row*17+13-bh,6,bh);
                        g.setColor(new Color(245,223,179));g.fillRect(x+8+book*8,y+9+row*17+13-bh,4,2);
                    }
                    g.setColor(new Color(102,74,55));g.fillRect(x+4,y+21+row*17,w-8,3);
                }
            }
            default -> { }
        }
    }
    private static void mug(Graphics2D g,int x,int y){
        g.setColor(new Color(116,151,144));g.fillRect(x,y,8,9);g.drawRect(x+7,y+2,4,4);
        g.setColor(new Color(100,75,54));g.fillRect(x+1,y+1,6,3);
    }
    static void drawWalls(Graphics2D g,int ox,int oy,int s){
        window(g,ox+2*s,oy+4,4*s,22);
        window(g,ox+10*s,oy+4,4*s,22);
        window(g,ox+2*s,oy+18*s+4,4*s,22);
        window(g,ox+10*s,oy+18*s+4,4*s,22);
        window(g,ox+19*s,oy+18*s+4,4*s,22);
        // Small framed pictures sit entirely on the dividing walls.
        picture(g,ox+8*s+5,oy+3*s+4,false);
        picture(g,ox+16*s+5,oy+14*s+4,true);
        // Hallway wall clock, coat pegs and a welcome plaque (all on the wall).
        int x=ox+9*s,y=oy+7*s;
        g.setColor(new Color(80,67,55));g.fillOval(x+3,y+3,25,25);
        g.setColor(new Color(243,228,188));g.fillOval(x+6,y+6,19,19);
        g.setColor(new Color(86,77,63));g.drawLine(x+15,y+15,x+15,y+9);g.drawLine(x+15,y+15,x+21,y+18);
        g.setColor(new Color(165,120,83));g.fillRect(ox+17*s+3,oy+11*s+8,56,15);
        g.setColor(new Color(242,217,176));for(int i=0;i<3;i++)g.fillRect(ox+17*s+10+i*16,oy+11*s+13,4,9);
    }
    private static void window(Graphics2D g,int x,int y,int w,int h){
        g.setColor(new Color(84,91,78));g.fillRect(x,y,w,h);
        g.setColor(new Color(173,207,201));g.fillRect(x+4,y+3,w-8,h-6);
        g.setColor(new Color(223,236,213));g.fillRect(x+w/2-2,y+3,4,h-6);g.fillRect(x+4,y+h/2-1,w-8,3);
        g.setColor(new Color(229,184,153));g.fillRect(x-3,y,11,h);g.fillRect(x+w-8,y,11,h);
        g.setColor(new Color(189,137,114));g.drawLine(x+2,y+2,x+2,y+h-3);g.drawLine(x+w-3,y+2,x+w-3,y+h-3);
    }
    private static void picture(Graphics2D g,int x,int y,boolean leaves){
        g.setColor(new Color(168,123,82));g.fillRect(x,y,22,27);
        g.setColor(new Color(246,229,192));g.fillRect(x+3,y+3,16,21);
        g.setColor(new Color(127,158,128));g.fillRect(x+6,y+14,12,7);
        g.setColor(leaves?new Color(100,134,104):new Color(227,171,116));g.fillRect(x+7,y+6,6,7);
    }
}
