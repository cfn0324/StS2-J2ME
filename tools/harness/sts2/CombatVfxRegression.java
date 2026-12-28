package sts2;
import java.util.*;
import java.lang.reflect.*;
import javax.microedition.lcdui.*;

public class CombatVfxRegression {
    static int checks;
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;System.out.println("VFX PASS "+message);}
    static Combat battle(int character,int hp,int count) {
        Player p=new Player();p.charId=character;p.initDeck(CardLibrary.starterDeck());
        Enemy[] enemies=new Enemy[count];for(int i=0;i<count;i++)enemies[i]=new Enemy("训练敌人",hp);
        Combat c=new Combat(p,enemies);p.energy=99;p.orbs.removeAllElements();p.minions.removeAllElements();c.vfx.clear();return c;
    }
    static Vector drain(CombatVfx vfx) {
        Vector events=new Vector();int ticks=0;
        while(vfx.busy()) {
            CombatVfx.Event e=vfx.current();events.addElement(e);
            while(vfx.current()==e){vfx.advance();if(++ticks>1000)throw new AssertionError("queue stuck");}
        }
        return events;
    }
    static CombatVfx.Event at(Vector v,int i){return (CombatVfx.Event)v.elementAt(i);}
    static void set(Game g,String key,Object value)throws Exception {Field f=Game.class.getDeclaredField(key);f.setAccessible(true);f.set(g,value);}
    static Object get(Game g,String key)throws Exception {Field f=Game.class.getDeclaredField(key);f.setAccessible(true);return f.get(g);}
    public static void main(String[] args)throws Exception {
        Combat c=battle(Player.CHAR_DEFECT,100,3);Player p=c.player;
        p.orbs.addElement(new Orb(Orb.T_LIGHTNING));p.orbs.addElement(new Orb(Orb.T_LIGHTNING));
        c.endPlayerTurn();Vector events=drain(c.vfx);int[] losses=new int[3];
        check(events.size()==2,"each lightning passive produces an event");
        for(int i=0;i<events.size();i++){CombatVfx.Event e=at(events,i);check(e.kind==CombatVfx.LIGHTNING && e.source==CombatVfx.ORB-i && e.damage==3,"lightning source and damage "+i);losses[e.target]+=e.damage;}
        for(int i=0;i<3;i++)check(((Enemy)c.enemies.elementAt(i)).hp==100-losses[i],"lightning tracks actual random target "+i);
        c=battle(Player.CHAR_DEFECT,100,2);p=c.player;p.orbs.addElement(new Orb(Orb.T_ICE));p.orbs.addElement(new Orb(Orb.T_LIGHTNING));
        p.evokeRightmostAndResolve(2);events=drain(c.vfx);
        check(events.size()==2 && at(events,0).damage==8 && at(events,1).damage==8,"dualcast has two electrical impacts");
        check(at(events,0).source==CombatVfx.ORB-1,"evoked rightmost orb retains source slot");
        c=battle(Player.CHAR_DEFECT,100,1);p=c.player;
        p.orbs.addElement(new Orb(Orb.T_LIGHTNING));p.orbs.addElement(new Orb(Orb.T_ICE));p.orbs.addElement(new Orb(Orb.T_DARK));
        p.channelOrb(Orb.T_PLASMA);events=drain(c.vfx);
        check(events.size()==2 && at(events,0).kind==CombatVfx.LIGHTNING && at(events,1).marker==CombatVfx.CHANNEL,"overflow evoke precedes new channel");
        p.orbs.removeAllElements();p.orbs.addElement(new Orb(Orb.T_PLASMA));p.startTurn();events=drain(c.vfx);
        check(events.size()==1 && at(events,0).kind==CombatVfx.ENERGY,"plasma passive emits energy feedback");
        Orb frost=new Orb(Orb.T_ICE);frost.applyPassive(p,p.combatEnemies);check(c.vfx.current().kind==CombatVfx.FROST,"frost passive feedback");drain(c.vfx);
        Orb dark=new Orb(Orb.T_DARK);dark.applyPassive(p,p.combatEnemies);events=drain(c.vfx);check(at(events,0).marker==CombatVfx.CHARGE,"dark charge feedback");
        dark.applyEvoke(p,p.combatEnemies);check(c.vfx.current().kind==CombatVfx.DARK && c.vfx.current().damage==12,"dark evoke damage");drain(c.vfx);

        c=battle(0,100,3);p=c.player;p.hand.removeAllElements();
        Card multi=new Card("连斩",Card.TYPE_ATTACK,1);multi.damage=4;multi.hits=3;multi.hitAll=true;p.hand.addElement(multi);
        c.tryPlayCard(0,0);events=drain(c.vfx);check(events.size()==9,"three-hit AOE records all nine impacts");
        for(int i=0;i<3;i++)check(((Enemy)c.enemies.elementAt(i)).hp==88,"AOE damage unchanged "+i);
        c=battle(0,100,1);p=c.player;Enemy foe=(Enemy)c.enemies.elementAt(0);foe.block=20;
        foe.takeDamage(7);check(c.vfx.current().damage==0 && c.vfx.current().blocked==7,"fully blocked hit still visible");drain(c.vfx);
        foe.poison=3;foe.tickPoison();check(c.vfx.current().kind==CombatVfx.POISON && c.vfx.current().damage==3,"poison bypasses block with poison VFX");drain(c.vfx);
        foe.loseHp(4,CombatVfx.DOOM);check(c.vfx.current().kind==CombatVfx.DOOM,"Doom uses distinct impact");drain(c.vfx);
        p.thorns=2;p.block=0;foe.block=0;foe.poison=0;foe.intent=Enemy.INTENT_MULTI_ATK;foe.intentHits=3;foe.intentValue=2;
        c.endPlayerTurn();c.playNextEnemyAction();events=drain(c.vfx);
        check(events.size()==6,"enemy multiattack and each thorn retaliation recorded");
        for(int i=0;i<6;i++)check(at(events,i).target==(i%2==0?CombatVfx.PLAYER:0),"retaliation target ordering "+i);
        check(at(events,1).kind==CombatVfx.THORN,"thorns have their own visual");

        c=battle(Player.CHAR_NECRO,100,1);p=c.player;p.minions.addElement(new Minion("奥斯提",10,6));
        c.endPlayerTurn();events=drain(c.vfx);
        check(events.size()==1 && at(events,0).source==CombatVfx.MINION && at(events,0).kind==CombatVfx.GHOST && at(events,0).damage==6,"minion attacks have their own source and effect");
        c=battle(0,100,1);p=c.player;p.hand.removeAllElements();
        Card fire=new Card("火焰",Card.TYPE_ATTACK,1);fire.catalogId="fire-strike";fire.damage=5;p.hand.addElement(fire);
        p.energy=0;p.playCard(0,(Enemy)c.enemies.elementAt(0));check(!c.vfx.busy(),"rejected card produces no attack effect");
        p.energy=5;p.playCard(0,(Enemy)c.enemies.elementAt(0));events=drain(c.vfx);
        check(events.size()==1 && at(events,0).kind==CombatVfx.FIRE && at(events,0).damage==5,"direct card playback preserves typed impact");

        // Playback must never make a second random target choice or alter HP.
        Field random=RNG.class.getDeclaredField("rng");random.setAccessible(true);Random rng=new Random(12345);random.set(null,rng);
        c=battle(0,100,1);rng.setSeed(12345);int expected=new Random(12345).nextInt(999);
        ((Enemy)c.enemies.elementAt(0)).takeDamage(9);drain(c.vfx);
        check(RNG.nextInt(999)==expected && ((Enemy)c.enemies.elementAt(0)).hp==91,"playback consumes no RNG and applies no damage");
        for(int i=0;i<500;i++)c.vfx.emit(CombatVfx.LIGHTNING,-2,0,1,0,0);
        check(c.vfx.size()<=96,"extreme replay queue memory bounded");drain(c.vfx);

        // Test actual Game input and victory delay around a killing passive.
        c=battle(Player.CHAR_DEFECT,3,1);p=c.player;p.orbs.addElement(new Orb(Orb.T_LIGHTNING));c.endPlayerTurn();
        Game game=new Game();set(game,"player",p);set(game,"combat",c);set(game,"state",Constants.STATE_COMBAT);
        game.keyPressed('0');check(c.turn==0 && c.vfx.size()==1,"queued lethal passive blocks extra input");
        game.start();Thread.sleep(110);game.pause();
        check((Integer)get(game,"state")==Constants.STATE_COMBAT,"victory waits for lethal lightning");
        int frame=c.vfx.frame();Thread.sleep(110);check(c.vfx.frame()==frame,"pause freezes queued effects");
        set(game,"map",MapGen.forAct(0));drain(c.vfx);game.start();
        for(int i=0;i<40 && ((Integer)get(game,"state")).intValue()==Constants.STATE_COMBAT;i++)Thread.sleep(25);
        game.pause();check(((Integer)get(game,"state")).intValue()!=Constants.STATE_COMBAT,"victory proceeds after final impact");game.stop();

        // Render every effect over the real room/actors, eight frames each.
        for(int kind=1;kind<=15;kind++) {
            c=battle(Player.CHAR_DEFECT,100,2);p=c.player;p.orbs.addElement(new Orb(Orb.T_LIGHTNING));
            for(int i=0;i<2;i++){Enemy enemy=(Enemy)c.enemies.elementAt(i);enemy.kind=Enemy.KIND_SLIME;enemy.name="史莱姆";}
            game=new Game();set(game,"player",p);set(game,"combat",c);set(game,"state",Constants.STATE_COMBAT);set(game,"act1Biome",3);
            c.vfx.emit(kind,kind==CombatVfx.LIGHTNING?CombatVfx.ORB:CombatVfx.PLAYER,1,8,kind==CombatVfx.SHIELD?5:0,CombatVfx.HIT);
            for(int frameIdx=0;frameIdx<8;frameIdx++) {Graphics g=new Graphics();game.paint(g);g.save("tools/qa/vfx/"+kind+"-"+frameIdx+".png");c.vfx.advance();}
        }
        System.out.println("VFX regression complete: "+checks+" checks; 15 animated effect families rendered.");
    }
}
