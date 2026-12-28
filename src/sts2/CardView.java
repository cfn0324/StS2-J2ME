package sts2;

import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

/** Card illustrations are bitmaps; all card lettering stays at device font size. */
public final class CardView {
    public static final Font TEXT = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_MEDIUM);
    private static final Font SMALL = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL);
    public static final int INK = 0xF4ECDC;
    public static final int GOLD = 0xE7C785;
    private CardView() {}

    public static String cost(Card c) {
        if (c.unplayable) return "—";
        if (c.costZero) return "0";
        if (c.catalogCostX) return "X";
        return c.cost < 0 ? "—" : String.valueOf(c.cost);
    }

    public static String type(Card c) {
        if (c.type == Card.TYPE_ATTACK) return "攻击";
        if (c.type == Card.TYPE_POWER) return "能力";
        if (c.type == Card.TYPE_CURSE) return "诅咒";
        if (c.type == Card.TYPE_STATUS) return "状态";
        return "技能";
    }

    public static String rarity(Card c) {
        if (c.rarity == Card.RARITY_RARE) return "稀有";
        if (c.rarity == Card.RARITY_UNCOMMON) return "罕见";
        if (c.rarity == Card.RARITY_COMMON) return "普通";
        if (c.rarity == Card.RARITY_BASIC) return "基础";
        return "特殊";
    }

    private static int tint(Card c) {
        if (c.type == Card.TYPE_ATTACK) return 0x683C34;
        if (c.type == Card.TYPE_SKILL) return 0x305247;
        if (c.type == Card.TYPE_POWER) return 0x454466;
        return 0x4C4650;
    }

    public static String fit(String text, int width, Font font) {
        if (font.stringWidth(text) <= width) return text;
        int n = text.length();
        while (n > 0 && font.stringWidth(text.substring(0,n) + "…") > width) n--;
        return n == 0 && font.stringWidth("…") > width ? "" : text.substring(0,n) + "…";
    }

    /** Explicit newlines and Chinese/Latin text use the same measured font. */
    public static Vector wrap(String text, int width) {
        Vector lines = new Vector();
        StringBuffer line = new StringBuffer();
        for (int i=0; i<text.length(); i++) {
            char c = text.charAt(i);
            if (c=='\r') continue;
            if (c=='\n') { lines.addElement(line.toString()); line.setLength(0); continue; }
            if (line.length()>0 && TEXT.stringWidth(line.toString()+c)>width) {
                lines.addElement(line.toString()); line.setLength(0);
            }
            line.append(c);
        }
        if (line.length()>0) lines.addElement(line.toString());
        return lines;
    }

    public static int lineHeight() { return TEXT.getHeight()+1; }

    public static void lines(Graphics g, Vector lines, int first, int count, int x, int y) {
        g.setFont(TEXT);
        for (int i=0; i<count && first+i<lines.size(); i++)
            g.drawString((String)lines.elementAt(first+i),x,y+i*lineHeight(),Graphics.TOP|Graphics.LEFT);
    }

    public static String battleCost(Card c, Player player) {
        if (c.unplayable || c.costZero) return cost(c);
        if (c.freeOnTurn == player.combatTurnNumber) return "0";
        int price = player.energyCost(c);
        if (c.catalogCostX && (price > 0 || player.energy == 0)) return "X";
        return String.valueOf(price);
    }

    public static void art(Graphics g, Card c, int x, int y, int w, int h) {
        if (w < 1 || h < 1 || Assets.cover(g,ContentCatalog.cardArtResource(c.catalogId),x,y,w,h)) return;
        // Original seal for cards with no illustration in the packaged catalog.
        int cx=x+w/2,cy=y+h/2,r=Math.min(w,h)/2-1;
        g.setColor(tint(c));g.fillRect(x,y,w,h);
        if(r<4)return;
        g.setColor(0x18232B);g.fillArc(cx-r,cy-r,r*2,r*2,0,360);
        g.setColor(GOLD);g.drawArc(cx-r,cy-r,r*2,r*2,0,360);
        r=r*3/4;
        if(c.type==Card.TYPE_ATTACK) {
            g.fillTriangle(cx-r/2,cy+r/2,cx+r,cy-r,cx+r/2,cy);
            g.drawLine(cx-r,cy+r,cx,cy);g.drawLine(cx-r,cy,cx,cy+r);
        } else if(c.type==Card.TYPE_SKILL) {
            g.fillTriangle(cx-r,cy-r/2,cx+r,cy-r/2,cx,cy+r);
            g.setColor(0x398984);g.fillTriangle(cx,cy-r/2,cx+r-2,cy-r/2,cx,cy+r-2);
        } else {
            g.fillTriangle(cx,cy-r,cx-r/2,cy,cx+r/2,cy);
            g.fillTriangle(cx,cy+r,cx-r/2,cy,cx+r/2,cy);
        }
    }

    public static void hand(Graphics g, Card c, Player p, int x, int y, int w, int h, boolean selected) {
        boolean playable=p.playRestriction(c)==null;
        int rim=selected?0xFFDB83:!playable?0x995955:c.rarity==Card.RARITY_RARE?GOLD:0x829597;
        g.setColor(0x091015);g.fillRoundRect(x,y,w,h,6,6);
        g.setColor(rim);g.drawRoundRect(x,y,w-1,h-1,6,6);
        if(selected)g.drawRoundRect(x+1,y+1,w-3,h-3,5,5);
        Font nameFont=TEXT.stringWidth(c.name)<=w-6?TEXT:SMALL;
        int nameH=nameFont.getHeight()+2;
        int split=y+h-nameH-3;
        art(g,c,x+3,y+3,w-6,split-y-3);
        g.setColor(tint(c));g.fillRect(x+3,split,w-6,nameH);
        g.setColor(rim);g.drawLine(x+3,split,x+w-4,split);
        g.setFont(nameFont);g.setColor(c.upgraded?0xAEFFBD:INK);
        g.drawString(fit(c.name,w-6,nameFont),x+w/2,split+1,Graphics.TOP|Graphics.HCENTER);
        String price=battleCost(c,p);
        int size=Math.max(SMALL.stringWidth(price)+4,SMALL.getHeight()+2);
        g.setColor(playable?0x523510:0x63262A);g.fillRoundRect(x+2,y+2,size,size,7,7);
        g.setColor(playable?0xFFDC8D:0xFF988B);g.drawRoundRect(x+2,y+2,size,size,7,7);
        g.setFont(SMALL);g.drawString(price,x+2+size/2,y+2+(size-SMALL.getHeight())/2,Graphics.TOP|Graphics.HCENTER);
        if(c.starCost>0 || c.catalogCostStarX) {
            g.setColor(0x24203B);g.fillRect(x+w-18,y+3,15,SMALL.getHeight());
            g.setColor(0xFFDE79);g.drawString(c.catalogCostStarX?"X":String.valueOf(c.starCost),x+w-10,y+3,Graphics.TOP|Graphics.HCENTER);
        }
    }

    public static void card(Graphics g, Card c, int x, int y, int w, int h, boolean selected, boolean playable) {
        int border = selected ? GOLD : c.rarity==Card.RARITY_RARE ? 0xB69751 : 0x6E7777;
        g.setColor(0x131C20);g.fillRoundRect(x,y,w,h,5,5);
        g.setColor(border);g.drawRoundRect(x,y,w-1,h-1,5,5);
        if(selected)g.drawRoundRect(x+1,y+1,w-3,h-3,4,4);
        int lh=lineHeight();
        g.setColor(tint(c));g.fillRect(x+3,y+3,w-6,TEXT.getHeight()+3);
        g.setFont(TEXT);g.setColor(INK);
        g.drawString(cost(c),x+7,y+3,Graphics.TOP|Graphics.LEFT);
        g.drawString(type(c),x+w-7,y+3,Graphics.TOP|Graphics.RIGHT);
        Vector names=wrap(c.name,w-12);
        int nameLines=Math.min(2,names.size());
        g.setColor(c.upgraded?0xA6E8B3:INK);
        for(int i=0;i<nameLines;i++) {
            String s=(String)names.elementAt(i);
            if(i==1 && names.size()>2)s=fit(s+"…",w-12,TEXT);
            g.drawString(s,x+w/2,y+TEXT.getHeight()+8+i*lh,Graphics.TOP|Graphics.HCENTER);
        }
        int artY=y+TEXT.getHeight()+11+nameLines*lh;
        int artH=Math.min(55,y+h-artY-6);
        if(artH>0)art(g,c,x+5,artY,w-10,artH);
        int bodyY=artY+artH+4;
        int count=(y+h-5-bodyY)/lh;
        if(count>0) {
            Vector body=wrap(c.description(),w-12);
            g.setColor(INK);lines(g,body,0,count,x+6,bodyY);
        }
    }

    public static void row(Graphics g, Card c, int x,int y,int w,int h,boolean selected,boolean playable) {
        Presentation.panel(g,x,y,w,h,selected);
        art(g,c,x+3,y+3,27,h-6);
        g.setFont(TEXT);g.setColor(playable?INK:0xB7B6B1);
        g.drawString(cost(c),x+37,y+(h-TEXT.getHeight())/2,Graphics.TOP|Graphics.LEFT);
        g.setColor(c.upgraded?0xA6E8B3:INK);
        g.drawString(fit(c.name,w-136,TEXT),x+60,y+(h-TEXT.getHeight())/2,Graphics.TOP|Graphics.LEFT);
        g.setFont(SMALL);g.setColor(GOLD);
        g.drawString(type(c)+" · "+rarity(c),x+w-7,y+(h-SMALL.getHeight())/2,Graphics.TOP|Graphics.RIGHT);
    }
}
