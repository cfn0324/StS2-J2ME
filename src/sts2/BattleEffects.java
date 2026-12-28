package sts2;

import javax.microedition.lcdui.Graphics;

/** Lightweight battle VFX for small MIDP screens. */
public final class BattleEffects {
    private BattleEffects() {}

    public static int color(int kind) {
        switch(kind) {
            case CombatVfx.LIGHTNING:return 0x7EECFF;
            case CombatVfx.FIRE:return 0xFF9850;
            case CombatVfx.FROST:case CombatVfx.SHIELD:return 0x92D8FF;
            case CombatVfx.DARK:case CombatVfx.DOOM:return 0xC483F5;
            case CombatVfx.POISON:return 0x91E968;
            case CombatVfx.STAR:return 0xFFDE73;
            case CombatVfx.GHOST:return 0x95F4CA;
            case CombatVfx.BEAM:return 0x8ACFFF;
            case CombatVfx.THORN:return 0xD2C7A0;
            case CombatVfx.MIGHT:case CombatVfx.EXPOSE:return 0xFF956F;
            case CombatVfx.AGILITY:case CombatVfx.DRAW:return 0x88F3CD;
            case CombatVfx.WEAK:case CombatVfx.FOCUS:return 0xC6ABFF;
            case CombatVfx.ENERGY:return 0xFFB6ED;
            default:return 0xFFE7B0;
        }
    }

