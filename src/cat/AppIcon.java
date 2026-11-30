package cat;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Native app/window icon, drawn from the exact in-game cat sprite at each requested resolution. */
public final class AppIcon {
    private AppIcon() {}
    public static BufferedImage image(int size){
        BufferedImage image=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        int margin=Math.max(1,size/24),edge=size-2*margin,round=size/4;
        g.setColor(new Color(171,125,83,35));g.fillRoundRect(margin,margin+size/60,edge,edge,round,round);
        g.setPaint(new GradientPaint(0,0,new Color(255,246,221),0,size,new Color(237,211,169)));
        g.fillRoundRect(margin,margin,edge,edge,round,round);
        g.setColor(new Color(255,251,233,180));g.setStroke(new BasicStroke(Math.max(1,size/128f)));
        g.drawRoundRect(margin+size/80,margin+size/80,edge-size/40,edge-size/40,round,round);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
        CatSprite.draw(g,(int)(size*.09),(int)(size*.115),32,size/49.0);
        g.dispose();return image;
    }
    public static void install(Window window){
        window.setIconImages(java.util.List.of(image(32),image(64),image(128),image(256)));
        if(Taskbar.isTaskbarSupported()){
            Taskbar taskbar=Taskbar.getTaskbar();
            if(taskbar.isSupported(Taskbar.Feature.ICON_IMAGE))taskbar.setIconImage(image(512));
        }
    }
    public static void main(String[] args)throws Exception{
        Path destination=Path.of(args.length>0?args[0]:"assets");
        Path iconset=destination.resolve("cat.iconset");Files.createDirectories(iconset);
        for(int logical:new int[]{16,32,128,256,512})for(int scale:new int[]{1,2}){
            String name="icon_"+logical+"x"+logical+(scale==2?"@2x":"")+".png";
            ImageIO.write(image(logical*scale),"png",iconset.resolve(name).toFile());
        }
        ImageIO.write(image(1024),"png",destination.resolve("app-icon.png").toFile());
        System.out.println("Generated native icon sizes in "+destination);
    }
}
