package sts2;

import javax.microedition.lcdui.*;

/** Original art, baked offline; only MIDP 2.0 image operations at runtime. */
public final class Presentation {
    private Presentation() {}
    public static final String ROOT = "/res/presentation/";
    public static final String[] CHARACTERS = {"ironclad", "silent", "defect", "regent", "necrobinder"};
    public static final String[] ZONES = {"overgrowth", "hive", "glory", "underdocks"};
    public static boolean actor(Graphics g, String rig, String action, int frame, int cx, int feet, boolean small) {
        if (rig == null) return false;
        String suffix = small ? "-s.png" : ".png";
        Image sheet = Assets.get(ROOT + "actors/" + rig + "/" + action + suffix);
        if (sheet == null) sheet = Assets.get(ROOT + "actors/" + rig + "/idle" + suffix);
        if (sheet == null) return false;
        int w = sheet.getWidth() / 6, h = sheet.getHeight();
        g.drawRegion(sheet, (frame % 6) * w, 0, w, h, 0, cx, feet, Graphics.HCENTER | Graphics.BOTTOM);
        return true;
    }
    public static String enemyRig(Enemy e) {
        String id = e.catalogId;
        if (id == null) {
            if (e.kind == Enemy.KIND_CULTIST) return "cultists";
            if (e.kind == Enemy.KIND_SLIME) return "leaf_slime_m";
            switch(e.subType) {
                case Enemy.SUB_BEAST: return "ceremonial_beast";
                case Enemy.SUB_FQUEEN: return "queen";
                case Enemy.SUB_INSATIABLE: return "the_insatiable";
                case Enemy.SUB_CHOMPER: return "chomper";
                case Enemy.SUB_SLUG: return "corpse_slug";
                case Enemy.SUB_BOWLBUG: return "bowlbug";
                case Enemy.SUB_MUSHROOM: return "flying_mushrooms";
                case Enemy.SUB_TWIG: return "twig_slime_m";
                case Enemy.SUB_PRIEST: return "kin_priest";
                default: return null;
            }
        }
        return ActorCatalog.rig(id);
    }
    public static void panel(Graphics g, int x, int y, int w, int h, boolean selected) {
        g.setColor(0x151B20); g.fillRoundRect(x, y, w, h, 8, 8);
        g.setColor(selected ? 0xE6C47E : 0x625C50); g.drawRoundRect(x, y, w-1, h-1, 8, 8);
        if(selected) {g.setColor(0x8D7955);g.drawRoundRect(x+2,y+2,w-5,h-5,6,6);}
    }
    public static void dotted(Graphics g, int x1, int y1, int x2, int y2) {
        int distance = Math.max(Math.abs(x2-x1), Math.abs(y2-y1));
        for(int d=6;d<distance-5;d+=5) {
            int x=x1+(x2-x1)*d/distance, y=y1+(y2-y1)*d/distance;
            g.fillArc(x-1,y-1,2,2,0,360);
        }
    }
}