    /** Source-to-target travel, impact and recovery; no combat RNG consumption. */
    public static void drawEvent(Graphics g,CombatVfx.Event event,int sx,int sy,int tx,int ty,int frame) {
        int kind=event.kind,phase=Math.min(7,frame),col=color(kind);
        int impact=Math.max(0,phase-2);
        if(kind==CombatVfx.WEAK || kind==CombatVfx.EXPOSE) {
            // Falling chevrons for weakness, a closing reticle for vulnerability.
            int r=23-phase*2;
            g.setColor(col);
            for(int i=-1;i<=1;i+=2) {
                if(kind==CombatVfx.WEAK) {
                    int y=ty+phase*3-14+i*6;
                    g.fillTriangle(tx-15,y,tx,y+5,tx,y+10);
                    g.fillTriangle(tx+15,y,tx,y+5,tx,y+10);
                } else {
                    g.drawArc(tx-r,ty-r,2*r,2*r,90*i+phase*12,135);
                    g.drawLine(tx+i*(r+5),ty,tx+i*(r-5),ty);
                    g.drawLine(tx,ty+i*(r+5),tx,ty+i*(r-5));
                }
            }
            return;
        }
        if(kind==CombatVfx.DRAW) {
            for(int i=-1;i<=1;i++) {
                int x=tx+i*(5+phase)-6,y=ty-3*phase+Math.abs(i)*4;
                g.setColor(0x193641);g.fillRect(x,y,13,18);
                g.setColor(col);g.drawRect(x,y,12,17);star(g,x+6,y+9,4,col);
            }
            return;
        }
        if(event.marker==CombatVfx.GAIN && kind==CombatVfx.SHIELD) {
            drawBlock(g,tx,ty,phase);drawCrystal(g,tx,ty,10+impact*2,col);return;
        }
        if(event.marker==CombatVfx.CHANNEL || event.marker==CombatVfx.CHARGE || event.marker==CombatVfx.GAIN) {
            if(kind==CombatVfx.STAR)star(g,tx,ty,8+phase,col);
            if(kind==CombatVfx.MIGHT || kind==CombatVfx.AGILITY || kind==CombatVfx.FOCUS) {
                g.setColor(col);
                for(int i=-1;i<=1;i++) {
                    int x=tx+i*10,y=ty+12-phase*4+Math.abs(i)*5;
                    g.fillTriangle(x-4,y,x,y-7,x+4,y);g.fillRect(x-1,y,3,9);
                }
            }
            int r=9+phase*2;g.setColor(col);g.drawArc(tx-r,ty-r,r*2,r*2,phase*35,260);
            drawSparks(g,tx,ty,phase/2,col);
            if(kind==CombatVfx.FROST)drawCrystal(g,tx,ty,11+phase,col);
            if(kind==CombatVfx.LIGHTNING)drawLightning(g,tx,ty,phase);
            if(kind==CombatVfx.DARK){g.setColor(0x231A3C);g.fillArc(tx-7,ty-7,14,14,0,360);}
            return;
        }
        if(kind==CombatVfx.LIGHTNING) {
            drawBolt(g,sx,sy,tx,ty,phase,0x358FC3,3);
            drawBolt(g,sx,sy,tx,ty,phase,0xDDFBFF,1);
            if(phase>=2){
                drawBolt(g,tx-24,ty-22+phase,tx,ty,phase,0x7EECFF,1);
                drawBolt(g,tx+19,ty+22-phase,tx,ty,phase+2,0x7EECFF,1);
                drawLightning(g,tx,ty,impact);drawSparks(g,tx,ty,impact,0xFFF7A1);
            }
        } else if(kind==CombatVfx.BEAM) {
            int thickness=phase<2?1:phase<6?4:2;
            for(int i=-thickness;i<=thickness;i++) {g.setColor(Math.abs(i)<2?0xF5FEFF:0x4269D9);g.drawLine(sx,sy+i,tx,ty+i);}
            if(phase>=2)drawBlunt(g,tx,ty,impact);
        } else if(kind==CombatVfx.SLASH || kind==CombatVfx.BLUNT || kind==CombatVfx.THORN) {
            if(phase<2){g.setColor(col);g.drawLine(sx,sy,sx+(tx-sx)*(phase+1)/3,sy+(ty-sy)*(phase+1)/3);}
            else if(kind==CombatVfx.SLASH){drawSlash(g,tx,ty,impact,event.source>=0);drawSlash(g,tx+4,ty-3,impact/2,event.source>=0);}
            else if(kind==CombatVfx.BLUNT)drawBlunt(g,tx,ty,impact);
            else drawCrystal(g,tx,ty,8+impact*3,col);
        } else if(kind==CombatVfx.SHIELD || kind==CombatVfx.FROST) {
            drawCrystal(g,tx,ty,10+impact*2,col);drawBlock(g,tx,ty,phase);
            if(kind==CombatVfx.FROST && event.target>=0)drawBolt(g,sx,sy,tx,ty,phase,col,1);
        } else if(kind==CombatVfx.FIRE) {
            int q=Math.min(3,phase+1),cx=sx+(tx-sx)*q/3,cy=sy+(ty-sy)*q/3;
            int r=6+impact*2;
            g.setColor(0xE8572D);g.fillArc(cx-r,cy-r,r*2,r*2,0,360);
            g.setColor(0xFFD26E);g.fillTriangle(cx-r,cy,cx+r,cy,cx+phase%3-1,cy-r*2);
            g.setColor(0xFFF4B9);g.fillArc(cx-3,cy-4,6,8,0,360);
            drawSparks(g,cx,cy,impact,col);
        } else if(kind==CombatVfx.POISON) {
            int r=5+phase;
            for(int i=0;i<5;i++) {int x=tx+(i%3-1)*r,y=ty+(i/3)*8-phase*2;g.setColor(i%2==0?0x65B85D:0xC3F47B);g.drawArc(x-4,y-4,8,8,0,360);}
            if(phase<3){g.setColor(col);g.fillArc(sx+(tx-sx)*(phase+1)/3-3,sy+(ty-sy)*(phase+1)/3-3,6,6,0,360);}
        } else if(kind==CombatVfx.STAR) {
            int r=7+impact*2;
            int q=Math.min(3,phase+1),cx=sx+(tx-sx)*q/3,cy=sy+(ty-sy)*q/3;
            g.setColor(0xB78A46);g.drawArc(cx-r,cy-r,r*2,r*2,phase*30,290);
            star(g,cx,cy,r,col);star(g,cx,cy,r/2,0xFFF7DD);drawSparks(g,cx,cy,impact,col);
        } else if(kind==CombatVfx.DARK || kind==CombatVfx.DOOM) {
            int r=kind==CombatVfx.DOOM?23-phase:8+impact*2;
            g.setColor(0x24152F);g.fillArc(tx-r,ty-r,2*r,2*r,0,360);
            g.setColor(col);g.drawArc(tx-r,ty-r,2*r,2*r,phase*40,290);
            if(kind==CombatVfx.DOOM){g.drawLine(tx-r,ty-r,tx+r,ty+r);g.drawLine(tx-r,ty+r,tx+r,ty-r);}
            else drawBolt(g,sx,sy,tx,ty,phase,col,1);
            drawSparks(g,tx,ty,impact,col);
        } else if(kind==CombatVfx.GHOST) {
            int q=Math.min(3,phase+1),cx=sx+(tx-sx)*q/3,cy=sy+(ty-sy)*q/3;
            for(int i=0;i<3;i++){g.setColor(i==0?0xDEFDEB:0x519E8D);g.drawArc(cx-10-i*3,cy-8,20,18,0,300);}
            g.setColor(0xEDFFF2);g.fillRect(cx-4,cy-2,2,3);g.fillRect(cx+3,cy-2,2,3);
            if(phase>2)drawSlash(g,tx,ty,impact,false);
        } else {drawSparks(g,tx,ty,phase,col);drawAura(g,tx,ty,8+phase,col,phase);}
        if(phase>=2 && event.blocked>0)drawBlock(g,tx,ty+7,impact);
    }

