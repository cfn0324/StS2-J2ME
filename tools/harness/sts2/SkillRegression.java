package sts2;

import java.util.Vector;
import javax.microedition.lcdui.Graphics;

/** Integration checks through the same entry points as combat input. */
public final class SkillRegression extends CombatVfxRegression {
    private static Combat combat;
    private static Player player;
    private static Enemy foe;
    private static Game game;
    private static int count;

    private static void expect(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        count++;
        System.out.println("SKILL PASS " + message);
    }

    private static void deal(Card card, int energy, int enemies) throws Exception {
        combat = battle(0, 100, enemies);
        player = combat.player;
        player.energy = energy;
        player.hand.removeAllElements();
        player.hand.addElement(card);
        foe = (Enemy)combat.enemies.elementAt(0);
        for (int i=0;i<enemies;i++) ((Enemy)combat.enemies.elementAt(i)).kind=Enemy.KIND_SLIME;
        game = new Game();
        set(game,"player",player); set(game,"combat",combat);
        set(game,"state",Constants.STATE_COMBAT);
    }

    private static void shot(String name) throws Exception {
        Graphics g = new Graphics();
        game.paint(g);
        g.save("tools/qa/skill-"+name+".png");
    }

    private static void costs() throws Exception {
        Card power = new Card("驱动", Card.TYPE_POWER, 3);
        deal(power, 1, 1);
        player.powerCostReduction = 2;
        expect("1".equals(CardView.battleCost(power,player)), "power price includes discount");
        game.keyPressed('5');
        expect(player.energy==0 && player.hand.isEmpty() && player.cardsPlayedThisTurn==1, "discount accepted by Game input");
        Card card = new Card("潮涌", Card.TYPE_ATTACK, 4);
        card.damage=6; card.hitAll=true; card.exhaust=true;
        card.costReductionPerTurn=2; card.costReductionPerTurnType=Card.TYPE_SKILL;
        deal(card,0,2);
        player.skillsPlayedThisTurn=2;
        game.keyPressed('5');
        expect(foe.hp==94 && ((Enemy)combat.enemies.elementAt(1)).hp==94 && player.energy==0,"discounted area hit at zero energy");
        expect(player.exhaustPile.contains(card) && player.attacksPlayedThisTurn==1 && player.cardsPlayedThisTurn==1,"area payments, exhaustion and counters occur once");
        card.starCost=2; card.costZero=true;
        deal(card,0,2); player.stars=1; game.keyPressed('5');
        expect(player.hand.size()==1 && player.stars==1 && !combat.vfx.busy(),"free energy still requires stars");
        player.stars=2; game.keyPressed('5');
        expect(player.stars==0 && player.energy==0 && foe.hp==88,"fixed star cost spent once on area play");
        card.starCost=0; card.unplayable=true;
        deal(card,9,2); combat.tryPlayCard(0,0);
        expect(foe.hp==100 && !combat.vfx.busy() && player.hand.size()==1,"unplayable area card has no effects");
        card.unplayable=false; card.costZero=false;
        deal(card,0,2);
        Relic r=new Relic(Relic.R_IRON); r.catalogOnly=true; r.catalogFreeCardTurnThreshold=1; r.catalogMaxCardsPerTurn=1;
        player.relics.addElement(r);
        expect("0".equals(CardView.battleCost(card,player)),"free relic quote");
        game.keyPressed('5'); drain(combat.vfx);
        player.hand.addElement(card.copy()); player.energy=5; game.keyPressed('5');
        expect(foe.hp==94 && player.energy==5 && !combat.vfx.busy() && player.hand.size()==1,"card limit blocks area recast");
    }

