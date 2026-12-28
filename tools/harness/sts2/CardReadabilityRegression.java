package sts2;
import java.lang.reflect.*;
import java.util.Vector;
import javax.microedition.lcdui.*;

/** Exercise the actual menus and inspector, including long catalog rules. */
public class CardReadabilityRegression {
    static Game game=new Game();
    static Graphics g=new Graphics();
    static int checks;
    static Object get(String n)throws Exception {Field f=Game.class.getDeclaredField(n);f.setAccessible(true);return f.get(game);}
    static void set(String n,Object v)throws Exception {Field f=Game.class.getDeclaredField(n);f.setAccessible(true);f.set(game,v);}
    static Object call(String n)throws Exception {Method m=Game.class.getDeclaredMethod(n);m.setAccessible(true);return m.invoke(game);}
    static void check(boolean value,String name) {if(!value)throw new AssertionError(name);checks++;}
    static void shot(String name)throws Exception {game.paint(g);g.save("tools/qa/cards-"+name+".png");}
    static void state(int value)throws Exception {set("state",value);game.paint(g);}
    public static void main(String[] args)throws Exception {
        ContentCatalog.load();
        StringBuffer unresolved=new StringBuffer();
        Card longest=null, longestName=null;
        for(int i=0;i<ContentCatalog.cardCount();i++) {
            Card c=ContentCatalog.cardAt(i);
            if(longest==null || c.description().length()>longest.description().length())longest=c.copy();
            if(longestName==null || c.name.length()>longestName.name.length())longestName=c.copy();
            for(int upgraded=0;upgraded<2;upgraded++) {
                if(c.description().indexOf('?')>=0)unresolved.append(c.catalogId).append(upgraded==1?"+":"").append("\t").append(c.description().replace('\n',' ')).append('\n');
                check(c.description().indexOf('{')<0 && c.description().indexOf('}')<0 && c.description().indexOf('|')<0,"no template syntax: "+c.catalogId);
                Vector lines=CardView.wrap(c.description(),195);
                StringBuffer joined=new StringBuffer();
                for(int j=0;j<lines.size();j++) {
                    String line=(String)lines.elementAt(j);
                    check(CardView.TEXT.stringWidth(line)<=195,"rules fit device font: "+c.catalogId);
                    joined.append(line);
                }
                check(joined.toString().equals(c.description().replace("\r","").replace("\n","")),"complete rules: "+c.catalogId);
                c.upgrade();
            }
        }
        java.nio.file.Files.write(java.nio.file.Paths.get("tools/qa/card-text-unknowns.tsv"),unresolved.toString().getBytes("UTF-8"));
        Card icon=ContentCatalog.cardById("alignment-the-regent");
        check(icon.description().indexOf("2点能量")>=0,"energy icon template preserves amount");
        icon.upgrade();check(icon.description().indexOf("3点能量")>=0,"upgraded energy template preserves amount");
        Card branch=ContentCatalog.cardById("begone-the-regent");
        check(branch.description().indexOf("仆从打击+")<0,"base conditional text");
        branch.upgrade();check(branch.description().indexOf("仆从打击+")>=0,"upgraded conditional text");
        game.keyPressed('5');game.paint(g);game.keyPressed('5');game.paint(g);game.keyPressed('5');game.paint(g);game.keyPressed('5');game.paint(g);
        Player p=(Player)get("player");
        p.hand.removeAllElements();
        Card bash=ContentCatalog.cardById("bash-ironclad");
        p.hand.addElement(bash);p.hand.addElement(ContentCatalog.cardById("defend-ironclad"));
        p.hand.addElement(ContentCatalog.cardById("strike-ironclad"));p.hand.addElement(longestName);p.hand.addElement(longest);
        set("cursor",0);shot("hand");
        int energy=p.energy,hand=p.hand.size();
        game.keyPressed(Canvas.UP);shot("combat-detail");
        check((Boolean)get("inspectCard"),"combat detail opens");
        game.keyPressed('0');game.keyPressed('1');
        check(p.energy==energy && p.hand.size()==hand && ((Combat)get("combat")).turn==0,"inspection cannot play card or end turn");
        game.keyPressed('5');check(!(Boolean)get("inspectCard"),"confirmation closes without playing");

        set("pickOffers",new Card[]{bash,longestName,longest});set("menuCursor",2);state(Constants.STATE_CARD_PICK);shot("rewards");
        int deck=p.deck.size();game.keyPressed('*');shot("long-detail-top");
        for(int i=0;i<100;i++)game.keyPressed(Canvas.DOWN);
        shot("long-detail-bottom");
        Vector lines=(Vector)call("inspectLines");int page=(Integer)call("inspectPageLines");
        check((Integer)get("inspectScroll")==Math.max(0,lines.size()-page),"last rule reachable and scroll clamped");
        for(int i=0;i<100;i++)game.keyPressed(Canvas.UP);
        check((Integer)get("inspectScroll")==0,"top scroll clamped");
        game.keyPressed('#');check(p.deck.size()==deck && (Integer)get("state")==Constants.STATE_CARD_PICK,"detail close does not take/skip reward");
        game.keyPressed(Canvas.LEFT);check((Integer)get("menuCursor")==1,"reward horizontal browsing");

        bash.shopPrice=45;longestName.shopPrice=70;longest.shopPrice=95;
        set("shopOffers",new Card[]{bash,longestName,longest});set("menuCursor",0);state(Constants.STATE_SHOP);shot("shop");
        int gold=p.gold;game.keyPressed('*');shot("shop-detail");game.keyPressed('5');
        check(p.gold==gold && ((Card[])get("shopOffers"))[0]!=null,"detail confirmation does not buy");

        p.deck.removeAllElements();p.deck.addElement(bash);p.deck.addElement(longestName);p.deck.addElement(longest);
        set("forgeCursor",0);set("forgeScroll",0);state(Constants.STATE_FORGE);shot("forge");
        game.keyPressed('*');shot("upgrade-before");String before=bash.description();
        game.keyPressed('0');shot("upgrade-after");Card after=(Card)call("inspectedVersion");
        check(after.upgraded && !bash.upgraded && before.equals(bash.description()),"upgrade preview never mutates deck");
        check(!after.description().equals(before),"upgrade preview uses upgraded rules");
        game.keyPressed('#');
        state(Constants.STATE_REMOVE_CARD);game.keyPressed('*');shot("remove-detail");game.keyPressed('5');
        check(p.deck.size()==3,"remove inspector never removes");

        Card x=bash.copy();x.catalogCostX=true;x.cost=0;check("X".equals(CardView.cost(x)),"X energy shown");
        x.costZero=true;check("0".equals(CardView.cost(x)),"temporary free flag shown");
        x.unplayable=true;check("—".equals(CardView.cost(x)),"unplayable cost shown");

        // Ten-card hand pagination remains readable at both ends.
        while(p.hand.size()<10)p.hand.addElement(bash.copy());set("cursor",9);state(Constants.STATE_COMBAT);shot("ten-card-hand");
        game.keyPressed(Canvas.UP);check(get("inspectTarget")==p.hand.elementAt(9),"tenth card can be inspected");game.keyPressed('#');
        // The second page of a multi-select deck used to swallow confirmation/cancel.
        Card[] offers=new Card[10];for(int i=0;i<10;i++)offers[i]=bash.copy();
        set("pickOffers",offers);set("cardPickMode",1);set("transformPickFromDeck",true);
        set("transformPickSelected",new boolean[10]);set("transformPickCount",-1);
        set("transformPickReturnState",Constants.STATE_COMBAT);set("transformPickScroll",0);set("menuCursor",0);
        state(Constants.STATE_CARD_PICK);
        for(int i=0;i<8;i++)game.keyPressed(Canvas.RIGHT);
        shot("transform-page-two");check((Integer)get("transformPickScroll")==4,"transform follows cursor");
        game.keyPressed('*');game.keyPressed('#');check((Integer)get("state")==Constants.STATE_CARD_PICK,"transform inspector closes in place");
        game.keyPressed('#');check((Integer)get("state")==Constants.STATE_COMBAT,"deck transform cancel responds");
        System.out.println("Card readability checks: "+checks+"; catalog records: "+ContentCatalog.cardCount());
    }
}
