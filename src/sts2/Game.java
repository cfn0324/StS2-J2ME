package sts2;

import java.util.Vector;
import javax.microedition.lcdui.*;

public class Game extends Canvas implements Runnable {
    private Thread thread;
    private volatile boolean running;
    private volatile boolean paused;

    private int state;
    private Player player;
    private Combat combat;
    private int cursor;
    private int floor;
    private int ascension;
    private int pendingCharId;
    private int ascSelectCursor;
    private int titleMenuCursor;  // carousel index on title screen
    private int ancientCursor;
    private int ancientVisitCursor;
    private int timelineCursor;
    private int bossesKilled;
    private String flash;
    private int flashTimer;
    private int tick;
    private boolean inspectCard;
    private Card inspectTarget;
    private int inspectScroll;
    private boolean inspectUpgraded;

    private Card selectedReadableCard() {
        if(state==Constants.STATE_COMBAT && player!=null && combat!=null) {
            int i=combat.targeting?combat.selectedCardIdx:cursor;
            return i>=0 && i<player.hand.size()?(Card)player.hand.elementAt(i):null;
        }
        if(state==Constants.STATE_SHOP)
            return shopOffers!=null && menuCursor>=0 && menuCursor<shopOffers.length?shopOffers[menuCursor]:null;
        if(state==Constants.STATE_CARD_PICK)
            return pickOffers!=null && menuCursor>=0 && menuCursor<pickOffers.length?pickOffers[menuCursor]:null;
        if(state==Constants.STATE_FORGE) {
            int n=0;
            for(int i=0;i<player.deck.size();i++) {
                Card c=(Card)player.deck.elementAt(i);
                if(!c.upgraded && n++==forgeCursor)return c;
            }
        }
        if(state==Constants.STATE_REMOVE_CARD || state==Constants.STATE_ENCHANT_PICK)
            return forgeCursor>=0 && forgeCursor<player.deck.size()?(Card)player.deck.elementAt(forgeCursor):null;
        return null;
    }

    private Card inspectedVersion() {
        if(inspectTarget==null)return null;
        if(!inspectUpgraded)return inspectTarget;
        Card upgraded=inspectTarget.copy();upgraded.upgrade();return upgraded;
    }

    private Vector inspectLines() {
        Card c=inspectedVersion();
        return CardView.wrap(c==null?"":c.description(),getWidth()-125);
    }

    private int inspectPageLines() { return Math.max(1,(getHeight()-91)/CardView.lineHeight()); }

    private boolean handleCardInspector(int ga,int keyCode) {
        if(inspectCard) {
            if(keyCode=='#' || keyCode=='*' || ga==FIRE) {inspectCard=false;return true;}
            if(keyCode=='0' && state==Constants.STATE_FORGE) {inspectUpgraded=!inspectUpgraded;inspectScroll=0;}
            else if(ga==UP)inspectScroll=Math.max(0,inspectScroll-1);
            else if(ga==DOWN)inspectScroll=Math.min(Math.max(0,inspectLines().size()-inspectPageLines()),inspectScroll+1);
            return true;
        }
        boolean combatInspect=state==Constants.STATE_COMBAT && ga==UP && combat!=null
                && !combat.targeting && combat.turn==0 && !combat.isOver && fxTimer==0 && !combat.vfx.busy();
        boolean menuInspect=keyCode=='*' && (state==Constants.STATE_SHOP || state==Constants.STATE_CARD_PICK
                || state==Constants.STATE_FORGE || state==Constants.STATE_REMOVE_CARD || state==Constants.STATE_ENCHANT_PICK);
        if(combatInspect || menuInspect) {
            inspectTarget=selectedReadableCard();
            if(inspectTarget!=null) {inspectScroll=0;inspectUpgraded=false;inspectCard=true;}
            return true;
        }
        return false;
    }

    private void paintCardInspector(Graphics g) {
        Card c=inspectedVersion();if(c==null)return;
        int w=getWidth(),h=getHeight();
        Presentation.panel(g,4,4,w-8,h-8,true);
        g.setFont(CardView.TEXT);g.setColor(c.upgraded?0xA6E8B3:CardView.INK);
        Vector title=CardView.wrap(c.name,w-68);
        CardView.lines(g,title,0,2,14,11);
        g.setColor(0xC6A56B);g.fillRoundRect(w-45,13,30,30,6,6);
        g.setColor(0x121B21);g.drawString(state==Constants.STATE_COMBAT?CardView.battleCost(c,player):CardView.cost(c),w-30,17,Graphics.TOP|Graphics.HCENTER);
        CardView.art(g,c,14,59,86,65);
        g.setFont(CardView.TEXT);g.setColor(CardView.GOLD);
        g.drawString(CardView.type(c)+" · "+CardView.rarity(c),14,131,Graphics.TOP|Graphics.LEFT);
        g.setColor(CardView.INK);
        g.drawString(c.upgraded?"已升级":"原始卡牌",14,155,Graphics.TOP|Graphics.LEFT);
        if(c.starCost>0 || c.catalogCostStarX)g.drawString(c.catalogCostStarX?"星辰 X":"星辰 "+c.starCost,14,178,Graphics.TOP|Graphics.LEFT);
        Vector body=inspectLines();int count=inspectPageLines();
        inspectScroll=Math.max(0,Math.min(inspectScroll,Math.max(0,body.size()-count)));
        g.setColor(CardView.INK);CardView.lines(g,body,inspectScroll,count,112,59);
        if(body.size()>count) {
            int track=h-93,thumb=Math.max(8,track*count/body.size());
            g.setColor(0x38434A);g.fillRect(w-10,59,2,track);
            g.setColor(CardView.GOLD);g.fillRect(w-10,59+(track-thumb)*inspectScroll/(body.size()-count),2,thumb);
        }
        g.setColor(0x655B47);g.drawLine(13,h-31,w-14,h-31);
        g.setFont(F_TINY);g.setColor(CardView.GOLD);
        String hint=state==Constants.STATE_FORGE?"上下滚动 · 0 升级对照 · # / 5 关闭":"上下滚动 · # / 5 关闭";
        g.drawString(hint,w/2,h-24,Graphics.TOP|Graphics.HCENTER);
    }

    private int enemyActor = -1;
    private boolean enemyActionApplied;
    private int[] lastEnemyHp = new int[16];
    private int[] damageNumbers = new int[16];
    private int playerDamage;
    private int lastPlayerHp;
    private int numberTimer;
    private int renderedState = -1;
    private boolean eventTextOpen;
    private int eventTextScroll;

    // Battle presentation state. The logic remains synchronous; these values
    // only drive the 50 ms render loop so old MIDP phones stay responsive.
    private int fxType;
    private int fxTimer;
    private int fxTarget;
    private int fxSource;
    private boolean fxAll;
    private boolean enemyTurnPending;
    private static final int FX_NONE = 0;
    private static final int FX_SLASH = 1;
    private static final int FX_BLUNT = 2;
    private static final int FX_BLOCK = 3;
    private static final int FX_LIGHTNING = 4;
    private static final int FX_SPARK = 5;
    private static final int FX_FRAMES = 12;
    private String castName;

    // Map system
    private MapGen map;
    private int mapSelRow;
    private int mapSelCol;
    private int pendingNodeType;
    private int act1Biome;
    /** Normal map combats consumed in the current act; non-combat rooms do not count. */
    private int normalEncountersInAct;
    /** Elite encounters consumed in the current act; the site pool has three. */
    private int eliteEncountersInAct;

    // Shop / event / treasure / campfire transient state
    private int menuCursor;
    private int menuCount;
    private String lastMessage;
    private int messageTimer;

    // Forge (campfire smithing)
    private int forgeCursor;
    private int forgeScroll;

    // Card-pick screen (combat reward)
    private Card[] pickOffers;
    /** Card-pick mode 0 is a reward; mode 1 is a hand-transform target picker. */
    private int cardPickMode;
    private boolean[] transformPickSelected;
    private int transformPickCount;
    private boolean transformPickFromDraw;
    private boolean transformPickFromDeck;
    private int transformPickScroll;
    private String transformPickTargetId;
    private boolean transformPickTargetUpgraded;
    private int transformPickReturnState;
    // Power Potion reuses this screen but gives a temporary hand card.
    private boolean potionCardPick;
    private int potionReturnState;

    // Potion picker (combat)
    private int potionCursor;

    // Relic pick screen
    private Relic[] relicOffers;
    // When true, the relic pick flow ends in BOSS_WIN instead of returning to map
    private boolean relicPickIsBossReward;
    // Act-boss reward in StS2 is an Ancient choice, not a generic relic roll.
    private ContentCatalog.AncientChoice activeAncient;
    private boolean ancientPick;
    // 1 = transform+upgrade, 2 = upgrade only.
    private int ancientPickupPendingAction;
    private int ancientPickupReturnState;
    // Elite rewards show the three-card choice before the three-relic choice.
    private boolean rewardAfterCardRelic;

    // Enchantment picker.  A single picker handles event choices and relic
    // pickups while preserving the deck card objects for the whole run.
    private String pendingEnchantmentId;
    private int pendingEnchantmentLevel;
    private int pendingEnchantmentType;
    private int pendingEnchantmentRemaining;
    private int enchantReturnState;
    private boolean pendingRelicEnchantment;

    // Shared deck-removal picker for shop and multi-card event outcomes.
    private int pendingRemoveCount;
    private int removeCardCost;
    private Card removeAddCard;
    private int removeReturnState;
    /** 0=hallway card reward, 1=elite/boss relic reward, 2=run victory. */
    private int pendingCombatReward = -1;
    private boolean pendingCombatRewardElite;
    // 1/2/3 are the three Battleworn Dummy settings; its reward replaces the
    // normal hallway card reward after the dummy is defeated.
    private int pendingDummyReward;

