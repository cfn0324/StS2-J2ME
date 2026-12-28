package javax.microedition.lcdui;
public class Font {
    public static final int FACE_SYSTEM=0,STYLE_PLAIN=0,STYLE_BOLD=1,SIZE_SMALL=8,SIZE_MEDIUM=0,SIZE_LARGE=16;
    final java.awt.Font font;
    private final java.awt.FontMetrics metrics;
    Font(int style,int size) {
        font=new java.awt.Font("Microsoft YaHei",style,size==8?10:size==16?20:13);
        metrics=new java.awt.image.BufferedImage(1,1,2).createGraphics().getFontMetrics(font);
    }
    public static Font getFont(int face,int style,int size){return new Font(style,size);}
    public int stringWidth(String s){return metrics.stringWidth(s);}
    public int charWidth(char c){return metrics.charWidth(c);}
    public int getHeight(){return metrics.getHeight();}
}
