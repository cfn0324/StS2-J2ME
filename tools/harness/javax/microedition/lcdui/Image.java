package javax.microedition.lcdui;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
public class Image {
    final BufferedImage pixels;
    Image(BufferedImage pixels) { this.pixels=pixels; }
    public int getWidth(){return pixels.getWidth();}
    public int getHeight(){return pixels.getHeight();}
    public static Image createImage(String name)throws IOException {
        InputStream stream=Image.class.getResourceAsStream(name);
        if(stream==null)throw new IOException(name);
        try {BufferedImage data=ImageIO.read(stream);if(data==null)throw new IOException(name);return new Image(data);}
        finally {stream.close();}
    }
    public void getRGB(int[] rgb,int offset,int scanlength,int x,int y,int w,int h) {
        pixels.getRGB(x,y,w,h,rgb,offset,scanlength);
    }
    public static Image createRGBImage(int[] rgb,int w,int h,boolean alpha) {
        BufferedImage data=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        data.setRGB(0,0,w,h,rgb,0,w);return new Image(data);
    }
}