    private static final Font F_TINY  = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL);
    private static final Font F_SMALL = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_MEDIUM);
    private static final Font F_BIG   = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE);

    public Game() {
        setFullScreenMode(true);
        newRun();
        state = Constants.STATE_TITLE;
    }

    public synchronized void start() {
        paused = false;
        if (running) return;
        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public synchronized void stop() {
        running = false;
    }

    public void pause() {
        paused = true;
    }

    private void newRun() {
        player = new Player();
        player.initDeck(CardLibrary.starterDeck());
        // Apply ascension penalties (0-10, per StS rules)
        if (ascension >= 1) player.gold -= 0;  // AS1: no change needed (Elite harder)
        if (ascension >= 2) player.hp -= 5;     // AS2: -5 starting HP
        if (ascension >= 3) player.hp -= 5;     // AS3: another -5 HP
        if (ascension >= 4) { /* AS4: fewer potions */ }
        if (ascension >= 5) player.hp -= 5;     // AS5: -5 more HP
        if (ascension >= 6) { /* AS6: less gold */ player.gold -= 10; }
        if (ascension >= 7) { /* AS7: first boss relic random */ }
        if (ascension >= 8) { /* AS8: fewer card choices */ }
        if (ascension >= 9) { /* AS9: Elite encounters harder */ }
        if (ascension >= 10) { /* AS10: final ascension */ }
        if (player.hp < 1) player.hp = 1;
        floor = 0;
        fxTimer=0; enemyTurnPending=false; inspectCard=false; numberTimer=0;
        bossesKilled = 0;
        flash = null;
        flashTimer = 0;
        act1Biome = RNG.chance(50) ? 0 : 3; // Overgrowth / Underdocks branch
        normalEncountersInAct = 0;
        eliteEncountersInAct = 0;
        pendingRemoveCount = 0;
        pendingCombatReward = -1;
        pendingCombatRewardElite = false;
        pendingDummyReward = 0;
        activeAncient = null;
        ancientPick = false;
        ancientPickupPendingAction = 0;
        ancientPickupReturnState = Constants.STATE_BOSS_WIN;
        pendingRelicEnchantment = false;
        potionCardPick = false;
        potionReturnState = Constants.STATE_COMBAT;
        removeCardCost = 75;
        removeAddCard = null;
        removeReturnState = Constants.STATE_SHOP;
        map = MapGen.forAct(bossesKilled);
        map.generate();
        map.current = 0;
        map.visitCurrent();
        resetMapSelection();
        pendingNodeType = -1;
        menuCursor = 0;
        menuCount = 0;
        lastMessage = null;
        messageTimer = 0;
        fxType = FX_NONE;
        fxTimer = 0;
        fxAll = false;
        fxTarget = -1;
        fxSource = -1;
        fxAll = false;
        enemyTurnPending = false;
        rewardAfterCardRelic = false;
    }

    /** Begin a combat for the given node type. */
    private void startCombatForNode(int nodeType) {
        boolean isElite = (nodeType == MapNode.T_ELITE);
        boolean isBoss = (nodeType == MapNode.T_BOSS);
        Enemy[] foes;
        if (isBoss) {
            // Prefer the captured site's boss encounter for this act.  The
            // compact hand-authored boss remains a safe fallback when a
            // reduced jar has no matching encounter record.
            Enemy[] catalogBoss = ContentCatalog.encounterForTier(
                    bossesKilled, bossesKilled == 0 ? act1Biome : 0, "boss", 0);
            foes = catalogBoss != null && catalogBoss.length > 0
                    ? catalogBoss : new Enemy[] { makeBoss(bossesKilled) };
            for (int i = 0; i < foes.length; i++) {
                foes[i].kind = Enemy.KIND_BOSS;
                foes[i].powerBonus = powerBonusFor();
            }
        } else if (isElite) {
            // Elite rows use the site's ordered combination pool instead of
            // collapsing every elite node to one random legacy enemy.
            Enemy[] catalogElite = ContentCatalog.encounterForTier(
                    bossesKilled, bossesKilled == 0 ? act1Biome : 0, "elite",
                    eliteEncountersInAct);
            foes = catalogElite != null && catalogElite.length > 0
                    ? catalogElite : new Enemy[] { makeElite() };
            for (int i = 0; i < foes.length; i++) {
                foes[i].kind = Enemy.KIND_ELITE;
                foes[i].powerBonus = powerBonusFor();
            }
        } else {
            foes = rollNormalFight();
        }
        int pb = powerBonusFor();
        for (int i = 0; i < foes.length; i++) foes[i].powerBonus = pb;
        player.combatIsElite = isElite;
        combat = new Combat(player, foes);
        // Apply combat-start relic effects
        if (player.hasRelic(Relic.R_WIND_BOOTS)) {
            player.dexterity += 1;
        }
        state = Constants.STATE_COMBAT;
        cursor = 0;
        enemyTurnPending = false;
        fxType = FX_NONE;
        fxTimer = 0;
    }

    private void startDummyCombat(int hp) {
        Enemy dummy = new Enemy("训练假人", hp, Enemy.KIND_GENERIC);
        dummy.powerBonus = 0;
        combat = new Combat(player, new Enemy[] { dummy });
        state = Constants.STATE_COMBAT;
        cursor = 0;
        enemyTurnPending = false;
        fxType = FX_NONE;
        fxTimer = 0;
    }

    /** Current row within the act map (0-based). */
    private int actRow() {
        if (map == null || map.here() == null) return 0;
        return map.here().row;
    }

    private int actFloorOffset(int act) {
        if (act <= 0) return 0;
        if (act == 1) return Constants.ACT1_FLOORS;
        return Constants.ACT1_FLOORS + Constants.ACT2_FLOORS;
    }

    /** Flat attack bonus for enemies, growing with act and depth. */
    private int powerBonusFor() {
        return bossesKilled * 3 + actRow() / 12;
    }

    /** Roll a normal encounter from the current zone's monster pool. */
    private Enemy[] rollNormalFight() {
        // The wiki catalog contains the full early-access roster. Use it for
        // normal encounters when resources are present; the compact legacy
        // pool below remains a deterministic fallback for small jars.
        if (ContentCatalog.isLoaded()) {
            Enemy[] catalogEncounter = ContentCatalog.encounterForAct(
                    bossesKilled, bossesKilled == 0 ? act1Biome : 0,
                    normalEncountersInAct);
            if (catalogEncounter != null && catalogEncounter.length > 0) {
                for (int i = 0; i < catalogEncounter.length; i++) {
                    catalogEncounter[i].powerBonus = powerBonusFor();
                }
                return catalogEncounter;
            }
            Enemy first = ContentCatalog.enemyForAct(bossesKilled, bossesKilled == 0 ? act1Biome : 0,
                    normalEncountersInAct);
            if (first != null) {
                first.powerBonus = powerBonusFor();
                if (actRow() >= (bossesKilled == 0 ? 5 : 3) && RNG.chance(30)) {
                    Enemy second = ContentCatalog.enemyForAct(bossesKilled, bossesKilled == 0 ? act1Biome : 0,
                            normalEncountersInAct);
                    if (second != null) {
                        second.powerBonus = powerBonusFor();
                        return new Enemy[] { first, second };
                    }
                }
                return new Enemy[] { first };
            }
        }
        int zone = sceneZone();
        // pool of foe subtypes per zone
        int[] pool;
        if (zone == 0)      pool = new int[] { -1, -1, Enemy.SUB_CHOMPER, Enemy.SUB_TWIG };
        else if (zone == 1) pool = new int[] { -1, Enemy.SUB_MUSHROOM, Enemy.SUB_BOWLBUG, Enemy.SUB_TWIG };
        else if (zone == 2) pool = new int[] { -1, Enemy.SUB_SLUG, Enemy.SUB_BOWLBUG, Enemy.SUB_CHOMPER };
        else if (zone == 3) pool = new int[] { Enemy.SUB_SLUG, Enemy.SUB_MUSHROOM, Enemy.SUB_CHOMPER, Enemy.SUB_TWIG };
        else                pool = new int[] { -1, Enemy.SUB_BOWLBUG, Enemy.SUB_SLUG, Enemy.SUB_MUSHROOM };
        int row = actRow();
        int hp = 16 + row * 4 / 3 + bossesKilled * 14;
        // Duo encounters from row 5 on
        boolean duo = (row >= 5 && RNG.chance(40));
        if (duo) {
            Enemy a = makePoolFoe(pool, hp);
            Enemy b = makePoolFoe(pool, hp);
            return new Enemy[] { a, b };
        }
        Enemy a = makePoolFoe(pool, hp + 6);
        return new Enemy[] { a };
    }

    /** pool value -1 = classic cultist; others are foe subtypes. */
    private Enemy makePoolFoe(int[] pool, int hp) {
        int sub = pool[RNG.nextInt(pool.length)];
        if (sub == -1) return new Enemy("邪教徒", hp, Enemy.KIND_CULTIST);
        switch (sub) {
            case Enemy.SUB_CHOMPER:  return new Enemy("食人花", hp, Enemy.KIND_GENERIC, Enemy.SUB_CHOMPER);
            case Enemy.SUB_SLUG:     return new Enemy("尸蛞蝓", hp, Enemy.KIND_GENERIC, Enemy.SUB_SLUG);
            case Enemy.SUB_BOWLBUG:  return new Enemy("碗甲虫", hp, Enemy.KIND_GENERIC, Enemy.SUB_BOWLBUG);
            case Enemy.SUB_MUSHROOM: return new Enemy("孢子菇", hp, Enemy.KIND_GENERIC, Enemy.SUB_MUSHROOM);
            case Enemy.SUB_TWIG:     return new Enemy("枝条怪", hp, Enemy.KIND_GENERIC, Enemy.SUB_TWIG);
            default:                 return new Enemy("史莱姆", hp, Enemy.KIND_SLIME);
        }
    }

    /** Fixed boss per act: 0=仪式巨兽 1=伪女王 2=饕餮(终局). */
    private Enemy makeBoss(int act) {
        int ascBonus = ascension * 6;
        if (act == 0) {
            int hp = 230 + ascBonus;
            return new Enemy("仪式巨兽", hp, Enemy.KIND_BOSS, Enemy.SUB_BEAST);
        } else if (act == 1) {
            int hp = 310 + ascBonus;
            return new Enemy("伪女王", hp, Enemy.KIND_BOSS, Enemy.SUB_FQUEEN);
        } else {
            int hp = 400 + ascBonus;
            return new Enemy("饕餮", hp, Enemy.KIND_BOSS, Enemy.SUB_INSATIABLE);
        }
    }

    /** Pick one of six elite subtypes. */
    private Enemy makeElite() {
        int pick = RNG.nextInt(6);
        int hp = 42 + actRow() * 2 + bossesKilled * 30;
        switch (pick) {
            case 0:  return new Enemy("祭司", hp, Enemy.KIND_ELITE, Enemy.SUB_PRIEST);
            case 1:  return new Enemy("投弹手", hp, Enemy.KIND_ELITE, Enemy.SUB_GRENADIER);
            case 2:  return new Enemy("巨螺", hp + 15, Enemy.KIND_ELITE, Enemy.SUB_SNAIL);
            case 3:  return new Enemy("六火魂", hp + 10, Enemy.KIND_ELITE, Enemy.SUB_HEXAGHOST);
            case 4:  return new Enemy("史莱姆王", hp + 20, Enemy.KIND_ELITE, Enemy.SUB_SLIME_KING);
            default: return new Enemy("女王", hp + 10, Enemy.KIND_ELITE, Enemy.SUB_QUEEN);
        }
    }

    public void run() {
        while (running) {
            try { Thread.sleep(50); } catch (InterruptedException ie) {}
            if (paused) continue;
            synchronized(this) {
            tick++;

            if (player != null && player.hurtFlash > 0) player.hurtFlash--;
            if (combat != null) {
                for (int i = 0; i < combat.enemies.size(); i++) {
                    Enemy e = (Enemy) combat.enemies.elementAt(i);
                    if (e.hitFlash > 0) e.hitFlash--;
                }
            }
            if (fxTimer > 0) fxTimer--;
            if(combat!=null && state==Constants.STATE_COMBAT) {
                combat.vfx.advance();
                if(!combat.vfx.busy())castName=null;
            }
            if (numberTimer > 0) numberTimer--;

            if (combat != null && combat.isOver && fxTimer <= 0 && !combat.vfx.busy() && state == Constants.STATE_COMBAT) {
                if (combat.playerWon) {
                    // Apply post-combat relic effects
                    if (player.hasRelic(Relic.R_BURNING_BLOOD) && player.hp < player.maxHp) {
                        int h = 6;
                        if (player.hasRelic(Relic.R_DRUMSTICK)) h = h * 3 / 2;
                        player.heal(h);
                        flash("燃烧之血 +" + h);
                    }
                    if (player.hasRelic(Relic.R_BLOOD_VIAL) && player.hp < player.maxHp) {
                        player.heal(2);
                    }
                    int catalogHeal = 0;
                    int catalogGold = 0;
                    for (int i = 0; i < player.relics.size(); i++) {
                        Relic r = (Relic) player.relics.elementAt(i);
                        if (r.catalogOnly) {
                            catalogHeal += r.catalogCombatHeal;
                            catalogGold += r.catalogCombatGold;
                        }
                    }
                    if (catalogHeal > 0) player.heal(catalogHeal);
                    if (catalogGold > 0) player.gainGold(catalogGold);
                    int catalogEndMaxHp = 0;
                    int catalogEndHealThreshold = 0;
                    int catalogEndHeal = 0;
                    for (int i = 0; i < player.relics.size(); i++) {
                        Relic r = (Relic) player.relics.elementAt(i);
                        if (!r.catalogOnly) continue;
                        catalogEndMaxHp += r.catalogEndCombatMaxHp;
                        if (r.catalogEndCombatHealThresholdPercent > catalogEndHealThreshold) {
                            catalogEndHealThreshold = r.catalogEndCombatHealThresholdPercent;
                            catalogEndHeal = r.catalogEndCombatHeal;
                        }
                    }
                    if (catalogEndMaxHp > 0) player.maxHp += catalogEndMaxHp;
                    if (catalogEndHealThreshold > 0
                            && player.hp * 100 <= player.maxHp * catalogEndHealThreshold)
                        player.heal(catalogEndHeal);
                    if (player.grantGuaranteedCombatPotion()) flash("白兽雕像：获得药水");
                    if (player.endCombatGold > 0) {
                        player.gainGold(player.endCombatGold);
                        flash("战斗结束金币 +" + player.endCombatGold);
                        player.endCombatGold = 0;
                    }
                    if (player.upgradeRandomCardAfterCombat) {
                        if (player.upgradeRandomDeckCard()) flash("精进：随机升级一张牌");
                        player.upgradeRandomCardAfterCombat = false;
                    }
                    // Feed relic: +1 max HP for each enemy that died
                    if (player.hasRelic(Relic.R_FEED) && combat != null) {
                        int killed = 0;
                        for (int i = 0; i < combat.enemies.size(); i++) {
                            Enemy e = (Enemy) combat.enemies.elementAt(i);
                            if (e.isDead()) killed++;
                        }
                        if (killed > 0) {
                            player.maxHp += killed;
                            player.heal(killed);
                        }
                    }
                    boolean boss = (map.here() != null && map.here().type == MapNode.T_BOSS);
                    boolean elite = (map.here() != null && map.here().type == MapNode.T_ELITE);
                    // The public timeline explicitly uses cumulative score.
                    // The source does not publish a complete scoring formula,
                    // so this compatibility score is deliberately simple and
                    // kept separate from combat rewards.
                    SaveData.addTimelineScore(boss ? 1000 : (elite ? 100 : 50));
                    if (boss) bossesKilled++;
                    boolean finalBoss = boss && bossesKilled >= Constants.ACTS;
                    if (player.endCombatRemoveCharges > 0 && player.deck.size() > 0) {
                        pendingCombatReward = finalBoss ? 2 : (boss ? 1 : 0);
                        pendingCombatRewardElite = elite;
                        int available = player.deck.size();
                        pendingRemoveCount = player.endCombatRemoveCharges < available
                                ? player.endCombatRemoveCharges : available;
                        player.endCombatRemoveCharges = 0;
                        removeCardCost = 0;
                        removeAddCard = null;
                        removeReturnState = Constants.STATE_MAP;
                        forgeCursor = 0;
                        forgeScroll = 0;
                        state = Constants.STATE_REMOVE_CARD;
                        continue;
                    }
                    if (pendingDummyReward > 0) {
                        int dummyReward = pendingDummyReward;
                        pendingDummyReward = 0;
                        if (dummyReward == 1) {
                            player.addPotion(Potion.roll());
                            flash("训练假人：获得随机药水");
                        } else if (dummyReward == 2) {
                            upgradeRandomCards(2);
                            flash("训练假人：随机升级2张牌");
                        } else {
                            Relic[] dummyRelic = Relic.rollSet(1, player.relics);
                            if (dummyRelic.length > 0 && dummyRelic[0] != null)
                                player.addRelic(dummyRelic[0]);
                            flash("训练假人：获得随机遗物");
                        }
                        returnToMap();
                        continue;
                    }
                    // Heart/beast of the act beaten: final boss ends the run
                    if (finalBoss) {
                        SaveData.markRunVictory(player.charId, ascension);
                        state = Constants.STATE_VICTORY;
                    } else if (boss) {
                        // Act bosses lead into an Ancient visit.  The Ancient
                        // heals first, then offers three choices from its
                        // own site-defined pool.
                        beginAncientReward();
                        relicPickIsBossReward = true;
                        menuCursor = 0;
                        state = Constants.STATE_RELIC_PICK;
                    } else {
                        // Every hallway victory gives gold plus a three-card
                        // choice. Elites continue to a relic choice after it.
                        beginCombatCardReward(elite);
                    }
                } else {
                    state = Constants.STATE_GAME_OVER;
                }
            }

            if (combat != null && combat.turn == 1 && !combat.isOver && state==Constants.STATE_COMBAT) {
                if (!enemyTurnPending && fxTimer<=0 && !combat.vfx.busy()) {
                    snapshotHealth();
                    enemyActor=combat.nextEnemyActor();
                    captureDamage();
                    if(enemyActor>=0) {
                        startEnemyTurnAnimation();
                        enemyTurnPending=true; enemyActionApplied=false;
                    }
                } else if(enemyTurnPending) {
                    if(!enemyActionApplied && fxTimer<=6 && !combat.vfx.busy()) {
                        snapshotHealth(); combat.playNextEnemyAction(); captureDamage();
                        enemyActionApplied=true;
                    }
                    if(fxTimer<=0 && enemyActionApplied && !combat.vfx.busy()) enemyTurnPending=false;
                }
            }
            if (flashTimer > 0) flashTimer--;
            repaint();
            }
        }
    }

    private void flash(String msg) {
        flash = msg;
        flashTimer = 30;
    }

    private void snapshotHealth() {
        lastPlayerHp=player.hp;
        for(int i=0;i<combat.enemies.size() && i<lastEnemyHp.length;i++)lastEnemyHp[i]=((Enemy)combat.enemies.elementAt(i)).hp;
    }
    private void captureDamage() {
        playerDamage=lastPlayerHp-player.hp;
        for(int i=0;i<damageNumbers.length;i++)damageNumbers[i]=i<combat.enemies.size()?lastEnemyHp[i]-((Enemy)combat.enemies.elementAt(i)).hp:0;
        numberTimer=combat.vfx.busy()?0:20;
    }

    private void startCardAnimation(Card c, int target) {
        if (c == null) return;
        castName = c.name;
        fxTarget = target;
        fxSource = 0;
        fxAll = c.hitAll;
        fxTimer = FX_FRAMES;
        if (c.damage > 0 || c.hitAll) {
            fxType = c.damage >= 10 ? FX_BLUNT : FX_SLASH;
        } else if (c.block > 0 || c.dexterityAmount > 0) {
            fxType = FX_BLOCK;
        } else if (c.channelOrb > 0 || c.starGain > 0 || c.energyAmount > 0) {
            fxType = FX_LIGHTNING;
        } else {
            fxType = FX_SPARK;
        }
        if(combat.vfx.busy()){fxType=FX_NONE;fxTimer=0;}
    }

    private void startEnemyTurnAnimation() {
        fxSource=1;fxTarget=-1;fxAll=false;fxTimer=FX_FRAMES;fxType=FX_SPARK;
        if(combat==null || enemyActor<0 || enemyActor>=combat.enemies.size())return;
        Enemy e=(Enemy)combat.enemies.elementAt(enemyActor);
        if(e.intent==Enemy.INTENT_ATTACK || e.intent==Enemy.INTENT_MULTI_ATK)
            fxType=e.intent==Enemy.INTENT_MULTI_ATK?FX_SLASH:FX_BLUNT;
        else if(e.intent==Enemy.INTENT_DEFEND)fxType=FX_BLOCK;
    }

    private int idleBob(int phase) {
        int p = phase & 15;
        if (p < 4) return 0;
        if (p < 8) return -1;
        if (p < 12) return -2;
        return -1;
    }

    private void paintBattleFx(Graphics g, int w, int battleTop, int battleBottom,
                               int playerColW, int enemyColX, int enemyColW) {
        if(combat!=null && combat.vfx.busy()) {
            paintRecordedFx(g,battleTop,battleBottom,playerColW,enemyColX,enemyColW);
            return;
        }
        if (combat == null || fxTimer <= 0) return;
        if(fxType==FX_NONE || (fxSource==1 && enemyTurnPending && !enemyActionApplied))return;
        int px = playerColW / 2;
        int py = battleTop + (battleBottom - battleTop) * 58 / 100;
        int tx = px;
        int ty = py;
        if (fxSource == 0 && fxTarget >= 0 && fxTarget < combat.enemies.size()) {
            int en = combat.enemies.size();
            int gap = 3;
            int slotW = (enemyColW - (en + 1) * gap) / en;
            tx = enemyColX + gap + fxTarget * (slotW + gap) + slotW / 2;
            ty = battleTop + (battleBottom - battleTop) * 55 / 100;
        }
        if(fxTimer>8)return;
        if(fxSource==1 && (fxType==FX_BLOCK || fxType==FX_SPARK) && enemyActor>=0) {
            tx=enemyColX+(enemyActor*2+1)*enemyColW/(combat.enemies.size()*2);
        }
        int frame = (FX_FRAMES - fxTimer) / 2;
        if (frame < 0) frame = 0;
        if (frame > 5) frame = 5;

        if (fxSource == 1) {
            BattleEffects.drawAura(g, px, py, 18, 0xB43A38, tick / 2);
        } else {
            BattleEffects.drawAura(g, tx, ty, 13, fxType == FX_BLOCK ? 0x4A9AD0 : 0xD68B42, tick / 2);
        }

        if (fxAll && fxSource == 0) {
            int en = combat.enemies.size();
            int gap = 3;
            int slotW = (enemyColW - (en + 1) * gap) / en;
            for (int i = 0; i < en; i++) {
                Enemy e = (Enemy) combat.enemies.elementAt(i);
                if (!e.isDead()) {
                    int ax = enemyColX + gap + i * (slotW + gap) + slotW / 2;
                    int ay = battleTop + (battleBottom - battleTop) * 55 / 100;
                    BattleEffects.drawAura(g, ax, ay, 10, 0xD68B42, tick / 2 + i);
                    drawBattleFxAt(g, ax, ay, frame);
                }
            }
            return;
        }

        drawBattleFxAt(g, tx, ty, frame);
    }

    private int effectX(int who,int playerW,int enemyX,int enemyW) {
        if(who>=0)return enemyX+(who*2+1)*enemyW/Math.max(2,combat.enemies.size()*2);
        if(who==CombatVfx.MINION)return playerW-14;
        if(who<=CombatVfx.ORB)return 17+Math.min(5,CombatVfx.ORB-who)*14;
        return playerW/2;
    }

    private void paintRecordedFx(Graphics g,int top,int bottom,int playerW,int enemyX,int enemyW) {
        CombatVfx.Event e=combat.vfx.current();int frame=combat.vfx.phase();
        int sx=effectX(e.source,playerW,enemyX,enemyW),tx=effectX(e.target,playerW,enemyX,enemyW);
        int ty=top+(bottom-top)*55/100,sy=ty;
        if(e.source<=CombatVfx.ORB && e.source>CombatVfx.MINION)sy=top+34;
        if(e.source==CombatVfx.MINION)sy=bottom-34;
        if(e.marker==CombatVfx.CHANNEL || e.marker==CombatVfx.CHARGE)ty=top+35;
        BattleEffects.drawEvent(g,e,sx,sy,tx,ty,frame);
        if(frame>=2) {
            String label=CombatVfx.label(e);
            if(label.length()==0)return;
            if(e.repeats>1)label+=" ×"+e.repeats;
            int half=F_SMALL.stringWidth(label)/2+4;
            int lx=Math.max(half,Math.min(getWidth()-half,tx)),ly=Math.max(top+3,ty-27-frame);
            g.setFont(F_SMALL);g.setColor(0x10171C);
            g.fillRoundRect(lx-half,ly,half*2+1,F_SMALL.getHeight(),6,6);
            g.setColor(e.marker==CombatVfx.HIT && e.damage>0 && e.target==CombatVfx.PLAYER?0xFFA593:BattleEffects.color(e.kind));
            g.drawString(label,lx,ly,Graphics.TOP|Graphics.HCENTER);
        }
    }

    private void drawBattleFxAt(Graphics g, int tx, int ty, int frame) {

        if (fxType == FX_SLASH) {
            if (!BattleEffects.drawFrame(g, "attack_slash", frame % 4, tx, ty))
                BattleEffects.drawSlash(g, tx, ty, frame, fxSource == 1);
        } else if (fxType == FX_BLUNT) {
            if (!BattleEffects.drawFrame(g, "attack_blunt", frame % 4, tx, ty))
                BattleEffects.drawBlunt(g, tx, ty, frame);
        } else if (fxType == FX_BLOCK) {
            if (!BattleEffects.drawFrame(g, "block", frame % 6, tx, ty))
                BattleEffects.drawBlock(g, tx, ty, frame);
        } else if (fxType == FX_LIGHTNING) {
            if (!BattleEffects.drawFrame(g, "lightning", frame % 5, tx, ty))
                BattleEffects.drawLightning(g, tx, ty, frame);
        } else {
            BattleEffects.drawSparks(g, tx, ty, frame, 0xF0D36A);
        }
    }

    /** 0=overgrowth 1=hive 2=glory 3=underdocks 4=summit(塔顶) — by act + depth. */
    private int sceneZone() {
        if (bossesKilled == 0) return act1Biome;
        if (bossesKilled == 1) return 1;
        return 2;
    }

    private void paintRoomBackdrop(Graphics g, int w, int h, int zone, boolean boss, boolean rest) {
        String z = Presentation.ZONES[Math.min(3, Math.max(0, zone))];
        if (!Assets.backdrop(g, Presentation.ROOT + "rooms/" + z + (rest ? "-rest" : "") + ".png", w, h))
            Sprites.paintBackdrop(g, w, h, zone, boss, rest);
        if (!rest) {
            for (int i=0;i<9;i++) {
                int xx=(i*47+tick/(3+i%3))%w, yy=40+(i*19+tick/4)%100;
                g.setColor(zone==1 ? 0xB19451 : zone==2 ? 0xA1ABB8 : 0x778E52);
                g.fillRect(xx,yy,1,(i%3==0)?2:1);
            }
        }
    }

    private boolean combatIsBoss() {
        if (combat == null) return false;
        for (int i = 0; i < combat.enemies.size(); i++) {
            if (((Enemy) combat.enemies.elementAt(i)).kind == Enemy.KIND_BOSS) return true;
        }
        return false;
    }

    protected synchronized void paint(Graphics g) {
        if (renderedState != state) { Assets.clear(); renderedState = state; inspectCard = false; eventTextOpen = false; }
        int w = getWidth();
        int h = getHeight();
        g.setColor(Palette.BG_DEEP);
        g.fillRect(0, 0, w, h);

        // Room backdrop behind scene states
        switch (state) {
            case Constants.STATE_POTION:
            case Constants.STATE_COMBAT:
                paintRoomBackdrop(g, w, h, sceneZone(), combatIsBoss(), false);
                break;
            case Constants.STATE_MAP:
            case Constants.STATE_SHOP:
            case Constants.STATE_EVENT:
            case Constants.STATE_TREASURE:
            case Constants.STATE_BOSS_WIN:
            case Constants.STATE_CARD_PICK:
            case Constants.STATE_RELIC_PICK:
            case Constants.STATE_REMOVE_CARD:
                paintRoomBackdrop(g, w, h, sceneZone(), false, false);
                break;
            case Constants.STATE_CAMPFIRE:
            case Constants.STATE_FORGE:
                paintRoomBackdrop(g, w, h, sceneZone(), false, true);
                break;
            default:
                break;
        }

        switch (state) {
            case Constants.STATE_TITLE:     paintTitle(g); break;
            case Constants.STATE_POTION:
            case Constants.STATE_COMBAT:    paintCombat(g); break;
            case Constants.STATE_GAME_OVER: paintGameOver(g); break;
            case Constants.STATE_VICTORY:   paintVictory(g); break;
            case Constants.STATE_MAP:       paintMap(g); break;
            case Constants.STATE_CAMPFIRE:  paintCampfire(g); break;
            case Constants.STATE_SHOP:      paintShop(g); break;
            case Constants.STATE_EVENT:     paintEvent(g); break;
            case Constants.STATE_TREASURE:  paintTreasure(g); break;
            case Constants.STATE_BOSS_WIN:  paintBossWin(g); break;
            case Constants.STATE_FORGE:     paintForge(g); break;
            case Constants.STATE_CARD_PICK: paintCardPick(g); break;
            case Constants.STATE_RELIC_PICK: paintRelicPick(g); break;
            case Constants.STATE_CHAR_SELECT: paintCharSelect(g); break;
            case Constants.STATE_ASCENSION_SELECT: paintAscensionSelect(g); break;
            case Constants.STATE_HELP: paintHelp(g); break;
            case Constants.STATE_ABOUT: paintAbout(g); break;
            case Constants.STATE_REMOVE_CARD: paintRemoveCard(g); break;
            case Constants.STATE_ENCHANT_PICK: paintEnchantmentPick(g); break;
            case Constants.STATE_ANCIENTS: paintAncients(g); break;
            case Constants.STATE_TIMELINE: paintTimeline(g); break;
        }

        if (flashTimer > 0 && flash != null) {
            g.setFont(F_TINY);
            g.setColor(Palette.TEXT_GOLD);
            g.drawString(flash, w/2, h - 18, Graphics.TOP | Graphics.HCENTER);
        }
        if(inspectCard)paintCardInspector(g);
    }

    private void paintTitle(Graphics g) {
        int w=getWidth(), h=getHeight();
        if(!Assets.backdrop(g,Presentation.ROOT+"main_menu_bottom.png",w,h))
            paintRoomBackdrop(g,w,h,0,false,false);
        Assets.draw(g, Presentation.ROOT+"main_menu_top.png",0,0,Graphics.TOP|Graphics.LEFT);
        if(!Assets.draw(g,Presentation.ROOT+"logo.png",w/2,16,Graphics.HCENTER|Graphics.TOP)) {
            g.setFont(F_BIG);g.setColor(Palette.TEXT_GOLD);g.drawString("杀戮尖塔 II",w/2,36,Graphics.TOP|Graphics.HCENTER);
        }
        g.setFont(F_TINY);g.setColor(0xD8C7A2);
        g.drawString("掌上重制 · 三幕旅程",w/2,118,Graphics.TOP|Graphics.HCENTER);
        String[] items={"开始游戏","游戏帮助","关于本作","古神","时间线","退出游戏"};
        int cur=(titleMenuCursor%6+6)%6;
        Presentation.panel(g,w/2-72,h-76,144,32,true);
        g.setFont(F_SMALL);g.setColor(0xF2DEAF);
        g.drawString("‹  "+items[cur]+"  ›",w/2,h-69,Graphics.TOP|Graphics.HCENTER);
        g.setFont(F_TINY);g.setColor(0xD4C6AB);
        g.drawString("左右选择 · 5 确认",w/2,h-27,Graphics.TOP|Graphics.HCENTER);
    }

    private void paintHelp(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;
        g.setColor(Palette.BG_DEEP);
        g.fillRect(0, 0, w, h);
        g.setFont(F_BIG);
        g.setColor(Palette.TEXT_GOLD);
        g.drawString("游戏帮助", cx, 16, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT);
        int y = 44;
        int lineH = 14;
        String[] lines = {
            "《杀戮尖塔2》J2ME掌上版",
            "",
            "基本操作:",
            "  方向键/1-5: 选择菜单",
            "  确认键/5: 确定",
            "  #: 取消/返回",
            "  *: 药水栏",
            "  0: 结束回合",
            "",
            "战斗中:",
            "  选牌 → 确认 → 选目标",
            "  能量不足时无法出牌",
            "",
            "目标: 击败塔顶首领",
            "难度: 每角色独立计算",
            "　　　打败上一档才能解锁"
        };
        for (int i = 0; i < lines.length; i++) {
            if (y > h - 20) break;
            g.drawString(lines[i], 8, y, Graphics.TOP | Graphics.LEFT);
            y += lineH;
        }
        g.setColor(Palette.TEXT_DIM);
        g.drawString("[#/确认] 返回", cx, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void paintAbout(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;
        g.setColor(Palette.BG_DEEP);
        g.fillRect(0, 0, w, h);
        g.setFont(F_BIG);
        g.setColor(Palette.TEXT_GOLD);
        g.drawString("关于本作", cx, 16, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT);
        int y = 42;
        int lineH = 13;
        String[] lines = {
            "《杀戮尖塔2》J2ME掌上版",
            "",
            "本作品是基于个人兴趣",
            "爱好与学习目的，将",
            "《Slay the Spire 2》的",
            "核心玩法移植至J2ME",
            "(Java Micro Edition)平台。",
            "",
            "本作品为非营利性质，",
            "不涉及任何商业行为。",
            "所有美术资源、音乐、",
            "角色形象及相关知识",
            "产权归原作者所有。",
            "",
            "仅供学习交流，严禁",
            "用于任何商业用途。",
            "",
            "J2ME Demake  2026"
        };
        for (int i = 0; i < lines.length; i++) {
            if (y > h - 20) break;
            g.drawString(lines[i], 8, y, Graphics.TOP | Graphics.LEFT);
            y += lineH;
        }
        g.setColor(Palette.TEXT_DIM);
        g.drawString("[#/确认] 返回", cx, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void paintAncients(Graphics g) {
        int w = getWidth(), h = getHeight(), cx = w / 2;
        g.setColor(Palette.BG_DEEP); g.fillRect(0, 0, w, h);
        g.setFont(F_BIG); g.setColor(Palette.TEXT_GOLD);
        g.drawString("\u53e4\u795e\u8bbf\u8c08", cx, 10, Graphics.TOP | Graphics.HCENTER);
        int n = ContentCatalog.ancientCount();
        if (n == 0) {
            g.setFont(F_SMALL); g.setColor(Palette.TEXT_DIM);
            g.drawString("\u6682\u65e0\u6570\u636e", cx, 70, Graphics.TOP | Graphics.HCENTER);
            return;
        }
        ancientCursor = (ancientCursor % n + n) % n;
        g.setFont(F_TINY);
        for (int i = 0; i < n; i++) {
            ContentCatalog.AncientRecord r = ContentCatalog.ancientAt(i);
            g.setColor(i == ancientCursor ? Palette.TEXT_GOLD : Palette.TEXT_DIM);
            g.drawString((i == ancientCursor ? "> " : "  ") + safeText(r == null ? "" : r.label), 8, 40 + i * 16, Graphics.TOP | Graphics.LEFT);
        }
        ContentCatalog.AncientRecord selected = ContentCatalog.ancientAt(ancientCursor);
        g.setColor(Palette.TEXT);
        g.drawString("\u5df2\u8f7d\u5165\u8bbf\u8c08\u6570\u636e", 135, 48, Graphics.TOP | Graphics.LEFT);
        g.setColor(Palette.TEXT_DIM);
        g.drawString(selected == null ? "" : "ID: " + safeText(selected.id), 135, 66, Graphics.TOP | Graphics.LEFT);
        int visits = countJsonItems(selected == null ? "" : selected.visits);
        if (visits > 0) ancientVisitCursor = (ancientVisitCursor % visits + visits) % visits;
        g.drawString("\u8bbf\u95ee\u8bb0\u5f55: " + visits + "  #" + (visits == 0 ? 0 : ancientVisitCursor + 1), 135, 84, Graphics.TOP | Graphics.LEFT);
        String quote = ancientVisitText(selected == null ? "" : selected.visits, ancientVisitCursor);
        Vector quoteLines = wrapLines(stripEventMarkup(quote), w - 145);
        g.setColor(Palette.TEXT);
        g.setFont(F_TINY);
        for (int i = 0; i < quoteLines.size() && i < 4; i++) {
            g.drawString((String) quoteLines.elementAt(i), 135, 104 + i * 13, Graphics.TOP | Graphics.LEFT);
        }
        g.setColor(Palette.TEXT_DIM);
        g.drawString("\u5de6\u53f3: \u5207\u6362\u53e4\u795e  \u4e0a\u4e0b: \u8bbf\u8c08  #: \u8fd4\u56de", cx, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void paintTimeline(Graphics g) {
        int w = getWidth(), h = getHeight(), cx = w / 2;
        g.setColor(Palette.BG_DEEP); g.fillRect(0, 0, w, h);
        g.setFont(F_BIG); g.setColor(Palette.TEXT_GOLD);
        g.drawString("\u65f6\u95f4\u7ebf", cx, 10, Graphics.TOP | Graphics.HCENTER);
        int score = SaveData.getTimelineScore();
        int total = ContentCatalog.timelineCount();
        int unlocked = ContentCatalog.timelineUnlockedCount(score);
        g.setFont(F_SMALL); g.setColor(Palette.TEXT);
        g.drawString("\u5206\u6570 " + score + "   \u5df2\u89e3\u9501 " + unlocked + "/" + total, cx, 38, Graphics.TOP | Graphics.HCENTER);
        if (total > 0) {
            timelineCursor = (timelineCursor % total + total) % total;
            int start = timelineCursor - 2;
            if (start < 0) start = 0;
            if (start > total - 5) start = Math.max(0, total - 5);
            g.setFont(F_TINY);
            for (int row = 0; row < 5 && start + row < total; row++) {
                ContentCatalog.TimelineRecord r = ContentCatalog.timelineAt(start + row);
                boolean open = ContentCatalog.isTimelineUnlocked(r, score);
                g.setColor(start + row == timelineCursor ? Palette.TEXT_GOLD : (open ? Palette.TEXT : Palette.TEXT_DIM));
                String label = r == null ? "" : (r.name == null || r.name.length() == 0 ? r.title : r.name);
                if (label == null || label.length() == 0) label = r == null ? "" : r.id;
                String req = r != null && r.scoreRequirement > 0 ? " [" + r.scoreRequirement + "]" : "";
                g.drawString((start + row == timelineCursor ? "> " : "  ") + safeText(label) + req, 8, 62 + row * 22, Graphics.TOP | Graphics.LEFT);
            }
            ContentCatalog.TimelineRecord selected = ContentCatalog.timelineAt(timelineCursor);
            if (selected != null) {
                boolean open = ContentCatalog.isTimelineUnlocked(selected, score);
                String detail = selected.description == null || selected.description.length() == 0
                        ? selected.unlockSummary : selected.description;
                Vector detailLines = wrapLines(stripEventMarkup(detail), w - 16);
                g.setColor(open ? Palette.TEXT : Palette.TEXT_DIM);
                for (int i = 0; i < detailLines.size() && i < 2; i++) {
                    g.drawString((String) detailLines.elementAt(i), 8, 174 + i * 13, Graphics.TOP | Graphics.LEFT);
                }
                if (selected.unlocks != null && selected.unlocks.length() > 0) {
                    g.setColor(Palette.TEXT_DIM);
                    g.drawString("解锁数据", 8, 204, Graphics.TOP | Graphics.LEFT);
                }
            }
        }
        g.setColor(Palette.TEXT_DIM);
        g.drawString("\u5de6\u53f3: \u6d4f\u89c8   #: \u8fd4\u56de", cx, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private String safeText(String value) { return value == null ? "" : value; }

    private int countJsonItems(String value) {
        if (value == null || value.length() == 0) return 0;
        int count = 0;
        String marker = "visitIndex";
        for (int i = 0; i + marker.length() <= value.length(); i++) {
            if (value.substring(i, i + marker.length()).equals(marker)) count++;
        }
        return count;
    }

    private String ancientVisitText(String value, int index) {
        if (value == null) return "";
        String visitMarker = "\"visitIndex\":" + index;
        int visit = value.indexOf(visitMarker);
        if (visit < 0) return "";
        int start = value.lastIndexOf("{\"visitIndex\"", visit);
        if (start < 0) start = visit;
        int next = value.indexOf("},{\"visitIndex\"", visit + visitMarker.length());
        if (next < 0) next = value.length();
        String visitJson = value.substring(start, next);
        StringBuffer out = new StringBuffer();
        int at = 0;
        while (at < visitJson.length()) {
            int compact = visitJson.indexOf("\"text\":\"", at);
            int spaced = visitJson.indexOf("\"text\": \"", at);
            int markerAt = compact;
            String marker = "\"text\":\"";
            if (spaced >= 0 && (markerAt < 0 || spaced < markerAt)) {
                markerAt = spaced;
                marker = "\"text\": \"";
            }
            if (markerAt < 0) break;
            int textStart = markerAt + marker.length();
            int end = textStart;
            while (end < visitJson.length()) {
                if (visitJson.charAt(end) == '"' && (end == textStart || visitJson.charAt(end - 1) != '\\')) break;
                end++;
            }
            if (out.length() > 0) out.append(' ');
            out.append(unescapeAncientText(end < visitJson.length()
                    ? visitJson.substring(textStart, end) : visitJson.substring(textStart)));
            at = end + 1;
        }
        return out.toString();
    }

    private String unescapeAncientText(String value) {
        StringBuffer out = new StringBuffer();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\\' && i + 1 < value.length()) {
                char next = value.charAt(i + 1);
                if (next == 'n') { out.append(' '); i++; continue; }
                if (next == '"') { out.append('"'); i++; continue; }
            }
            out.append(ch);
        }
        return out.toString();
    }

    private void paintCharSelect(Graphics g) {
        int w=getWidth(), h=getHeight();
        paintRoomBackdrop(g,w,h,menuCursor==1?0:menuCursor==3?2:3,false,false);
        String[] names={"铁甲战士","静默猎手","故障机器人","储君","亡灵契约师"};
        String[] themes={"烈焰与钢铁","毒素与利刃","充能与释放","星辰与君王之剑","灵魂与奥斯提"};
        g.setFont(F_BIG);g.setColor(Palette.TEXT_GOLD);
        g.drawString(names[menuCursor],12,17,Graphics.TOP|Graphics.LEFT);
        g.setFont(F_TINY);g.setColor(Palette.TEXT);
        g.drawString(themes[menuCursor],12,43,Graphics.TOP|Graphics.LEFT);
        Presentation.actor(g,Presentation.CHARACTERS[menuCursor],"idle",tick/5,230,164,false);
        g.setColor(0xC9BC9E);g.drawString("选择你的登塔者",12,91,Graphics.TOP|Graphics.LEFT);
        g.drawString("左右切换角色",12,111,Graphics.TOP|Graphics.LEFT);
        for(int i=0;i<5;i++) {
            int x=8+i*61;
            Presentation.panel(g,x,169,58,45,i==menuCursor);
            g.setFont(F_TINY);g.setColor(i==menuCursor?Palette.TEXT_GOLD:Palette.TEXT_DIM);
            g.drawString(String.valueOf(i+1),x+29,174,Graphics.TOP|Graphics.HCENTER);
            String shortName=i==0?"铁甲":i==1?"静默":i==2?"故障":i==3?"储君":"亡灵";
            g.drawString(shortName,x+29,191,Graphics.TOP|Graphics.HCENTER);
        }
        g.setFont(F_TINY);g.setColor(Palette.TEXT);g.drawString("5 确认角色",w/2,h-F_TINY.getHeight()-1,Graphics.TOP|Graphics.HCENTER);
    }

    // =====================================================================
    //   ASCENSION SELECT - per-character difficulty 0-10
    // =====================================================================
    private void paintAscensionSelect(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;

        // Character name
        String[] names = {"铁甲战士", "静默猎手", "故障机器人", "储君", "亡灵契约师"};
        String charName = names[pendingCharId];
        int maxAsc = SaveData.getAscension(pendingCharId);

        g.setFont(F_BIG);
        g.setColor(Palette.TEXT_GOLD);
        g.drawString(charName, cx, 20, Graphics.TOP | Graphics.HCENTER);

        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("选择难度 (已解锁: 0-" + maxAsc + ")", cx, 44, Graphics.TOP | Graphics.HCENTER);

        // Draw 11 difficulty buttons (0-10) in a grid
        int cols = 4;
        int rows = 3;
        int btnW = 50;
        int btnH = 30;
        int gapX = 8;
        int gapY = 10;
        int gridW = cols * btnW + (cols - 1) * gapX;
        int startX = cx - gridW / 2;
        int startY = 64;

        for (int i = 0; i <= 10; i++) {
            int col = i % cols;
            int row = i / cols;
            int bx = startX + col * (btnW + gapX);
            int by = startY + row * (btnH + gapY);
            boolean unlocked = (i <= maxAsc);
            boolean sel = (i == ascSelectCursor);

            if (sel) {
                g.setColor(unlocked ? Palette.SELECT_GLOW : 0x4A2A2A);
            } else {
                g.setColor(unlocked ? Palette.PANEL : Palette.PANEL_DARK);
            }
            g.fillRoundRect(bx, by, btnW, btnH, 4, 4);
            g.setColor(unlocked ? Palette.CARD_BORDER : Palette.BORDER_DIM);
            g.drawRoundRect(bx, by, btnW - 1, btnH - 1, 4, 4);

            g.setFont(F_SMALL);
            g.setColor(sel && unlocked ? 0x211908 : unlocked ? Palette.TEXT : Palette.TEXT_DIM);
            g.drawString(String.valueOf(i), bx + btnW / 2, by + (btnH-F_SMALL.getHeight())/2, Graphics.TOP | Graphics.HCENTER);
            if (!unlocked) {
                int lx=bx+btnW-12,ly=by+btnH/2;
                g.drawArc(lx+1,ly-5,5,7,0,180);
                g.fillRoundRect(lx,ly-2,8,7,3,3);
                g.setColor(Palette.PANEL_DARK);g.fillRect(lx+3,ly,2,3);
            }
        }

        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("方向:选择  确认:开始  #: 返回", cx, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void handleAscensionSelectKey(int ga, int keyCode) {
        int maxAsc = SaveData.getAscension(pendingCharId);
        if (ga == LEFT) {
            ascSelectCursor = Math.max(0, ascSelectCursor - 1);
        } else if (ga == RIGHT) {
            ascSelectCursor = Math.min(10, ascSelectCursor + 1);
        } else if (ga == UP) {
            ascSelectCursor = Math.max(0, ascSelectCursor - 4);
        } else if (ga == DOWN) {
            ascSelectCursor = Math.min(10, ascSelectCursor + 4);
        } else if (keyCode == '#') {
            state = Constants.STATE_CHAR_SELECT;
        } else if (ga == FIRE || keyCode == '5') {
            // Can only play unlocked levels
            if (ascSelectCursor > maxAsc) {
                flash("未解锁该难度");
                return;
            }
            // Start the run!
            ascension = ascSelectCursor;
            newRun();
            if (pendingCharId == 0) {
                player.charId = Player.CHAR_IRONCLAD;
                player.initDeck(CardLibrary.starterDeck());
                player.addRelic(new Relic(Relic.R_BURNING_BLOOD));
            } else if (pendingCharId == 1) {
                player.charId = Player.CHAR_SILENT;
                player.initDeck(CardLibrary.silentStarter());
                player.addRelic(new Relic(Relic.R_RING_OF_SNAKE));
            } else if (pendingCharId == 2) {
                player.charId = Player.CHAR_DEFECT;
                player.initDeck(CardLibrary.defectStarter());
                player.addRelic(new Relic(Relic.R_CRACKED_CORE));
            } else if (pendingCharId == 3) {
                player.charId = Player.CHAR_REGENT;
                player.initDeck(CardLibrary.regentStarter());
                player.addRelic(new Relic(Relic.R_DIVINE_RIGHT));
            } else {
                player.charId = Player.CHAR_NECRO;
                player.initDeck(CardLibrary.necroStarter());
                player.addRelic(new Relic(Relic.R_BOUND_PHYLACTERY));
            }
            ContentCatalog.applyCharacterProfile(player, pendingCharId);
            Card[] scrapedStarter = ContentCatalog.starterDeckForChar(pendingCharId);
            if (scrapedStarter != null) player.initDeck(scrapedStarter);
            state = Constants.STATE_MAP;
        }
    }

    private void handleCharSelectKey(int ga, int keyCode) {
        int nChars = 5;
        if (ga == LEFT)       menuCursor = (menuCursor + nChars - 1) % nChars;
        else if (ga == RIGHT) menuCursor = (menuCursor + 1) % nChars;
        else if (keyCode >= '1' && keyCode <= '4') menuCursor = keyCode - '1';
        else if (ga == FIRE || keyCode == '5') {
            pendingCharId = menuCursor;
            ascSelectCursor = 0;
            state = Constants.STATE_ASCENSION_SELECT;
        }
    }

    // =====================================================================
    //   COMBAT LAYOUT
    //   Player on LEFT, enemies on RIGHT.
    //   HP bars float above each character's head.
    //   Hand at bottom. Hint at very bottom.
    // =====================================================================
    private void paintCombat(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        // === Top HUD ===
        paintTopHud(g, w);

        // === Battle area: y = HUD_BOTTOM .. HAND_TOP ===
        int hudBottom = 18;
        int handH = 60 + F_TINY.getHeight() + 2;
        int handTop = h - handH;
        int hintTop = h - F_TINY.getHeight() - 1;

        int battleTop = hudBottom;
        int battleBottom = handTop - 2;
        int battleH = battleBottom - battleTop;

        // Player takes the left column. Enemies take the rest, as in StS2.
        int playerColW = (w * 33) / 100;
        int enemyColX = playerColW + 2;
        int enemyColW = w - enemyColX;

        // Player figure
        paintPlayerColumn(g, 0, battleTop, playerColW, battleH);

        // Enemies — horizontally distributed in right area
        int en = combat.enemies.size();
        if (en > 0) {
            int gap = 3;
            int slotW = (enemyColW - (en + 1) * gap) / en;
            for (int i = 0; i < en; i++) {
                Enemy e = (Enemy) combat.enemies.elementAt(i);
                int sx = enemyColX + gap + i * (slotW + gap);
                boolean sel = combat.targeting && i == cursor;
                paintEnemyColumn(g, e, sx, battleTop, slotW, battleH, sel);
            }
        }

        // Layer VFX above the models and below the hand so attacks read as
        // part of the room rather than as a UI notification.
        paintBattleFx(g, w, battleTop, battleBottom, playerColW, enemyColX, enemyColW);

        if(numberTimer>0) {
            g.setFont(F_SMALL);g.setColor(0xFFE0B0);
            int yy=77-(20-numberTimer);
            if(playerDamage!=0)g.drawString((playerDamage>0?"-":"+")+Math.abs(playerDamage),playerColW/2,yy,Graphics.TOP|Graphics.HCENTER);
            for(int i=0;i<combat.enemies.size() && i<damageNumbers.length;i++)if(damageNumbers[i]!=0)
                g.drawString((damageNumbers[i]>0?"-":"+")+Math.abs(damageNumbers[i]),enemyColX+(i*2+1)*enemyColW/(combat.enemies.size()*2),yy,Graphics.TOP|Graphics.HCENTER);
        }
        // === Hand ===
        paintHand(g, 0, handTop, w, handH);

        // Full card text is available through the device-font inspector.

        // === Potion tray (right of hand panel) ===
        if (state == Constants.STATE_POTION) {
            paintPotionPicker(g, 0, handTop, w, hintTop - handTop);
        } else {
            paintPotionTray(g, w, handTop);
        }

        // === Hint bar ===
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        String hint;
        if (state == Constants.STATE_POTION) {
            hint = "1-5: 使用   *: 取消";
        } else if (combat.targeting) {
            hint = "左右/上下: 选目标   确认: 确定   #: 取消   *: 药水";
        } else {
            hint = "左右选牌 5出牌 ↑详情 0结束 *药水";
            if (player.charId == Player.CHAR_REGENT) hint += " 7星辰";
        }
        g.drawString(CardView.fit(hint,w-6,F_TINY), 3, hintTop, Graphics.TOP | Graphics.LEFT);
    }

    private void paintPotionTray(Graphics g, int w, int handTop) {
        // Compact 5-slot potion tray at top-right of hand area
        if (player.potions.size() == 0) return;
        int gap = 1;
        int slotW = Math.min(13,43/player.potions.size()-gap);
        int slotH = slotW;
        int totalW = player.potions.size() * (slotW + gap) - gap;
        int x0 = w - totalW - 4;
        int y0 = handTop + 2;
        for (int i = 0; i < player.potions.size(); i++) {
            Potion p = (Potion) player.potions.elementAt(i);
            int sx = x0 + i * (slotW + gap);
            g.setColor(Palette.PANEL);
            g.fillRect(sx, y0, slotW, slotH);
            g.setColor(Palette.BORDER_DIM);
            g.drawRect(sx, y0, slotW - 1, slotH - 1);
            g.setColor(p.glyphColor());
            g.fillArc(sx + 2, y0 + 2, slotW - 4, slotH - 4, 0, 360);
            g.setColor(0xFFFFFF);
            g.fillArc(sx + 3, y0 + 3, 3, 3, 0, 360);
            g.setColor(0x000000);
            g.setFont(F_TINY);

        }
    }

    private void paintPotionPicker(Graphics g, int x, int y, int w, int h) {
        // Overlay the hand area with a potion picker
        g.setColor(Palette.PANEL_DARK);
        g.fillRect(x, y, w, h);
        g.setColor(Palette.BG_PURPLE);
        g.drawLine(x, y, x + w, y);

        g.setFont(F_SMALL);
        g.setColor(Palette.TEXT_GOLD);
        g.drawString("选择药水", x + 4, y + 4, Graphics.TOP | Graphics.LEFT);

        int n = player.potions.size();
        if (n == 0) {
            g.setFont(F_TINY);
            g.setColor(Palette.TEXT_DIM);
            g.drawString("(无药水)", x + w/2, y + h/2 - 6, Graphics.TOP | Graphics.HCENTER);
            return;
        }

        int slotW = 30;
        int slotH = h - 30;
        int gap = 4;
        int totalW = n * slotW + (n - 1) * gap;
        int x0 = x + (w - totalW) / 2;
        int y0 = y + 22;
        for (int i = 0; i < n; i++) {
            Potion p = (Potion) player.potions.elementAt(i);
            int sx = x0 + i * (slotW + gap);
            boolean sel = (i == potionCursor);
            int border = sel ? Palette.SELECT_GLOW : Palette.CARD_BORDER;
            g.setColor(Palette.PANEL);
            g.fillRect(sx, y0, slotW, slotH);
            g.setColor(border);
            g.drawRect(sx, y0, slotW - 1, slotH - 1);
            // Bottle body
            int bx = sx + slotW/2 - 6;
            int by = y0 + 8;
            g.setColor(p.glyphColor());
            g.fillArc(bx, by, 12, 12, 0, 360);
            g.setColor(0xFFFFFF);
            g.fillArc(bx + 2, by + 2, 3, 3, 0, 360);
            // Cork
            g.setColor(0x6A4830);
            g.fillRect(bx + 4, by - 3, 4, 3);
            // Label
            g.setFont(F_TINY);
            g.setColor(Palette.TEXT);
            g.drawString(p.shortTag(), sx + slotW/2, y0 + 22, Graphics.TOP | Graphics.HCENTER);
            g.drawString(String.valueOf(i + 1), sx + slotW/2, y0 + slotH - 10, Graphics.TOP | Graphics.HCENTER);
        }
    }

    private void paintTopHud(Graphics g, int w) {
        g.setColor(Palette.PANEL_DARK);
        g.fillRect(0, 0, w, 18);
        g.setColor(Palette.BG_PURPLE);
        g.drawLine(0, 18, w, 18);

        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_GOLD);
        StringBuffer fl = new StringBuffer();
        fl.append(actName(bossesKilled)).append(' ').append(floor).append("层");
        g.drawString(fl.toString(), 3, 3, Graphics.TOP | Graphics.LEFT);

        g.setColor(Palette.TEXT_DIM);
        StringBuffer deck = new StringBuffer();
        deck.append("牌").append(player.drawPile.size())
            .append(" 手").append(player.hand.size())
            .append(" 弃").append(player.discardPile.size());
        g.drawString(deck.toString(), w - 3, 3, Graphics.TOP | Graphics.RIGHT);
        if(combat!=null && state==Constants.STATE_COMBAT) {
            int idx=combat.targeting?combat.selectedCardIdx:cursor;
            String name=combat.vfx.busy()?castName:null;
            if(!combat.vfx.busy() && combat.turn==0 && idx>=0 && idx<player.hand.size())
                name=((Card)player.hand.elementAt(idx)).name;
            if(name!=null) {
                int left=F_TINY.stringWidth(fl.toString())+10;
                int right=w-F_TINY.stringWidth(deck.toString())-10;
                g.setColor(combat.vfx.busy()?CardView.GOLD:CardView.INK);
                g.drawString(CardView.fit(name,right-left,F_TINY),(left+right)/2,3,Graphics.TOP|Graphics.HCENTER);
            }
        }

        // Relic icons row (small chips below floor number, in HUD strip)
        if (player.relics.size() > 0) {
            int rx = 3;
            int ry = 14;
            for (int i = 0; i < player.relics.size() && i < 6; i++) {
                Relic r = (Relic) player.relics.elementAt(i);
                g.setColor(r.glyphColor());
                g.fillArc(rx, ry, 6, 6, 0, 360);
                rx += 8;
            }
        }

        if (combat.turn == 1) {
            g.setColor(Palette.INTENT_ATK);
            g.drawString("敌方回合", w/2, 3, Graphics.TOP | Graphics.HCENTER);
        }
    }

    // =====================================================================
    //   PLAYER (skull-mask wanderer) — left column
    // =====================================================================
    private void paintPlayerColumn(Graphics g,int x,int y,int w,int h) {
        int feet=y+h-19, cx=x+w/2;
        CombatVfx.Event event=combat.vfx.current();
        int phase=combat.vfx.phase();
        boolean attacking=event==null ? fxTimer>0 && fxSource==0 : event.source==CombatVfx.PLAYER;
        boolean hit=event==null ? player.hurtFlash>0 : combat.vfx.targets(CombatVfx.PLAYER) && phase>=2;
        boolean dying=player.isDead() && !combat.vfx.laterHit(CombatVfx.PLAYER) && (event==null || hit);
        String action=dying?"death":hit?"hit":attacking?"attack":"idle";
        int frame=hit?Math.max(0,phase-2):attacking?Math.min(5,event==null?(FX_FRAMES-fxTimer)/2:phase):tick/5;
        int lunge=hit && phase<5?-3:attacking && event!=null && event.target>=0?Math.max(0,10-3*Math.abs(phase-3)):0;
        g.setColor(0x101515);g.fillArc(cx-27,feet-5,54,8,0,360);
        if(!Presentation.actor(g,Presentation.CHARACTERS[player.charId],action,frame,cx+lunge,feet,false))
            paintSkullWanderer(g,x+4,feet-96,w-8,96);
        paintHpBarStyled(g,x+9,feet+2,w-18,11,player.hp,player.maxHp);
        if(player.block>0)paintBlockChip(g,x+w-20,feet-10,player.block);
        paintPlayerStatusRow(g,x+5,y+9,w-10);
        for(int i=0;i<player.orbs.size() && i<6;i++) {
            Orb orb=(Orb)player.orbs.elementAt(i);
            int ox=x+12+i*14, oy=y+29+idleBob(tick+i*3);
            g.setColor(0x151D27);g.fillArc(ox-1,oy-1,12,12,0,360);
            g.setColor(orb.passiveColor());g.fillArc(ox,oy,10,10,0,360);
            g.setColor(0xFFF1CC);g.fillArc(ox+2,oy+1,3,3,0,360);
        }
        if(player.minions.size()>0) {
            Minion m=(Minion)player.minions.elementAt(0);
            if(!m.isDead()) {
                boolean striking=event!=null && event.source==CombatVfx.MINION;
                Presentation.actor(g,"osty",striking?"attack":"idle",striking?Math.min(5,combat.vfx.phase()):tick/5,cx+49,feet,true);
                g.setFont(F_TINY);g.setColor(0xD7C6EC);g.drawString("奥斯提 "+m.hp,cx+25,feet-2,Graphics.TOP|Graphics.LEFT);
            }
        }
        if(player.byrdpipActive) Presentation.actor(g,"byrdpip","idle",tick/5,cx-28,feet,true);
    }

    /** Small low-cost pet model; the site describes Byrdpip as cosmetic. */
    private void paintByrdpip(Graphics g, int x, int y) {
        int bob = (tick / 3) % 3;
        int yy = y + bob;
        g.setColor(0x17111F);
        g.fillArc(x - 2, yy + 14, 22, 5, 0, 360);
        g.setColor(0x66B9D8);
        g.fillArc(x, yy, 18, 17, 0, 360);
        g.setColor(0xA7E8F2);
        g.fillArc(x + 3, yy + 2, 12, 9, 0, 360);
        g.setColor(0x3B789D);
        g.fillArc(x - 4, yy + 5, 9, 11, 90, 180);
        g.fillArc(x + 13, yy + 5, 9, 11, 270, 180);
        g.setColor(0xF6D27A);
        g.fillTriangle(x + 17, yy + 7, x + 24, yy + 10, x + 17, yy + 12);
        g.setColor(0x17111F);
        g.fillArc(x + 6, yy + 5, 2, 2, 0, 360);
        g.fillArc(x + 12, yy + 5, 2, 2, 0, 360);
        g.setColor(0xD8B36A);
        g.fillRect(x + 5, yy - 3, 2, 5);
        g.fillRect(x + 9, yy - 5, 2, 7);
        g.fillRect(x + 13, yy - 3, 2, 5);
    }

    /** Player HP bar: dark socket, red fill with highlight, white text inside. */
    private void paintHpBarStyled(Graphics g, int x, int y, int w, int h, int hp, int maxHp) {
        g.setColor(0x0E0508);
        g.fillRoundRect(x, y, w, h, 3, 3);
        int fill = maxHp > 0 ? (hp * (w - 2) / maxHp) : 0;
        if (fill > 0) {
            boolean lowHp = (hp * 100 / (maxHp > 0 ? maxHp : 1)) <= 30;
            int dark = lowHp ? 0x6A1010 : 0x7E1414;
            int main = lowHp ? 0xA82020 : 0xC22525;
            int lite = lowHp ? 0xD04848 : 0xE85850;
            g.setColor(dark);
            g.fillRoundRect(x + 1, y + 1, fill, h - 2, 2, 2);
            g.setColor(main);
            g.fillRoundRect(x + 1, y + 1, fill, h - 3, 2, 2);
            g.setColor(lite);
            g.fillRect(x + 2, y + 2, fill > 2 ? fill - 2 : 0, 2);
        }
        g.setColor(0x4A2A2A);
        g.drawRoundRect(x, y, w - 1, h - 1, 3, 3);
        // Numbers inside the bar
        g.setFont(F_TINY);
        g.setColor(0x300000);
        StringBuffer t = new StringBuffer();
        t.append(hp).append('/').append(maxHp);
        g.drawString(t.toString(), x + w / 2 + 1, y + h / 2 - 5, Graphics.TOP | Graphics.HCENTER);
        g.setColor(0xFFFFFF);
        g.drawString(t.toString(), x + w / 2, y + h / 2 - 6, Graphics.TOP | Graphics.HCENTER);
    }

    /** Small blue shield chip with the block value. */
    private void paintBlockChip(Graphics g, int x, int y, int block) {
        g.setColor(0x0A0E18);
        g.fillRoundRect(x, y, 16, 11, 3, 3);
        g.setColor(0x2A5A8A);
        g.fillRoundRect(x + 1, y + 1, 14, 9, 2, 2);
        g.setColor(0x4A8AC4);
        g.fillRoundRect(x + 2, y + 1, 12, 5, 2, 2);
        g.setColor(0x8AC8F0);
        g.fillRect(x + 3, y + 2, 10, 1);
        g.setColor(0x0E141E);
        g.drawRoundRect(x, y, 15, 10, 3, 3);
        g.setFont(F_TINY);
        g.setColor(0xFFFFFF);
        g.drawString(String.valueOf(block), x + 8, y - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void paintPlayerStatusRow(Graphics g, int x, int y, int w) {
        g.setFont(F_TINY);
        int cx = x;
        if (player.strength != 0) {
            g.setColor(Palette.TEXT_GOLD);
            StringBuffer s = new StringBuffer("力");
            s.append(player.strength >= 0 ? "+" : "").append(player.strength);
            g.drawString(s.toString(), cx, y, Graphics.TOP | Graphics.LEFT);
            cx += 28;
        }
        if (player.dexterity != 0) {
            g.setColor(Palette.BLOCK_FILL);
            StringBuffer s = new StringBuffer("敏");
            s.append(player.dexterity >= 0 ? "+" : "").append(player.dexterity);
            g.drawString(s.toString(), cx, y, Graphics.TOP | Graphics.LEFT);
            cx += 28;
        }
        if (player.plating > 0) {
            g.setColor(0xD0A0FF);
            StringBuffer s = new StringBuffer("覆");
            s.append(player.plating);
            g.drawString(s.toString(), cx, y, Graphics.TOP | Graphics.LEFT);
            cx += 28;
        }
        if (player.vigor > 0) {
            g.setColor(0xFF9A48);
            StringBuffer s = new StringBuffer("活力");
            s.append(player.vigor);
            g.drawString(s.toString(), cx, y, Graphics.TOP | Graphics.LEFT);
        }
        int cx2 = x;
        int y2 = y + 8;
        if (player.vulnerable > 0) {
            g.setColor(Palette.INTENT_BUFF);
            StringBuffer s = new StringBuffer("易伤");
            s.append(player.vulnerable);
            g.drawString(s.toString(), cx2, y2, Graphics.TOP | Graphics.LEFT);
            cx2 += 30;
        }
        if (player.weak > 0) {
            g.setColor(Palette.INTENT_DEF);
            StringBuffer s = new StringBuffer("虚弱");
            s.append(player.weak);
            g.drawString(s.toString(), cx2, y2, Graphics.TOP | Graphics.LEFT);
            cx2 += 30;
        }
        if (player.frail > 0) {
            g.setColor(0xBB88FF);
            StringBuffer s = new StringBuffer("脆弱");
            s.append(player.frail);
            g.drawString(s.toString(), cx2, y2, Graphics.TOP | Graphics.LEFT);
        }
    }

    /** Player figure: uses original StS2 character battle sprites. */
    private void paintSkullWanderer(Graphics g, int x, int y, int w, int h) {
        if (player == null) { Sprites.drawWanderer(g, x, y, w, h); return; }
        if (paintCharacterImage(g, player.charId, x, y, w, h, true)) return;
        switch (player.charId) {
            case Player.CHAR_SILENT: Sprites.drawSilent(g, x, y, w, h); break;
            case Player.CHAR_DEFECT: Sprites.drawDefect(g, x, y, w, h); break;
            case Player.CHAR_REGENT: Sprites.drawRegent(g, x, y, w, h); break;
            case Player.CHAR_NECRO:  Sprites.drawNecrobinder(g, x, y, w, h); break;
            default:                 Sprites.drawWanderer(g, x, y, w, h); break;
        }
    }

    // =====================================================================
    //   ENEMY COLUMN — right side
    // =====================================================================
    private void paintEnemyColumn(Graphics g, Enemy e,int x,int y,int w,int h,boolean sel) {
        int index=combat.enemies.indexOf(e), feet=y+h-19, cx=x+w/2;
        CombatVfx.Event event=combat.vfx.current();
        boolean acting=(fxTimer>0 && fxSource==1 && enemyActor==index) || (event!=null && event.source==index);
        int phase=combat.vfx.phase();
        boolean hit=combat.vfx.targets(index) && phase>=2;
        boolean dying=e.isDead() && hit && !combat.vfx.laterHit(index);
        if(e.isDead() && !combat.vfx.pendingTarget(index)) return;
        String action=dying?"death":hit?"hit":acting?"attack":"idle";
        int frame=hit?phase-2:acting?Math.min(5,event!=null?phase:(FX_FRAMES-fxTimer)/2):tick/5+index;
        int dx=acting ? -(fxTimer>6?(12-fxTimer):fxTimer)*2 : hit && phase<5?4:0;
        g.setColor(0x101515);g.fillArc(cx-w/3,feet-4,w*2/3,7,0,360);
        if(!Presentation.actor(g,Presentation.enemyRig(e),action,frame,cx+dx,feet,w<92)) {
            String art=enemyArtFor(e);
            if(art==null || !Assets.fit(g,art,x+3+dx,feet-90,w-6,90)) paintFoeSub(g,x+3+dx,feet-70,w-6,70,e);
        }
        if(e.isDead())return;
        paintIntentBadge(g,e,x+2,y+3,w-4);
        if(sel) {
            g.setColor(0xF4D391);g.drawArc(cx-w/3,feet-6,w*2/3,10,0,360);
            g.fillTriangle(cx-5,y+23,cx+5,y+23,cx,y+29);
        }
        int hpw=Math.min(86,w-8);
        paintHpBarStyled(g,cx-hpw/2,feet+2,hpw,11,e.hp,e.maxHp);
        if(e.block>0)paintBlockChip(g,x+w-19,feet-10,e.block);
        g.setFont(F_TINY);g.setColor(0xD9D0BC);
        StringBuffer statuses=new StringBuffer();
        if(e.poison>0)statuses.append("毒").append(e.poison).append(' ');
        if(e.weak>0)statuses.append("弱").append(e.weak).append(' ');
        if(e.vulnerable>0)statuses.append("易").append(e.vulnerable).append(' ');
        if(e.doom>0)statuses.append("厄").append(e.doom);
        String label=statuses.length()>0?statuses.toString().trim():e.name;
        g.drawString(CardView.fit(label,w-4,F_TINY),cx,y+20,Graphics.TOP|Graphics.HCENTER);
    }

    /** Draws a downloaded site character render, with procedural fallback. */
    private boolean paintCharacterImage(Graphics g, int charId, int x, int y,
                                        int w, int h, boolean battle) {
        String id;
        if (charId == Player.CHAR_SILENT) id = "silent";
        else if (charId == Player.CHAR_DEFECT) id = "defect";
        else if (charId == Player.CHAR_REGENT) id = "regent";
        else if (charId == Player.CHAR_NECRO) id = "necrobinder";
        else id = "ironclad";
        String kind = battle ? "battle" : "select";
        String resource = "/res/characters/site/" + id + "/" + kind + ".png";
        if (battle) {
            return Assets.draw(g, resource, x + w / 2, y + h,
                               Graphics.HCENTER | Graphics.BOTTOM);
        }
        return Assets.draw(g, resource, x + w / 2, y,
                           Graphics.HCENTER | Graphics.TOP);
    }

    private String enemyArtFor(Enemy e) {
        if (e.catalogId != null) return ContentCatalog.enemyArtResource(e.catalogId);
        if (e.kind == Enemy.KIND_CULTIST) return "/res/monsters/site/calcified-cultist.png";
        switch (e.subType) {
            case Enemy.SUB_BEAST:       return "/res/monsters/site/ceremonial-beast.png";
            case Enemy.SUB_FQUEEN:      return "/res/monsters/site/queen.png";
            case Enemy.SUB_INSATIABLE:  return "/res/monsters/site/the-insatiable.png";
            case Enemy.SUB_CHOMPER:     return "/res/monsters/site/chomper.png";
            case Enemy.SUB_SLUG:        return "/res/monsters/site/corpse-slug.png";
            case Enemy.SUB_BOWLBUG:     return "/res/monsters/site/bowlbug-silk.png";
            case Enemy.SUB_MUSHROOM:    return "/res/monsters/site/flyconid.png";
            case Enemy.SUB_TWIG:        return "/res/monsters/site/twig-slime-m.png";
            case Enemy.SUB_PRIEST:      return "/res/monsters/site/kin-priest.png";
            case Enemy.SUB_GRENADIER:   return "/res/monsters/site/turret-operator.png";
            default:                    return null;
        }
    }

    private void paintIntentBadge(Graphics g, Enemy e, int x, int y, int w) {
        int color;
        String label;
        if (e.intent == Enemy.INTENT_ATTACK || e.intent == Enemy.INTENT_MULTI_ATK) {
            color = Palette.INTENT_ATK;
        } else if (e.intent == Enemy.INTENT_DEFEND) {
            color = Palette.INTENT_DEF;
        } else if (e.intent == Enemy.INTENT_DEBUFF) {
            color = 0xBB88FF;
        } else {
            color = Palette.INTENT_BUFF;
        }
        label = e.intentText();
        int badgeW = 36;
        int bx = x + (w - badgeW) / 2;
        g.setColor(color);
        g.fillRoundRect(bx, y, badgeW, 11, 3, 3);
        g.setColor(0x000000);
        g.drawRoundRect(bx, y, badgeW, 11, 3, 3);
        g.setFont(F_TINY);
        g.setColor(0xFFFFFF);
        g.drawString(label, bx + badgeW/2, y + 1, Graphics.TOP | Graphics.HCENTER);
    }

    // =====================================================================
    //   HP BAR — bright green, used for both player and enemies
    // =====================================================================
    private void paintHpBar(Graphics g, int x, int y, int w, int h, int hp, int maxHp, boolean small) {
        g.setColor(0x0E0508);
        g.fillRoundRect(x, y, w, h, 2, 2);
        int fill = maxHp > 0 ? (hp * (w - 2) / maxHp) : 0;
        if (fill > 0) {
            g.setColor(0x7E1414);
            g.fillRoundRect(x + 1, y + 1, fill, h - 2, 2, 2);
            g.setColor(0xC22525);
            g.fillRoundRect(x + 1, y + 1, fill, small ? h - 2 : h - 3, 2, 2);
            g.setColor(0xE85850);
            g.fillRect(x + 2, y + 2, fill > 2 ? fill - 2 : 0, small ? 1 : 2);
        }
        g.setColor(0x4A2A2A);
        g.drawRoundRect(x, y, w - 1, h - 1, 2, 2);
        // Numeric overlay
        g.setFont(F_TINY);
        g.setColor(0x300000);
        StringBuffer t = new StringBuffer();
        t.append(hp).append('/').append(maxHp);
        g.drawString(t.toString(), x + w / 2 + 1, y + (small ? 0 : 0) + (h - 10) / 2 + 1, Graphics.TOP | Graphics.HCENTER);
        g.setColor(0xFFFFFF);
        g.drawString(t.toString(), x + w / 2, y + (h - 10) / 2, Graphics.TOP | Graphics.HCENTER);
    }

    // =====================================================================
    //   ENEMY FIGURES
    // =====================================================================

    /** Cultist: uses original StS2 cultist sprite. */
    private void paintCultist(Graphics g, int x, int y, int w, int h) {
        Sprites.drawCultist(g, x, y, w, h);
    }

    /** Slime: uses original StS2 leaf slime sprite. */
    private void paintSlime(Graphics g, int x, int y, int w, int h, Enemy e) {
        Sprites.drawSlime(g, x, y, w, h);
    }

    /** Boss: large dark purple demon with bone crown. */
    private void paintBoss(Graphics g, int x, int y, int w, int h) {
        Sprites.drawBoss(g, x, y, w, h);
    }

    /** Dispatch boss sprite by sub-type. */
    private void paintBossSub(Graphics g, int x, int y, int w, int h, Enemy e) {
        if (e.subType == Enemy.SUB_BEAST)           Sprites.drawCeremonialBeast(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_FQUEEN)     Sprites.drawFalseQueen(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_INSATIABLE) Sprites.drawInsatiable(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_HEXAGHOST)  Sprites.drawHexaghost(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_SLIME_KING) Sprites.drawSlimeKing(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_QUEEN)      Sprites.drawQueen(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_HEART)      Sprites.drawCorruptHeart(g, x, y, w, h);
        else                                        Sprites.drawBoss(g, x, y, w, h);
    }

    /** Dispatch elite sprite by sub-type. */
    private void paintEliteSub(Graphics g, int x, int y, int w, int h, Enemy e) {
        if (e.subType == Enemy.SUB_PRIEST)           Sprites.drawPriest(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_GRENADIER)   Sprites.drawGrenadier(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_SNAIL)       Sprites.drawGiantSnail(g, x, y, w, h);
        else                                          Sprites.drawCultist(g, x, y, w, h);
    }

    private void paintGenericFoe(Graphics g, int x, int y, int w, int h) {
        Sprites.drawGeneric(g, x, y, w, h);
    }

    /** Dispatch normal foe sprite by sub-type (zone pools). */
    private void paintFoeSub(Graphics g, int x, int y, int w, int h, Enemy e) {
        if (e.subType == Enemy.SUB_CHOMPER)      Sprites.drawChomper(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_SLUG)    Sprites.drawCorpseSlug(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_BOWLBUG) Sprites.drawBowlbug(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_MUSHROOM) Sprites.drawMushroom(g, x, y, w, h);
        else if (e.subType == Enemy.SUB_TWIG)    Sprites.drawTwigSlime(g, x, y, w, h);
        else                                     Sprites.drawGeneric(g, x, y, w, h);
    }

    /** Full selected-card flyout; compact hand cards intentionally omit prose. */
    private void paintSelectedCardDetail(Graphics g, Card c, int x, int y, int w, int h) {
        boolean playable = !c.unplayable && c.cost <= player.energy;
        g.setColor(0x0A0A16);
        g.fillRoundRect(x, y, w, h, 6, 6);
        g.setColor(playable ? Palette.SELECT_GLOW : Palette.BORDER_DIM);
        g.drawRoundRect(x, y, w - 1, h - 1, 6, 6);

        g.setFont(F_SMALL);
        g.setColor(playable ? Palette.TEXT : Palette.TEXT_DIM);
        String title = c.name + "  " + (c.unplayable || c.cost < 0 ? "-" : String.valueOf(c.cost)) + "E";
        g.drawString(title, x + 7, y + 3, Graphics.TOP | Graphics.LEFT);

        String meta;
        if (c.type == Card.TYPE_ATTACK) meta = "Attack";
        else if (c.type == Card.TYPE_POWER) meta = "Power";
        else if (c.type == Card.TYPE_CURSE) meta = "Curse";
        else if (c.type == Card.TYPE_STATUS) meta = "Status";
        else meta = "Skill";
        if (c.upgraded) meta += " +";
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_GOLD);
        g.drawString(meta, x + w - 7, y + 5, Graphics.TOP | Graphics.RIGHT);

        Vector lines = wrapLines(c.description(), w - 14);
        int lineY = y + 19;
        int lineH = 9;
        int maxLines = (h - 23) / lineH;
        g.setColor(Palette.TEXT);
        for (int i = 0; i < lines.size() && i < maxLines; i++) {
            g.drawString((String) lines.elementAt(i), x + 7, lineY, Graphics.TOP | Graphics.LEFT);
            lineY += lineH;
        }
        if (lines.size() > maxLines) {
            g.setColor(Palette.TEXT_DIM);
            g.drawString("...", x + w - 7, y + h - 10, Graphics.TOP | Graphics.RIGHT);
        }
    }

    /** Compact hand preview retained for other screens. */
    private void paintCardDetailBar(Graphics g, Card c, int x, int y, int w, int h) {
        boolean playable = !c.unplayable && c.cost <= player.energy;
        g.setColor(0x0A0A16);
        g.fillRoundRect(x, y, w, h, 4, 4);
        g.setColor(playable ? Palette.CARD_BORDER : Palette.BORDER_DIM);
        g.drawRoundRect(x, y, w - 1, h - 1, 4, 4);

        int orbR = 14;
        g.setColor(playable ? Palette.ENERGY_DARK : 0x2A2A30);
        g.fillArc(x + 4, y + (h - orbR) / 2, orbR, orbR, 0, 360);
        g.setColor(playable ? Palette.ENERGY : 0x555560);
        g.fillArc(x + 5, y + (h - orbR) / 2 + 1, orbR - 2, orbR - 2, 0, 360);
        g.setColor(0x000000);
        g.setFont(F_SMALL);
        String costTxt = (c.unplayable || c.cost < 0) ? "-" : String.valueOf(c.cost);
        g.drawString(costTxt, x + 4 + orbR / 2, y + (h - orbR) / 2 - 1,
                     Graphics.TOP | Graphics.HCENTER);

        int textX = x + orbR + 12;
        int textW = w - (textX - x) - 6;
        g.setFont(F_SMALL);
        g.setColor(playable ? Palette.TEXT : Palette.TEXT_DIM);
        g.drawString(c.name, textX, y + 3, Graphics.TOP | Graphics.LEFT);

        Vector lines = wrapLines(c.description(), textW);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT);
        int lineY = y + (h / 2) + 2;
        for (int i = 0; i < lines.size() && i < 2; i++) {
            g.drawString((String) lines.elementAt(i), textX, lineY,
                         Graphics.TOP | Graphics.LEFT);
            lineY += 12;
        }
    }

    // =====================================================================
    //   HAND
    // =====================================================================
    private void paintHand(Graphics g,int x,int y,int w,int h) {
        g.setColor(0x10171C);g.fillRect(x,y,w,h);
        g.setColor(0x504B3B);g.drawLine(0,y,w,y);
        paintEnergyOrb(g,21,y+31,17);
        if(player.charId==Player.CHAR_REGENT)paintStarGauge(g,7,y+4);
        int count=player.hand.size(), selected=combat.targeting?combat.selectedCardIdx:cursor;
        int shown=Math.min(5,count), start=Math.max(0,Math.min(count-shown,selected-2));
        int area=w-91, gap=3;
        int cw=Math.min(48,(area-12-gap*(shown-1))/Math.max(1,shown));
        int xx=43+(area-(cw+gap)*shown+gap-12)/2;
        for(int i=0;i<shown;i++) {
            int idx=start+i;boolean sel=idx==selected;
            Card c=(Card)player.hand.elementAt(idx);
            int yy=y+(sel?-5:3), width=cw+(sel?12:0);
            CardView.hand(g,c,player,xx,yy,width,sel?65:57,sel);
            xx+=width+gap;
        }
        if(count>5) {
            g.setColor(CardView.GOLD);g.setFont(F_TINY);
            g.drawString((selected+1)+"/"+count,21,y+49,Graphics.TOP|Graphics.HCENTER);
            if(start>0)g.fillTriangle(42,y+30,38,y+34,42,y+38);
            if(start+shown<count)g.fillTriangle(w-47,y+30,w-43,y+34,w-47,y+38);
        }
        Presentation.panel(g,w-45,y+19,43,33,combat.turn==0);
        g.setFont(F_TINY);g.setColor(combat.turn==0?Palette.TEXT_GOLD:Palette.TEXT_DIM);
        g.drawString(combat.turn==0?"结束":"敌方",w-24,y+23,Graphics.TOP|Graphics.HCENTER);
        g.drawString("[0]",w-24,y+36,Graphics.TOP|Graphics.HCENTER);
        if(count==0) {g.setColor(Palette.TEXT_DIM);g.drawString("手牌为空",w/2,y+20,Graphics.TOP|Graphics.HCENTER);}

    }

    /** Amber energy orb with the current energy count inside. */
    private void paintEnergyOrb(Graphics g, int cx, int cy, int r) {
        boolean full = (player.energy >= Constants.START_ENERGY);
        // Glow when full
        if (full) {
            g.setColor(0x5A4010);
            g.fillArc(cx - r - 2, cy - r - 2, (r + 2) * 2, (r + 2) * 2, 0, 360);
        }
        // Dark socket
        g.setColor(0x14100A);
        g.fillArc(cx - r, cy - r, r * 2, r * 2, 0, 360);
        // Gem body
        g.setColor(player.energy > 0 ? 0x9A6414 : 0x2C2820);
        g.fillArc(cx - r + 2, cy - r + 2, (r - 2) * 2, (r - 2) * 2, 0, 360);
        g.setColor(player.energy > 0 ? 0xC88A20 : 0x38342A);
        g.fillArc(cx - r + 4, cy - r + 4, (r - 4) * 2, (r - 4) * 2, 0, 360);
        // Top highlight crescent
        g.setColor(player.energy > 0 ? 0xF0C060 : 0x484438);
        g.fillArc(cx - r + 5, cy - r + 5, (r - 5) * 2, (r - 5) * 2, 200, 160);
        // Metal rim
        g.setColor(0x8A5A18);
        g.drawArc(cx - r, cy - r, r * 2 - 1, r * 2 - 1, 0, 360);
        g.setColor(0xD8A840);
        g.drawArc(cx - r + 1, cy - r + 1, r * 2 - 3, r * 2 - 3, 200, 140);
        // Count
        g.setFont(F_SMALL);
        g.setColor(0xFFE8B0);
        g.drawString(String.valueOf(player.energy), cx, cy - 6, Graphics.TOP | Graphics.HCENTER);
    }

    /** Regent star gauge: two rows of five small gold stars. */
    private void paintStarGauge(Graphics g, int x, int y) {
        for (int i = 0; i < 10; i++) {
            int sx = x + (i % 5) * 6;
            int sy = y + (i / 5) * 6;
            boolean on = (i < player.stars);
            if (on) {
                g.setColor(0xFFD860);
                g.fillTriangle(sx, sy + 1, sx + 4, sy + 1, sx + 2, sy + 4);
                g.fillTriangle(sx - 1, sy + 2, sx + 5, sy + 2, sx + 2, sy);
            } else {
                g.setColor(0x3A3428);
                g.fillTriangle(sx, sy + 1, sx + 4, sy + 1, sx + 2, sy + 4);
                g.fillTriangle(sx - 1, sy + 2, sx + 5, sy + 2, sx + 2, sy);
            }
        }
    }

    private void paintCard(Graphics g, Card c, int x, int y, int w, int h, boolean sel, boolean playable) {
        CardView.card(g,c,x,y,w,h,sel,playable);
    }

    /** Draws a cropped site illustration, clipped to the card face. */
    private void paintCardArt(Graphics g, Card c, int x, int y, int w, int h) {
        CardView.art(g,c,x,y,w,h);
    }

    /** Draws the complete original card face into the current card bounds. */


    /** Roll from the normal reward pool, or from every character color when
     * the site relic Prismatic Gem is active. */
    private Card rollCardReward() {
        return CardLibrary.rollRewardForChar(
                player.hasCatalogCrossColorRewards() ? -1 : player.charId);
    }

    private Card rollCardReward(int rarity) {
        return CardLibrary.rollRewardForChar(
                player.hasCatalogCrossColorRewards() ? -1 : player.charId, rarity);
    }

    /** Award hallway gold and open the standard three-card reward choice. */
    private void beginCombatCardReward(boolean elite) {
        int gold = elite ? RNG.range(25, 35) : RNG.range(10, 20);
        if (player.hasRelic(Relic.R_GOLD_KEY)) gold = gold * 115 / 100;
        if (player.hasRelic(Relic.R_GOLD_SCYTHE)) gold = gold * 125 / 100;
        int extraCards = catalogRewardCards(elite);
        int extraRareCards = catalogEliteRareCards(elite);
        int catalogGold = catalogRewardGold();
        gold += catalogGold;
        int goldBonusPercent = 0;
        for (int i = 0; i < player.relics.size(); i++) {
            Relic r = (Relic) player.relics.elementAt(i);
            if (r.catalogOnly) goldBonusPercent += r.catalogGoldBonusPercent;
        }
        if (goldBonusPercent > 0) gold = gold * (100 + goldBonusPercent) / 100;
        player.gainGold(gold);
        // Build off-screen first: the UI thread may complete a previous
        // reward and clear the field while the game loop is rolling offers.
        // Using a local array prevents the assignment/length race that could
        // leave the run stuck in combat with a NullPointerException.
        Card[] offers = new Card[3 + extraCards];
        for (int i = 0; i < offers.length; i++) {
            offers[i] = i >= 3 && i < 3 + extraRareCards
                    ? rollCardReward(Card.RARITY_RARE)
                    : rollCardReward();
        }
        applyCardRewardEnchantments(offers);
        pickOffers = offers;
        rewardAfterCardRelic = elite;
        menuCursor = 0;
        flash("获得 " + gold + " 金币");
        state = Constants.STATE_CARD_PICK;
    }

    private int catalogRewardCards(boolean elite) {
        int count = 0;
        for (int i = 0; i < player.relics.size(); i++) {
            Relic r = (Relic) player.relics.elementAt(i);
            if (!r.catalogOnly) continue;
            count += elite ? r.catalogEliteCardReward : r.catalogNormalCardReward;
        }
        return count;
    }

    private int catalogEliteRareCards(boolean elite) {
        if (!elite) return 0;
        int count = 0;
        for (int i = 0; i < player.relics.size(); i++) {
            Relic r = (Relic) player.relics.elementAt(i);
            if (r.catalogOnly && r.catalogId != null && "white-star".equals(r.catalogId)) count++;
        }
        return count;
    }

    private int catalogRewardGold() {
        int count = 0;
        for (int i = 0; i < player.relics.size(); i++) {
            Relic r = (Relic) player.relics.elementAt(i);
            if (r.catalogOnly) count += r.catalogEnemyGoldBonus;
        }
        return count;
    }

    private void applyCardRewardEnchantments(Card[] offers) {
        if (offers == null || offers.length == 0) return;
        for (int i = 0; i < player.relics.size(); i++) {
            Relic r = (Relic) player.relics.elementAt(i);
            if (!r.catalogOnly || r.catalogRewardEnchantmentId == null) continue;
            if (r.catalogRewardEnchantmentAll
                    || (r.catalogRewardEnchantmentFirstOnly && !r.catalogRewardEnchantmentUsed)) {
                for (int j = 0; j < offers.length; j++)
                    if (offers[j] != null)
                        Enchantment.apply(offers[j], r.catalogRewardEnchantmentId,
                                r.catalogRewardEnchantmentLevel);
                if (r.catalogRewardEnchantmentFirstOnly)
                    r.catalogRewardEnchantmentUsed = true;
            } else if (!r.catalogRewardEnchantmentFirstOnly) {
                int start = RNG.nextInt(offers.length);
                for (int j = 0; j < offers.length; j++) {
                    int index = (start + j) % offers.length;
                    if (offers[index] != null && offers[index].enchantmentId == null) {
                        Enchantment.apply(offers[index], r.catalogRewardEnchantmentId,
                                r.catalogRewardEnchantmentLevel);
                        break;
                    }
                }
            }
        }
    }

    /** Enlarged card preview shown while browsing the hand (original game: select card -> enlarge). */


    /** Wrap text into a Vector of lines fitting within maxW using F_TINY. */
    private Vector wrapLines(String s, int maxW) {
        Vector v = new Vector();
        StringBuffer cur = new StringBuffer();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            cur.append(ch);
            if (F_TINY.stringWidth(cur.toString()) > maxW) {
                v.addElement(cur.toString().substring(0, cur.length() - 1));
                cur = new StringBuffer();
                cur.append(ch);
            }
        }
        if (cur.length() > 0) v.addElement(cur.toString());
        return v;
    }

    private void paintGameOver(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        int cy = h / 2;
        g.setFont(F_BIG);
        g.setColor(Palette.INTENT_ATK);
        g.drawString("游戏结束", w/2, cy - 36, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_SMALL);
        g.setColor(Palette.TEXT);
        StringBuffer s = new StringBuffer("到达第 ");
        s.append(floor).append(" 层");
        g.drawString(s.toString(), w/2, cy + 4, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("确认: 重新开始", w/2, h - 22, Graphics.TOP | Graphics.HCENTER);
    }

    private void paintVictory(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        boolean trueVictory = (bossesKilled >= Constants.ACTS);
        int cy = h / 2 - 30;
        g.setFont(F_BIG);
        g.setColor(trueVictory ? Palette.TEXT_GOLD : Palette.HP_FILL);
        g.drawString(trueVictory ? "通关塔顶!" : "胜利", w/2, cy - 18, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_SMALL);
        g.setColor(Palette.TEXT);
        StringBuffer s = new StringBuffer("通过第 ");
        s.append(floor).append(" 层");
        if (trueVictory) s.append("  飞升 ").append(ascension);
        g.drawString(s.toString(), w/2, cy + 12, Graphics.TOP | Graphics.HCENTER);

        if (trueVictory) {
            g.setFont(F_SMALL);
            g.setColor(Palette.TEXT_GOLD);
            g.drawString("腐化之心已陨落", w/2, cy + 44, Graphics.TOP | Graphics.HCENTER);
            g.setFont(F_TINY);
            g.setColor(Palette.TEXT_DIM);
            g.drawString("你已征服整座塔", w/2, cy + 62, Graphics.TOP | Graphics.HCENTER);
            g.drawString("确认: 重新开始", w/2, h - 22, Graphics.TOP | Graphics.HCENTER);
            return;
        }

        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        int y = cy + 40;
        g.drawString("1. +8 最大生命", w/2, y, Graphics.TOP | Graphics.HCENTER); y += 14;
        g.drawString("2. 治疗 20 点", w/2, y, Graphics.TOP | Graphics.HCENTER); y += 14;
        g.drawString("3. 选奖励卡牌", w/2, y, Graphics.TOP | Graphics.HCENTER); y += 14;
        g.drawString("4. 获得药水",   w/2, y, Graphics.TOP | Graphics.HCENTER); y += 14;
        g.drawString("5. 金币 +25",  w/2, y, Graphics.TOP | Graphics.HCENTER);
    }

    // =====================================================================
    //   MAP — layered node graph
    // =====================================================================
    private void paintMap(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        int rows = map.numRows;
        int visRows = 7;
        Assets.backdrop(g,Presentation.ROOT+"map/"+Presentation.ZONES[sceneZone()]+".png",w,h);

        // Header: act + progress
        g.setColor(Palette.PANEL_DARK);
        g.fillRect(0, 0, w, 18);
        g.setColor(Palette.BG_PURPLE);
        g.drawLine(0, 18, w, 18);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT);
        StringBuffer hdr = new StringBuffer();
        hdr.append(actName(bossesKilled)).append(' ')
           .append(actRow() + 1).append('/').append(rows)
           .append("  金币 ").append(player.gold);
        g.drawString(hdr.toString(), 3, 2, Graphics.TOP | Graphics.LEFT);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("地图", w - 3, 2, Graphics.TOP | Graphics.RIGHT);

        // Map area: y = 20 .. h-22 (scrollable window of visRows rows)
        int mapTop = 22;
        int mapBottom = h - 22;
        int mapH = mapBottom - mapTop;
        int rowH = mapH / visRows;

        // Scroll window: keep the player position and the cursor visible
        int curRow = (map.here() != null) ? map.here().row : 0;
        int topRow = curRow - 4;
        if (mapSelRow - topRow >= visRows) topRow = mapSelRow - visRows + 1;
        if (mapSelRow < topRow) topRow = mapSelRow;
        if (topRow > rows - visRows) topRow = rows - visRows;
        if (topRow < 0) topRow = 0;

        // Compute column X centers
        int cols = MapGen.COLS;
        int leftPad = 18;
        int rightPad = 18;
        int usableW = w - leftPad - rightPad;
        int colW = usableW / cols;

        // Draw edges first (so nodes sit on top)
        for (int i = 0; i < map.nodeCount; i++) {
            MapNode n = map.nodes[i];
            if (n == null) continue;
            if (n.row < topRow || n.row >= topRow + visRows) continue;
            int ax = nodeCenterX(n.col, leftPad, colW);
            int ay = rowCenterY(n.row, topRow, visRows, rowH, mapTop);
            for (int k = 0; k < n.nextCount; k++) {
                int j = n.next[k];
                if (j < 0 || map.nodes[j] == null) continue;
                if (map.nodes[j].row < topRow || map.nodes[j].row >= topRow + visRows) continue;
                int bx = nodeCenterX(map.nodes[j].col, leftPad, colW);
                int by = rowCenterY(map.nodes[j].row, topRow, visRows, rowH, mapTop);
                if (n.visited && map.nodes[j].visited) {
                    g.setColor(0x684F34);
                } else if (n.visited && map.nodes[j].reachable) {
                    g.setColor(Palette.SELECT_GLOW);
                } else {
                    g.setColor(0x79674B);
                }
                if(n.visited && map.nodes[j].visited) g.drawLine(ax,ay,bx,by);
                else Presentation.dotted(g,ax,ay,bx,by);
            }
        }

        // Draw nodes
        for (int i = 0; i < map.nodeCount; i++) {
            MapNode n = map.nodes[i];
            if (n == null) continue;
            if (n.row < topRow || n.row >= topRow + visRows) continue;
            int cx = nodeCenterX(n.col, leftPad, colW);
            int cy = rowCenterY(n.row, topRow, visRows, rowH, mapTop);
            paintMapNode(g, n, cx, cy, i, rowH);
        }

        // Scroll indicators
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        if (topRow + visRows < rows) g.drawString("▲", w - 14, mapTop + 2, Graphics.TOP | Graphics.HCENTER);
        if (topRow > 0) g.drawString("▼", w - 14, mapBottom - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);

        // Bottom hint
        g.setColor(0x12191E);g.fillRect(0,h-20,w,20);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        MapNode sel = selectedNode();
        String hint;
        if (sel != null) {
            hint = "方向: 移动   确认: 进入「" + sel.typeName() + "」";
        } else {
            hint = "方向: 移动光标";
        }
        g.drawString(hint, 3, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.LEFT);
    }

    private String actName(int act) {
        if (act == 0) return act1Biome == 3 ? "第一幕·下层码头" : "第一幕·蔓生之野";
        if (act == 1) return "第二幕·蜂巢";
        return "第三幕·荣耀";
    }

    private int nodeCenterX(int col, int leftPad, int colW) {
        return leftPad + col * colW + colW / 2;
    }

    /** Player climbs UP: row 0 (start) at the bottom of the window, boss on top. */
    private int rowCenterY(int row, int topRow, int visRows, int rowH, int mapTop) {
        return mapTop + (visRows - 1 - (row - topRow)) * rowH + rowH / 2;
    }

    private MapNode selectedNode() {
        if (map == null) return null;
        for (int i = 0; i < map.nodeCount; i++) {
            MapNode n = map.nodes[i];
            if (n != null && n.row == mapSelRow && n.col == mapSelCol) {
                return n;
            }
        }
        return null;
    }

    private int selectedNodeIndex() {
        if (map == null) return -1;
        for (int i = 0; i < map.nodeCount; i++) {
            MapNode n = map.nodes[i];
            if (n != null && n.row == mapSelRow && n.col == mapSelCol) {
                return i;
            }
        }
        return -1;
    }

    private void paintMapNode(Graphics g,MapNode n,int cx,int cy,int idx,int rowH) {
        String[] icons={"map_marker_ironclad","map_monster","map_elite","map_rest","map_shop","map_unknown","map_chest","map_chest_boss"};
        boolean sel=n.row==mapSelRow && n.col==mapSelCol;
        if(sel || idx==map.current) {
            g.setColor(sel?0xE8CE95:0x85683E);g.fillArc(cx-12,cy-12,24,24,0,360);
            g.setColor(0x493C2C);g.drawArc(cx-13,cy-13,26,26,0,360);
        }
        if(!Assets.draw(g,Presentation.ROOT+"icons/"+icons[n.type]+".png",cx,cy,Graphics.HCENTER|Graphics.VCENTER)) {
            g.setFont(F_TINY);g.setColor(0x342C24);g.drawString(String.valueOf(n.glyph()),cx,cy-6,Graphics.TOP|Graphics.HCENTER);
        }
        if(n.visited && idx!=map.current) {g.setColor(0x665033);g.drawLine(cx-7,cy+8,cx+7,cy-8);}
        if(idx==map.current) {g.setColor(0x493C2C);g.fillTriangle(cx-4,cy+15,cx+4,cy+15,cx,cy+11);}
    }
    private void handleMapKey(int ga, int keyCode) {
        if (map == null) return;
        // Player climbs UP visually: row 0 (start) at bottom, row N-1 (boss) at top.
        // So UP arrow advances toward boss (row++), DOWN retreats toward start (row--).
        int rows = map.numRows;
        int row = mapSelRow;
        int col = mapSelCol;

        // Sensible initial selection: first reachable node ahead of the player.
        // Persist it into the fields so an immediate FIRE press works.
        if (mapSelRow == 0 && mapSelCol == 0
                && map.here() != null && map.here().row == 0) {
            resetMapSelection();
        }
        row = mapSelRow;
        col = mapSelCol;

        if (ga == UP) {
            row++;
            if (row >= rows) row = rows - 1;
        } else if (ga == DOWN) {
            row--;
            if (row < 0) row = 0;
        } else if (ga == LEFT) {
            col--;
            if (col < 0) col = 0;
        } else if (ga == RIGHT) {
            col++;
            if (col >= MapGen.COLS) col = MapGen.COLS - 1;
        } else if (ga == FIRE || keyCode == '5') {
            MapNode sel = selectedNode();
            if (sel != null && sel.reachable && !sel.visited) {
                enterNode(selectedNodeIndex());
                return;
            }
            flash("无法到达该节点");
            return;
        }

        MapNode snapped = snapToReachableExisting(row, col);
        if (snapped == null) snapped = snapToExisting(row, col);
        if (snapped != null) {
            mapSelRow = snapped.row;
            mapSelCol = snapped.col;
        }
    }

    private MapNode snapToExisting(int row, int col) {
        // Find the existing node in `row` whose col is closest to `col`.
        MapNode best = null;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < map.nodeCount; i++) {
            MapNode n = map.nodes[i];
            if (n == null) continue;
            if (n.row != row) continue;
            int d = (n.col - col) * (n.col - col);
            if (d < bestDist) { bestDist = d; best = n; }
        }
        return best;
    }

    private MapNode snapToReachableExisting(int row, int col) {
        MapNode best = null;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < map.nodeCount; i++) {
            MapNode n = map.nodes[i];
            if (n == null || n.row != row || !n.reachable || n.visited) continue;
            int d = (n.col - col) * (n.col - col);
            if (d < bestDist) { bestDist = d; best = n; }
        }
        return best;
    }

    /** Resolve whatever node the player just clicked. */
    private void enterNode(int nodeIdx) {
        if (nodeIdx < 0 || nodeIdx >= map.nodeCount) return;
        MapNode n = map.nodes[nodeIdx];
        if (n == null) return;
        map.current = nodeIdx;
        n.visited = true;
        floor = actFloorOffset(bossesKilled) + n.row + 1;
        player.notifyFloorClimbed();

        switch (n.type) {
            case MapNode.T_COMBAT:
                normalEncountersInAct++;
                startCombatForNode(n.type);
                break;
            case MapNode.T_ELITE:
                eliteEncountersInAct++;
                startCombatForNode(n.type);
                break;
            case MapNode.T_BOSS:
                startCombatForNode(n.type);
                break;
            case MapNode.T_CAMPFIRE:
                state = Constants.STATE_CAMPFIRE;
                menuCursor = 0;
                menuCount = 2 + (hasByrdonisEgg() ? 1 : 0)
                        + (hasCloneEnchantment() ? 1 : 0);
                break;
            case MapNode.T_SHOP:
                int shopHeal = player.hasRelic(Relic.R_MEAL_TICKET) ? 5 : 0;
                for (int i = 0; i < player.relics.size(); i++) {
                    Relic r = (Relic) player.relics.elementAt(i);
                    if (r.catalogOnly && r.catalogShopHeal > shopHeal) shopHeal = r.catalogShopHeal;
                }
                if (shopHeal > 0 && player.hp < player.maxHp) {
                    player.heal(shopHeal);
                }
                state = Constants.STATE_SHOP;
                menuCursor = 0;
                menuCount = 3;
                break;
            case MapNode.T_EVENT:
                player.enterQuestionRoom();
                for (int i = 0; i < player.relics.size(); i++) {
                    Relic r = (Relic) player.relics.elementAt(i);
                    if (r.catalogOnly && r.catalogQuestionHeal > 0) player.heal(r.catalogQuestionHeal);
                }
                state = Constants.STATE_EVENT;
                menuCursor = 0;
                menuCount = 2;
                rollEvent();
                break;
            case MapNode.T_TREASURE:
                state = Constants.STATE_TREASURE;
                int gold = RNG.range(15, 30);
                player.gainGold(gold);
                Card[] pool = CardLibrary.rewardPool();
                Card reward = pool[RNG.nextInt(pool.length)].copy();
                player.addCardToDeck(reward);
                lastMessage = "+" + gold + " 金币  获得 " + reward.name;
                break;
            default:
                returnToMap();
                break;
        }
    }

    // =====================================================================
    //   CAMPFIRE
    // =====================================================================
    private void paintCampfire(Graphics g) {
        int w=getWidth(),h=getHeight();
        g.setFont(F_BIG);g.setColor(Palette.TEXT_GOLD);g.drawString("片刻喘息",14,15,Graphics.TOP|Graphics.LEFT);
        g.setFont(F_TINY);g.setColor(Palette.TEXT);g.drawString("生命 "+player.hp+" / "+player.maxHp,15,43,Graphics.TOP|Graphics.LEFT);
        Presentation.actor(g,Presentation.CHARACTERS[player.charId],"idle",tick/6,69,190,false);
        int flame=idleBob(tick*2);
        g.setColor(0x382715);g.fillArc(88,182,42,10,0,360);
        g.setColor(0x6F4229);g.drawLine(96,188,118,181);g.drawLine(96,181,119,189);
        g.setColor(0xD55C25);g.fillTriangle(97,183,119,183,108+flame,155);
        g.setColor(0xF5AC41);g.fillTriangle(100,182,115,182,106-flame,163);
        g.setColor(0xFFE69C);g.fillTriangle(104,181,113,181,109,170+flame);
        int heal=Math.min(player.maxHp-player.hp,player.maxHp*30/100);
        String[] labels={"休息  +"+heal+" 生命","锻造  升级卡牌","孵化异鸟蛋","复制附魔牌"};
        int count=2+(hasByrdonisEgg()?1:0)+(hasCloneEnchantment()?1:0);
        for(int i=0;i<count;i++) {
            int yy=70+i*34;
            Presentation.panel(g,137,yy,w-146,29,menuCursor==i);
            g.setFont(F_TINY);g.setColor(menuCursor==i?Palette.TEXT_GOLD:Palette.TEXT);
            String label=i<2?labels[i]:i==2 && hasByrdonisEgg()?labels[2]:labels[3];
            g.drawString((i+1)+". "+label,146,yy+8,Graphics.TOP|Graphics.LEFT);
        }
        g.setColor(Palette.TEXT);g.drawString("上下选择 · 5 行动",w/2,h-17,Graphics.TOP|Graphics.HCENTER);
    }

    private void handleCampfireKey(int ga, int keyCode) {
        if (ga == UP) menuCursor = (menuCursor + (menuCount - 1)) % menuCount;
        else if (ga == DOWN) menuCursor = (menuCursor + 1) % menuCount;
        else if (ga == FIRE || keyCode == '5' || keyCode == '1' || keyCode == '2'
                || keyCode == '3' || keyCode == '4') {
            int choice = menuCursor;
            if (keyCode == '1') choice = 0;
            if (keyCode == '2') choice = 1;
            if (keyCode == '3') choice = 2;
            if (keyCode == '4') choice = 3;
            if (choice == 0) {
                int heal = player.maxHp * 30 / 100;
                player.heal(heal);
                for (int i = 0; i < player.relics.size(); i++) {
                    Relic r = (Relic) player.relics.elementAt(i);
                    if (r.catalogOnly && r.catalogRestMaxHp > 0) {
                        player.maxHp += r.catalogRestMaxHp;
                        player.heal(r.catalogRestMaxHp);
                    }
                }
                player.notifyRestSite();
                flash("恢复 " + heal + " 生命");
                returnToMap();
            } else if (choice == 1) {
                // Open forge screen
                if (countUpgradeable() == 0) {
                    flash("没有可升级的卡");
                    returnToMap();
                    return;
                }
                forgeScroll = 0;
                forgeCursor = 0;
                state = Constants.STATE_FORGE;
            } else if (choice == 2 && hasByrdonisEgg()) {
                hatchByrdonisEgg();
            } else if (choice == (hasByrdonisEgg() ? 3 : 2)
                    && hasCloneEnchantment()) {
                beginClonePick();
            }
        }
    }

    private int countUpgradeable() {
        int n = 0;
        for (int i = 0; i < player.deck.size(); i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (!c.upgraded) n++;
        }
        return n;
    }

    private boolean hasByrdonisEgg() {
        for (int i = 0; i < player.deck.size(); i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (c != null && "byrdonis-egg-quest".equals(c.catalogId)) return true;
        }
        return false;
    }

    private boolean hasCloneEnchantment() {
        for (int i = 0; i < player.deck.size(); i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (c != null && c.enchantClone) return true;
        }
        return false;
    }

    /** Hatch every egg at a Rest Site, replacing each with Byrd Swoop. */
    private void hatchByrdonisEgg() {
        int eggs = 0;
        for (int i = player.deck.size() - 1; i >= 0; i--) {
            Card c = (Card) player.deck.elementAt(i);
            if (c != null && "byrdonis-egg-quest".equals(c.catalogId)) {
                player.deck.removeElementAt(i);
                eggs++;
            }
        }
        if (eggs == 0) {
            menuCount = 2;
            menuCursor = 0;
            return;
        }
        Card swoop = ContentCatalog.cardById("byrd-swoop-event");
        for (int i = 0; i < eggs; i++) if (swoop != null) player.addCardToDeck(swoop.copy());
        Relic byrdpip = null;
        for (int i = 0; i < ContentCatalog.relicCount(); i++) {
            Relic r = ContentCatalog.relicAt(i);
            if (r != null && "byrdpip".equals(r.catalogId)) { byrdpip = r; break; }
        }
        if (byrdpip != null) player.addRelic(byrdpip, false);
        menuCount = 2;
        menuCursor = 0;
        flash("异鸟蛋孵化完成");
        returnToMap();
    }

    // =====================================================================
    //   SHOP — simplistic: 3 random cards, buy with gold
    // =====================================================================
    private Card[] shopOffers;

    private void paintShop(Graphics g) {
        int w=getWidth(),h=getHeight();
        g.setColor(0x11191E);g.fillRect(0,0,w,30);
        g.setFont(F_SMALL);g.setColor(Palette.TEXT_GOLD);g.drawString("行商 · "+player.gold+" 金",w/2,7,Graphics.TOP|Graphics.HCENTER);
        if (shopOffers == null) {
            shopOffers = new Card[3];
            for (int i = 0; i < 3; i++) {
                shopOffers[i] = CardLibrary.rollRewardForChar(player.charId);
                int base = 25;
                if (shopOffers[i].rarity == Card.RARITY_UNCOMMON) base = 45;
                if (shopOffers[i].rarity == Card.RARITY_RARE) base = 75;
                shopOffers[i].shopPrice = player.catalogShopPrice(
                        base + shopOffers[i].cost * 8 + RNG.nextInt(15));
            }
        }


        for(int i=0;i<3;i++) {
            int x=6+i*105;
            Presentation.panel(g,x,34,98,130,menuCursor==i);
            Card c=shopOffers[i];
            if(c!=null) {
                paintCard(g,c,x+3,37,92,107,menuCursor==i,player.gold>=c.shopPrice);
                g.setFont(F_TINY);g.setColor(Palette.TEXT_GOLD);
                g.drawString(c.shopPrice+" 金",x+49,147,Graphics.TOP|Graphics.HCENTER);
            } else {g.setFont(F_TINY);g.setColor(Palette.TEXT_DIM);g.drawString("已售出",x+49,90,Graphics.TOP|Graphics.HCENTER);}
        }
        String[] labels={"治疗20","随机药水","移除卡牌"};int[] prices={15,45,75};
        for(int i=0;i<3;i++) {
            int x=6+i*105;
            Presentation.panel(g,x,171,100,43,menuCursor==i+3);
            g.setFont(F_TINY);g.setColor(menuCursor==i+3?Palette.TEXT_GOLD:Palette.TEXT);
            g.drawString(labels[i],x+50,177,Graphics.TOP|Graphics.HCENTER);
            g.drawString(player.catalogShopPrice(prices[i])+" 金",x+50,193,Graphics.TOP|Graphics.HCENTER);
        }
        g.setFont(F_TINY);g.setColor(Palette.TEXT_DIM);g.drawString("上下选择 · 5 购买 · * 详情 · # 离开",w/2,h-F_TINY.getHeight()-1,Graphics.TOP|Graphics.HCENTER);
    }

    private void handleShopKey(int ga, int keyCode) {
        if (shopOffers == null) {
            shopOffers = new Card[3];
            for (int i = 0; i < 3; i++) {
                shopOffers[i] = CardLibrary.rollRewardForChar(player.charId);
                int base = 25;
                if (shopOffers[i].rarity == Card.RARITY_UNCOMMON) base = 45;
                if (shopOffers[i].rarity == Card.RARITY_RARE) base = 75;
                shopOffers[i].shopPrice = player.catalogShopPrice(
                        base + shopOffers[i].cost * 8 + RNG.nextInt(15));
            }
        }
        int count = 6;
        if (ga == UP) menuCursor = (menuCursor + (count - 1)) % count;
        else if (ga == DOWN) menuCursor = (menuCursor + 1) % count;
        else if (keyCode == '#') {
            returnToMap();
        } else if (ga == FIRE || keyCode == '5') {
            if (menuCursor < 3) {
                Card c = shopOffers[menuCursor];
                if (c == null) return;
                if (player.gold >= c.shopPrice) {
                    player.gold -= c.shopPrice;
                    player.notifyShopGoldSpent();
                    player.addCardToDeck(c);
                    flash("购买 " + c.name);
                    shopOffers[menuCursor] = null;
                } else {
                    flash("金币不足");
                }
            } else if (menuCursor == 3) {
                int healPrice = player.catalogShopPrice(15);
                if (player.gold >= healPrice) {
                    player.gold -= healPrice;
                    player.notifyShopGoldSpent();
                    player.heal(20);
                    flash("+20 生命");
                } else {
                    flash("金币不足");
                }
            } else if (menuCursor == 4) {
                // Potion purchase
                if (player.potions.size() >= player.maxPotionSlots()) {
                    flash("药水栏已满");
                } else {
                    int potionPrice = player.catalogShopPrice(45);
                    if (player.gold < potionPrice) {
                        flash("金币不足");
                        return;
                    }
                    player.gold -= potionPrice;
                    player.notifyShopGoldSpent();
                    Potion p = Potion.roll();
                    player.addPotion(p);
                    flash("购买 " + p.name);
                }
            } else {
                // Card removal
                if (player.deck.size() == 0) {
                    flash("卡组为空");
                } else {
                    int removePrice = player.catalogShopPrice(75);
                    if (player.gold < removePrice) {
                        flash("金币不足");
                        return;
                    }
                    pendingRemoveCount = 0;
                    removeCardCost = removePrice;
                    removeAddCard = null;
                    removeReturnState = Constants.STATE_SHOP;
                    forgeScroll = 0;
                    forgeCursor = 0;
                    state = Constants.STATE_REMOVE_CARD;
                }
            }
        } else if (keyCode >= '1' && keyCode <= '6') {
            menuCursor = keyCode - '1';
        }
    }

    // =====================================================================
    //   EVENT — scraped event text, options and best-effort outcomes
    // =====================================================================
    private String eventPrompt;
    private String[] eventChoices;
    private ContentCatalog.EventRecord activeEvent;
    private String activeFollowUpId;

    private void rollEvent() {
        activeFollowUpId = null;
        activeEvent = ContentCatalog.randomEvent();
        if (activeEvent != null) {
            eventPrompt = activeEvent.title;
            int count = ContentCatalog.eventOptionCount(activeEvent);
            if (count < 1) count = 1;
            eventChoices = new String[count];
            for (int i = 0; i < count; i++) {
                String title = ContentCatalog.eventOption(activeEvent, i, "title");
                eventChoices[i] = title.length() == 0 ? ("选项 " + (i + 1)) : stripEventMarkup(title);
            }
            menuCount = count;
            return;
        }
        int n = RNG.nextInt(7);
        if (n == 0) {
            eventPrompt = "祭坛献祭";
            eventChoices = new String[] {
                "失去 8 生命, 获得 25 金币",
                "离开"
            };
        } else if (n == 1) {
            eventPrompt = "神秘工匠";
            eventChoices = new String[] {
                "花费 20 金币 治疗 15",
                "离开"
            };
        } else if (n == 2) {
            eventPrompt = "蓝色火焰";
            eventChoices = new String[] {
                "升级一张牌",
                "获得 12 金币"
            };
        } else if (n == 3) {
            eventPrompt = "大鱼";
            eventChoices = new String[] {
                "+5 最大生命",
                "-5 生命 +30 金币",
                "离开"
            };
        } else if (n == 4) {
            eventPrompt = "竞技场";
            eventChoices = new String[] {
                "战斗 -30% 生命",
                "喝彩 +12 金币"
            };
        } else if (n == 5) {
            eventPrompt = "活墙";
            eventChoices = new String[] {
                "获得一张诅咒",
                "升级一张牌",
                "获得 25 金币"
            };
        } else {
            eventPrompt = "心智花开";
            eventChoices = new String[] {
                "选择遗物 (-20% 生命)",
                "+2 力量 但永久虚弱 1",
                "离开"
            };
        }
    }

    private void paintEvent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        if (activeEvent != null) {
            paintCatalogEvent(g, w, h);
            return;
        }
        g.setFont(F_BIG);
        g.setColor(Palette.PLAYER_EYE);
        g.drawString(eventPrompt, w/2, 60, Graphics.TOP | Graphics.HCENTER);

        g.setFont(F_SMALL);
        for (int i = 0; i < eventChoices.length; i++) {
            g.setColor(menuCursor == i ? Palette.SELECT_GLOW : Palette.TEXT);
            g.drawString((i + 1) + ". " + eventChoices[i], w/2, 130 + i * 30, Graphics.TOP | Graphics.HCENTER);
        }
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("上下: 选择   确认: 行动", w/2, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void paintCatalogEvent(Graphics g,int w,int h) {
        if(eventTextOpen) { paintEventText(g,w,h); return; }
        String title=activeFollowUpId==null?activeEvent.title:ContentCatalog.eventFollowUpField(activeEvent,activeFollowUpId,"title");
        if(title==null || title.length()==0)title=activeEvent.title;
        g.setFont(F_SMALL);g.setColor(Palette.TEXT_GOLD);
        g.drawString(fitEventText(stripEventMarkup(title),w-20),w/2,10,Graphics.TOP|Graphics.HCENTER);
        String art=activeEvent.id.replace('-','_').toLowerCase();
        boolean illustrated=Assets.fit(g,Presentation.ROOT+"events/"+art+".png",8,37,117,155);
        if(!illustrated)Assets.fit(g,Presentation.ROOT+"events/whispering_hollow.png",8,37,117,155);
        Presentation.panel(g,131,33,w-139,75,false);
        String body=activeFollowUpId==null?activeEvent.descriptionPlain:ContentCatalog.eventFollowUpField(activeEvent,activeFollowUpId,"description");
        if(body==null || body.length()==0)body=activeEvent.description;
        g.setFont(F_TINY);g.setColor(Palette.TEXT);
        Vector lines=wrapLines(stripEventMarkup(body),w-155);
        for(int i=0;i<lines.size() && i<5;i++)g.drawString((String)lines.elementAt(i),139,39+i*12,Graphics.TOP|Graphics.LEFT);
        int start=Math.max(0,menuCursor-2);
        for(int i=start;i<eventChoices.length && i<start+3;i++) {
            int y=114+(i-start)*34;
            Presentation.panel(g,131,y,w-139,31,menuCursor==i);
            g.setColor(menuCursor==i?Palette.TEXT_GOLD:Palette.TEXT);
            g.drawString(fitEventText((i+1)+". "+eventChoices[i],w-151),137,y+3,Graphics.TOP|Graphics.LEFT);
            String detail=activeFollowUpId==null?ContentCatalog.eventOption(activeEvent,i,"description"):ContentCatalog.eventFollowUpOption(activeEvent,activeFollowUpId,i,"description");
            g.setColor(Palette.TEXT_DIM);g.drawString(fitEventText(stripEventMarkup(detail),w-151),137,y+16,Graphics.TOP|Graphics.LEFT);
        }
        g.setColor(Palette.TEXT_DIM);g.drawString("上下选择 · 5 行动 · 0 全文",w/2,h-F_TINY.getHeight()-1,Graphics.TOP|Graphics.HCENTER);
    }

    private Vector eventTextLines() {
        String body=activeFollowUpId==null?activeEvent.descriptionPlain:ContentCatalog.eventFollowUpField(activeEvent,activeFollowUpId,"description");
        if(body==null || body.length()==0)body=activeEvent.description;
        String option=activeFollowUpId==null?ContentCatalog.eventOption(activeEvent,menuCursor,"description"):ContentCatalog.eventFollowUpOption(activeEvent,activeFollowUpId,menuCursor,"description");
        return wrapLines(stripEventMarkup(body)+"  【"+eventChoices[menuCursor]+"】 "+stripEventMarkup(option),getWidth()-32);
    }

    private void paintEventText(Graphics g,int w,int h) {
        Presentation.panel(g,6,9,w-12,h-31,true);
        g.setFont(F_SMALL);g.setColor(Palette.TEXT_GOLD);
        g.drawString("事件与所选选项",w/2,17,Graphics.TOP|Graphics.HCENTER);
        g.setFont(F_TINY);g.setColor(Palette.TEXT);
        Vector lines=eventTextLines();int visible=(h-70)/14;
        eventTextScroll=Math.max(0,Math.min(eventTextScroll,Math.max(0,lines.size()-visible)));
        for(int i=0;i<visible && eventTextScroll+i<lines.size();i++)g.drawString((String)lines.elementAt(eventTextScroll+i),16,42+i*14,Graphics.TOP|Graphics.LEFT);
        g.setColor(Palette.TEXT_DIM);g.drawString("上下滚动 · 0 / # 返回选项",w/2,h-F_TINY.getHeight()-1,Graphics.TOP|Graphics.HCENTER);
    }

    private String stripEventMarkup(String text) {
        if (text == null) return "";
        StringBuffer out = new StringBuffer();
        boolean tag = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '[') { tag = true; continue; }
            if (tag) { if (ch == ']') tag = false; continue; }
            if (ch == '\\' && i + 1 < text.length() && text.charAt(i + 1) == 'n') {
                out.append(' '); i++; continue;
            }
            out.append(ch);
        }
        return out.toString();
    }

    private String fitEventText(String text, int maxW) {
        if (text == null) return "";
        if (F_TINY.stringWidth(text) <= maxW) return text;
        String s = text;
        while (s.length() > 3 && F_TINY.stringWidth(s + "...") > maxW) s = s.substring(0, s.length() - 1);
        return s + "...";
    }

    private void handleEventKey(int ga, int keyCode) {
        if(eventTextOpen) {
            if(ga==UP)eventTextScroll--;
            else if(ga==DOWN)eventTextScroll++;
            else if(keyCode=='0' || keyCode=='#' || ga==FIRE)eventTextOpen=false;
            return;
        }
        if(keyCode=='0' && activeEvent!=null) {eventTextOpen=true;eventTextScroll=0;return;}
        int count = eventChoices.length;
        if (ga == UP) menuCursor = (menuCursor + (count - 1)) % count;
        else if (ga == DOWN) menuCursor = (menuCursor + 1) % count;
        else if (ga == FIRE || keyCode == '5' ||
                 (keyCode >= '1' && keyCode <= '9' && (keyCode - '1') < count)) {
            int choice = menuCursor;
            if (keyCode >= '1' && keyCode <= '9') choice = keyCode - '1';
            resolveEvent(choice);
        }
    }

    /** Apply the most common site event outcomes to the compact J2ME model. */
    private void resolveCatalogEvent(int choice) {
        ContentCatalog.EventRecord event = activeEvent;
        String id = activeFollowUpId == null
                ? ContentCatalog.eventOption(event, choice, "id")
                : ContentCatalog.eventFollowUpOption(event, activeFollowUpId, choice, "id");
        String title = eventChoices != null && choice >= 0 && choice < eventChoices.length ? eventChoices[choice] : "选项";
        String raw = activeFollowUpId == null
                ? ContentCatalog.eventOption(event, choice, "description")
                : ContentCatalog.eventFollowUpOption(event, activeFollowUpId, choice, "description");
        String text = stripEventMarkup(raw);
        String key = id == null ? "" : id.toUpperCase();
        String eventId = event == null || event.id == null ? "" : event.id;
        int amount = firstEventNumber(text);
        if (amount <= 0) amount = 5;
        if (activeFollowUpId == null && ContentCatalog.eventHasFollowUp(event, key)) {
            if (key.equals("REACH_DEEPER_1") || key.equals("REACH_DEEPER_2")) {
                player.takeDamage(amount);
                if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            }
            activeFollowUpId = key;
            int nextCount = ContentCatalog.eventFollowUpOptionCount(event, key);
            eventChoices = new String[nextCount < 1 ? 1 : nextCount];
            for (int i = 0; i < eventChoices.length; i++) {
                String nextTitle = ContentCatalog.eventFollowUpOption(event, key, i, "title");
                eventChoices[i] = nextTitle.length() == 0 ? ("选项 " + (i + 1)) : stripEventMarkup(nextTitle);
            }
            menuCount = eventChoices.length;
            menuCursor = 0;
            return;
        }
        activeEvent = null;
        activeFollowUpId = null;

        // Exact option ids with persistent effects are resolved before the
        // broad text adapter below. This keeps localized wording separate
        // from the actual site rule selected by the player.
        if (key.equals("POLLINOUS_CORE")) {
            player.takeDamage(amount);
            addCatalogRelic("pollinous-core");
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            returnToMap();
            return;
        }
        if (key.equals("EXTERMINATION")) { addCatalogCard("exterminate-event"); returnToMap(); return; }
        if (key.equals("SQUASH")) { addCatalogCard("squash-event"); returnToMap(); return; }
        if (key.equals("COMBINE_DEFENDS") || key.equals("COMBINE_STRIKES")) {
            pendingRemoveCount = 2;
            removeAddCard = ContentCatalog.cardById(key.equals("COMBINE_DEFENDS")
                    ? "ultimate-defend-colorless" : "ultimate-strike-colorless");
            removeReturnState = Constants.STATE_MAP;
            forgeScroll = 0;
            forgeCursor = 0;
            state = Constants.STATE_REMOVE_CARD;
            return;
        }
        if (key.equals("ACCEPT")) { addCatalogRelic("forgotten-soul"); returnToMap(); return; }
        if (key.equals("CONFRONT")) {
            addCatalogCard("decay-curse");
            beginEnchantmentPick(Enchantment.SOULS_POWER, 1, -1, 1);
            return;
        }
        if (key.equals("STUDY")) {
            addCatalogCardFromType(Card.TYPE_POWER);
            returnToMap();
            return;
        }
        if (key.equals("TOUCH_CORE")) {
            Card zero = null;
            for (int i = 0; i < 20 && zero == null; i++) {
                Card candidate = CardLibrary.rollRewardForChar(player.charId);
                if (candidate != null && candidate.cost == 0) zero = candidate;
            }
            if (zero == null) zero = CardLibrary.rollRewardForChar(player.charId);
            if (zero != null) player.addCardToDeck(zero);
            returnToMap();
            return;
        }
        if (key.equals("PAYMENT_PLAN")) { addCatalogCard("debt-curse"); returnToMap(); return; }
        if (key.equals("UNCOVER_FUTURE")) {
            if (player.gold >= 50) player.gold -= 50;
            returnToMap();
            return;
        }
        if (key.equals("EXAMINE") || key.equals("TAKE_SOME_TIME")) {
            player.takeDamage(amount);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            openEventRelicPick();
            return;
        }
        if (key.equals("LET_GO") || key.equals("KILL_WITH_FIRE") || key.equals("HUG")) {
            if (key.equals("HUG")) player.takeDamage(amount);
            transformRandomDeckCard();
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            returnToMap();
            return;
        }
        if (key.equals("MAINTAIN_CONTROL") || key.equals("OBSERVE_CHEF") || key.equals("DECIPHER_1")) {
            if (key.equals("DECIPHER_1")) player.maxHp -= amount;
            upgradeFirstCard();
            returnToMap();
            return;
        }
        if (key.equals("REJECTION")) {
            player.takeDamage(amount);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            upgradeFirstCard();
            returnToMap();
            return;
        }
        if (key.equals("TAKE")) { addCatalogCard("byrdonis-egg-quest"); returnToMap(); return; }
        if (key.equals("NAB")) {
            addCatalogCard("injury-curse");
            openEventRelicPick();
            return;
        }
        if (key.equals("SHATTER")) {
            int original = player.deck.size();
            for (int i = 0; i < original; i++) player.addCardToDeck((Card) player.deck.elementAt(i));
            addCatalogCard("bad-luck-curse");
            returnToMap();
            return;
        }
        if (key.equals("BOTTOM") || key.equals("MIDDLE") || key.equals("TOP")) {
            if (player.relics.size() > 0) player.relics.removeElementAt(0);
            openEventRelicPick();
            return;
        }
        if (key.equals("GORGE")) {
            addCatalogCardFromType(Card.TYPE_ATTACK);
            addCatalogCardFromType(Card.TYPE_SKILL);
            returnToMap();
            return;
        }
        if (key.equals("SEARCH")) {
            player.takeDamage(amount);
            addCatalogRelic("chosen-cheese");
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            returnToMap();
            return;
        }
        if (key.equals("LET_IT_IN")) {
            player.heal(amount);
            addCatalogCard("metamorphosis-event");
            returnToMap();
            return;
        }
        if (key.equals("DIVE_INTO_WATER")) {
            player.gainGold(111);
            player.takeDamage(7);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            returnToMap();
            return;
        }
        if (key.equals("GRAB_SWORD")) { addCatalogRelic("sword-of-stone"); returnToMap(); return; }
        if (key.equals("ORNATE")) {
            addCatalogCard("clumsy-curse");
            openEventRelicPick();
            return;
        }
        if (key.equals("PLAIN")) {
            player.takeDamage(6);
            player.gainGold(RNG.range(41, 68));
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            returnToMap();
            return;
        }
        if (key.equals("DIVE_IN")) {
            player.takeDamage(8);
            openEventRelicPick();
            return;
        }
        if (key.equals("GRAB")) {
            player.gainGold(100);
            addCatalogCardFromType(RNG.nextInt(3));
            returnToMap();
            return;
        }
        if (key.equals("KILL")) {
            player.maxHp -= 8;
            if (player.hp > player.maxHp) player.hp = player.maxHp;
            openEventRelicPick();
            return;
        }
        if (key.equals("REST")) { player.hp = player.maxHp; returnToMap(); return; }
        if (key.equals("UNLOCK_CAGE")) { addCatalogRelic("history-course"); returnToMap(); return; }
        if (key.equals("UNLOCK_CHEST")) {
            addEventPotions(2);
            openEventRelicPick();
            return;
        }
        if (key.equals("ARACHNID_ACUPUNCTURE") || key.equals("EMOTIONAL_AWARENESS")) {
            int price = key.equals("ARACHNID_ACUPUNCTURE") ? 250 : 125;
            if (player.gold < price) { flash("GOLD INSUFFICIENT"); returnToMap(); return; }
            player.gold -= price;
            pendingRemoveCount = key.equals("ARACHNID_ACUPUNCTURE") ? 2 : 1;
            removeAddCard = null;
            removeReturnState = Constants.STATE_MAP;
            forgeScroll = 0;
            forgeCursor = 0;
            state = Constants.STATE_REMOVE_CARD;
            return;
        }
        if (key.equals("BREATHING_TECHNIQUES")) {
            if (player.gold >= 50) player.gold -= 50;
            addCatalogCard("enlightenment-event");
            addCatalogCard("enlightenment-event");
            returnToMap();
            return;
        }
        if (key.equals("GOLD")) {
            if (player.gold >= 35) player.gold -= 35;
            addEventPotions(2);
            returnToMap();
            return;
        }

        if (key.equals("BONE_TEA")) { if (player.gold >= 50) player.gold -= 50; player.nextCombatOpeningUpgrade = 5; returnToMap(); return; }
        if (key.equals("EMBER_TEA")) { if (player.gold >= 150) player.gold -= 150; player.nextCombatStrength = 2; player.nextCombatStrengthCombats = 5; returnToMap(); return; }
        if (key.equals("TEA_OF_DISCOURTESY")) { player.nextCombatDazed = 2; returnToMap(); return; }
        if (key.equals("ENERGIZED")) { player.nextCombatEnergy += 2; returnToMap(); return; }
        if (key.equals("WISDOM")) { player.nextCombatDraw += 3; returnToMap(); return; }
        if (key.equals("EXPERTISE")) { player.nextCombatStrength += 2; player.nextCombatDexterity += 2; player.nextCombatStrengthCombats = 1; returnToMap(); return; }
        if (key.equals("LONER")) { player.maxHp += 5; player.heal(5); returnToMap(); return; }
        if (key.equals("GROUP")) { player.gold = 0; transformRandomDeckCard(); transformRandomDeckCard(); returnToMap(); return; }
        if (key.equals("OVERCOME")) { if (player.deck.size() > 0) player.deck.removeElementAt(RNG.nextInt(player.deck.size())); returnToMap(); return; }
        if (key.equals("TOUCH_A_MIRROR")) { downgradeRandomCards(2); upgradeFirstCard(); upgradeFirstCard(); upgradeFirstCard(); upgradeFirstCard(); returnToMap(); return; }
        if (key.equals("KEEP_THE_KEY") || key.equals("CONTINUE_FIGHT") || key.equals("I_CAN_TAKE_THEM")) { startCombatForNode(MapNode.T_COMBAT); return; }
        if (key.equals("RETURN_THE_KEY")) { player.gainGold(100); returnToMap(); return; }
        if (key.equals("CLAIM")) { addCatalogCard("decay-curse"); returnToMap(); return; }
        if (key.equals("NAB_THE_MAP") || key.equals("NO_OPTIONS") || key.equals("LOCKED")) { returnToMap(); return; }
        if (key.equals("CHAOS")) { addCatalogCardFromType(RNG.nextInt(3)); returnToMap(); return; }
        if (key.equals("SAPPING")) {
            player.nextCombatWeak += 2;
            player.nextCombatVulnerable += 2;
            returnToMap(); return;
        }
        if (key.equals("VIOLENCE")) { player.nextCombatAttackBonusHits += 2; returnToMap(); return; }
        if (key.equals("CHOKING")) { player.nextCombatChokeDamage += 6; returnToMap(); return; }
        if (key.equals("CURIOUS")) { player.nextCombatPowerCostReduction += 1; returnToMap(); return; }
        if (key.equals("IMPROVEMENT")) { player.upgradeRandomCardAfterCombat = true; returnToMap(); return; }

        // Resolve the stable site option ids before the broad text fallback.
        // Localized descriptions are intentionally presentation-only: using
        // the id avoids losing effects when a translated string is truncated
        // or contains several rewards at once.
        if (key.indexOf("EXTRACT_CURRENT_PRIZE") >= 0 || key.equals("EXTRACT_INSTEAD")
                || key.equals("JOIN_FORCES") || key.equals("SOLO_QUEST")) {
            if (key.equals("SOLO_QUEST")) player.takeDamage(18);
            player.gainGold(amount);
            flash("金币 +" + amount);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            returnToMap();
            return;
        }
        if (key.equals("REACH_DEEPER_1") || key.equals("REACH_DEEPER_2") || key.equals("HOLD_ON_0")) {
            player.takeDamage(amount);
            flash("生命 -" + amount);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            returnToMap();
            return;
        }
        if (key.equals("EAT")) {
            player.maxHp += amount;
            player.heal(amount);
            flash("EAT +MAX HP " + amount);
            returnToMap();
            return;
        }
        if (key.equals("ABSTAIN")) {
            player.heal(10);
            returnToMap();
            return;
        }
        if (key.equals("SETTING_1") || key.equals("SETTING_2") || key.equals("SETTING_3")) {
            pendingDummyReward = key.equals("SETTING_1") ? 1 : key.equals("SETTING_2") ? 2 : 3;
            startDummyCombat(key.equals("SETTING_1") ? 75 : key.equals("SETTING_2") ? 150 : 300);
            return;
        }
        if (key.equals("IMMERSE")) {
            player.maxHp += 2;
            player.heal(2);
            player.takeDamage(3);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            returnToMap();
            return;
        }
        if (key.equals("BOTTLE") && eventId.equals("drowning-beacon")) {
            Potion glowwater = ContentCatalog.potionById("glowwater-potion");
            if (glowwater != null) player.addPotion(glowwater);
            returnToMap();
            return;
        }
        if (key.equals("CLIMB")) {
            addCatalogRelic("fresnel-lens");
            player.maxHp -= 13;
            if (player.hp > player.maxHp) player.hp = player.maxHp;
            returnToMap();
            return;
        }
        if (key.equals("INSERT_ANY_POTION")) {
            if (player.potions.size() > 0) {
                player.removePotion(player.potions.size() - 1);
                Potion upgradedPotion = Potion.roll();
                upgradedPotion.upgraded = true;
                player.addPotion(upgradedPotion);
            }
            returnToMap();
            return;
        }
        if (key.equals("TINKER_ACCEPT")) {
            addCatalogCardFromType(-1);
            returnToMap();
            return;
        }
        if (key.equals("ACCEPT_TRIAL") || key.equals("REJECT_TRIAL")) {
            returnToMap();
            return;
        }
        if (key.equals("BLUE") || key.equals("RED") || key.equals("PINK")
                || key.equals("ORANGE") || key.equals("GREEN")) {
            String character = key.equals("BLUE") ? "Defect"
                    : key.equals("RED") ? "Ironclad"
                    : key.equals("PINK") ? "Necrobinder"
                    : key.equals("ORANGE") ? "Regent" : "Silent";
            addCardsForCharacter(character, 3);
            returnToMap();
            return;
        }
        if (key.equals("EQUALITY")) {
            addCatalogRelic("prismatic-gem");
            returnToMap();
            return;
        }
        if (key.equals("TRUDGE_ON")) {
            player.takeDamage(11);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            pendingRemoveCount = 1;
            removeCardCost = 0;
            removeAddCard = null;
            removeReturnState = Constants.STATE_MAP;
            forgeScroll = 0;
            forgeCursor = 0;
            state = Constants.STATE_REMOVE_CARD;
            return;
        }
        if (key.equals("BIG_MUSHROOM") || key.equals("FRAGRANT_MUSHROOM")) {
            addCatalogRelic(key.equals("BIG_MUSHROOM") ? "big-mushroom" : "fragrant-mushroom");
            returnToMap();
            return;
        }
        if (key.equals("OFFER_TRIBUTE")) {
            if (player.gold < 125) { flash("金币不足"); returnToMap(); return; }
            player.gold -= 125;
            openEventRelicPick();
            return;
        }
        if (key.equals("REACH_INTO_THE_FLESH")) {
            pendingRemoveCount = 2;
            removeCardCost = 0;
            removeAddCard = ContentCatalog.cardById("spore-mind-curse");
            removeReturnState = Constants.STATE_MAP;
            forgeScroll = 0;
            forgeCursor = 0;
            state = Constants.STATE_REMOVE_CARD;
            return;
        }
        if (key.equals("GIVE_100_GOLD") || key.equals("GIVE_A_POTION") || key.equals("GIVE_A_RELIC")) {
            if (key.equals("GIVE_100_GOLD")) {
                if (player.gold < 100) { flash("金币不足"); returnToMap(); return; }
                player.gold -= 100;
            } else if (key.equals("GIVE_A_POTION")) {
                if (player.potions.size() == 0) { flash("没有可交出的药水"); returnToMap(); return; }
                player.removePotion(player.potions.size() - 1);
            } else {
                if (player.relics.size() == 0) { flash("没有可交出的遗物"); returnToMap(); return; }
                player.relics.removeElementAt(player.relics.size() - 1);
            }
            openEventRelicPick();
            return;
        }
        if (key.equals("ENJOY_YOUR_TEA")) {
            addCatalogRelic("royal-poison");
            player.hp = player.maxHp;
            returnToMap();
            return;
        }
        if (key.equals("PICK_A_FIGHT")) {
            player.takeDamage(11);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            openEventRelicPick();
            return;
        }
        if (key.equals("DRINK")) {
            player.heal(RNG.range(5, 15));
            returnToMap();
            return;
        }
        if (key.equals("REACH_IN")) {
            addCatalogCard("writhe-curse");
            openEventRelicPick();
            return;
        }
        if (key.equals("FIRST_CHEST")) {
            player.gainGold(60);
            returnToMap();
            return;
        }
        if (key.equals("SECOND_CHEST")) {
            player.gainGold(333);
            addCatalogCard("greed-curse");
            returnToMap();
            return;
        }
        if (key.equals("WONGOS_BARGAIN_BIN") || key.equals("WONGOS_FEATURED_ITEM")) {
            int price = key.equals("WONGOS_BARGAIN_BIN") ? 100 : 200;
            if (player.gold < price) { flash("金币不足"); returnToMap(); return; }
            player.gold -= price;
            openEventRelicPick();
            return;
        }
        if (key.equals("LEAVE")) {
            downgradeRandomCards(1);
            returnToMap();
            return;
        }
        if (key.equals("WONGOS_MYSTERY_BOX")) {
            if (player.gold < 300) { flash("金币不足"); returnToMap(); return; }
            player.gold -= 300;
            addCatalogRelic("wongos-mystery-ticket");
            returnToMap();
            return;
        }
        if (key.equals("BIRD") || key.equals("TORUS")) {
            transformStarterCard(key.equals("BIRD") ? "peck-event" : "toric-toughness-event");
            returnToMap();
            return;
        }
        if (key.equals("SMASH")) {
            player.heal(amount);
            flash("生命 +" + amount);
            returnToMap();
            return;
        }
        if (key.equals("GRAB_POTIONS") || key.equals("RANSACK") || key.equals("BOTTLE")) {
            int count = key.equals("GRAB_POTIONS") ? amount : 1;
            if (count <= 1 && key.equals("GRAB_POTIONS")) count = 3;
            int added = 0;
            for (int i = 0; i < count && player.potions.size() < player.maxPotionSlots(); i++) {
                if (player.addPotion(Potion.roll())) added++;
            }
            flash("获得 " + added + " 瓶药水");
            returnToMap();
            return;
        }
        if (key.equals("RIP") || key.equals("SLOWLY_FIND_AN_EXIT")) {
            int loss = amount;
            player.takeDamage(loss);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            if (key.equals("RIP")) {
                beginEventCardReward(3);
            } else {
                returnToMap();
            }
            return;
        }
        if (key.equals("SHARE_KNOWLEDGE")) {
            // The site event explicitly offers one of five random cards.
            beginEventCardReward(5);
            return;
        }
        if (key.equals("RANDOM") || key.equals("TAKE_SOME_TIME")) {
            relicOffers = Relic.rollSet(3, player.relics);
            relicPickIsBossReward = false;
            menuCursor = 0;
            state = Constants.STATE_RELIC_PICK;
            return;
        }

        // Enchantments are persistent card modifiers, so these site choices
        // open a real deck picker instead of silently returning to the map.
        if (key.equals("ENTER_YOUR_HOLE")) {
            beginEnchantmentPick(Enchantment.PERFECT_FIT, 1, -1, 1);
            return;
        }
        if (key.equals("PLANT")) {
            beginEnchantmentPick(Enchantment.SOWN, 1, -1, 1);
            return;
        }
        if (key.equals("READ_ENTIRE_BOOK")) {
            beginEnchantmentPick(Enchantment.SWIFT, 2, Card.TYPE_POWER, 1);
            return;
        }
        if (key.equals("READ_PASSAGE")) {
            beginEnchantmentPick(Enchantment.NIMBLE, 2, Card.TYPE_SKILL, 1);
            return;
        }
        if (key.equals("READ_THE_BACK")) {
            beginEnchantmentPick(Enchantment.SHARP, 2, Card.TYPE_ATTACK, 1);
            return;
        }
        if (key.equals("PUSH")) {
            player.takeDamage(6);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            beginEnchantmentPick(Enchantment.VIGOROUS, 8, Card.TYPE_ATTACK, 1);
            return;
        }
        if (key.equals("APPROACH")) {
            beginEnchantmentPick(Enchantment.CORRUPTED, 1, Card.TYPE_ATTACK, 1);
            return;
        }
        if (key.equals("OBSERVE") && eventId.equals("spiraling-whirlpool")) {
            beginEnchantmentPick(Enchantment.SPIRAL, 1, -1, 1);
            return;
        }
        if (key.equals("SNAKE")) {
            beginEnchantmentPick(Enchantment.SLITHER, 1, -1, 1);
            return;
        }
        if (key.equals("PRICKLY_SPONGE") || key.equals("TENTACLE_QUILL")) {
            int price = amount;
            if (player.gold < price) { flash("金币不足"); returnToMap(); return; }
            player.gold -= price;
            int count = key.equals("PRICKLY_SPONGE") ? 2 : 1;
            beginEnchantmentPick(Enchantment.STEADY, 1, -1, count);
            return;
        }
        if (key.equals("LIFT")) {
            if (player.potions.size() > 0) player.removePotion(0);
            player.maxHp += 10;
            player.heal(10);
            flash("最大生命 +10");
            returnToMap();
            return;
        }
        if (key.equals("BLOODY_INK")) {
            player.maxHp += 6;
            player.heal(6);
            flash("最大生命 +6");
            returnToMap();
            return;
        }
        if (key.equals("RESIST")) {
            removeCardCost = 0;
            pendingRemoveCount = 2;
            removeAddCard = Card.makeCurseNormality();
            removeReturnState = Constants.STATE_MAP;
            forgeScroll = 0;
            forgeCursor = 0;
            state = Constants.STATE_REMOVE_CARD;
            return;
        }
        if (key.equals("DARK")) {
            pendingRemoveCount = 1;
            removeCardCost = 0;
            removeAddCard = null;
            removeReturnState = Constants.STATE_MAP;
            forgeScroll = 0;
            forgeCursor = 0;
            state = Constants.STATE_REMOVE_CARD;
            return;
        }
        if (key.equals("BATHE")) {
            pendingRemoveCount = 1;
            removeCardCost = 0;
            removeAddCard = Card.makeCurseGuilty();
            removeReturnState = Constants.STATE_MAP;
            forgeScroll = 0;
            forgeCursor = 0;
            state = Constants.STATE_REMOVE_CARD;
            return;
        }
        if (key.equals("LIGHT")) {
            upgradeFirstCard();
            upgradeFirstCard();
            flash("两张牌已升级");
            returnToMap();
            return;
        }

        if (key.indexOf("FIGHT") >= 0 || key.indexOf("COMBAT") >= 0 || key.indexOf("BATTLE") >= 0) {
            flash("遭遇战斗");
            startCombatForNode(MapNode.T_COMBAT);
            return;
        }
        if (key.indexOf("REMOVE") >= 0 || key.indexOf("PURGE") >= 0 || text.indexOf("移除") >= 0) {
            pendingRemoveCount = 1;
            removeCardCost = 0;
            removeAddCard = null;
            removeReturnState = Constants.STATE_MAP;
            forgeScroll = 0;
            forgeCursor = 0;
            state = Constants.STATE_REMOVE_CARD;
            return;
        }
        if (key.indexOf("RELIC") >= 0 || key.indexOf("ARTIFACT") >= 0 || text.indexOf("遗物") >= 0) {
            relicOffers = Relic.rollSet(3, player.relics);
            relicPickIsBossReward = false;
            menuCursor = 0;
            state = Constants.STATE_RELIC_PICK;
            return;
        }
        if (key.indexOf("POTION") >= 0 || text.indexOf("药水") >= 0) {
            Potion potion = Potion.roll();
            if (player.addPotion(potion)) flash("获得 " + potion.name);
            else flash("药水栏已满");
            returnToMap();
            return;
        }
        if (key.indexOf("UPGRADE") >= 0 || key.indexOf("IMPROV") >= 0 || text.indexOf("升级") >= 0) {
            flash(upgradeFirstCard() ? "一张卡牌已升级" : "没有可升级的卡牌");
            returnToMap();
            return;
        }
        if (key.indexOf("MAX_HP") >= 0 || key.indexOf("MAXHEALTH") >= 0 || text.indexOf("最大生命") >= 0) {
            player.maxHp += amount;
            player.heal(amount);
            flash("最大生命 +" + amount);
            returnToMap();
            return;
        }
        if (key.indexOf("HEAL") >= 0 || key.indexOf("RESTORE") >= 0 || text.indexOf("恢复") >= 0 || text.indexOf("治疗") >= 0) {
            player.heal(amount);
            flash("生命 +" + amount);
            returnToMap();
            return;
        }
        if (key.indexOf("GOLD") >= 0 || key.indexOf("COIN") >= 0 || key.indexOf("PRIZE") >= 0 || text.indexOf("金币") >= 0) {
            int gold = amount;
            if (player.hasRelic(Relic.R_SOUL_BELL)) gold *= 2;
            player.gainGold(gold);
            flash("金币 +" + gold);
            returnToMap();
            return;
        }
        // A large portion of StS2 events ask the player to choose a card.
        if (key.indexOf("CARD") >= 0 || key.indexOf("PICK") >= 0 || key.indexOf("TAKE") >= 0 ||
                key.indexOf("CHOOSE") >= 0 || key.indexOf("SHARE") >= 0 || text.indexOf("卡牌") >= 0) {
            pickOffers = new Card[3];
            for (int i = 0; i < pickOffers.length; i++) pickOffers[i] = rollCardReward();
            menuCursor = 0;
            state = Constants.STATE_CARD_PICK;
            return;
        }
        if (key.equals("EAT") || key.indexOf("FEED") >= 0) {
            player.maxHp += amount;
            player.heal(amount);
            flash("最大生命 +" + amount);
            returnToMap();
            return;
        }
        if (key.indexOf("RIP") >= 0 || key.indexOf("SACRIF") >= 0 || text.indexOf("失去") >= 0 || text.indexOf("损失") >= 0) {
            player.takeDamage(amount);
            if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
            flash("生命 -" + amount);
            returnToMap();
            return;
        }
        flash("已选择: " + title);
        returnToMap();
    }

    private void addCatalogCard(String id) {
        Card c = ContentCatalog.cardById(id);
        if (c != null) player.addCardToDeck(c);
    }

    private void addCatalogCardFromType(int type) {
        Card c = ContentCatalog.randomCardOfType(type);
        if (c != null) player.addCardToDeck(c);
    }

    private void addCardsForCharacter(String character, int count) {
        for (int i = 0; i < count; i++) {
            Card c = ContentCatalog.randomCardForCharacter(character);
            if (c != null) player.addCardToDeck(c);
        }
    }

    private void upgradeRandomCards(int count) {
        for (int i = 0; i < count; i++) player.upgradeRandomDeckCard();
    }

    private boolean transformStarterCard(String targetId) {
        for (int i = 0; i < player.deck.size(); i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (c != null && "Basic".equals(c.catalogRarity))
                return player.transformDeckIndexTo(i, targetId, false);
        }
        return player.deck.size() > 0 && player.transformDeckIndexTo(0, targetId, false);
    }

    private void addCatalogRelic(String id) {
        for (int i = 0; i < ContentCatalog.relicCount(); i++) {
            Relic r = ContentCatalog.relicAt(i);
            if (r != null && id.equals(r.catalogId)) {
                if (player.hasCatalogRelic(id)) return;
                if (r.catalogPickupEnchantmentId != null) {
                    player.addRelic(r, false);
                    if (r.catalogPickupEnchantmentAllStrikes || r.catalogPickupEnchantmentAllDefends) {
                        applyAllDeckEnchantment(r.catalogPickupEnchantmentId,
                                r.catalogPickupEnchantmentLevel,
                                r.catalogPickupEnchantmentAllStrikes,
                                r.catalogPickupEnchantmentAllDefends);
                    } else if (r.catalogPickupEnchantmentRandom
                            || r.catalogPickupEnchantmentType == -1) {
                        applyRandomDeckEnchantment(r.catalogPickupEnchantmentId,
                                r.catalogPickupEnchantmentLevel,
                                r.catalogPickupEnchantmentCount);
                    } else {
                        pendingRelicEnchantment = true;
                        beginEnchantmentPick(r.catalogPickupEnchantmentId,
                                r.catalogPickupEnchantmentLevel,
                                r.catalogPickupEnchantmentType,
                                r.catalogPickupEnchantmentCount,
                                Constants.STATE_MAP);
                    }
                } else {
                    player.addRelic(r);
                }
                return;
            }
        }
    }

    private void applyAllDeckEnchantment(String id, int level,
                                          boolean strikes, boolean defends) {
        for (int i = 0; i < player.deck.size(); i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (c == null || c.unplayable || c.enchantmentId != null) continue;
            boolean match = (strikes && c.type == Card.TYPE_ATTACK
                    && c.catalogId != null && c.catalogId.indexOf("strike") >= 0)
                    || (defends && c.type == Card.TYPE_SKILL
                    && c.catalogId != null && c.catalogId.indexOf("defend") >= 0);
            if (match) Enchantment.apply(c, id, level);
        }
    }

    private void addEventPotions(int count) {
        for (int i = 0; i < count && player.potions.size() < player.maxPotionSlots(); i++) {
            player.addPotion(Potion.roll());
        }
    }

    private void openEventRelicPick() {
        relicOffers = Relic.rollSet(3, player.relics);
        relicPickIsBossReward = false;
        menuCursor = 0;
        state = Constants.STATE_RELIC_PICK;
    }

    private void transformRandomDeckCard() {
        if (player.deck.size() == 0) return;
        int at = RNG.nextInt(player.deck.size());
        Card old = (Card) player.deck.elementAt(at);
        Card replacement = ContentCatalog.randomCardOfType(old.type);
        if (replacement == null) replacement = CardLibrary.rollRewardForChar(player.charId);
        if (replacement != null) player.deck.setElementAt(replacement, at);
    }

    private void downgradeRandomCards(int count) {
        for (int n = 0; n < count; n++) {
            Vector upgraded = new Vector();
            for (int i = 0; i < player.deck.size(); i++) {
                if (((Card) player.deck.elementAt(i)).upgraded) upgraded.addElement(new Integer(i));
            }
            if (upgraded.size() == 0) return;
            int pick = ((Integer) upgraded.elementAt(RNG.nextInt(upgraded.size()))).intValue();
            Card old = (Card) player.deck.elementAt(pick);
            Card base = old.catalogId == null ? null : ContentCatalog.cardById(old.catalogId);
            if (base != null) {
                base.enchantmentId = old.enchantmentId;
                base.enchantmentLevel = old.enchantmentLevel;
                player.deck.setElementAt(base, pick);
            } else {
                old.upgraded = false;
            }
        }
    }

    /** Opens the site-sized card picker for an event reward. */
    private void beginEventCardReward(int count) {
        int n = count < 1 ? 1 : count;
        if (n > 5) n = 5;
        pickOffers = new Card[n];
        for (int i = 0; i < n; i++) pickOffers[i] = rollCardReward();
        menuCursor = 0;
        state = Constants.STATE_CARD_PICK;
    }

    private int firstEventNumber(String text) {
        if (text == null) return 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch >= '0' && ch <= '9') {
                int value = 0;
                while (i < text.length() && text.charAt(i) >= '0' && text.charAt(i) <= '9') {
                    value = value * 10 + (text.charAt(i) - '0');
                    i++;
                }
                return value;
            }
        }
        return 0;
    }

    private void resolveEvent(int choice) {
        if (activeEvent != null) {
            resolveCatalogEvent(choice);
            return;
        }
        if ("祭坛献祭".equals(eventPrompt)) {
            if (choice == 0) {
                player.takeDamage(8);
                if (player.isDead()) {
                    state = Constants.STATE_GAME_OVER;
                    return;
                }
                int g = 25;
                if (player.hasRelic(Relic.R_SOUL_BELL)) g *= 2;
                player.gainGold(g);
                flash("-8 生命  +" + g + " 金币");
            } else {
                flash("离开");
            }
        } else if ("神秘工匠".equals(eventPrompt)) {
            if (choice == 0) {
                if (player.gold >= 20) {
                    player.gold -= 20;
                    player.heal(15);
                    flash("+15 生命");
                } else {
                    flash("金币不足");
                }
            } else {
                flash("离开");
            }
        } else if ("蓝色火焰".equals(eventPrompt)) {
            if (choice == 0) {
                if (countUpgradeable() == 0) {
                    flash("没有可升级的卡");
                    returnToMap();
                } else {
                    forgeScroll = 0;
                    forgeCursor = 0;
                    state = Constants.STATE_FORGE;
                }
                return;
            } else {
                player.gainGold(12);
                flash("+12 金币");
            }
        } else if ("大鱼".equals(eventPrompt)) {
            if (choice == 0) {
                player.maxHp += 5;
                player.heal(5);
                flash("+5 最大生命");
            } else if (choice == 1) {
                player.takeDamage(5);
                if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
                player.gainGold(30);
                flash("-5 生命 +30 金币");
            } else {
                flash("离开");
            }
        } else if ("竞技场".equals(eventPrompt)) {
            if (choice == 0) {
                int dmg = player.maxHp * 30 / 100;
                player.takeDamage(dmg);
                if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
                player.maxHp += 3;
                player.heal(3);
                flash("-" + dmg + " 生命 +3 最大");
            } else {
                player.gainGold(12);
                flash("+12 金币");
            }
        } else if ("活墙".equals(eventPrompt)) {
            if (choice == 0) {
                player.addCardToDeck(Card.rollCurse());
                flash("获得一张诅咒");
            } else if (choice == 1) {
                if (countUpgradeable() == 0) {
                    flash("没有可升级的卡");
                } else {
                    forgeScroll = 0;
                    forgeCursor = 0;
                    state = Constants.STATE_FORGE;
                    return;
                }
            } else {
                player.gainGold(25);
                flash("+25 金币");
            }
        } else if ("心智花开".equals(eventPrompt)) {
            if (choice == 0) {
                int dmg = player.hp * 20 / 100;
                player.takeDamage(dmg);
                if (player.isDead()) { state = Constants.STATE_GAME_OVER; return; }
                relicOffers = Relic.rollSet(3, player.relics);
                relicPickIsBossReward = false;
                menuCursor = 0;
                state = Constants.STATE_RELIC_PICK;
                return;
            } else if (choice == 1) {
                player.strength += 2;
                player.weak += 1;
                flash("+2 力量 永久虚弱 1 (忽略)");
                player.weak = 0; // simplification: weakness is per-combat; strength persists
            } else {
                flash("离开");
            }
        }
        returnToMap();
    }

    // =====================================================================
    //   TREASURE — instant reward screen
    // =====================================================================
    private void paintTreasure(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        g.setFont(F_BIG);
        g.setColor(Palette.TEXT_GOLD);
        g.drawString("宝箱", w/2, h/2 - 30, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_SMALL);
        g.setColor(Palette.TEXT);
        g.drawString(lastMessage != null ? lastMessage : "获得战利品", w/2, h/2 + 4, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("确认: 继续", w/2, h - 22, Graphics.TOP | Graphics.HCENTER);
    }

    // =====================================================================
    //   BOSS WIN — run complete
    // =====================================================================
    private void paintBossWin(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        int cy = h / 2 - 30;
        boolean finalAct = (bossesKilled >= Constants.ACTS);
        g.setFont(F_BIG);
        g.setColor(Palette.HP_FILL);
        g.drawString(finalAct ? "登顶!" : "幕间", w/2, cy - 18, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_SMALL);
        g.setColor(Palette.TEXT);
        StringBuffer s = new StringBuffer("击败");
        s.append(bossesKilled == 1 ? "仪式巨兽" : (bossesKilled == 2 ? "伪女王" : "饕餮"));
        s.append(", 塔阶 ").append(floor).append(" 层");
        g.drawString(s.toString(), w/2, cy + 12, Graphics.TOP | Graphics.HCENTER);

        g.setFont(F_SMALL);
        g.setColor(Palette.TEXT_GOLD);
        g.drawString("5: 进入下一幕", w/2, cy + 44, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("生命将完全恢复", w/2, cy + 62, Graphics.TOP | Graphics.HCENTER);
        g.drawString("*: 重新开始", w/2, h - 22, Graphics.TOP | Graphics.HCENTER);
    }

    /** Upgrade the first non-upgraded card in the player's deck. Returns true if upgraded. */
    private boolean upgradeFirstCard() {
        for (int i = 0; i < player.deck.size(); i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (!c.upgraded) {
                c.upgrade();
                return true;
            }
        }
        return false;
    }

    // =====================================================================
    //   FORGE — pick a card to upgrade at the campfire
    // =====================================================================
    private void paintForge(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        g.setFont(F_BIG);
        g.setColor(Palette.ENERGY);
        g.drawString("锻造", w/2, 6, Graphics.TOP | Graphics.HCENTER);

        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("选择要升级的卡牌", w/2, 30, Graphics.TOP | Graphics.HCENTER);

        // List the deck's upgradable cards
        int deckN = player.deck.size();
        int visible = 5;
        int y0 = 46;
        int rowH = 32;
        int padX = 6;

        // Compute scroll bounds
        int total = 0;
        for (int i = 0; i < deckN; i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (!c.upgraded) total++;
        }
        int maxScroll = total > visible ? total - visible : 0;
        if (forgeScroll > maxScroll) forgeScroll = maxScroll;
        if (forgeScroll < 0) forgeScroll = 0;

        int drawIdx = -1;
        for (int i = 0; i < deckN; i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (c.upgraded) continue;
            drawIdx++;
            if (drawIdx < forgeScroll) continue;
            if (drawIdx >= forgeScroll + visible) break;
            int rowPos = drawIdx - forgeScroll;
            int cx = padX;
            int cy = y0 + rowPos * rowH;
            int cw = w - padX * 2;
            int ch = rowH - 4;
            boolean sel = (drawIdx == forgeCursor);
            paintCardRow(g, c, cx, cy, cw, ch, sel, true);
        }

        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("上下选牌 · * 升级对照 · 5 升级 · # 返回", w/2, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void handleForgeKey(int ga, int keyCode) {
        int total = countUpgradeable();
        if (total == 0) {
            state = Constants.STATE_CAMPFIRE;
            return;
        }
        if (ga == UP) {
            forgeCursor = (forgeCursor + (total - 1)) % total;
            if (forgeCursor < forgeScroll) forgeScroll = forgeCursor;
        } else if (ga == DOWN) {
            forgeCursor = (forgeCursor + 1) % total;
            if (forgeCursor >= forgeScroll + 5) forgeScroll = forgeCursor - 4;
        } else if (keyCode == '#') {
            state = Constants.STATE_CAMPFIRE;
            return;
        } else if (ga == FIRE || keyCode == '5') {
            // Find the forgeCursor-th upgradable card and upgrade it
            int n = -1;
            for (int i = 0; i < player.deck.size(); i++) {
                Card c = (Card) player.deck.elementAt(i);
                if (c.upgraded) continue;
                n++;
                if (n == forgeCursor) {
                    c.upgrade();
                    flash(c.name + " 已升级");
                    break;
                }
            }
            returnToMap();
        }
    }

    // =====================================================================
    //   CARD PICK — post-combat reward screen
    // =====================================================================
    private void paintCardPick(Graphics g) {
        paintCardPickLandscape(g);
        return;
    }

    private void paintCardPickLandscape(Graphics g) {
        if(cardPickMode==2) {paintClonePick(g);return;}
        if(cardPickMode==1) {paintTransformPick(g);return;}
        if(pickOffers==null) {pickOffers=new Card[3];for(int i=0;i<3;i++)pickOffers[i]=rollCardReward();}
        paintOfferCards(g,potionCardPick?"药水选牌 · 本回合免能量":"选择奖励卡","方向选牌 · 5 拿取 · * 详情 · # 跳过",false);
    }

    private void paintOfferCards(Graphics g,String title,String hint,boolean multi) {
        int w=getWidth(),h=getHeight(),n=pickOffers==null?0:pickOffers.length;
        g.setColor(0x111A20);g.fillRect(0,0,w,39);
        g.setFont(F_SMALL);g.setColor(CardView.GOLD);g.drawString(title,w/2,3,Graphics.TOP|Graphics.HCENTER);
        g.setFont(F_TINY);g.setColor(CardView.INK);g.drawString(hint,w/2,24,Graphics.TOP|Graphics.HCENTER);
        if(n==0)return;
        int visible=Math.min(cardPickMode==0?3:5,n);
        int start=Math.max(0,Math.min(n-visible,menuCursor-visible/2));
        // Preserve the existing five-card numeric page in transform/clone menus.
        if(cardPickMode!=0) {start=transformPickScroll;start=Math.max(0,Math.min(n-visible,start));}
        int cw=(w-12-(visible-1)*5)/visible;
        for(int i=0;i<visible;i++) {
            int idx=start+i;Card c=pickOffers[idx];
            boolean selected=multi && transformPickSelected!=null && transformPickSelected[idx];
            paintCard(g,c,6+i*(cw+5),43,cw,111,idx==menuCursor || selected,true);
            if(selected) {g.setColor(CardView.GOLD);g.fillRect(8+i*(cw+5),148,cw-4,4);}
        }
        Card c=pickOffers[Math.max(0,Math.min(n-1,menuCursor))];
        Presentation.panel(g,6,160,w-12,h-180,true);
        g.setFont(F_SMALL);g.setColor(c.upgraded?0xA6E8B3:CardView.GOLD);
        g.drawString(CardView.fit((menuCursor+1)+"/"+n+"  "+c.name,w-24,F_SMALL),12,163,Graphics.TOP|Graphics.LEFT);
        Vector lines=CardView.wrap(c.description(),w-24);
        int count=Math.max(1,(h-201)/CardView.lineHeight());
        g.setColor(CardView.INK);CardView.lines(g,lines,0,count,12,183);
        g.setFont(F_TINY);g.setColor(CardView.GOLD);
        g.drawString(multi?"已选 "+transformPickSelectedCount()+" · 数字键切换 · * 全文":"* 阅读完整效果",w/2,h-F_TINY.getHeight()-1,Graphics.TOP|Graphics.HCENTER);
    }

    private void paintClonePick(Graphics g) {
        paintOfferCards(g,"复制附魔牌","方向选牌 · 5 复制 · * 详情 · # 取消",false);
    }

    private void beginClonePick() {
        int n = 0;
        for (int i = 0; i < player.deck.size(); i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (c != null && c.enchantClone) n++;
        }
        if (n == 0) {
            returnToMap();
            return;
        }
        pickOffers = new Card[n];
        int at = 0;
        for (int i = 0; i < player.deck.size(); i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (c != null && c.enchantClone) pickOffers[at++] = c;
        }
        cardPickMode = 2;
        transformPickScroll = 0;
        menuCursor = 0;
        state = Constants.STATE_CARD_PICK;
    }

    private void finishClonePick(boolean cancel) {
        if (!cancel && pickOffers != null && menuCursor >= 0
                && menuCursor < pickOffers.length) {
            Card source = pickOffers[menuCursor];
            if (source != null) {
                player.addCardToDeck(source.copy());
                flash("已复制 " + source.name);
            }
        }
        pickOffers = null;
        transformPickScroll = 0;
        cardPickMode = 0;
        returnToMap();
    }

    /** Select one or more cards from the hand for a Transform card. */
    private void paintTransformPick(Graphics g) {
        paintOfferCards(g,"选择变形卡牌","方向选牌 · 数字键标记 · 5 确认",true);
    }

    private int transformPickSelectedCount() {
        int n = 0;
        if (transformPickSelected != null) {
            for (int i = 0; i < transformPickSelected.length; i++)
                if (transformPickSelected[i]) n++;
        }
        return n;
    }

    private void beginTransformPick() {
        boolean fromDraw = player.pendingTransformFromDraw;
        Vector source = fromDraw ? player.drawPile : player.hand;
        int n = source.size();
        if (n <= 0 || player.pendingTransformCount == 0) return;
        pickOffers = new Card[n];
        for (int i = 0; i < n; i++) pickOffers[i] = (Card) source.elementAt(i);
        transformPickSelected = new boolean[n];
        transformPickCount = player.pendingTransformCount;
        transformPickFromDraw = fromDraw;
        transformPickFromDeck = false;
        transformPickScroll = 0;
        transformPickTargetId = player.pendingTransformTargetId;
        transformPickTargetUpgraded = player.pendingTransformTargetUpgraded;
        transformPickReturnState = Constants.STATE_COMBAT;
        player.pendingTransformCount = 0;
        player.pendingTransformTargetId = null;
        player.pendingTransformTargetUpgraded = false;
        player.pendingTransformFromDraw = false;
        cardPickMode = 1;
        menuCursor = 0;
        state = Constants.STATE_CARD_PICK;
    }

    /** Open the landscape card picker for cards in the persistent deck. */
    private void beginAncientDeckPick(int action, int count) {
        if (player.deck.size() == 0 || count <= 0) {
            finishAncientPickupAction();
            return;
        }
        pickOffers = new Card[player.deck.size()];
        for (int i = 0; i < pickOffers.length; i++) pickOffers[i] = (Card) player.deck.elementAt(i);
        transformPickSelected = new boolean[pickOffers.length];
        transformPickCount = count;
        transformPickFromDraw = false;
        transformPickFromDeck = true;
        transformPickScroll = 0;
        transformPickTargetId = null;
        transformPickTargetUpgraded = action == 2;
        transformPickReturnState = Constants.STATE_BOSS_WIN;
        cardPickMode = 1;
        menuCursor = 0;
        state = Constants.STATE_CARD_PICK;
    }

    private void finishTransformPick(boolean cancel) {
        if (!cancel && ancientPickupPendingAction != 0
                && transformPickSelectedCount() < transformPickCount) {
            flash("请一次选择 " + transformPickCount + " 张牌");
            return;
        }
        if (!cancel) {
            if (transformPickSelectedCount() == 0 && transformPickSelected != null
                    && menuCursor < transformPickSelected.length)
                transformPickSelected[menuCursor] = true;
            // Apply from the end so the original hand/deck indices remain stable.
            if (transformPickSelected != null) {
                int applied = 0;
                for (int i = transformPickSelected.length - 1; i >= 0; i--) {
                    if (transformPickSelected[i] && (transformPickCount <= 0 || applied < transformPickCount)) {
                        if (transformPickFromDeck) {
                            if (transformPickTargetUpgraded && transformPickTargetId == null)
                                player.upgradeDeckIndex(i);
                            else
                                player.transformDeckIndex(i, transformPickTargetUpgraded);
                        } else if (transformPickFromDraw)
                            player.transformDrawIndex(i, transformPickTargetId, transformPickTargetUpgraded);
                        else
                            player.transformHandIndex(i, transformPickTargetId, transformPickTargetUpgraded);
                        applied++;
                    }
                }
            }
        }
        pickOffers = null;
        transformPickSelected = null;
        transformPickCount = 0;
        transformPickTargetId = null;
        transformPickTargetUpgraded = false;
        transformPickFromDraw = false;
        transformPickFromDeck = false;
        transformPickScroll = 0;
        cardPickMode = 0;
        if (ancientPickupPendingAction != 0) {
            finishAncientPickupAction();
            return;
        }
        state = transformPickReturnState;
    }

    private void finishAncientPickupAction() {
        ancientPickupPendingAction = 0;
        relicPickIsBossReward = false;
        ancientPick = false;
        activeAncient = null;
        relicOffers = null;
        state = ancientPickupReturnState;
    }

    private void finishCardReward() {
        pickOffers = null;
        if (potionCardPick) {
            potionCardPick = false;
            state = potionReturnState;
            return;
        }
        if (rewardAfterCardRelic) {
            rewardAfterCardRelic = false;
            int extra = 0;
            for (int i = 0; i < player.relics.size(); i++) {
                Relic r = (Relic) player.relics.elementAt(i);
                if (r.catalogOnly) extra += r.catalogEliteRelicReward;
            }
            relicOffers = Relic.rollSet(3 + extra, player.relics);
            relicPickIsBossReward = false;
            menuCursor = 0;
            state = Constants.STATE_RELIC_PICK;
        } else {
            returnToMap();
        }
    }

    private void continueAfterCombatRemoval() {
        int reward = pendingCombatReward;
        boolean elite = pendingCombatRewardElite;
        pendingCombatReward = -1;
        pendingCombatRewardElite = false;
        pendingRemoveCount = 0;
        if (reward == 2) {
            state = Constants.STATE_VICTORY;
        } else if (reward == 1) {
            beginAncientReward();
            relicPickIsBossReward = true;
            menuCursor = 0;
            state = Constants.STATE_RELIC_PICK;
        } else {
            beginCombatCardReward(elite);
        }
    }

    private void handleCardPickKey(int ga, int keyCode) {
        if (cardPickMode == 2) {
            int n = pickOffers == null ? 0 : pickOffers.length;
            if (n == 0) { finishClonePick(true); return; }
            if (ga == LEFT || ga == UP) menuCursor = (menuCursor + n - 1) % n;
            else if (ga == RIGHT || ga == DOWN) menuCursor = (menuCursor + 1) % n;
            if (menuCursor < transformPickScroll) transformPickScroll = menuCursor;
            if (menuCursor >= transformPickScroll + 5) transformPickScroll = menuCursor - 4;
            if (keyCode == '#') finishClonePick(true);
            else if (ga == FIRE || keyCode == '5') finishClonePick(false);
            else if (keyCode >= '1' && keyCode <= '9') {
                int idx = keyCode - '1' + transformPickScroll;
                if (idx >= 0 && idx < n) {
                    menuCursor = idx;
                    finishClonePick(false);
                }
            }
            return;
        }
        if (cardPickMode == 1) {
            int n = pickOffers == null ? 0 : pickOffers.length;
            if (n == 0) { finishTransformPick(true); return; }
            if (ga == LEFT || ga == UP) menuCursor = (menuCursor + n - 1) % n;
            else if (ga == RIGHT || ga == DOWN) menuCursor = (menuCursor + 1) % n;
            {
                int visible = n < 5 ? n : 5;
                if (menuCursor < transformPickScroll) transformPickScroll = menuCursor;
                if (menuCursor >= transformPickScroll + visible) transformPickScroll = menuCursor - visible + 1;
            }
            if (keyCode == '#') finishTransformPick(true);
            else if (ga == FIRE || keyCode == '5') finishTransformPick(false);
            else if (keyCode >= '1' && keyCode <= '9') {
                int idx = keyCode - '1';
                if (transformPickFromDeck) idx += transformPickScroll;
                if (idx < n) {
                    if (transformPickCount > 0 && transformPickSelectedCount() >= transformPickCount
                            && !transformPickSelected[idx]) return;
                    transformPickSelected[idx] = !transformPickSelected[idx];
                    menuCursor = idx;
                    if (transformPickCount == 1) finishTransformPick(false);
                }
            }
            return;
        }
        if (pickOffers == null) {
            pickOffers = new Card[3];
            for (int i = 0; i < 3; i++) pickOffers[i] = rollCardReward();
        }
        int n = pickOffers.length;
        if (ga == UP || ga == LEFT) menuCursor = (menuCursor + (n - 1)) % n;
        else if (ga == DOWN || ga == RIGHT) menuCursor = (menuCursor + 1) % n;
        else if (ga == FIRE || keyCode == '5') {
            Card c = pickOffers[menuCursor];
            if (c != null) {
                acceptPickedCard(c);
            }
            finishCardReward();
        } else if (keyCode == '#' || keyCode == '0') {
            finishCardReward();
        } else if (keyCode >= '1' && keyCode <= '5') {
            int idx = keyCode - '1';
            if (idx < n) {
                Card c = pickOffers[idx];
                if (c != null) {
                    acceptPickedCard(c);
                }
                finishCardReward();
            }
        }
    }

    /** Compact card row used by Forge / CardPick screens. */
    private void paintCardRow(Graphics g, Card c, int x, int y, int w, int h, boolean sel, boolean playable) {
        CardView.row(g,c,x,y,w,h,sel,playable);
    }

    public synchronized void keyPressed(int keyCode) {
        int ga = getGameAction(keyCode);
        if(combat!=null && combat.vfx.busy() && (state==Constants.STATE_COMBAT || state==Constants.STATE_POTION))return;
        if(handleCardInspector(ga,keyCode))return;

        switch (state) {
            case Constants.STATE_TITLE:
                if (ga == LEFT) titleMenuCursor--;
                else if (ga == RIGHT) titleMenuCursor++;
                else if (ga == FIRE || keyCode == '5') {
                    int cur = titleMenuCursor % 6;
                    if (cur < 0) cur += 6;
                    if (cur == 0) { state = Constants.STATE_CHAR_SELECT; menuCursor = 0; }
                    else if (cur == 1) { state = Constants.STATE_HELP; }
                    else if (cur == 2) { state = Constants.STATE_ABOUT; }
                    else if (cur == 3) { state = Constants.STATE_ANCIENTS; ancientCursor = 0; ancientVisitCursor = 0; }
                    else if (cur == 4) { state = Constants.STATE_TIMELINE; timelineCursor = 0; }
                    else { /* exit */ flash("\u611f\u8c22\u6e38\u73a9!"); }
                }
                return;
            case Constants.STATE_HELP:
                if (ga == FIRE || keyCode == '5' || keyCode == '#') state = Constants.STATE_TITLE;
                return;
            case Constants.STATE_ABOUT:
                if (ga == FIRE || keyCode == '5' || keyCode == '#') state = Constants.STATE_TITLE;
                return;
            case Constants.STATE_ANCIENTS:
                if (ga == LEFT) ancientCursor--;
                else if (ga == RIGHT) ancientCursor++;
                else if (ga == UP) ancientVisitCursor--;
                else if (ga == DOWN) ancientVisitCursor++;
                else if (ga == FIRE || keyCode == '5' || keyCode == '#') state = Constants.STATE_TITLE;
                return;
            case Constants.STATE_TIMELINE:
                if (ga == LEFT) timelineCursor--;
                else if (ga == RIGHT) timelineCursor++;
                else if (ga == FIRE || keyCode == '5' || keyCode == '#') state = Constants.STATE_TITLE;
                return;
            case Constants.STATE_GAME_OVER:
                if (ga == FIRE || keyCode == '5') { state = Constants.STATE_CHAR_SELECT; menuCursor = 0; }
                return;
            case Constants.STATE_VICTORY:
                handleVictoryKey(keyCode);
                return;
            case Constants.STATE_COMBAT:
                handleCombatKey(ga, keyCode);
                return;
            case Constants.STATE_MAP:
                handleMapKey(ga, keyCode);
                return;
            case Constants.STATE_CAMPFIRE:
                handleCampfireKey(ga, keyCode);
                return;
            case Constants.STATE_SHOP:
                handleShopKey(ga, keyCode);
                return;
            case Constants.STATE_EVENT:
                handleEventKey(ga, keyCode);
                return;
            case Constants.STATE_TREASURE:
                if (ga == FIRE || keyCode == '5') returnToMap();
                return;
            case Constants.STATE_BOSS_WIN:
                if (keyCode == '5') {
                    // Unlock next ascension for this character
                    SaveData.unlockNextAscension(player.charId);
                    // Continue to Heart run: regenerate map, keep player + deck + relics
                    map = MapGen.forAct(bossesKilled);
                    map.generate();
                    map.current = 0;
                    map.visitCurrent();
                    resetMapSelection();
                    normalEncountersInAct = 0;
                    eliteEncountersInAct = 0;
                    player.hp = player.maxHp; // full heal between runs
                    state = Constants.STATE_MAP;
                } else if (keyCode == '*') {
                    SaveData.unlockNextAscension(player.charId);
                    state = Constants.STATE_CHAR_SELECT; menuCursor = 0;
                }
                return;
            case Constants.STATE_FORGE:
                handleForgeKey(ga, keyCode);
                return;
            case Constants.STATE_CARD_PICK:
                handleCardPickKey(ga, keyCode);
                return;
            case Constants.STATE_POTION:
                handlePotionPickerKey(ga, keyCode);
                return;
            case Constants.STATE_RELIC_PICK:
                handleRelicPickKey(ga, keyCode);
                break;
            case Constants.STATE_REMOVE_CARD:
                handleRemoveCardKey(ga, keyCode);
                return;
            case Constants.STATE_ENCHANT_PICK:
                handleEnchantmentPickKey(ga, keyCode);
                return;
            case Constants.STATE_ASCENSION_SELECT:
                handleAscensionSelectKey(ga, keyCode);
                return;
            case Constants.STATE_CHAR_SELECT:
                handleCharSelectKey(ga, keyCode);
                return;
        }
    }

    private void handleVictoryKey(int keyCode) {
        // True victory (all three acts cleared): only restart option
        if (bossesKilled >= Constants.ACTS) {
            if (keyCode == '5' || keyCode == '*') {
                SaveData.unlockNextAscension(player.charId);
                state = Constants.STATE_CHAR_SELECT;
                menuCursor = 0;
            }
            return;
        }
        if (keyCode == '1') {
            player.maxHp += 8;
            player.heal(player.maxHp - player.hp);
            flash("+8 最大生命");
            returnToMap();
        } else if (keyCode == '2') {
            player.heal(20);
            flash("+20 生命");
            returnToMap();
        } else if (keyCode == '3') {
            pickOffers = new Card[3];
            for (int i = 0; i < 3; i++) pickOffers[i] = rollCardReward();
            menuCursor = 0;
            state = Constants.STATE_CARD_PICK;
        } else if (keyCode == '4') {
            if (player.potions.size() < player.maxPotionSlots()) {
                Potion p = Potion.roll();
                player.addPotion(p);
                flash("获得 " + p.name);
            } else {
                flash("药水栏已满");
            }
            returnToMap();
        } else if (keyCode == '5') {
            int g = 25;
            if (player.hasRelic(Relic.R_GOLD_KEY)) g = g * 115 / 100;
            if (player.hasRelic(Relic.R_GOLD_SCYTHE)) g = g * 125 / 100;
            player.gainGold(g);
            flash("+" + g + " 金币");
            returnToMap();
        }
    }

    /** End of reward screen — push player back to the map and visit current node. */
    private void returnToMap() {
        if (state == Constants.STATE_ENCHANT_PICK && pendingEnchantmentId != null) return;
        if (map.here() != null && map.here().type == MapNode.T_BOSS) {
            // Beat the boss — act complete
            state = Constants.STATE_BOSS_WIN;
            return;
        }
        map.visitCurrent();
        resetMapSelection();
        state = Constants.STATE_MAP;
    }

    /** Put the map cursor on the first reachable node ahead of the player. */
    private void resetMapSelection() {
        mapSelRow = 0;
        mapSelCol = 0;
        for (int i = 0; i < map.nodeCount; i++) {
            MapNode n = map.nodes[i];
            if (n != null && n.reachable && !n.visited) {
                mapSelRow = n.row;
                mapSelCol = n.col;
                return;
            }
        }
    }

    private void handleCombatKey(int ga, int keyCode) {
        if (combat == null || combat.isOver) return;
        if (combat.turn != 0 || fxTimer > 0 || combat.vfx.busy()) return;

        // Potion menu toggle
        if (state == Constants.STATE_POTION) {
            handlePotionPickerKey(ga, keyCode);
            return;
        }
        if (keyCode == '*') {
            if (player.potions.size() > 0) {
                state = Constants.STATE_POTION;
                potionCursor = 0;
            } else {
                flash("没有药水");
            }
            return;
        }
        // Regent: convert 3 stars into 1 energy (second energy system)
        if (keyCode == '7') {
            if (player.charId == Player.CHAR_REGENT) {
                if (player.stars >= 3) {
                    player.stars -= 3;
                    player.energy += 1;
                    flash("星辰转化: +1能量");
                } else {
                    flash("星辰不足(需3点)");
                }
            }
            return;
        }

        int handN = player.hand.size();

        if (combat.targeting) {
            int en = combat.enemies.size();
            if (ga == LEFT) {
                cursor = (cursor - 1 + en) % en;
                while (((Enemy) combat.enemies.elementAt(cursor)).isDead()) {
                    cursor = (cursor - 1 + en) % en;
                }
            } else if (ga == RIGHT) {
                cursor = (cursor + 1) % en;
                while (((Enemy) combat.enemies.elementAt(cursor)).isDead()) {
                    cursor = (cursor + 1) % en;
                }
            } else if (ga == UP) {
                // also allow up/down for vertical target cycling on tight keypads
                cursor = (cursor - 1 + en) % en;
                while (((Enemy) combat.enemies.elementAt(cursor)).isDead()) {
                    cursor = (cursor - 1 + en) % en;
                }
            } else if (ga == DOWN) {
                cursor = (cursor + 1) % en;
                while (((Enemy) combat.enemies.elementAt(cursor)).isDead()) {
                    cursor = (cursor + 1) % en;
                }
            } else if (ga == FIRE || keyCode == '5') {
                playCardAndAnimate(combat.selectedCardIdx, cursor);
                combat.targeting = false;
                combat.selectedCardIdx = -1;
                cursor = 0;
                if (cursor >= player.hand.size() && player.hand.size() > 0) {
                    cursor = player.hand.size() - 1;
                }
            } else if (keyCode == '#') {
                combat.targeting = false;
                combat.selectedCardIdx = -1;
                cursor = 0;
            } else if (keyCode >= '1' && keyCode <= '9') {
                // Direct target pick during targeting
                int idx = keyCode - '1';
                if (idx < en && !((Enemy) combat.enemies.elementAt(idx)).isDead()) {
                    playCardAndAnimate(combat.selectedCardIdx, idx);
                    combat.targeting = false;
                    combat.selectedCardIdx = -1;
                    cursor = 0;
                }
            }
            return;
        }

        if (ga == LEFT && handN > 0) {
            cursor = (cursor - 1 + handN) % handN;
        } else if (ga == RIGHT && handN > 0) {
            cursor = (cursor + 1) % handN;
        } else if ((ga == FIRE || keyCode == '5') && handN > 0) {
            tryPlayCurrent();
        } else if (keyCode == '0') {
            combat.endPlayerTurn();
        } else if (keyCode >= '1' && keyCode <= '9') {
            int idx = keyCode - '1';
            if (idx < handN) cursor = idx;
        }
    }

    private void tryPlayCurrent() {
        if (cursor < 0 || cursor >= player.hand.size()) return;
        Card c = (Card) player.hand.elementAt(cursor);
        String restriction = player.playRestriction(c);
        if (restriction != null) { flash(restriction); return; }
        if (c.needsTarget()) {
            int target = combat.firstLivingEnemy();
            if (target == -1) return;
            // If more than one enemy lives, enter targeting mode so the player
            // can pick which one to attack.
            int living = 0;
            for (int i = 0; i < combat.enemies.size(); i++) {
                if (!((Enemy) combat.enemies.elementAt(i)).isDead()) living++;
            }
            if (living > 1) {
                combat.targeting = true;
                combat.selectedCardIdx = cursor;
                cursor = target;
                return;
            }
            playCardAndAnimate(cursor, target);
            if (cursor >= player.hand.size() && player.hand.size() > 0) {
                cursor = player.hand.size() - 1;
            }
        } else {
            playCardAndAnimate(cursor, -1);
            if (cursor >= player.hand.size() && player.hand.size() > 0) {
                cursor = player.hand.size() - 1;
            }
        }
    }

    private void playCardAndAnimate(int handIdx, int targetIdx) {
        if (combat == null || handIdx < 0 || handIdx >= player.hand.size()) return;
        Card c = (Card) player.hand.elementAt(handIdx);
        boolean handTransform = (c.transformHandCount > 0 || c.transformAllHand)
                && player.hand.size() > 1;
        if (handTransform) player.deferHandTransformSelection = true;
        boolean drawTransform = c.transformDrawCount > 0 && player.drawPile.size() > 0;
        if (drawTransform) player.deferDrawTransformSelection = true;
        int before = player.hand.size();
        snapshotHealth();
        int energyBefore=player.energy;
        combat.tryPlayCard(handIdx, targetIdx);
        captureDamage();
        if (!player.hand.contains(c) || player.energy!=energyBefore || player.hand.size()!=before) startCardAnimation(c, targetIdx);
        if (player.pendingTransformCount != 0) beginTransformPick();
    }

    private void handlePotionPickerKey(int ga, int keyCode) {
        int n = player.potions.size();
        if (n == 0) {
            state = Constants.STATE_COMBAT;
            return;
        }
        if (ga == LEFT) potionCursor = (potionCursor + (n - 1)) % n;
        else if (ga == RIGHT) potionCursor = (potionCursor + 1) % n;
        else if (keyCode == '*' || keyCode == '#') {
            state = Constants.STATE_COMBAT;
        } else if (ga == FIRE || keyCode == '5') {
            usePotion(potionCursor);
        } else if (keyCode >= '1' && keyCode <= '9') {
            int idx = keyCode - '1';
            if (idx < n) usePotion(idx);
        }
    }

    private void usePotion(int idx) {
        if (idx < 0 || idx >= player.potions.size()) return;
        Potion p = (Potion) player.potions.elementAt(idx);
        int pickType = ContentCatalog.potionChoiceType(p.catalogId);
        if (pickType != -2) {
            if (player.hand.size() >= 10) { flash("手牌已满，药水未消耗"); return; }
            Card[] offers = ContentCatalog.potionChoices(pickType);
            if (offers.length == 0) { flash("没有可选卡牌"); return; }
            beginPotionCardPick(offers);
            player.notifyPotionUsed();
            player.removePotion(idx);
            potionCursor = 0;
            return;
        }
        int context=combat.vfx.push(p.type==Potion.T_FIRE?CombatVfx.FIRE:p.type==Potion.T_FEAR?CombatVfx.DOOM:CombatVfx.SPARK,CombatVfx.PLAYER);
        switch (p.type) {
            case Potion.T_HEAL:
                player.heal(p.potency);
                flash("+" + p.potency + " 生命");
                break;
            case Potion.T_ENERGY:
                player.energy += p.potency;
                flash("+" + p.potency + " 能量");
                break;
            case Potion.T_STRENGTH:
                player.strength += p.potency;
                flash("+" + p.potency + " 力量");
                break;
            case Potion.T_DEXTERITY:
                player.dexterity += p.potency;
                flash("+" + p.potency + " 敏捷");
                break;
            case Potion.T_BLOCK:
                player.block += p.potency;
                flash("+" + p.potency + " 格挡");
                break;
            case Potion.T_DRAW:
                player.drawCards(p.potency);
                flash("抽 " + p.potency + " 张");
                break;
            case Potion.T_SWIFT:
                player.energy += 1;
                player.drawCards(1);
                flash("+1 能量 抽 1 牌");
                break;
            case Potion.T_VULNERABLE:
                for (int i = 0; i < combat.enemies.size(); i++) {
                    Enemy e = (Enemy) combat.enemies.elementAt(i);
                    if (!e.isDead()) e.vulnerable += p.potency;
                }
                flash("全敌易伤 " + p.potency);
                break;
            case Potion.T_WEAK:
                for (int i = 0; i < combat.enemies.size(); i++) {
                    Enemy e = (Enemy) combat.enemies.elementAt(i);
                    if (!e.isDead()) e.weak += p.potency;
                }
                flash("全敌虚弱 " + p.potency);
                break;
            case Potion.T_FIRE:
                for (int i = 0; i < combat.enemies.size(); i++) {
                    Enemy e = (Enemy) combat.enemies.elementAt(i);
                    if (!e.isDead()) {
                        e.takeDamage(p.potency);
                        e.vulnerable += 1;
                    }
                }
                flash("全敌 " + p.potency + " 火伤");
                break;
            case Potion.T_FEAR:
                for (int i = 0; i < combat.enemies.size(); i++) {
                    Enemy e = (Enemy) combat.enemies.elementAt(i);
                    if (!e.isDead()) {
                        int loss = e.hp * p.potency / 100;
                        e.loseHp(loss,CombatVfx.DOOM);
                    }
                }
                flash("全敌 -" + p.potency + "% HP");
                break;
            case Potion.T_FRUIT:
                player.maxHp += 1;
                player.heal(p.potency);
                flash("+" + p.potency + " HP +1 最大");
                break;
            case Potion.T_STONE:
                player.strength += p.potency;
                flash("+" + p.potency + " 力量");
                break;
            case Potion.T_FRAY:
                for (int i = 0; i < combat.enemies.size(); i++) {
                    Enemy e = (Enemy) combat.enemies.elementAt(i);
                    if (!e.isDead()) e.vulnerable += p.potency;
                }
                flash("全敌易伤 " + p.potency);
                break;
            case Potion.T_SITE_GENERIC:
                if ("cure-all".equals(p.catalogId)) {
                    player.energy += 1;
                    player.drawCards(2);
                    flash("万能药水：+1能量，抽2张牌");
                } else {
                    ContentCatalog.applyPotion(p, player, combat);
                }
                flash(p.name == null ? "药水生效" : p.name);
                break;
            case Potion.T_GHOST:
                player.ghostActive = true;
                flash("下次受伤 0");
                break;
        }
        player.notifyPotionUsed();
        combat.vfx.pop(context);
        player.removePotion(idx);
        potionCursor = 0;
        if (!potionCardPick) state = Constants.STATE_COMBAT;
    }

    // =====================================================================
    //   REMOVE CARD — paid service at shop (75 gold)
    // =====================================================================
    //   ENCHANTMENT PICK
    // =====================================================================
    private boolean enchantEligible(Card c) {
        if (c == null || c.unplayable || c.enchantmentId != null) return false;
        if (pendingEnchantmentType == -2)
            return c.type == Card.TYPE_ATTACK || c.type == Card.TYPE_SKILL;
        return pendingEnchantmentType < 0 || c.type == pendingEnchantmentType;
    }

    private int firstEnchantmentCard() {
        for (int i = 0; i < player.deck.size(); i++) {
            if (enchantEligible((Card) player.deck.elementAt(i))) return i;
        }
        return -1;
    }

    /** Apply a pickup effect that explicitly targets random eligible cards. */
    private void applyRandomDeckEnchantment(String id, int level, int count) {
        Vector eligible = new Vector();
        for (int i = 0; i < player.deck.size(); i++) {
            Card c = (Card) player.deck.elementAt(i);
            if (c != null && !c.unplayable && c.enchantmentId == null)
                eligible.addElement(new Integer(i));
        }
        int applied = 0;
        while (applied < count && eligible.size() > 0) {
            int slot = RNG.nextInt(eligible.size());
            int deckIndex = ((Integer) eligible.elementAt(slot)).intValue();
            eligible.removeElementAt(slot);
            Enchantment.apply((Card) player.deck.elementAt(deckIndex), id, level);
            applied++;
        }
        if (applied > 0) flash("闅忔満闄勯瓟 " + applied + " 张牌");
    }

    private int nextEnchantmentCard(int from, int direction) {
        int n = player.deck.size();
        if (n == 0) return -1;
        for (int step = 1; step <= n; step++) {
            int idx = (from + direction * step) % n;
            if (idx < 0) idx += n;
            if (enchantEligible((Card) player.deck.elementAt(idx))) return idx;
        }
        return -1;
    }

    private void beginEnchantmentPick(String id, int level, int type, int count) {
        beginEnchantmentPick(id, level, type, count, Constants.STATE_MAP);
    }

    private void beginEnchantmentPick(String id, int level, int type, int count, int returnState) {
        pendingEnchantmentId = id;
        pendingEnchantmentLevel = level < 1 ? 1 : level;
        pendingEnchantmentType = type;
        pendingEnchantmentRemaining = count < 1 ? 1 : count;
        enchantReturnState = returnState;
        forgeCursor = firstEnchantmentCard();
        forgeScroll = 0;
        if (forgeCursor < 0) {
            pendingEnchantmentId = null;
            pendingRelicEnchantment = false;
            flash("没有符合条件的牌");
            returnToMap();
        } else {
            state = Constants.STATE_ENCHANT_PICK;
        }
    }

    private void acceptPickedCard(Card c) {
        if (potionCardPick) {
            c.freeOnTurn = player.combatTurnNumber;
            player.hand.addElement(c);
            cursor = player.hand.size() - 1;
        } else {
            player.addCardToDeck(c);
        }
        flash("获得 " + c.name);
    }

    private void beginPotionCardPick(Card[] offers) {
        potionCardPick = true;
        potionReturnState = Constants.STATE_COMBAT;
        combat.targeting = false;
        combat.selectedCardIdx = -1;
        cardPickMode = 0;
        pickOffers = offers;
        menuCursor = 0;
        state = Constants.STATE_CARD_PICK;
    }

    private void paintEnchantmentPick(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        g.setFont(F_BIG);
        g.setColor(Palette.TEXT_GOLD);
        g.drawString("选择附魔", w / 2, 6, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        StringBuffer sub = new StringBuffer("附魔: ");
        sub.append(Enchantment.displayName(pendingEnchantmentId, pendingEnchantmentLevel));
        sub.append("  剩余 ").append(pendingEnchantmentRemaining);
        g.drawString(sub.toString(), w / 2, 28, Graphics.TOP | Graphics.HCENTER);

        int deckN = player.deck.size();
        int visible = 5;
        int y0 = 46;
        int rowH = 32;
        int padX = 6;
        if (forgeCursor < 0) forgeCursor = firstEnchantmentCard();
        if (forgeCursor < 0) {
            returnToMap();
            return;
        }
        int maxScroll = deckN > visible ? deckN - visible : 0;
        if (forgeScroll > maxScroll) forgeScroll = maxScroll;
        if (forgeCursor < forgeScroll) forgeScroll = forgeCursor;
        if (forgeCursor >= forgeScroll + visible) forgeScroll = forgeCursor - visible + 1;

        for (int i = forgeScroll; i < deckN && i < forgeScroll + visible; i++) {
            Card c = (Card) player.deck.elementAt(i);
            int cy = y0 + (i - forgeScroll) * rowH;
            boolean eligible = enchantEligible(c);
            paintCardRow(g, c, padX, cy, w - padX * 2, rowH - 4, eligible && i == forgeCursor, eligible);
        }
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("上下选牌 · * 详情 · 5 附魔 · # 取消", w / 2, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void handleEnchantmentPickKey(int ga, int keyCode) {
        if (ga == UP) {
            int next = nextEnchantmentCard(forgeCursor, -1);
            if (next >= 0) forgeCursor = next;
        } else if (ga == DOWN) {
            int next = nextEnchantmentCard(forgeCursor, 1);
            if (next >= 0) forgeCursor = next;
        } else if (keyCode == '#') {
            pendingEnchantmentId = null;
            pendingRelicEnchantment = false;
            state = enchantReturnState;
        } else if (ga == FIRE || keyCode == '5') {
            if (forgeCursor < 0 || forgeCursor >= player.deck.size()) return;
            Card c = (Card) player.deck.elementAt(forgeCursor);
            if (!enchantEligible(c)) return;
            Enchantment.apply(c, pendingEnchantmentId, pendingEnchantmentLevel);
            pendingEnchantmentRemaining--;
            flash(c.name + " · " + Enchantment.displayName(pendingEnchantmentId, pendingEnchantmentLevel));
            if (pendingEnchantmentRemaining <= 0) {
                pendingEnchantmentId = null;
                pendingRelicEnchantment = false;
                state = enchantReturnState;
                return;
            }
            int next = nextEnchantmentCard(forgeCursor, 1);
            if (next < 0) {
                pendingEnchantmentId = null;
                pendingRelicEnchantment = false;
                state = enchantReturnState;
            } else {
                forgeCursor = next;
            }
        }
    }

    // =====================================================================
    private void paintRemoveCard(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        g.setFont(F_BIG);
        g.setColor(Palette.ENERGY);
        g.drawString("移除卡牌", w/2, 6, Graphics.TOP | Graphics.HCENTER);
        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        StringBuffer costLine = new StringBuffer();
        if (removeCardCost > 0) costLine.append("花费 ").append(removeCardCost).append(" 金币移除一张牌");
        else costLine.append("选择 ").append(pendingRemoveCount).append(" 张牌移除");
        g.drawString(costLine.toString(), w/2, 30, Graphics.TOP | Graphics.HCENTER);

        int deckN = player.deck.size();
        int visible = 5;
        int y0 = 46;
        int rowH = 32;
        int padX = 6;

        if (deckN == 0) {
            g.setFont(F_SMALL);
            g.setColor(Palette.TEXT_DIM);
            g.drawString("卡组为空", w/2, 100, Graphics.TOP | Graphics.HCENTER);
            g.drawString("#: 返回", w/2, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
            return;
        }

        int maxScroll = deckN > visible ? deckN - visible : 0;
        if (forgeScroll > maxScroll) forgeScroll = maxScroll;
        if (forgeScroll < 0) forgeScroll = 0;

        for (int i = forgeScroll; i < deckN && i < forgeScroll + visible; i++) {
            Card c = (Card) player.deck.elementAt(i);
            int rowPos = i - forgeScroll;
            int cx = padX;
            int cy = y0 + rowPos * rowH;
            int cw = w - padX * 2;
            int ch = rowH - 4;
            boolean sel = (i == forgeCursor);
            paintCardRow(g, c, cx, cy, cw, ch, sel, true);
        }

        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("上下选牌 · * 详情 · 5 移除 · # 取消", w/2, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void handleRemoveCardKey(int ga, int keyCode) {
        int deckN = player.deck.size();
        if (deckN == 0) {
            if (keyCode == '#') {
                if (ancientPickupPendingAction == 3) {
                    if (removeAddCard != null) player.addCardToDeck(removeAddCard);
                    removeAddCard = null;
                    pendingRemoveCount = 0;
                    ancientPickupPendingAction = 0;
                    state = removeReturnState;
                } else if (pendingCombatReward >= 0) continueAfterCombatRemoval();
                else state = removeReturnState;
            }
            return;
        }
        if (ga == UP) {
            forgeCursor = (forgeCursor + (deckN - 1)) % deckN;
            if (forgeCursor < forgeScroll) forgeScroll = forgeCursor;
        } else if (ga == DOWN) {
            forgeCursor = (forgeCursor + 1) % deckN;
            if (forgeCursor >= forgeScroll + 5) forgeScroll = forgeCursor - 4;
        } else if (keyCode == '#') {
            if (ancientPickupPendingAction == 3) {
                flash("请完成移除 5 张牌");
            } else if (pendingCombatReward >= 0) continueAfterCombatRemoval();
            else state = removeReturnState;
        } else if (ga == FIRE || keyCode == '5') {
            if (pendingRemoveCount > 0) {
                Card c = (Card) player.deck.elementAt(forgeCursor);
                player.deck.removeElementAt(forgeCursor);
                pendingRemoveCount--;
                if (pendingRemoveCount <= 0) {
                    if (removeAddCard != null) player.addCardToDeck(removeAddCard);
                    removeAddCard = null;
                    if (ancientPickupPendingAction == 3) ancientPickupPendingAction = 0;
                    if (pendingCombatReward >= 0) continueAfterCombatRemoval();
                    else state = removeReturnState;
                } else if (forgeCursor >= player.deck.size()) {
                    forgeCursor = player.deck.size() - 1;
                }
                flash("移除 " + c.name);
                return;
            }
            if (player.gold < 75) {
                flash("金币不足");
                return;
            }
            Card c = (Card) player.deck.elementAt(forgeCursor);
            player.gold -= 75;
            player.notifyShopGoldSpent();
            player.deck.removeElementAt(forgeCursor);
            flash("移除 " + c.name);
            if (forgeCursor >= player.deck.size()) forgeCursor = player.deck.size() - 1;
            if (forgeCursor < 0) {
                state = Constants.STATE_SHOP;
            }
        }
    }

    // =====================================================================
    //   RELIC PICK — three-choice relic reward
    // =====================================================================
    private void beginAncientReward() {
        activeAncient = ContentCatalog.rollAncientChoice();
        relicOffers = ContentCatalog.ancientRelicOffers(activeAncient, player.relics);
        ancientPick = true;
        int missing = player.maxHp - player.hp;
        if (missing > 0) {
            int heal = ascension >= 2 ? missing * 80 / 100 : missing;
            if (heal > 0) player.heal(heal);
        }
        boolean empty = true;
        for (int i = 0; i < relicOffers.length; i++) if (relicOffers[i] != null) empty = false;
        if (empty) relicOffers = Relic.rollSet(3, player.relics);
    }

    private void paintRelicPick(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        if (ancientPick && activeAncient != null) {
            g.setFont(F_SMALL);
            g.setColor(Palette.TEXT_GOLD);
            g.drawString(activeAncient.name + "  古神祝福", w / 2, 22,
                    Graphics.TOP | Graphics.HCENTER);
        }

        g.setFont(F_BIG);
        g.setColor(Palette.TEXT_GOLD);
        g.drawString("选择遗物", w/2, 8, Graphics.TOP | Graphics.HCENTER);

        if (relicOffers == null || relicOffers.length == 0) {
            returnToMap();
            return;
        }

        int n = relicOffers.length;
        int gap = 6;
        int padX = 10;
        int cw = (w - padX * 2 - gap * (n - 1)) / n;
        int y0 = 34;
        int cardH = h - 48;
        for (int i = 0; i < n; i++) {
            Relic r = relicOffers[i];
            int cx = padX + i * (cw + gap);
            boolean sel = (i == menuCursor);
            int border = sel ? Palette.SELECT_GLOW : Palette.TEXT_GOLD;

            g.setColor(Palette.PANEL);
            g.fillRect(cx, y0, cw, cardH);
            g.setColor(border);
            g.drawRect(cx, y0, cw - 1, cardH - 1);
            g.drawRect(cx + 1, y0 + 1, cw - 3, cardH - 3);

            // Big circular icon near the top, like a StS2 reward tile.
            int iconSize = Math.min(52, cw - 18);
            int ix = cx + (cw - iconSize) / 2;
            int iy = y0 + 8;
            g.setColor(0x2A2A2A);
            g.fillArc(ix, iy, iconSize, iconSize, 0, 360);
            g.setColor(r.glyphColor());
            g.fillArc(ix + 2, iy + 2, iconSize - 4, iconSize - 4, 0, 360);
            g.setColor(0xFFFFFF);
            g.fillArc(ix + 4, iy + 4, 6, 6, 0, 360);
            g.setColor(0x000000);
            g.setFont(F_SMALL);
            g.drawString(r.shortTag(), ix + iconSize/2, iy + iconSize/2 - 6, Graphics.TOP | Graphics.HCENTER);

            g.setFont(F_SMALL);
            g.setColor(Palette.TEXT_GOLD);
            g.drawString(r.name, cx + cw / 2, y0 + iconSize + 14,
                         Graphics.TOP | Graphics.HCENTER);
            g.setFont(F_TINY);
            g.setColor(Palette.TEXT);
            drawWrapped(g, r.desc, cx + 6, y0 + iconSize + 28, cw - 12);
        }

        g.setFont(F_TINY);
        g.setColor(Palette.TEXT_DIM);
        g.drawString("上下: 选择   确认: 拿走   #: 跳过", w/2, h - F_TINY.getHeight() - 1, Graphics.TOP | Graphics.HCENTER);
    }

    private void drawWrapped(Graphics g, String s, int x, int y, int maxW) {
        int lineY = y;
        int lineHeight = 12;
        StringBuffer cur = new StringBuffer();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            cur.append(ch);
            if (F_TINY.stringWidth(cur.toString()) > maxW) {
                // Back off one char
                String line = cur.toString().substring(0, cur.length() - 1);
                g.drawString(line, x, lineY, Graphics.TOP | Graphics.LEFT);
                lineY += lineHeight;
                cur = new StringBuffer();
                cur.append(ch);
            }
        }
        if (cur.length() > 0) {
            g.drawString(cur.toString(), x, lineY, Graphics.TOP | Graphics.LEFT);
        }
    }

    private void handleRelicPickKey(int ga, int keyCode) {
        if (relicOffers == null) {
            finishRelicPick();
            return;
        }
        int n = relicOffers.length;
        if (ga == UP || ga == LEFT) menuCursor = (menuCursor + (n - 1)) % n;
        else if (ga == DOWN || ga == RIGHT) menuCursor = (menuCursor + 1) % n;
        else if (keyCode == '#') {
            return;
        } else if (ga == FIRE || keyCode == '5') {
            Relic r = relicOffers[menuCursor];
            if (r != null) {
                acceptRelicPick(r);
                flash("获得 " + r.name);
            }
            relicOffers = null;
            finishRelicPick();
        } else if (keyCode >= '1' && keyCode <= '3') {
            int idx = keyCode - '1';
            if (idx < n) {
                Relic r = relicOffers[idx];
                if (r != null) {
                    acceptRelicPick(r);
                    flash("获得 " + r.name);
                }
                return;
            }
        }
    }

    /** Accept a relic and open the exact deck picker for its Ancient pickup effect. */
    private void acceptRelicPick(Relic r) {
        if (r == null) return;
        boolean ancientChoice = ancientPick && r.catalogId != null;
        int action = 0;
        if (ancientChoice && "astrolabe".equals(r.catalogId)) action = 1;
        else if (ancientChoice && "yummy-cookie".equals(r.catalogId)) action = 2;
        else if (ancientChoice && ("paels-tooth".equals(r.catalogId)
                || "preserved-fog".equals(r.catalogId))) action = 3;

        if (action == 0 && r.catalogPickupEnchantmentId != null) {
            player.addRelic(r, false);
            relicOffers = null;
            if (r.catalogPickupEnchantmentAllStrikes || r.catalogPickupEnchantmentAllDefends) {
                applyAllDeckEnchantment(r.catalogPickupEnchantmentId,
                        r.catalogPickupEnchantmentLevel,
                        r.catalogPickupEnchantmentAllStrikes,
                        r.catalogPickupEnchantmentAllDefends);
                finishRelicPick();
            } else if (r.catalogPickupEnchantmentRandom
                    || r.catalogPickupEnchantmentType == -1) {
                applyRandomDeckEnchantment(r.catalogPickupEnchantmentId,
                        r.catalogPickupEnchantmentLevel,
                        r.catalogPickupEnchantmentCount);
                finishRelicPick();
            } else {
                pendingRelicEnchantment = true;
                beginEnchantmentPick(r.catalogPickupEnchantmentId,
                        r.catalogPickupEnchantmentLevel,
                        r.catalogPickupEnchantmentType,
                        r.catalogPickupEnchantmentCount,
                        relicPickIsBossReward ? Constants.STATE_BOSS_WIN : Constants.STATE_MAP);
            }
            flash("获得 " + r.name);
            return;
        }
        player.addRelic(r, action == 0);
        relicOffers = null;
        if (action == 1 || action == 2) {
            ancientPickupPendingAction = action;
            ancientPickupReturnState = Constants.STATE_BOSS_WIN;
            beginAncientDeckPick(action, action == 1 ? 3 : 4);
        } else if (action == 3) {
            ancientPickupPendingAction = 3;
            ancientPickupReturnState = Constants.STATE_BOSS_WIN;
            relicPickIsBossReward = false;
            ancientPick = false;
            activeAncient = null;
            if ("paels-tooth".equals(r.catalogId)) player.upgradeRandomCardAfterCombat = true;
            pendingRemoveCount = 5;
            removeCardCost = 0;
            removeAddCard = "preserved-fog".equals(r.catalogId) ? ContentCatalog.cardById("folly-curse") : null;
            removeReturnState = Constants.STATE_BOSS_WIN;
            forgeScroll = 0;
            forgeCursor = 0;
            state = Constants.STATE_REMOVE_CARD;
        } else {
            finishRelicPick();
        }
        flash("获得 " + r.name);
    }

    /** After relic pick: route to BOSS_WIN if boss reward, else back to map. */
    private void finishRelicPick() {
        // The picker has already advanced to a follow-up screen for an
        // Ancient relic; the follow-up screen owns completion from here.
        if (ancientPickupPendingAction != 0 && state != Constants.STATE_RELIC_PICK) return;
        if (pendingRelicEnchantment && state == Constants.STATE_ENCHANT_PICK) return;
        if (relicPickIsBossReward) {
            relicPickIsBossReward = false;
            ancientPick = false;
            activeAncient = null;
            state = Constants.STATE_BOSS_WIN;
        } else {
            ancientPick = false;
            activeAncient = null;
            returnToMap();
        }
    }

    public void keyReleased(int keyCode) {}
    public void keyRepeated(int keyCode) {}
}
