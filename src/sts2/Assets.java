package sts2;

import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * Optional, on-demand image resources packaged under {@code /res}.
 *
 * MIDP devices have small heaps, so callers should load only the image needed
 * by the current screen. The cache is deliberately bounded and can be
 * cleared at a screen transition or when a low-memory device reports trouble.
 */
public final class Assets {
    // Cover background + logo + five character-select icons fit together.
    private static final int MAX_CACHED = 48;
    private static final int MAX_BYTES = 3 * 1024 * 1024;
    private static final Hashtable cache = new Hashtable();
    private static final Vector recent = new Vector();
    private static int cachedBytes;
    private static final Hashtable missing = new Hashtable();

    private Assets() {}

    /**
     * Loads an image from the JAR, returning null when it is not packaged or
     * cannot be decoded by the device. Both "res/foo.png" and "/res/foo.png"
     * are accepted.
     */
    public static synchronized Image get(String resource) {
        String path = normalize(resource);
        if (path == null) return null;
        if (missing.get(path) != null) return null;

        Image hit = (Image) cache.get(path);
        if (hit != null) { recent.removeElement(path); recent.addElement(path); return hit; }

        try {
            Image image = Image.createImage(path);
            remember(path, image);
            return image;
        } catch (Exception ex) {
            // Missing/unsupported resources fall back to the vector renderer.
            System.out.println("Image load failed: " + path + " (" + ex.toString() + ")");
            missing.put(path, Boolean.TRUE);
            return null;
        }
    }

    /** Draws an optional image and reports whether anything was drawn. */
    public static boolean draw(Graphics g, String resource, int x, int y,
                               int anchor) {
        Image image = get(resource);
        if (image == null) return false;
        g.drawImage(image, x, y, anchor);
        return true;
    }

    /** Fill the whole viewport, including screens larger than the 320x240 bake. */
    public static boolean backdrop(Graphics g,String path,int w,int h) {
        return cover(g,path,0,0,w,h);
    }

    public static synchronized boolean cover(Graphics g,String path,int x,int y,int w,int h) {
        if(w<1 || h<1)return false;
        Image source=get(path);
        if(source==null)return false;
        if(source.getWidth()==w && source.getHeight()==h) {
            g.drawImage(source,x,y,Graphics.TOP|Graphics.LEFT);return true;
        }
        String key=normalize(path)+"@cover"+w+"x"+h;
        Image target=(Image)cache.get(key);
        if(target==null) {
            int sw=source.getWidth(),sh=source.getHeight();
            int cropW=sw,cropH=sh;
            if(sw*h>sh*w)cropW=sh*w/h;else cropH=sw*h/w;
            int ox=(sw-cropW)/2,oy=(sh-cropH)/2;
            int[] row=new int[sw],pixels=new int[w*h];int last=-1;
            for(int yy=0;yy<h;yy++) {
                int sy=oy+yy*cropH/h;
                if(sy!=last) {source.getRGB(row,0,sw,0,sy,sw,1);last=sy;}
                for(int xx=0;xx<w;xx++)pixels[yy*w+xx]=row[ox+xx*cropW/w];
            }
            target=Image.createRGBImage(pixels,w,h,false);remember(key,target);
        } else {recent.removeElement(key);recent.addElement(key);}
        g.drawImage(target,x,y,Graphics.TOP|Graphics.LEFT);return true;
    }

    /** Releases all decoded images. Use before entering a memory-heavy screen. */
    public static synchronized void clear() {
        cache.clear();
        recent.removeAllElements();
        cachedBytes = 0;
        missing.clear();
    }

    private static void remember(String key, Image image) {
        int bytes = image.getWidth() * image.getHeight() * 4;
        while (recent.size() > 0 && (cache.size() >= MAX_CACHED || cachedBytes + bytes > MAX_BYTES)) {
            String old = (String) recent.elementAt(0);
            Image removed = (Image) cache.remove(old);
            cachedBytes -= removed.getWidth() * removed.getHeight() * 4;
            recent.removeElementAt(0);
        }
        cache.put(key, image); recent.addElement(key); cachedBytes += bytes;
    }

    /** MIDP has no scaled drawImage. Resize once, then retain within the byte budget. */
    public static synchronized boolean fit(Graphics g, String path, int x, int y, int w, int h) {
        if (w < 1 || h < 1) return false;
        String key = normalize(path) + "@" + w + "x" + h;
        Image scaled = (Image) cache.get(key);
        if (scaled == null) {
            Image source = get(path);
            if (source == null) return false;
            int sw = source.getWidth(), sh = source.getHeight();
            int dw = w, dh = sh * w / sw;
            if (dh > h) { dh = h; dw = sw * h / sh; }
            if (dw < 1) dw = 1;
            if (dh < 1) dh = 1;
            if (dw == sw && dh == sh) scaled = source;
            else {
                int[] row = new int[sw];
                int[] pixels = new int[dw * dh];
                int last = -1;
                for (int yy = 0; yy < dh; yy++) {
                    int sy = yy * sh / dh;
                    if (sy != last) { source.getRGB(row, 0, sw, 0, sy, sw, 1); last = sy; }
                    for (int xx = 0; xx < dw; xx++) pixels[yy * dw + xx] = row[xx * sw / dw];
                }
                scaled = Image.createRGBImage(pixels, dw, dh, true);
            }
            remember(key, scaled);
        } else { recent.removeElement(key); recent.addElement(key); }
        g.drawImage(scaled, x + w / 2, y + h, Graphics.HCENTER | Graphics.BOTTOM);
        return true;
    }

    private static String normalize(String resource) {
        if (resource == null || resource.length() == 0) return null;
        if (resource.charAt(0) == '/') return resource;
        return "/" + resource;
    }
}
