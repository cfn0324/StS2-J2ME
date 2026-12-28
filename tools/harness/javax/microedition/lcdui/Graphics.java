package javax.microedition.lcdui;
import java.awt.image.BufferedImage;
public class Graphics {
    public static final int LEFT=4,RIGHT=8,TOP=16,BOTTOM=32,HCENTER=1,VCENTER=2,BASELINE=64;
    public final BufferedImage pixels;
    private final java.awt.Graphics2D g;
    private Font font=Font.getFont(0,0,8);
    public Graphics(){this(320,240);}
    public Graphics(int w,int h){pixels=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);g=pixels.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);setFont(font);}
    public void save(String path)throws java.io.IOException {java.io.File f=new java.io.File(path);f.getParentFile().mkdirs();javax.imageio.ImageIO.write(pixels,"png",f);}
    public void setFont(Font f){font=f;g.setFont(f.font);}
    public Font getFont(){return font;}
    public void setColor(int color){g.setColor(new java.awt.Color(color));}
    public int getColor(){return g.getColor().getRGB()&0xffffff;}
    public void fillRect(int x,int y,int w,int h){g.fillRect(x,y,w,h);}
    public void drawRect(int x,int y,int w,int h){g.drawRect(x,y,w,h);}
    public void drawLine(int x,int y,int a,int b){g.drawLine(x,y,a,b);}
    public void fillArc(int x,int y,int w,int h,int a,int b){g.fillArc(x,y,w,h,a,b);}
    public void drawArc(int x,int y,int w,int h,int a,int b){g.drawArc(x,y,w,h,a,b);}
    public void fillRoundRect(int x,int y,int w,int h,int a,int b){g.fillRoundRect(x,y,w,h,a,b);}
    public void drawRoundRect(int x,int y,int w,int h,int a,int b){g.drawRoundRect(x,y,w,h,a,b);}
    public void fillTriangle(int x,int y,int a,int b,int c,int d){g.fillPolygon(new int[]{x,a,c},new int[]{y,b,d},3);}
    private int ax(int x,int w,int anchor){return x-((anchor&HCENTER)!=0?w/2:(anchor&RIGHT)!=0?w:0);}
    private int ay(int y,int h,int anchor){return y-((anchor&VCENTER)!=0?h/2:(anchor&BOTTOM)!=0?h:0);}
    public void drawString(String s,int x,int y,int anchor){int base=(anchor&BASELINE)!=0?y:ay(y,font.getHeight(),anchor)+g.getFontMetrics().getAscent();g.drawString(s,ax(x,font.stringWidth(s),anchor),base);}
    public void drawSubstring(String s,int off,int len,int x,int y,int anchor){drawString(s.substring(off,off+len),x,y,anchor);}
    public void drawImage(Image img,int x,int y,int anchor){g.drawImage(img.pixels,ax(x,img.getWidth(),anchor),ay(y,img.getHeight(),anchor),null);}
    public void drawRegion(Image img,int sx,int sy,int w,int h,int transform,int x,int y,int anchor){if(transform!=0)throw new IllegalArgumentException("unsupported transform");g.drawImage(img.pixels.getSubimage(sx,sy,w,h),ax(x,w,anchor),ay(y,h,anchor),null);}
}