    private static void effects() throws Exception {
        Card skill = new Card("守势",Card.TYPE_SKILL,1);
        skill.block=8; skill.drawAmount=3; skill.starGain=4;
        deal(skill,1,1); player.stars=9; player.dexterity=2;
        player.drawPile.removeAllElements();player.drawPile.addElement(CardLibrary.makeStrike());
        game.keyPressed('5');
        for(int i=0;i<4;i++)combat.vfx.advance();
        shot("guard");
        for(int i=0;i<8;i++)combat.vfx.advance();
        shot("draw");
        expect(player.block==10 && player.hand.size()==1 && player.stars==10, "shield, actual draw and capped stars");
        Vector v=drain(combat.vfx);
        expect(v.size()==2 && at(v,0).kind==CombatVfx.DRAW && at(v,0).damage==1 && at(v,1).kind==CombatVfx.STAR && at(v,1).damage==1, "feedback reports actual gains rather than nominal amounts");
        skill = new Card("薄雾",Card.TYPE_SKILL,1);
        skill.hitAll=true; skill.weakAllAmount=2; skill.poisonAllAmount=3;
        deal(skill,1,2); player.strength=7; game.keyPressed('5');
        for(int i=0;i<4;i++)combat.vfx.advance();
        shot("weak"); v=drain(combat.vfx);
        expect(v.size()==4 && at(v,0).marker==CombatVfx.STATUS && at(v,2).target==1 && foe.hp==100 && foe.weak==2 && foe.poison==3,"area debuffs do not deal phantom strength damage");
        Card drain = new Card("回流",Card.TYPE_ATTACK,1); drain.damage=150; drain.lifesteal=true;
        deal(drain,1,1); foe.hp=7; foe.block=9; player.hp=10; game.keyPressed('5');
        expect(player.hp==17 && combat.playerWon,"lifesteal excludes blocked damage and overkill even on lethal");
        Card twice=new Card("倍增",Card.TYPE_SKILL,4); twice.doubleStrength=true;twice.costZero=true;twice.exhaust=true;
        deal(twice,0,1); player.strength=3; game.keyPressed('5');
        expect(player.strength==6 && player.energy==0 && player.exhaustPile.contains(twice) && player.skillsPlayedThisTurn==1,"strength doubling follows normal card lifecycle");
    }

    private static void xCards() throws Exception {
        deal(ContentCatalog.cardById("whirlwind-ironclad"),0,2); game.keyPressed('5');
        expect(foe.hp==100 && player.hand.isEmpty(),"zero energy does not make a free whirlwind hit");
        deal(ContentCatalog.cardById("whirlwind-ironclad"),3,2); game.keyPressed('5');
        expect(player.energy==0 && foe.hp==85 && combat.vfx.size()==6,"three energy produces six area impacts across two targets");
        deal(ContentCatalog.cardById("stardust-the-regent"),2,2); player.stars=4;player.charId=Player.CHAR_REGENT;
        shot("stars"); game.keyPressed('5');
        expect(!combat.targeting && player.stars==0 && player.energy==2 && combat.vfx.size()==4 && foe.hp+((Enemy)combat.enemies.elementAt(1)).hp==180,"star X consumes stars, not energy, and hits random living enemies");
        deal(ContentCatalog.cardById("heavenly-drill-the-regent"),4,1); game.keyPressed('5');
        expect(foe.hp==36 && player.energy==0,"threshold doubles X at four");
        deal(ContentCatalog.cardById("tempest-defect"),0,1); game.keyPressed('5');
        expect(player.orbs.isEmpty(),"zero energy produces no orb");
        Card tempest=ContentCatalog.cardById("tempest-defect"); tempest.upgrade();
        deal(tempest,2,1); game.keyPressed('5');
        expect(player.orbs.size()==3 && player.energy==0,"upgraded X channel bonus");
        deal(ContentCatalog.cardById("multi-cast-defect"),0,1);player.orbs.addElement(new Orb(Orb.T_LIGHTNING));game.keyPressed('5');
        expect(player.orbs.size()==1 && foe.hp==100,"zero X does not remove an orb");
        Card malaise=ContentCatalog.cardById("malaise-silent");malaise.upgrade();
        deal(malaise,2,1);game.keyPressed('5');
        expect(foe.weak==3 && foe.strength==-3,"upgraded X reduction applies both debuffs once: weak="+foe.weak+" strength="+foe.strength+" parsedWeak="+malaise.weakAmount);
        Card cascade=ContentCatalog.cardById("cascade-ironclad");cascade.upgrade();
        deal(cascade,1,1);player.drawPile.removeAllElements();
        Card top=CardLibrary.makeStrike();player.drawPile.addElement(top);player.drawPile.addElement(CardLibrary.makeStrike());
        game.keyPressed('5');
        expect(foe.hp==88 && player.drawPile.isEmpty() && top.cost==1,"upgraded top-X auto-play preserves base costs");
        deal(ContentCatalog.cardById("cascade-ironclad"),0,1);game.keyPressed('5');
        expect(player.cardsPlayedThisTurn==1,"zero X does not auto-play a card");
        Card dirge=ContentCatalog.cardById("dirge-necrobinder");dirge.upgrade();
        deal(dirge,2,1);player.drawPile.removeAllElements();game.keyPressed('5');
        expect(player.minions.size()==4 && player.drawPile.size()==2 && ((Card)player.drawPile.elementAt(0)).upgraded,"upgraded summon respects minion cap and adds X upgraded souls");
        deal(ContentCatalog.cardById("dirge-necrobinder"),0,1);player.drawPile.removeAllElements();game.keyPressed('5');
        expect(player.minions.isEmpty() && player.drawPile.isEmpty(),"zero X creates neither souls nor minions");
        deal(ContentCatalog.cardById("volley-colorless"),2,2);foe.hp=1;((Enemy)combat.enemies.elementAt(1)).hp=1;game.keyPressed('5');
        expect(combat.playerWon && combat.vfx.size()==2,"random hits retarget living enemies");
        deal(ContentCatalog.cardById("skewer-silent"),2,1);game.keyPressed('5');
        expect(foe.hp==84,"single target X attack");
        deal(ContentCatalog.cardById("eradicate-necrobinder"),3,1);game.keyPressed('5');
        expect(foe.hp==67,"retained X attack");
    }