    private static void drawBolt(Graphics g,int sx,int sy,int tx,int ty,int phase,int color,int width) {
        g.setColor(color);int lastX=sx,lastY=sy;
        for(int i=1;i<=7;i++) {
            int x=sx+(tx-sx)*i/7,y=sy+(ty-sy)*i/7;
            if(i<7){x+=((i*13+phase*7)%11)-5;y+=((i+phase)%2==0?1:-1)*(7+(i*7+phase*3)%8);}
            for(int j=0;j<width;j++)g.drawLine(lastX,lastY+j,x,y+j);
            lastX=x;lastY=y;
        }
    }
    private static void star(Graphics g,int x,int y,int r,int color) {
        g.setColor(color);g.fillTriangle(x,y-r,x-r/3,y,x+r/3,y);g.fillTriangle(x,y+r,x-r/3,y,x+r/3,y);
        g.fillTriangle(x-r,y,x,y-r/3,x,y+r/3);g.fillTriangle(x+r,y,x,y-r/3,x,y+r/3);
    }
    private static void drawCrystal(Graphics g,int x,int y,int r,int color) {
        g.setColor(color);g.drawLine(x-r,y,x+r,y);g.drawLine(x,y-r,x,y+r);
        g.drawLine(x-r*2/3,y-r*2/3,x+r*2/3,y+r*2/3);g.drawLine(x-r*2/3,y+r*2/3,x+r*2/3,y-r*2/3);
        g.drawLine(x,y-r,x+r,y);g.drawLine(x+r,y,x,y+r);g.drawLine(x,y+r,x-r,y);g.drawLine(x-r,y,x,y-r);
    }

    public static void drawAura(Graphics g, int cx, int cy, int radius, int color, int phase) {
        int p = phase & 7;
        int outer = radius + (p < 4 ? p : 8 - p);
        g.setColor(mix(color, 0x000000, 78));
        g.fillArc(cx - outer, cy - outer, outer * 2, outer * 2, 0, 360);
        g.setColor(mix(color, 0x000000, 48));
        g.fillArc(cx - radius, cy - radius, radius * 2, radius * 2, 0, 360);
    }

    public static boolean drawFrame(Graphics g, String group, int frame, int cx, int cy) {
        if (frame < 0) frame = 0;
        String n = frame < 10 ? "0" + frame : String.valueOf(frame);
        return Assets.draw(g, "/res/animations/fx/" + group + "/" + n + ".png",
                          cx, cy, Graphics.HCENTER | Graphics.VCENTER);
    }

