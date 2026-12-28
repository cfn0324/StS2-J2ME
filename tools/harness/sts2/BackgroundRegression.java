package sts2;
import javax.microedition.lcdui.*;
import java.lang.reflect.*;
import java.util.*;

public class BackgroundRegression {
    static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);System.out.println("BACKGROUND PASS "+label);}
    public static void main(String[] args)throws Exception {
        Game game=new Game();
        Method paint=Game.class.getDeclaredMethod("paintRoomBackdrop",Graphics.class,int.class,int.class,int.class,boolean.class,boolean.class);
        paint.setAccessible(true);
        for(int zone=0;zone<4;zone++)for(boolean rest:new boolean[]{false,true}) {
            String name=Presentation.ZONES[zone]+(rest?"-rest":"");
            String path=Presentation.ROOT+"rooms/"+name+".png";
            Image source=Assets.get(path);
            check(source!=null && source.getWidth()==320 && source.getHeight()==240,name+" loads full-screen art");
            Graphics g=new Graphics();g.setColor(0xFF00FF);g.fillRect(0,0,320,240);
            paint.invoke(game,g,320,240,zone,false,rest);
            Set<Integer> colors=new HashSet<Integer>();long luminance=0;
            for(int y=0;y<240;y++)for(int x=0;x<320;x++) {
                int pixel=g.pixels.getRGB(x,y)&0xffffff;
                checkPixel(pixel!=0xFF00FF,name+" uncovered pixel");
                colors.add(pixel);luminance+=((pixel>>16)*299+((pixel>>8)&255)*587+(pixel&255)*114)/1000;
            }
            check(colors.size()>500,name+" preserves shadow color detail");
            check(luminance/(320*240)>35,name+" visible shadow exposure");
            g.save("tools/qa/background-"+name+".png");
            for(int[] size:new int[][]{{240,320},{480,320}}) {
                Graphics scaled=new Graphics(size[0],size[1]);scaled.setColor(0xFF00FF);scaled.fillRect(0,0,size[0],size[1]);
                check(Assets.backdrop(scaled,path,size[0],size[1]),name+" scales to "+size[0]+"x"+size[1]);
                check((scaled.pixels.getRGB(size[0]-1,size[1]-1)&0xffffff)!=0xFF00FF,name+" covers resized bottom edge");
            }
            // A missing/unsupported PNG must still render a scene, never an
            // empty black canvas. Exercise the real failure path through Game.
            Assets.clear();Field missing=Assets.class.getDeclaredField("missing");missing.setAccessible(true);
            ((Hashtable)missing.get(null)).put(path,Boolean.TRUE);
            Graphics fallback=new Graphics();paint.invoke(game,fallback,320,240,zone,false,rest);
            Set<Integer> fallbackColors=new HashSet<Integer>();
            for(int y=0;y<240;y+=3)for(int x=0;x<320;x+=3)fallbackColors.add(fallback.pixels.getRGB(x,y));
            check(fallbackColors.size()>30,name+" missing-image scene fallback");
            Assets.clear();
        }
    }
    static void checkPixel(boolean ok,String label){if(!ok)throw new AssertionError(label);}
}