    private static void potionPicks() throws Exception {
        String[] ids={"attack-potion","skill-potion","power-potion","colorless-potion"};
        int[] types={Card.TYPE_ATTACK,Card.TYPE_SKILL,Card.TYPE_POWER,-1};
        for(int k=0;k<ids.length;k++) {
            deal(CardLibrary.makeStrike(),0,1);
            player.potions.removeAllElements();
            player.addPotion(ContentCatalog.potionById(ids[k]));
            game.keyPressed('*'); game.keyPressed('5');
            Card[] offers=(Card[])get(game,"pickOffers");
            expect(offers!=null && offers.length==3 && player.potions.isEmpty(),ids[k]+" opens three choices");
            boolean valid=true;
            for(int i=0;i<offers.length;i++) {
                Card c=offers[i];
                valid &= !c.unplayable && !ContentCatalog.referenceOnly(c.catalogId);
                valid &= types[k]<0 ? "Colorless".equals(c.catalogCharacter) : c.type==types[k];
                for(int j=0;j<i;j++) valid &= !c.catalogId.equals(offers[j].catalogId);
            }
            expect(valid,ids[k]+" distinct cards from correct pool");
            if(k==3) shot("potion-offers");
            game.keyPressed('5');
            Card chosen=offers[0];
            expect(player.hand.size()==2 && player.hand.lastElement()==chosen && player.energyCost(chosen)==0
                    && ((Integer)get(game,"state")).intValue()==Constants.STATE_COMBAT,ids[k]+" returns to combat with free card");
            Card copy=chosen.copy(); copy.cost=3; copy.catalogCostX=false;
            player.combatTurnNumber++;
            expect(player.energyCost(copy)==3,ids[k]+" discount expires on turn change");
        }
        deal(CardLibrary.makeStrike(),0,1);
        while(player.hand.size()<10) player.hand.addElement(CardLibrary.makeDefend());
        player.potions.removeAllElements();player.addPotion(ContentCatalog.potionById(ids[0]));
        game.keyPressed('*');game.keyPressed('5');
        expect(player.potions.size()==1 && player.hand.size()==10,"full hand keeps potion");
        Card[] pool=ContentCatalog.rewardPoolForChar(-1);
        for(int i=0;i<pool.length;i++) if(ContentCatalog.referenceOnly(pool[i].catalogId)) throw new AssertionError(pool[i].catalogId);
        expect(pool.length>0 && ContentCatalog.cardById("tank-ironclad")!=null,"reference records retained but excluded from rewards");
    }

    public static void main(String[] args) throws Exception {
        costs();effects();xCards();potionPicks();
        System.out.println("Skill regression complete: "+count+" checks");
    }
}
