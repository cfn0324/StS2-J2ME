package sts2;
import java.lang.reflect.*;
import javax.microedition.lcdui.*;
public class PresentationRegression {
    static void check(boolean ok,String label){if(!ok)throw new RuntimeException(label);System.out.println("PASS "+label);}
    static Object get(Object o,String name)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    public static void main(String[] args)throws Exception{
        Player p=new Player();p.initDeck(CardLibrary.starterDeck());
        Enemy a=new Enemy("A",30),b=new Enemy("B",30);
        Combat c=new Combat(p,new Enemy[]{a,b});
        a.intent=Enemy.INTENT_ATTACK;a.intentValue=7;a.intentHits=1;
        b.intent=Enemy.INTENT_ATTACK;b.intentValue=9;b.intentHits=1;
        int hp=p.hp;c.endPlayerTurn();
        check(c.nextEnemyActor()==0,"first actor selected without damage");
        check(p.hp==hp,"windup leaves health unchanged");
        c.playNextEnemyAction();check(p.hp==hp-7 && c.turn==1,"only first enemy acts");
        check(c.nextEnemyActor()==1,"second actor follows first");
        c.playNextEnemyAction();check(p.hp==hp-16,"second enemy damage");
        check(c.nextEnemyActor()==-1 && c.turn==0,"player turn starts after last actor");
        int cards=p.hand.size();c.nextEnemyActor();c.playNextEnemyAction();
        check(p.hand.size()==cards && p.hp==hp-16,"phase cannot apply twice");
        Enemy poisoned=new Enemy("P",1);c=new Combat(p,new Enemy[]{poisoned});poisoned.poison=2;
        c.endPlayerTurn();check(c.nextEnemyActor()==-1 && c.isOver && c.playerWon,"poison victory before action");
        Game game=new Game();game.start();game.pause();game.start();
        check(!((Boolean)get(game,"paused")).booleanValue(),"MIDlet resumes existing loop");game.stop();
        Graphics g=new Graphics();
        for(int i=0;i<5;i++)for(String action:new String[]{"idle","attack","hit","death"})
            check(Presentation.actor(g,Presentation.CHARACTERS[i],action,5,160,160,false),"actor "+i+" "+action);
        Field bytes=Assets.class.getDeclaredField("cachedBytes");bytes.setAccessible(true);
        check(bytes.getInt(null)<=3*1024*1024,"decoded image cache bounded by bytes");
        System.out.println("Presentation regression complete");
    }
}
