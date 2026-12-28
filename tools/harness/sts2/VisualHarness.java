package sts2;
import javax.microedition.lcdui.*;
import java.lang.reflect.*;
public class VisualHarness {
    static Game game=new Game();
    static Graphics g=new Graphics();
    static Object get(String n)throws Exception {Field f=Game.class.getDeclaredField(n);f.setAccessible(true);return f.get(game);}
    static void set(String n,Object v)throws Exception {Field f=Game.class.getDeclaredField(n);f.setAccessible(true);f.set(game,v);}
    static void shot(String name)throws Exception {game.paint(g);g.save("tools/qa/"+name+".png");}
    static void call(String n,Class[] ts,Object[] vs)throws Exception {Method m=Game.class.getDeclaredMethod(n,ts);m.setAccessible(true);m.invoke(game,vs);}
    public static void main(String[] args)throws Exception {
        shot("01-title");game.keyPressed('5');shot("02-character");game.keyPressed('5');shot("03-ascension");game.keyPressed('5');shot("04-map");game.keyPressed('5');shot("05-combat");
        game.keyPressed(Canvas.UP);shot("06-card-details");game.keyPressed('#');
        Player p=(Player)get("player");
        p.addPotion(Potion.roll());game.keyPressed('*');shot("07-potions");game.keyPressed('#');
        for(int id=0;id<5;id++) {
            p.charId=id;
            set("combat",new Combat(p,new Enemy[]{new Enemy("邪教徒",48,Enemy.KIND_CULTIST),new Enemy("史莱姆",36,Enemy.KIND_SLIME)}));
            set("state",Constants.STATE_COMBAT);set("tick",id*9);shot("character-battle-"+id);
        }
        p.charId=0;
        set("fxSource",0);set("fxTimer",8);set("fxTarget",0);set("fxType",1);shot("08-attack");set("fxTimer",0);
        MapGen map=(MapGen)get("map");
        for(int type:new int[]{MapNode.T_CAMPFIRE,MapNode.T_SHOP,MapNode.T_EVENT,MapNode.T_TREASURE}) {
            for(int i=0;i<map.nodeCount;i++)if(map.nodes[i].type==type) {
                call("enterNode",new Class[]{int.class},new Object[]{i});shot("room-"+type);
                if(type==MapNode.T_EVENT){game.keyPressed('0');shot("event-full-text");game.keyPressed('#');}
                break;
            }
        }
        for(int act=0;act<3;act++) {set("bossesKilled",act);set("map",MapGen.forAct(act));map=(MapGen)get("map");map.generate();map.visitCurrent();set("state",Constants.STATE_MAP);shot("map-act-"+act);}
        System.out.println("Visual scenes rendered");
    }
}