    public static void drawSlash(Graphics g, int cx, int cy, int frame, boolean red) {
        int p = frame < 0 ? 0 : frame;
        int spread = 5 + p * 3;
        int col = red ? 0xF05A48 : 0xE7F4FF;
        g.setColor(mix(col, 0xFFFFFF, 25));
        g.drawLine(cx - spread, cy + spread, cx + spread, cy - spread);
        g.drawLine(cx - spread + 2, cy + spread + 3, cx + spread + 2, cy - spread + 3);
        if ((p & 1) == 0) {
            g.setColor(0xFFFFFF);
            g.drawLine(cx - spread + 3, cy + spread - 1, cx + spread - 2, cy - spread + 2);
        }
        if (p >= 2) {
            g.setColor(mix(col, 0x000000, 35));
            g.fillArc(cx - 3, cy - 3, 6, 6, 0, 360);
        }
    }

    public static void drawBlunt(Graphics g, int cx, int cy, int frame) {
        int r = 4 + (frame & 3) * 3;
        g.setColor(0xF5C15A);
        g.fillArc(cx - r, cy - r, r * 2, r * 2, 0, 360);
        g.setColor(0xFFF3B0);
        g.fillArc(cx - r / 2, cy - r / 2, r, r, 0, 360);
        g.setColor(0xD96B37);
        g.drawLine(cx - r - 4, cy, cx - r, cy);
        g.drawLine(cx + r, cy, cx + r + 4, cy);
        g.drawLine(cx, cy - r - 4, cx, cy - r);
        g.drawLine(cx, cy + r, cx, cy + r + 4);
    }

    public static void drawBlock(Graphics g, int cx, int cy, int frame) {
        int r = 12 + ((frame & 3) * 2);
        g.setColor(0x203A66);
        g.drawArc(cx - r, cy - r, r * 2, r * 2, 20, 140);
        g.drawArc(cx - r + 2, cy - r + 2, r * 2 - 4, r * 2 - 4, 20, 140);
        g.setColor(0x83C8F4);
        g.drawArc(cx - r + 1, cy - r + 1, r * 2 - 2, r * 2 - 2, 24, 132);
        g.drawLine(cx - 5, cy, cx, cy + 5);
        g.drawLine(cx, cy + 5, cx + 8, cy - 7);
    }

    public static void drawLightning(Graphics g, int cx, int cy, int frame) {
        int wobble = (frame & 1) == 0 ? -2 : 2;
        g.setColor(0x6CD8FF);
        g.drawLine(cx - 4, cy - 18, cx + wobble, cy - 5);
        g.drawLine(cx + wobble, cy - 5, cx - 3, cy + 1);
        g.drawLine(cx - 3, cy + 1, cx + 5, cy + 18);
        g.setColor(0xE7FBFF);
        g.drawLine(cx - 3, cy - 18, cx + wobble + 1, cy - 5);
        g.drawLine(cx + wobble + 1, cy - 5, cx - 2, cy + 1);
        g.drawLine(cx - 2, cy + 1, cx + 6, cy + 18);
        drawSparks(g, cx, cy, frame, 0xA6ECFF);
    }

    public static void drawSparks(Graphics g, int cx, int cy, int frame, int color) {
        int r = 6 + frame * 2;
        g.setColor(color);
        g.drawLine(cx - r, cy - r / 2, cx - r + 3, cy - r / 2);
        g.drawLine(cx + r - 3, cy + r / 2, cx + r, cy + r / 2);
        g.drawLine(cx - r / 2, cy + r, cx - r / 2, cy + r - 3);
        g.drawLine(cx + r / 2, cy - r, cx + r / 2, cy - r + 3);
        if ((frame & 1) == 0) g.fillArc(cx - 2, cy - 2, 4, 4, 0, 360);
    }

    public static void drawHitFlash(Graphics g, int x, int y, int w, int h, int phase) {
        if (phase <= 0) return;
        int inset = phase & 1;
        g.setColor(phase > 2 ? 0xFFFFFF : 0xFFD5A0);
        g.drawRect(x + inset, y + inset, w - 1 - inset * 2, h - 1 - inset * 2);
    }

    private static int mix(int a, int b, int t) {
        int r = ((a >> 16) & 255) * (100 - t) / 100 + ((b >> 16) & 255) * t / 100;
        int gg = ((a >> 8) & 255) * (100 - t) / 100 + ((b >> 8) & 255) * t / 100;
        int bl = (a & 255) * (100 - t) / 100 + (b & 255) * t / 100;
        return (r << 16) | (gg << 8) | bl;
    }
}
