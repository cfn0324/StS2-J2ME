package sts2;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Canvas;
import java.lang.reflect.*;
import java.util.Vector;

public class DebugHarness2 {
    static Graphics g = new Graphics();
    static Game game;
    static Thread runner;

    static Object getField(String name) throws Exception {
        Field f = Game.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(game);
    }
    static void setField(String name, Object v) throws Exception {
        Field f = Game.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(game, v);
    }
    static Object invoke(String name, Class[] sig, Object[] args) throws Exception {
        Method m = Game.class.getDeclaredMethod(name, sig);
        m.setAccessible(true);
        return m.invoke(game, args);
    }
    static String stateName() {
        try {
            int st = ((Integer) getField("state")).intValue();
            String[] n = {"TITLE","COMBAT","GAME_OVER","VICTORY","MAP","REWARD","CAMPFIRE","SHOP","EVENT","TREASURE","BOSS_WIN","NODE_IN","FORGE","CARD_PICK","CHARSEL","POTION","RELIC_PICK","REMOVE","ASC","HELP","ABOUT","ENCHANT","ANCIENTS","TIMELINE"};
            return st >= 0 && st < n.length ? n[st] : "s" + st;
        } catch (Exception e) { return "?"; }
    }
    static void key(int kc) {
        try { game.keyPressed(kc); }
        catch (Throwable t) { System.out.println("EX keyPressed " + (char) kc); t.printStackTrace(System.out); }
    }
    static void paint(String label) {
        try { game.paint(g); System.out.println("paint ok: " + label + " state=" + stateName()); }
        catch (Throwable t) { System.out.println("EX paint " + label); t.printStackTrace(System.out); }
    }

    static void require(boolean ok, String label) {
        if (!ok) throw new RuntimeException("assertion failed: " + label);
        System.out.println("assert ok: " + label);
    }

    static void assertMapShape() {
        for (int act = 0; act < Constants.ACTS; act++) {
            MapGen map = MapGen.forAct(act);
            map.generate();
            int[] rowCounts = new int[map.numRows];
            for (int i = 0; i < map.nodeCount; i++) {
                MapNode node = map.nodes[i];
                require(node != null && node.row >= 0 && node.row < map.numRows
                        && node.col >= 0 && node.col < MapGen.COLS,
                        "map node coordinates act " + act);
                rowCounts[node.row]++;
                require(node.nextCount <= 8 && node.prevCount <= 8,
                        "map links bounded act " + act);
            }
            require(rowCounts[0] == 1 && rowCounts[map.numRows - 1] == 1,
                    "map start/boss rows act " + act);
            for (int row = 1; row < map.numRows - 1; row++)
                require(rowCounts[row] >= 2 && rowCounts[row] <= MapGen.COLS,
                        "map row width <= six act " + act);
            require(map.nodes[map.nodeCount - 1].type == MapNode.T_BOSS,
                    "map boss terminal act " + act);
        }
        require(ContentCatalog.encounterForTier(0, 0, "monster", 0) != null
                && ContentCatalog.encounterForTier(0, 3, "monster", 0) != null
                && ContentCatalog.encounterForTier(1, 0, "monster", 0) != null
                && ContentCatalog.encounterForTier(2, 0, "monster", 0) != null,
                "four site environments map to three boss acts");
        System.out.println("assert ok: variable-width three-act map graph with four environments");
    }

    /** Jump the player onto the first node of the given type, then enter it. */
    static void forceNode(int type, String label) throws Exception {
        MapGen map = (MapGen) getField("map");
        for (int i = 0; i < map.nodeCount; i++) {
            MapNode n = map.nodes[i];
            if (n != null && n.type == type) {
                setField("mapSelRow", new Integer(n.row));
                setField("mapSelCol", new Integer(n.col));
                invoke("enterNode", new Class[]{int.class}, new Object[]{new Integer(i)});
                paint(label);
                return;
            }
        }
        System.out.println("no node type " + type);
    }

    /** Fake a won combat so the run() thread advances the flow. */
    static void winCombat() throws Exception {
        Combat c = (Combat) getField("combat");
        if (c == null) { System.out.println("no combat"); return; }
        for (int i = 0; i < c.enemies.size(); i++) {
            Enemy e = (Enemy) c.enemies.elementAt(i);
            e.hp = 0;
        }
        c.isOver = true;
        c.playerWon = true;
        Thread.sleep(400); // let run() process
        paint("after-win");
    }

    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread thread, Throwable error) {
                error.printStackTrace(System.out);
                System.exit(1);
            }
        });
        game = new Game();
        assertMapShape();
        game.start();
        System.out.println("catalog counts: cards=" + ContentCatalog.cardCount()
                + " potions=" + ContentCatalog.potionCount()
                + " enemies=" + ContentCatalog.enemyCount()
                + " relics=" + ContentCatalog.relicCount()
                + " encounters=" + ContentCatalog.encounterCount()
                + " ancients=" + ContentCatalog.ancientCount()
                + " timeline=" + ContentCatalog.timelineCount());
        Enemy indexAxebot = null;
        Enemy indexTestSubject = null;
        for (int i = 0; i < ContentCatalog.enemyCount(); i++) {
            Enemy candidate = ContentCatalog.enemyAt(i);
            if (candidate == null) continue;
            if ("AXEBOT".equals(candidate.catalogId)) indexAxebot = candidate;
            if ("TEST_SUBJECT".equals(candidate.catalogId)) indexTestSubject = candidate;
        }
        require(ContentCatalog.enemyCount() >= 103
                && indexAxebot != null && indexAxebot.catalogHpMin == 70
                && indexTestSubject != null && indexTestSubject.catalogMoves != null,
                "103-entry Chinese enemy index layer and #C record");
        indexAxebot.chooseNextIntent();
        require(indexAxebot.intent == Enemy.INTENT_DEFEND,
                "site enemy intent order is preserved");
        indexAxebot.chooseNextIntent();
        require(indexAxebot.intent == Enemy.INTENT_MULTI_ATK
                && indexAxebot.intentValue == 10 && indexAxebot.intentHits == 2,
                "site enemy move damage and hit count are used");
        indexAxebot.chooseNextIntent();
        require(indexAxebot.intent == Enemy.INTENT_ATTACK
                && indexAxebot.secondaryIntent == Enemy.INTENT_DEBUFF,
                "site enemy compound attack/debuff move is preserved");
        Player axebotTarget = new Player();
        indexAxebot.takeTurn(axebotTarget);
        require(axebotTarget.weak > 0 && axebotTarget.frail > 0,
                "site enemy move power applications affect the player");
        Card localizedCard = ContentCatalog.cardById("anger-ironclad");
        require(localizedCard != null
                && localizedCard.description().indexOf("伤害") >= 0
                && localizedCard.description().indexOf("Deal") < 0,
                "card details prefer Chinese over mechanics source");
        int englishDisplayLeaks = 0;
        for (int i = 0; i < ContentCatalog.cardCount(); i++) {
            Card listed = ContentCatalog.cardAt(i);
            if (listed == null || (listed.catalogId != null && listed.catalogId.indexOf("mock-") == 0)) continue;
            String shown = listed.description();
            if (shown.indexOf("Deal ") >= 0 || shown.indexOf("Gain ") >= 0
                    || shown.indexOf("Apply ") >= 0 || shown.indexOf("Draw ") >= 0) {
                englishDisplayLeaks++;
                System.out.println("card detail English leak: " + listed.catalogId + " => " + shown);
            }
        }
        require(englishDisplayLeaks == 0, "all real card details avoid English fallback");
        Card apparition = ContentCatalog.cardById("apparition-event");
        require(apparition != null && apparition.type == Card.TYPE_SKILL
                && apparition.cost == 1 && apparition.ethereal && apparition.exhaust,
                "PCK Apparition base keywords and cost");
        apparition.upgrade();
        require(apparition.upgraded && !apparition.ethereal && apparition.exhaust,
                "PCK Apparition upgrade removes Ethereal");
        Card scare = ContentCatalog.cardById("scare-silent");
        require(scare != null && scare.type == Card.TYPE_SKILL && scare.cost == 0
                && scare.hitAll && scare.weakAllAmount == 1 && scare.exhaust,
                "PCK Scare base all-enemy Weak and Exhaust");
        scare.upgrade();
        require(scare.upgraded && !scare.exhaust,
                "PCK Scare upgrade removes Exhaust");
        Card soot = ContentCatalog.cardById("soot-status");
        require(soot != null && soot.type == Card.TYPE_STATUS && soot.unplayable,
                "PCK Soot unplayable status card");
        Card calamity = ContentCatalog.cardById("calamity-colorless");
        Card eternalArmor = ContentCatalog.cardById("eternal-armor-colorless");
        Card juggling = ContentCatalog.cardById("juggling-ironclad");
        Card storm = ContentCatalog.cardById("storm-defect");
        Card upMySleeve = ContentCatalog.cardById("up-my-sleeve-silent");
        require(calamity != null && calamity.triggerCreateAttackOnAttack == 1
                && eternalArmor != null && eternalArmor.platingAmount == 9
                && eternalArmor.upgradePlating == 12
                && juggling != null && juggling.innate && juggling.copyThirdAttackOnThirdAttack
                && storm != null && storm.triggerLightningOnPower == 1
                && storm.upgradeTriggerLightningOnPower == 2
                && upMySleeve != null && upMySleeve.shivCount == 3,
                "PCK-bound card override mechanics");
        eternalArmor.upgrade();
        storm.upgrade();
        require(eternalArmor.platingAmount == 12 && storm.triggerLightningOnPower == 2,
                "PCK-bound card upgrade mechanics");
        Card sitePlaceholder = ContentCatalog.cardById("mock-attack-card-colorless");
        require(sitePlaceholder != null && sitePlaceholder.unplayable
                && sitePlaceholder.description().indexOf("占位") >= 0,
                "site mock card is non-obtainable");
        ContentCatalog.TimelineRecord act2Epoch = null;
        ContentCatalog.TimelineRecord event2Epoch = null;
        ContentCatalog.TimelineRecord regent7Epoch = null;
        for (int i = 0; i < ContentCatalog.timelineCount(); i++) {
            ContentCatalog.TimelineRecord record = ContentCatalog.timelineAt(i);
            if (record == null) continue;
            if ("ACT2_B_EPOCH".equals(record.id)) act2Epoch = record;
            if ("EVENT2_EPOCH".equals(record.id)) event2Epoch = record;
            if ("REGENT7_EPOCH".equals(record.id)) regent7Epoch = record;
        }
        require(act2Epoch != null && act2Epoch.scoreRequirement == 1700
                && event2Epoch != null && event2Epoch.scoreRequirement == 2500
                && ContentCatalog.isTimelineUnlocked(act2Epoch, 1700)
                && !ContentCatalog.isTimelineUnlocked(act2Epoch, 1699),
                "timeline score thresholds");
        require(!ContentCatalog.isCatalogEventUnlocked("reflections-snoitcelfer", 2499)
                && ContentCatalog.isCatalogEventUnlocked("reflections-snoitcelfer", 2500),
                "timeline event unlock gate");
        require(regent7Epoch != null && ContentCatalog.isCatalogCardUnlocked("patter-the-regent")
                == ContentCatalog.isTimelineUnlocked(regent7Epoch, SaveData.getTimelineScore()),
                "timeline card unlock gate");
        String[] requiredEvents = new String[] {
                "abyssal-baths", "battleworn-dummy", "colorful-philosophers",
                "dense-vegetation", "hungry-for-mushrooms", "luminous-choir",
                "ranwid-the-elder", "the-round-tea-party", "spiraling-whirlpool",
                "sunken-treasury", "welcome-to-wongos", "wood-carvings",
                "drowning-beacon", "the-future-of-potions", "tinker-time", "the-trial"
        };
        int foundEvents = 0;
        for (int i = 0; i < requiredEvents.length; i++) {
            for (int j = 0; j < ContentCatalog.eventCount(); j++) {
                ContentCatalog.EventRecord event = (ContentCatalog.EventRecord) ContentCatalog.allEvents().elementAt(j);
                if (requiredEvents[i].equals(event.id) && ContentCatalog.eventOptionCount(event) > 0) {
                    foundEvents++;
                    break;
                }
            }
        }
        require(foundEvents == requiredEvents.length, "site-index event compatibility records");
        boolean hasAstrolabe = false, hasBloodVial = false, hasIceCream = false;
        boolean hasYummyCookieIronclad = false;
        Relic membershipCard = null;
        Relic ectoplasm = null;
        Relic bronzeScales = null, vineBracelet = null, signetRing = null;
        for (int i = 0; i < ContentCatalog.relicCount(); i++) {
            Relic candidate = ContentCatalog.relicAt(i);
            if (candidate == null) continue;
            if ("astrolabe".equals(candidate.catalogId)) hasAstrolabe = true;
            if ("blood-vial".equals(candidate.catalogId)) hasBloodVial = true;
            if ("ice-cream".equals(candidate.catalogId)) hasIceCream = true;
            if ("yummy-cookie-ironclad".equals(candidate.catalogId)) hasYummyCookieIronclad = true;
            if ("bronze-scales".equals(candidate.catalogId)) bronzeScales = candidate;
            if ("vine-bracelet".equals(candidate.catalogId)) vineBracelet = candidate;
            if ("signet-ring".equals(candidate.catalogId)) signetRing = candidate;
            if ("membership-card".equals(candidate.catalogId)) membershipCard = candidate;
            if ("ectoplasm".equals(candidate.catalogId)) ectoplasm = candidate;
        }
        require(ContentCatalog.relicCount() >= 306 && hasAstrolabe && hasBloodVial
                && hasIceCream && hasYummyCookieIronclad
                && bronzeScales != null && bronzeScales.catalogCombatStartThorns == 3
                && vineBracelet != null && vineBracelet.catalogPickupMaxHp == 5
                && signetRing != null && signetRing.catalogPickupGold == 888
                && membershipCard != null && membershipCard.catalogShopDiscountPercent == 50,
                "306-entry Chinese relic index layer");
        Player shopDiscountPlayer = new Player();
        shopDiscountPlayer.addRelic(membershipCard);
        require(shopDiscountPlayer.catalogShopPrice(100) == 50
                && shopDiscountPlayer.catalogShopPrice(15) == 7,
                "Membership Card halves merchant prices");
        Player ectoplasmPlayer = new Player();
        ectoplasmPlayer.addRelic(ectoplasm);
        int ectoplasmGold = ectoplasmPlayer.gold;
        ectoplasmPlayer.gainGold(100);
        require(ectoplasm != null && ectoplasm.catalogNoGold
                && ectoplasm.catalogStartTurnEnergy == 1
                && ectoplasmPlayer.gold == ectoplasmGold,
                "Ectoplasm blocks later gold gains");
        Relic sozu = null;
        for (int i = 0; i < ContentCatalog.relicCount(); i++) {
            Relic candidate = ContentCatalog.relicAt(i);
            if (candidate != null && "sozu".equals(candidate.catalogId)) {
                sozu = candidate;
                break;
            }
        }
        Player sozuPlayer = new Player();
        sozuPlayer.addRelic(sozu);
        require(sozu != null && sozu.catalogNoPotions
                && sozu.catalogStartTurnEnergy == 1
                && !sozuPlayer.addPotion(Potion.roll()),
                "Sozu blocks later potion gains");
        Relic prismaticGem = null;
        for (int i = 0; i < ContentCatalog.relicCount(); i++) {
            Relic candidate = ContentCatalog.relicAt(i);
            if (candidate != null && "prismatic-gem".equals(candidate.catalogId)) {
                prismaticGem = candidate;
                break;
            }
        }
        Card[] ironcladRewards = ContentCatalog.rewardPoolForChar(Player.CHAR_IRONCLAD);
        Card[] allColorRewards = ContentCatalog.rewardPoolForChar(-1);
        boolean hasForeignColor = false;
        for (int i = 0; allColorRewards != null && i < allColorRewards.length; i++) {
            Card c = allColorRewards[i];
            if (c != null && c.catalogCharacter != null
                    && c.catalogCharacter.indexOf("Ironclad") < 0
                    && c.catalogCharacter.indexOf("Colorless") < 0) {
                hasForeignColor = true;
                break;
            }
        }
        require(prismaticGem != null && prismaticGem.catalogCrossColorRewards
                && allColorRewards != null && ironcladRewards != null
                && allColorRewards.length > ironcladRewards.length && hasForeignColor,
                "Prismatic Gem adds other character colors to card rewards");
        Relic fresnelLens = null;
        for (int i = 0; i < ContentCatalog.relicCount(); i++) {
            Relic candidate = ContentCatalog.relicAt(i);
            if (candidate != null && "fresnel-lens".equals(candidate.catalogId)) fresnelLens = candidate;
        }
        Player fresnelPlayer = new Player();
        fresnelPlayer.addRelic(fresnelLens);
        fresnelPlayer.addCardToDeck(ContentCatalog.cardById("shrug-it-off-ironclad"));
        Card fresnelCard = (Card) fresnelPlayer.deck.elementAt(0);
        require(fresnelLens != null && Enchantment.NIMBLE.equals(fresnelCard.enchantmentId)
                && fresnelCard.enchantmentLevel == 2, "Fresnel Lens enchants added Block cards");
        ContentCatalog.AncientRecord anyAncient = ContentCatalog.ancientAt(0);
        String ancientQuote = (String)invoke("ancientVisitText",
                new Class[]{String.class, int.class}, new Object[]{anyAncient.visits, new Integer(0)});
        require(ancientQuote != null && ancientQuote.length() > 0,
                "ancient visit dialogue parser");
        boolean hasTanx = false, hasVakuu = false;
        for (int i = 0; i < ContentCatalog.ancientCount(); i++) {
            ContentCatalog.AncientRecord record = ContentCatalog.ancientAt(i);
            if (record != null && "TANX".equals(record.id)) hasTanx = true;
            if (record != null && "VAKUU".equals(record.id)) hasVakuu = true;
        }
        require(ContentCatalog.ancientCount() == 9 && hasTanx && hasVakuu,
                "all nine ancient dialogue records");
        ContentCatalog.AncientChoice rolledAncient = ContentCatalog.rollAncientChoice();
        Relic[] ancientOffers = ContentCatalog.ancientRelicOffers(rolledAncient, new Vector());
        require(ContentCatalog.ancientChoiceCount() == 9
                && rolledAncient != null && rolledAncient.optionIds.length >= 10
                && ancientOffers.length == 3
                && ancientOffers[0] != null && ancientOffers[1] != null && ancientOffers[2] != null,
                "ancient option pools and three-choice reward");
        Enemy intentEnemy = new Enemy("site intent", 40, Enemy.KIND_GENERIC, Enemy.SUB_SITE);
        intentEnemy.catalogMoves = "[{\"intents\":[{\"key\":\"STUN\"}]},{\"intents\":[{\"key\":\"HEAL\"}]},{\"intents\":[{\"key\":\"ESCAPE\"}]}]";
        intentEnemy.chooseNextIntent();
        require(intentEnemy.intent == Enemy.INTENT_STUN, "site STUN intent is preserved");
        intentEnemy.chooseNextIntent();
        int hpBeforeHeal = intentEnemy.hp;
        intentEnemy.takeTurn(new Player());
        require(intentEnemy.intent == Enemy.INTENT_HEAL && intentEnemy.hp >= hpBeforeHeal
                && intentEnemy.hp <= intentEnemy.maxHp,
                "site HEAL intent executes without exceeding max HP");
        intentEnemy.chooseNextIntent();
        require(intentEnemy.intent == Enemy.INTENT_ESCAPE
                && intentEnemy.intentText().indexOf("\u9003\u8dd1") >= 0,
                "site ESCAPE intent is preserved");
        Enemy compoundIntentEnemy = new Enemy("compound site intent", 40,
                Enemy.KIND_GENERIC, Enemy.SUB_SITE);
        compoundIntentEnemy.catalogMoves = "[{\"intents\":[{\"key\":\"ATTACK\"},{\"key\":\"DEFEND\"}]}]";
        compoundIntentEnemy.chooseNextIntent();
        require(compoundIntentEnemy.intent == Enemy.INTENT_ATTACK
                && compoundIntentEnemy.secondaryIntent == Enemy.INTENT_DEFEND,
                "site compound move keeps multiple intents in one turn");
        Player compoundIntentPlayer = new Player();
        int compoundHp = compoundIntentPlayer.hp;
        compoundIntentEnemy.takeTurn(compoundIntentPlayer);
        require(compoundIntentPlayer.hp < compoundHp && compoundIntentEnemy.block > 0,
                "site compound move executes attack then block");
        Player ancientPickupPlayer = new Player();
        ancientPickupPlayer.initDeck(CardLibrary.starterDeck());
        ancientPickupPlayer.addRelic(ContentCatalog.ancientOptionRelic("astrolabe"));
        int astrolabeUpgraded = 0;
        for (int i = 0; i < ancientPickupPlayer.deck.size(); i++)
            if (((Card) ancientPickupPlayer.deck.elementAt(i)).upgraded) astrolabeUpgraded++;
        require(astrolabeUpgraded >= 3, "Astrolabe transforms and upgrades deck cards");
        Player preservedFogPlayer = new Player();
        preservedFogPlayer.initDeck(CardLibrary.starterDeck());
        preservedFogPlayer.addRelic(ContentCatalog.ancientOptionRelic("preserved-fog"));
        boolean hasFolly = false;
        for (int i = 0; i < preservedFogPlayer.deck.size(); i++)
            if ("folly-curse".equals(((Card) preservedFogPlayer.deck.elementAt(i)).catalogId)) hasFolly = true;
        require(preservedFogPlayer.deck.size() == 8
                && hasFolly,
                "Preserved Fog removes cards and adds Folly");
        Player choiceParadoxPlayer = new Player();
        choiceParadoxPlayer.addRelic(ContentCatalog.ancientOptionRelic("choices-paradox"));
        new Combat(choiceParadoxPlayer, new Enemy[]{new Enemy("Ancient Test", 20)});
        boolean retainedChoice = false;
        for (int i = 0; i < choiceParadoxPlayer.hand.size(); i++)
            if (((Card) choiceParadoxPlayer.hand.elementAt(i)).retain) retainedChoice = true;
        require(retainedChoice, "Choices Paradox adds a retained combat-start card");
        Player ancientDeckPicker = new Player();
        ancientDeckPicker.initDeck(CardLibrary.starterDeck());
        ancientDeckPicker.addRelic(ContentCatalog.ancientOptionRelic("astrolabe"), false);
        require(ancientDeckPicker.deck.size() == 10
                && ancientDeckPicker.transformDeckIndex(0, true)
                && ((Card) ancientDeckPicker.deck.elementAt(0)).upgraded,
                "Ancient deck picker transform and upgrade bridge");
        Player ancientUpgradePicker = new Player();
        ancientUpgradePicker.initDeck(CardLibrary.starterDeck());
        ancientUpgradePicker.addRelic(ContentCatalog.ancientOptionRelic("yummy-cookie"), false);
        require(ancientUpgradePicker.upgradeDeckIndex(0)
                && ((Card) ancientUpgradePicker.deck.elementAt(0)).upgraded,
                "Ancient deck picker upgrade bridge");
        require(ContentCatalog.cardById("echo-form-defect") != null
                && ContentCatalog.cardById("echo-form-defect").ethereal
                && ContentCatalog.cardById("echo-form-defect").repeatFirstCardEachTurn
                && ContentCatalog.cardById("tempest-defect") != null
                && ContentCatalog.cardById("tempest-defect").xChannel
                && ContentCatalog.cardById("tempest-defect").upgradeXChannelBonus == 1
                && ContentCatalog.cardById("terraforming-the-regent") != null
                && ContentCatalog.cardById("terraforming-the-regent").vigorAmount == 7
                && ContentCatalog.cardById("terraforming-the-regent").upgradeVigor == 10
                && ContentCatalog.cardById("stone-armor-ironclad") != null
                && ContentCatalog.cardById("stone-armor-ironclad").platingAmount == 4
                && ContentCatalog.cardById("zap-defect") != null
                && ContentCatalog.cardById("zap-defect").channelOrb == 2,
                "locale-repaired replay, X-channel, Vigor, Plating and Lightning cards");
        Enemy[] earlyEncounter = ContentCatalog.encounterForAct(0, 0, 0);
        Enemy[] earlyEncounterAgain = ContentCatalog.encounterForAct(0, 0, 0);
        require(earlyEncounter != null && earlyEncounter.length > 0
                && earlyEncounterAgain != null
                && earlyEncounterAgain.length == earlyEncounter.length
                && earlyEncounter[0].catalogId != null
                && earlyEncounter[0].catalogId.equals(earlyEncounterAgain[0].catalogId),
                "site normal encounter order is stable");
        Enemy[] siteElite = ContentCatalog.encounterForTier(0, 0, "elite", 0);
        Enemy[] decimillipedeElite = ContentCatalog.encounterForTier(1, 0, "elite", 0);
        Enemy[] hiveBoss = ContentCatalog.encounterForTier(1, 0, "boss", 0);
        Enemy[] gloryBoss = ContentCatalog.encounterForTier(2, 0, "boss", 0);
        require(siteElite != null && siteElite.length > 0 && siteElite[0].catalogId != null
                && decimillipedeElite != null && decimillipedeElite.length == 4
                && hiveBoss != null && hiveBoss.length > 0 && hiveBoss[0].catalogId != null
                && gloryBoss != null && gloryBoss.length > 0 && gloryBoss[0].catalogId != null,
                "site elite and boss encounter records, including Decimillipede segments");
        Relic[] catalogRelicOffers = Relic.rollSet(3, new Vector());
        int catalogRelicCount = 0;
        for (int i = 0; i < catalogRelicOffers.length; i++) {
            if (catalogRelicOffers[i] != null && catalogRelicOffers[i].catalogOnly) catalogRelicCount++;
        }
        System.out.println("catalog relic reward candidates=" + catalogRelicCount + "/3");
        Relic redMask = null;
        Relic potionBelt = null;
        Relic oldCoin = null;
        Relic gorget = null;
        Relic gamePiece = null;
        Relic gremlinHorn = null;
        Relic letterOpener = null;
        Relic helicalDart = null;
        Relic intimidatingHelmet = null;
        Relic ivoryTile = null;
        Relic inkBottle = null;
        Relic jossPaper = null;
        Relic daughterWind = null;
        Relic lostWisp = null;
        Relic kusarigama = null;
        Relic tingsha = null;
        Relic toughBandages = null;
        Relic selfFormingClay = null;
        Relic mercuryHourglass = null;
        Relic brimstone = null;
        Relic cloakClasp = null;
        Relic lunarPastry = null;
        Relic runicPyramid = null;
        Relic dowsingRod = null;
        Relic frozenEgg = null;
        Relic moltenEgg = null;
        Relic bingBong = null;
        Relic mummifiedHand = null;
        Relic pocketwatch = null;
        Relic planisphere = null;
        Relic stoneHumidifier = null;
        Relic reptileTrinket = null;
        Relic mawBank = null;
        Relic mealTicket = null;
        Relic bagPreparation = null;
        Relic fakeBloodVial = null;
        Relic divineDestiny = null;
        Relic fencingManual = null;
        Relic ninjaScroll = null;
        Relic vexingPuzzlebox = null;
        Relic centennialPuzzle = null;
        Relic demonTongue = null;
        Relic permafrost = null;
        Relic tuningFork = null;
        Relic burningSticks = null;
        Relic vambrace = null;
        Relic theAbacus = null;
        Relic whiteBeastStatue = null;
        Relic regalite = null;
        Relic anchor = null;
        Relic dataDisk = null;
        Relic veryHotCocoa = null;
        Relic artOfWar = null;
        Relic rippleBasin = null;
        Relic brilliantScarf = null;
        Relic velvetChoker = null;
        Relic candelabra = null;
        Relic chandelier = null;
        Relic hornCleat = null;
        Relic captainsWheel = null;
        Relic paelsFlesh = null;
        Relic sparklingRouge = null;
        Relic ornamentalFan = null;
        Relic nunchaku = null;
        Relic theBoot = null;
        Relic lizardTail = null;
        Relic redSkull = null;
        Relic runicCapacitor = null;
        Relic goldPlatedCables = null;
        Relic chemicalX = null;
        Relic akabeko = null;
        Relic beautifulBracelet = null;
        Relic royalStamp = null;
        Relic beatingRemnant = null;
        Relic bowlerHat = null;
        Relic diamondDiadem = null;
        Relic paperPhrog = null;
        Relic tungstenRod = null;
        Relic biiigHug = null;
        Relic toxicEgg = null;
        Relic darkstonePeriapt = null;
        Relic charonsAshes = null;
        Relic endlessAppetite = null;
        Relic eternalFeather = null;
        Relic happyFlower = null;
        Relic pendulum = null;
        Relic regalPillow = null;
        Relic tinyMailbox = null;
        Relic metronome = null;
        Relic amethystAubergine = null;
        Relic blackStar = null;
        Relic whiteStar = null;
        Relic prayerWheel = null;
        Relic boomingConch = null;
        Relic bigHat = null;
        Relic bellows = null;
        Relic boneTea = null;
        Relic chosenCheese = null;
        Relic meatOnTheBone = null;
        Relic ruinedHelmet = null;
        Relic paperKrane = null;
        Relic sturdyClamp = null;
        Relic strikeDummy = null;
        Relic miniatureCannon = null;
        Relic undyingSigil = null;
        Relic alchemicalCoffer = null;
        Relic arcaneScroll = null;
        Relic cauldron = null;
        Relic delicateFrond = null;
        Relic distinguishedCape = null;
        Relic largeCapsule = null;
        Relic electricShrymp = null;
        Relic nutritiousSoup = null;
        Relic paelsClaw = null;
        Relic paelsGrowth = null;
        Relic punchDagger = null;
        Relic triBoomerang = null;
        Relic glitter = null;
        Relic silkenTress = null;
        Relic wingCharm = null;
        Relic mysticLighter = null;
        for (int i = 0; i < ContentCatalog.relicCount(); i++) {
            Relic candidate = ContentCatalog.relicAt(i);
            if ("red-mask".equals(candidate.catalogId)) redMask = candidate;
            if ("potion-belt".equals(candidate.catalogId)) potionBelt = candidate;
            if ("old-coin".equals(candidate.catalogId)) oldCoin = candidate;
            if ("gorget".equals(candidate.catalogId)) gorget = candidate;
            if ("game-piece".equals(candidate.catalogId)) gamePiece = candidate;
            if ("gremlin-horn".equals(candidate.catalogId)) gremlinHorn = candidate;
            if ("letter-opener".equals(candidate.catalogId)) letterOpener = candidate;
            if ("helical-dart".equals(candidate.catalogId)) helicalDart = candidate;
            if ("intimidating-helmet".equals(candidate.catalogId)) intimidatingHelmet = candidate;
            if ("ivory-tile".equals(candidate.catalogId)) ivoryTile = candidate;
            if ("ink-bottle".equals(candidate.catalogId)) inkBottle = candidate;
            if ("joss-paper".equals(candidate.catalogId)) jossPaper = candidate;
            if ("daughter-of-the-wind".equals(candidate.catalogId)) daughterWind = candidate;
            if ("lost-wisp".equals(candidate.catalogId)) lostWisp = candidate;
            if ("kusarigama".equals(candidate.catalogId)) kusarigama = candidate;
            if ("tingsha".equals(candidate.catalogId)) tingsha = candidate;
            if ("tough-bandages".equals(candidate.catalogId)) toughBandages = candidate;
            if ("self-forming-clay".equals(candidate.catalogId)) selfFormingClay = candidate;
            if ("mercury-hourglass".equals(candidate.catalogId)) mercuryHourglass = candidate;
            if ("brimstone".equals(candidate.catalogId)) brimstone = candidate;
            if ("cloak-clasp".equals(candidate.catalogId)) cloakClasp = candidate;
            if ("lunar-pastry".equals(candidate.catalogId)) lunarPastry = candidate;
            if ("runic-pyramid".equals(candidate.catalogId)) runicPyramid = candidate;
            if ("dowsing-rod".equals(candidate.catalogId)) dowsingRod = candidate;
            if ("frozen-egg".equals(candidate.catalogId)) frozenEgg = candidate;
            if ("molten-egg".equals(candidate.catalogId)) moltenEgg = candidate;
            if ("toxic-egg".equals(candidate.catalogId)) toxicEgg = candidate;
            if ("darkstone-periapt".equals(candidate.catalogId)) darkstonePeriapt = candidate;
            if ("charons-ashes".equals(candidate.catalogId)) charonsAshes = candidate;
            if ("endless-appetite".equals(candidate.catalogId)) endlessAppetite = candidate;
            if ("eternal-feather".equals(candidate.catalogId)) eternalFeather = candidate;
            if ("happy-flower".equals(candidate.catalogId)) happyFlower = candidate;
            if ("pendulum".equals(candidate.catalogId)) pendulum = candidate;
            if ("regal-pillow".equals(candidate.catalogId)) regalPillow = candidate;
            if ("tiny-mailbox".equals(candidate.catalogId)) tinyMailbox = candidate;
            if ("metronome".equals(candidate.catalogId)) metronome = candidate;
            if ("amethyst-aubergine".equals(candidate.catalogId)) amethystAubergine = candidate;
            if ("black-star".equals(candidate.catalogId)) blackStar = candidate;
            if ("white-star".equals(candidate.catalogId)) whiteStar = candidate;
            if ("prayer-wheel".equals(candidate.catalogId)) prayerWheel = candidate;
            if ("booming-conch".equals(candidate.catalogId)) boomingConch = candidate;
            if ("big-hat".equals(candidate.catalogId)) bigHat = candidate;
            if ("bellows".equals(candidate.catalogId)) bellows = candidate;
            if ("bone-tea".equals(candidate.catalogId)) boneTea = candidate;
            if ("chosen-cheese".equals(candidate.catalogId)) chosenCheese = candidate;
            if ("meat-on-the-bone".equals(candidate.catalogId)) meatOnTheBone = candidate;
            if ("ruined-helmet".equals(candidate.catalogId)) ruinedHelmet = candidate;
            if ("paper-krane".equals(candidate.catalogId)) paperKrane = candidate;
            if ("sturdy-clamp".equals(candidate.catalogId)) sturdyClamp = candidate;
            if ("strike-dummy".equals(candidate.catalogId)) strikeDummy = candidate;
            if ("miniature-cannon".equals(candidate.catalogId)) miniatureCannon = candidate;
            if ("undying-sigil".equals(candidate.catalogId)) undyingSigil = candidate;
            if ("alchemical-coffer".equals(candidate.catalogId)) alchemicalCoffer = candidate;
            if ("arcane-scroll".equals(candidate.catalogId)) arcaneScroll = candidate;
            if ("cauldron".equals(candidate.catalogId)) cauldron = candidate;
            if ("delicate-frond".equals(candidate.catalogId)) delicateFrond = candidate;
            if ("distinguished-cape".equals(candidate.catalogId)) distinguishedCape = candidate;
            if ("large-capsule".equals(candidate.catalogId)) largeCapsule = candidate;
            if ("electric-shrymp".equals(candidate.catalogId)) electricShrymp = candidate;
            if ("nutritious-soup".equals(candidate.catalogId)) nutritiousSoup = candidate;
            if ("paels-claw".equals(candidate.catalogId)) paelsClaw = candidate;
            if ("paels-growth".equals(candidate.catalogId)) paelsGrowth = candidate;
            if ("punch-dagger".equals(candidate.catalogId)) punchDagger = candidate;
            if ("tri-boomerang".equals(candidate.catalogId)) triBoomerang = candidate;
            if ("glitter".equals(candidate.catalogId)) glitter = candidate;
            if ("silken-tress".equals(candidate.catalogId)) silkenTress = candidate;
            if ("wing-charm".equals(candidate.catalogId)) wingCharm = candidate;
            if ("mystic-lighter".equals(candidate.catalogId)) mysticLighter = candidate;
            if ("bing-bong".equals(candidate.catalogId)) bingBong = candidate;
            if ("mummified-hand".equals(candidate.catalogId)) mummifiedHand = candidate;
            if ("pocketwatch".equals(candidate.catalogId)) pocketwatch = candidate;
            if ("planisphere".equals(candidate.catalogId)) planisphere = candidate;
            if ("stone-humidifier".equals(candidate.catalogId)) stoneHumidifier = candidate;
            if ("reptile-trinket".equals(candidate.catalogId)) reptileTrinket = candidate;
            if ("maw-bank".equals(candidate.catalogId)) mawBank = candidate;
            if ("meal-ticket".equals(candidate.catalogId)) mealTicket = candidate;
            if ("bag-of-preparation".equals(candidate.catalogId)) bagPreparation = candidate;
            if ("fake-blood-vial".equals(candidate.catalogId)) fakeBloodVial = candidate;
            if ("divine-destiny".equals(candidate.catalogId)) divineDestiny = candidate;
            if ("fencing-manual".equals(candidate.catalogId)) fencingManual = candidate;
            if ("ninja-scroll".equals(candidate.catalogId)) ninjaScroll = candidate;
            if ("vexing-puzzlebox".equals(candidate.catalogId)) vexingPuzzlebox = candidate;
            if ("centennial-puzzle".equals(candidate.catalogId)) centennialPuzzle = candidate;
            if ("demon-tongue".equals(candidate.catalogId)) demonTongue = candidate;
            if ("permafrost".equals(candidate.catalogId)) permafrost = candidate;
            if ("tuning-fork".equals(candidate.catalogId)) tuningFork = candidate;
            if ("burning-sticks".equals(candidate.catalogId)) burningSticks = candidate;
            if ("vambrace".equals(candidate.catalogId)) vambrace = candidate;
            if ("the-abacus".equals(candidate.catalogId)) theAbacus = candidate;
            if ("white-beast-statue".equals(candidate.catalogId)) whiteBeastStatue = candidate;
            if ("regalite".equals(candidate.catalogId)) regalite = candidate;
            if ("anchor".equals(candidate.catalogId)) anchor = candidate;
            if ("data-disk".equals(candidate.catalogId)) dataDisk = candidate;
            if ("very-hot-cocoa".equals(candidate.catalogId)) veryHotCocoa = candidate;
            if ("art-of-war".equals(candidate.catalogId)) artOfWar = candidate;
            if ("ripple-basin".equals(candidate.catalogId)) rippleBasin = candidate;
            if ("brilliant-scarf".equals(candidate.catalogId)) brilliantScarf = candidate;
            if ("velvet-choker".equals(candidate.catalogId)) velvetChoker = candidate;
            if ("candelabra".equals(candidate.catalogId)) candelabra = candidate;
            if ("chandelier".equals(candidate.catalogId)) chandelier = candidate;
            if ("horn-cleat".equals(candidate.catalogId)) hornCleat = candidate;
            if ("captains-wheel".equals(candidate.catalogId)) captainsWheel = candidate;
            if ("paels-flesh".equals(candidate.catalogId)) paelsFlesh = candidate;
            if ("sparkling-rouge".equals(candidate.catalogId)) sparklingRouge = candidate;
            if ("ornamental-fan".equals(candidate.catalogId)) ornamentalFan = candidate;
            if ("nunchaku".equals(candidate.catalogId)) nunchaku = candidate;
            if ("the-boot".equals(candidate.catalogId)) theBoot = candidate;
            if ("lizard-tail".equals(candidate.catalogId)) lizardTail = candidate;
            if ("red-skull".equals(candidate.catalogId)) redSkull = candidate;
            if ("runic-capacitor".equals(candidate.catalogId)) runicCapacitor = candidate;
            if ("gold-plated-cables".equals(candidate.catalogId)) goldPlatedCables = candidate;
            if ("chemical-x".equals(candidate.catalogId)) chemicalX = candidate;
            if ("akabeko".equals(candidate.catalogId)) akabeko = candidate;
            if ("beautiful-bracelet".equals(candidate.catalogId)) beautifulBracelet = candidate;
            if ("royal-stamp".equals(candidate.catalogId)) royalStamp = candidate;
            if ("beating-remnant".equals(candidate.catalogId)) beatingRemnant = candidate;
            if ("bowler-hat".equals(candidate.catalogId)) bowlerHat = candidate;
            if ("diamond-diadem".equals(candidate.catalogId)) diamondDiadem = candidate;
            if ("paper-phrog".equals(candidate.catalogId)) paperPhrog = candidate;
            if ("tungsten-rod".equals(candidate.catalogId)) tungstenRod = candidate;
            if ("biiig-hug".equals(candidate.catalogId)) biiigHug = candidate;
        }
        require(beautifulBracelet != null
                && Enchantment.SWIFT.equals(beautifulBracelet.catalogPickupEnchantmentId)
                && beautifulBracelet.catalogPickupEnchantmentLevel == 3
                && beautifulBracelet.catalogPickupEnchantmentCount == 3
                && !beautifulBracelet.catalogPickupEnchantmentRandom
                && royalStamp != null
                && Enchantment.ROYALLY_APPROVED.equals(royalStamp.catalogPickupEnchantmentId)
                && royalStamp.catalogPickupEnchantmentType == -2,
                "relic pickup enchantment parser");
        Card eggCard = ContentCatalog.cardById("byrdonis-egg-quest");
        Relic byrdpipRelic = null;
        for (int i = 0; i < ContentCatalog.relicCount(); i++) {
            Relic candidate = ContentCatalog.relicAt(i);
            if (candidate != null && "byrdpip".equals(candidate.catalogId)) {
                byrdpipRelic = candidate;
                break;
            }
        }
        require(eggCard != null && eggCard.unplayable
                && byrdpipRelic != null
                && "byrd-swoop-event".equals(byrdpipRelic.catalogPickupAddCardId),
                "Byrdonis Egg quest catalog fallback");
        Player savedEggPlayer = (Player) getField("player");
        int savedEggState = ((Integer) getField("state")).intValue();
        Player byrdonisPlayer = new Player();
        byrdonisPlayer.initDeck(CardLibrary.starterDeck());
        byrdonisPlayer.addCardToDeck(eggCard.copy());
        byrdonisPlayer.addCardToDeck(eggCard.copy());
        setField("player", byrdonisPlayer);
        setField("state", new Integer(Constants.STATE_CAMPFIRE));
        invoke("hatchByrdonisEgg", new Class[0], new Object[0]);
        int eggCount = 0;
        int swoopCount = 0;
        for (int i = 0; i < byrdonisPlayer.deck.size(); i++) {
            Card c = (Card) byrdonisPlayer.deck.elementAt(i);
            if ("byrdonis-egg-quest".equals(c.catalogId)) eggCount++;
            if ("byrd-swoop-event".equals(c.catalogId)) swoopCount++;
        }
        require(eggCount == 0 && swoopCount == 2 && byrdonisPlayer.hasCatalogRelic("byrdpip")
                && byrdonisPlayer.byrdpipActive,
                "Byrdonis Egg hatch replaces all copies");
        setField("player", savedEggPlayer);
        setField("state", new Integer(savedEggState));
        Player savedGamePlayer = (Player) getField("player");
        int savedGameState = ((Integer) getField("state")).intValue();
        Player braceletPlayer = new Player();
        braceletPlayer.initDeck(CardLibrary.starterDeck());
        setField("player", braceletPlayer);
        setField("state", new Integer(Constants.STATE_MAP));
        invoke("addCatalogRelic", new Class[]{String.class}, new Object[]{"beautiful-bracelet"});
        int swiftCount = 0;
        for (int i = 0; i < braceletPlayer.deck.size(); i++) {
            Card c = (Card) braceletPlayer.deck.elementAt(i);
            if (Enchantment.SWIFT.equals(c.enchantmentId)) swiftCount++;
        }
        require(swiftCount == 0 && ((Integer) getField("state")).intValue() == Constants.STATE_ENCHANT_PICK
                && braceletPlayer.hasCatalogRelic("beautiful-bracelet"),
                "Beautiful Bracelet opens a three-card Swift 3 picker");
        key('5');
        key('5');
        key('5');
        swiftCount = 0;
        for (int i = 0; i < braceletPlayer.deck.size(); i++) {
            Card c = (Card) braceletPlayer.deck.elementAt(i);
            if (Enchantment.SWIFT.equals(c.enchantmentId)) swiftCount++;
            if (Enchantment.SWIFT.equals(c.enchantmentId))
                require(c.enchantmentLevel == 3, "Beautiful Bracelet applies Swift 3");
        }
        require(swiftCount == 3 && ((Integer) getField("state")).intValue() == Constants.STATE_MAP,
                "Beautiful Bracelet applies exactly three selected cards");
        Player glitterRewardPlayer = new Player();
        glitterRewardPlayer.addRelic(glitter);
        setField("player", glitterRewardPlayer);
        setField("state", new Integer(Constants.STATE_MAP));
        invoke("beginCombatCardReward", new Class[]{boolean.class}, new Object[]{Boolean.FALSE});
        Card[] glitterOffers = (Card[]) getField("pickOffers");
        int glamCount = 0;
        for (int i = 0; i < glitterOffers.length; i++)
            if (Enchantment.GLAM.equals(glitterOffers[i].enchantmentId)) glamCount++;
        require(glamCount == glitterOffers.length,
                "Glitter enchants every generated card reward");
        Player wingRewardPlayer = new Player();
        wingRewardPlayer.addRelic(wingCharm);
        setField("player", wingRewardPlayer);
        setField("state", new Integer(Constants.STATE_MAP));
        invoke("beginCombatCardReward", new Class[]{boolean.class}, new Object[]{Boolean.FALSE});
        Card[] wingOffers = (Card[]) getField("pickOffers");
        int wingSwiftCount = 0;
        for (int i = 0; i < wingOffers.length; i++)
            if (Enchantment.SWIFT.equals(wingOffers[i].enchantmentId)
                    && wingOffers[i].enchantmentLevel == 1) wingSwiftCount++;
        require(wingSwiftCount == 1,
                "Wing Charm enchants one generated card reward with Swift 1");
        setField("player", savedGamePlayer);
        setField("state", new Integer(savedGameState));
        Player stampPlayer = new Player();
        stampPlayer.initDeck(CardLibrary.starterDeck());
        setField("player", stampPlayer);
        setField("state", new Integer(Constants.STATE_MAP));
        invoke("addCatalogRelic", new Class[]{String.class}, new Object[]{"royal-stamp"});
        require(((Integer) getField("state")).intValue() == Constants.STATE_ENCHANT_PICK,
                "choice pickup enchantment opens deck picker");
        key('5');
        require(((Integer) getField("state")).intValue() == Constants.STATE_MAP
                && stampPlayer.hasCatalogRelic("royal-stamp"),
                "choice pickup enchantment returns after selection");
        setField("player", savedGamePlayer);
        setField("state", new Integer(savedGameState));
        Player relicRulesPlayer = new Player();
        int startingGold = relicRulesPlayer.gold;
        relicRulesPlayer.addRelic(redMask);
        relicRulesPlayer.addRelic(potionBelt);
        relicRulesPlayer.addRelic(oldCoin);
        relicRulesPlayer.addRelic(gorget);
        relicRulesPlayer.addRelic(anchor);
        relicRulesPlayer.addRelic(dataDisk);
        Combat relicRulesCombat = new Combat(relicRulesPlayer, new Enemy[]{new Enemy("Relic Test", 50)});
        Enemy relicTestEnemy = (Enemy) relicRulesCombat.enemies.elementAt(0);
        require(redMask != null && relicTestEnemy.weak > 0, "catalog combat-start relic rule");
        require(potionBelt != null && relicRulesPlayer.maxPotionSlots() > 5, "catalog potion-slot relic rule");
        require(oldCoin != null && relicRulesPlayer.gold >= startingGold + 300, "catalog pickup-gold relic rule");
        require(gorget != null && relicRulesPlayer.plating > 0
                && anchor != null && relicRulesPlayer.block >= 10
                && dataDisk != null && relicRulesPlayer.focus == 1,
                "catalog combat-start stats relic rule");
        require(gamePiece != null && gamePiece.catalogPlayPowerDraw == 1
                && gremlinHorn != null && gremlinHorn.catalogEnemyDeathEnergy == 1
                && gremlinHorn.catalogEnemyDeathDraw == 1
                && letterOpener != null && letterOpener.catalogPlaySkillThreshold == 3
                && letterOpener.catalogPlaySkillDamage == 5
                && helicalDart != null && helicalDart.catalogPlayShivDexterity == 1
                && intimidatingHelmet != null && intimidatingHelmet.catalogPlayCostThreshold == 2
                && intimidatingHelmet.catalogPlayCostBlock == 4
                && ivoryTile != null && ivoryTile.catalogPlayCostThreshold == 3
                && ivoryTile.catalogPlayCostEnergy == 1
                && inkBottle != null && inkBottle.catalogPlayCardThreshold == 10
                && jossPaper != null && jossPaper.catalogExhaustThreshold == 5
                && daughterWind != null && daughterWind.catalogPlayAttackBlock == 1
                && lostWisp != null && lostWisp.catalogPlayPowerDamage == 8
                && kusarigama != null && kusarigama.catalogPlayAttackThreshold == 3
                && tingsha != null && tingsha.catalogDiscardDamage == 3
                && toughBandages != null && toughBandages.catalogDiscardBlock == 3
                && selfFormingClay != null && selfFormingClay.catalogLoseHpNextBlock == 3
                && mercuryHourglass != null && mercuryHourglass.catalogStartTurnDamage == 3
                && brimstone != null && brimstone.catalogStartTurnStrength == 2
                && brimstone.catalogStartTurnAllEnemyStrength == 1
                && cloakClasp != null && cloakClasp.catalogEndTurnBlockPerCard == 1
                && lunarPastry != null && lunarPastry.catalogEndTurnStars == 1
                && runicPyramid != null && runicPyramid.catalogEndTurnRetainHand,
                "catalog relic trigger parser batch");
        Player dowsingPlayer = new Player();
        require(dowsingRod != null && dowsingPlayer.deck.size() == 0,
                "Dowsing Rod catalog lookup");
        dowsingPlayer.addRelic(dowsingRod);
        require(dowsingPlayer.dowsingRoomsRemaining == 5
                && dowsingPlayer.deck.size() == 1
                && "dowsing-quest".equals(((Card)dowsingPlayer.deck.elementAt(0)).catalogId),
                "Dowsing Rod adds quest card");
        for (int i = 0; i < 5; i++) dowsingPlayer.enterQuestionRoom();
        require(dowsingPlayer.dowsingRoomsRemaining == 0
                && "abundance-event".equals(((Card)dowsingPlayer.deck.elementAt(0)).catalogId),
                "Dowsing quest transforms after five question rooms");
        require(frozenEgg != null && moltenEgg != null && bingBong != null
                && mummifiedHand != null && pocketwatch != null
                && planisphere != null && planisphere.catalogQuestionHeal == 5
                && stoneHumidifier != null && stoneHumidifier.catalogRestMaxHp == 5
                && reptileTrinket != null && reptileTrinket.catalogPotionStrength == 3
                && mawBank != null && mawBank.catalogFloorGold == 12
                && mealTicket != null && mealTicket.catalogShopHeal == 15,
                "catalog relic secondary rule parser batch");
        require(bagPreparation != null && bagPreparation.catalogCombatStartDraw == 2
                && fakeBloodVial != null && fakeBloodVial.catalogCombatStartHeal == 1
                && divineDestiny != null && divineDestiny.catalogCombatStartStars == 7
                && fencingManual != null && fencingManual.catalogCombatStartForge == 10
                && ninjaScroll != null && ninjaScroll.catalogCombatStartShivs == 3
                && vexingPuzzlebox != null && vexingPuzzlebox.catalogCombatStartRandomCard
                && anchor != null && anchor.catalogStartBlock == 10
                && dataDisk != null && dataDisk.catalogCombatStartFocus == 1
                && veryHotCocoa != null && veryHotCocoa.catalogStartEnergy == 4
                && artOfWar != null && artOfWar.catalogNoAttackNextTurnEnergy == 1
                && rippleBasin != null && rippleBasin.catalogNoAttackEndTurnBlock == 4
                && brilliantScarf != null && brilliantScarf.catalogFreeCardTurnThreshold == 5
                && velvetChoker != null && velvetChoker.catalogMaxCardsPerTurn == 6
                && candelabra != null && candelabra.catalogTurnGate == 2
                && candelabra.catalogTurnGateEnergy == 2
                && chandelier != null && chandelier.catalogTurnGate == 3
                && chandelier.catalogTurnGateEnergy == 3
                && hornCleat != null && hornCleat.catalogTurnGate == 2
                && hornCleat.catalogTurnGateBlock == 14
                && captainsWheel != null && captainsWheel.catalogTurnGate == 3
                && captainsWheel.catalogTurnGateBlock == 18
                && paelsFlesh != null && paelsFlesh.catalogTurnGate == 3
                && paelsFlesh.catalogTurnGateEnergy == 1
                && paelsFlesh.catalogTurnGateRepeats
                && sparklingRouge != null && sparklingRouge.catalogTurnGate == 3
                && sparklingRouge.catalogTurnGateStrength == 1
                && sparklingRouge.catalogTurnGateDexterity == 1
                && ornamentalFan != null && ornamentalFan.catalogPlayAttackThreshold == 3
                && ornamentalFan.catalogAttackThresholdBlock == 4
                && nunchaku != null && nunchaku.catalogPlayAttackThreshold == 10
                && nunchaku.catalogAttackThresholdEnergy == 1
                && theBoot != null && theBoot.catalogMinUnblockedAttackDamage == 5
                && lizardTail != null && lizardTail.catalogDeathHealPercent == 50
                && redSkull != null && redSkull.catalogLowHpStrength == 3
                && runicCapacitor != null && runicCapacitor.catalogOrbSlots == 3
                && goldPlatedCables != null && goldPlatedCables.catalogRightmostOrbPassiveRepeats == 1
                && chemicalX != null && chemicalX.catalogXEffectBonus == 2,
                "catalog combat-opening relic parser batch");
        Player noAttackRelicPlayer = new Player();
        noAttackRelicPlayer.addRelic(artOfWar);
        noAttackRelicPlayer.addRelic(rippleBasin);
        noAttackRelicPlayer.attacksPlayedThisTurn = 0;
        noAttackRelicPlayer.endTurn();
        require(noAttackRelicPlayer.nextTurnEnergy == 1
                && noAttackRelicPlayer.block == 4,
                "catalog no-attack end-turn relic rules");
        Player scarfPlayer = new Player();
        scarfPlayer.addRelic(brilliantScarf);
        new Combat(scarfPlayer, new Enemy[]{new Enemy("Scarf Test", 100)});
        scarfPlayer.energy = 4;
        for (int i = 0; i < 5; i++) scarfPlayer.hand.addElement(new Card("scarf-" + i, Card.TYPE_SKILL, 1));
        for (int i = 0; i < 5; i++) scarfPlayer.playCard(0, null);
        require(scarfPlayer.cardsPlayedThisTurn == 5 && scarfPlayer.energy == 0,
                "Brilliant Scarf fifth card is free");
        Player chokerPlayer = new Player();
        chokerPlayer.addRelic(velvetChoker);
        new Combat(chokerPlayer, new Enemy[]{new Enemy("Choker Test", 100)});
        chokerPlayer.energy = 20;
        for (int i = 0; i < 7; i++) chokerPlayer.hand.addElement(new Card("choker-" + i, Card.TYPE_SKILL, 0));
        for (int i = 0; i < 7; i++) chokerPlayer.playCard(0, null);
        require(chokerPlayer.cardsPlayedThisTurn == 6 && chokerPlayer.hand.size() == 1,
                "Velvet Choker six-card limit");
        Player delayedTurnPlayer = new Player();
        delayedTurnPlayer.addRelic(candelabra);
        delayedTurnPlayer.addRelic(captainsWheel);
        new Combat(delayedTurnPlayer, new Enemy[]{new Enemy("Delayed Turn Test", 100)});
        require(delayedTurnPlayer.combatTurnNumber == 1 && delayedTurnPlayer.energy == 3,
                "delayed-turn relics wait for target turn");
        delayedTurnPlayer.startTurn();
        require(delayedTurnPlayer.combatTurnNumber == 2 && delayedTurnPlayer.energy == 5
                && delayedTurnPlayer.block == 0,
                "second-turn relic gate");
        delayedTurnPlayer.startTurn();
        require(delayedTurnPlayer.combatTurnNumber == 3 && delayedTurnPlayer.energy == 3
                && delayedTurnPlayer.block == 18,
                "third-turn relic gate");
        Player attackCountRelicPlayer = new Player();
        attackCountRelicPlayer.addRelic(ornamentalFan);
        new Combat(attackCountRelicPlayer, new Enemy[]{new Enemy("Attack Count Test", 100)});
        for (int i = 0; i < 3; i++)
            attackCountRelicPlayer.hand.addElement(new Card("fan-attack-" + i, Card.TYPE_ATTACK, 0));
        Enemy attackCountTarget = (Enemy) attackCountRelicPlayer.combatEnemies[0];
        for (int i = 0; i < 3; i++) attackCountRelicPlayer.playCard(0, attackCountTarget);
        require(attackCountRelicPlayer.attacksPlayedThisTurn == 3
                && attackCountRelicPlayer.block == 4,
                "Ornamental Fan third attack block");
        Player bootPlayer = new Player();
        bootPlayer.addRelic(theBoot);
        Combat bootCombat = new Combat(bootPlayer, new Enemy[]{new Enemy("Boot Test", 100)});
        Enemy bootTarget = (Enemy) bootCombat.enemies.elementAt(0);
        Card bootAttack = new Card("boot-attack", Card.TYPE_ATTACK, 0);
        bootAttack.damage = 3;
        bootPlayer.hand.addElement(bootAttack);
        bootPlayer.playCard(0, bootTarget);
        require(bootTarget.hp == 95, "The Boot raises small attack damage");
        Player tailPlayer = new Player();
        tailPlayer.addRelic(lizardTail);
        new Combat(tailPlayer, new Enemy[]{new Enemy("Tail Test", 100)});
        int tailHalfHp = tailPlayer.maxHp / 2;
        tailPlayer.takeDamage(9999);
        require(tailPlayer.hp == tailHalfHp && !tailPlayer.isDead(),
                "Lizard Tail prevents first death");
        tailPlayer.takeDamage(9999);
        require(tailPlayer.hp == 0 && tailPlayer.isDead(),
                "Lizard Tail is consumed once");
        Player skullPlayer = new Player();
        skullPlayer.addRelic(redSkull);
        Combat skullCombat = new Combat(skullPlayer, new Enemy[]{new Enemy("Skull Test", 100)});
        skullPlayer.hp = skullPlayer.maxHp / 2;
        Enemy skullTarget = (Enemy) skullCombat.enemies.elementAt(0);
        Card skullAttack = new Card("skull-attack", Card.TYPE_ATTACK, 0);
        skullAttack.damage = 1;
        skullPlayer.hand.addElement(skullAttack);
        skullPlayer.playCard(0, skullTarget);
        require(skullTarget.hp == 96, "Red Skull low-HP strength damage");
        Player orbRelicPlayer = new Player();
        orbRelicPlayer.addRelic(runicCapacitor);
        orbRelicPlayer.addRelic(goldPlatedCables);
        Combat orbRelicCombat = new Combat(orbRelicPlayer, new Enemy[]{new Enemy("Orb Relic Test", 100)});
        require(orbRelicPlayer.maxOrbs() == 6, "Runic Capacitor extra orb slots");
        orbRelicPlayer.orbs.addElement(new Orb(Orb.T_LIGHTNING));
        orbRelicCombat.endPlayerTurn();
        Enemy orbRelicTarget = (Enemy) orbRelicCombat.enemies.elementAt(0);
        require(orbRelicTarget.hp == 94, "Gold-Plated Cables rightmost passive");
        Player chemicalPlayer = new Player();
        chemicalPlayer.addRelic(chemicalX);
        Combat chemicalCombat = new Combat(chemicalPlayer, new Enemy[]{new Enemy("Chemical X Test", 100)});
        chemicalPlayer.energy = 3;
        Enemy chemicalTarget = (Enemy) chemicalCombat.enemies.elementAt(0);
        Card xAttack = new Card("chemical-x-attack", Card.TYPE_ATTACK, 0);
        xAttack.catalogCostX = true;
        xAttack.xRepeat = true;
        xAttack.damage = 1;
        chemicalPlayer.hand.addElement(xAttack);
        chemicalPlayer.playCard(0, chemicalTarget);
        require(chemicalTarget.hp == 95 && chemicalPlayer.energy == 0,
                "Chemical X increases X attack effect");
        Card terraforming = ContentCatalog.cardById("terraforming-the-regent");
        Card prepTime = ContentCatalog.cardById("prep-time-colorless");
        require(terraforming != null && terraforming.vigorAmount == 7
                && terraforming.upgradeVigor == 10
                && prepTime != null && prepTime.startTurnVigor == 4
                && prepTime.upgradeStartTurnVigor == 6
                && akabeko != null && akabeko.catalogCombatStartVigor == 8,
                "Vigor catalog parser and upgrade values");
        Player vigorPlayer = new Player();
        vigorPlayer.addRelic(akabeko);
        Combat vigorCombat = new Combat(vigorPlayer, new Enemy[]{new Enemy("Vigor Test", 100)});
        Enemy vigorTarget = (Enemy) vigorCombat.enemies.elementAt(0);
        Card vigorAttack = new Card("vigor-multi-hit", Card.TYPE_ATTACK, 0);
        vigorAttack.damage = 1;
        vigorAttack.hits = 2;
        vigorPlayer.hand.addElement(vigorAttack);
        vigorPlayer.playCard(0, vigorTarget);
        require(vigorTarget.hp == 82 && vigorPlayer.vigor == 0,
                "Vigor adds to every hit and is consumed by the attack");
        Card slyCard = ContentCatalog.cardById("untouchable-silent");
        Card handTrick = ContentCatalog.cardById("hand-trick-silent");
        Card masterPlanner = ContentCatalog.cardById("master-planner-silent");
        require(slyCard != null && slyCard.sly && handTrick != null && handTrick.grantSlyToSkill
                && masterPlanner != null && masterPlanner.makeSkillsSly,
                "Sly catalog parser and granting cards");
        Player slyPlayer = new Player();
        Combat slyCombat = new Combat(slyPlayer, new Enemy[]{new Enemy("Sly Test", 100)});
        Enemy slyTarget = (Enemy) slyCombat.enemies.elementAt(0);
        Card discardTrigger = new Card("sly-discard-trigger", Card.TYPE_SKILL, 0);
        discardTrigger.discardAmount = 1;
        Card slyAttack = new Card("sly-test-attack", Card.TYPE_ATTACK, 0);
        slyAttack.damage = 5;
        slyAttack.sly = true;
        slyPlayer.hand.addElement(slyAttack);
        slyPlayer.hand.addElement(discardTrigger);
        slyPlayer.playCard(1, slyTarget);
        require(slyTarget.hp == 95 && slyPlayer.cardsPlayedThisCombat == 2,
                "Sly discarded from hand plays for free");
        require(centennialPuzzle != null && centennialPuzzle.catalogFirstLoseHpDraw == 3
                && demonTongue != null && demonTongue.catalogFirstLoseHpHeal == 1
                && permafrost != null && permafrost.catalogFirstPowerBlock == 7
                && tuningFork != null && tuningFork.catalogPlaySkillCombatThreshold == 10
                && tuningFork.catalogPlaySkillBlock == 7,
                "catalog first-trigger relic parser batch");
        require(burningSticks != null && burningSticks.catalogFirstExhaustSkillCopy
                && vambrace != null && vambrace.catalogFirstCardBlockDouble
                && theAbacus != null && theAbacus.catalogShuffleBlock == 6
                && whiteBeastStatue != null && whiteBeastStatue.catalogGuaranteedCombatPotion
                && regalite != null && regalite.catalogCreateCardBlock == 4,
                "catalog card-source relic parser batch");
        require(charonsAshes != null && charonsAshes.catalogExhaustDamageAll == 3
                && endlessAppetite != null && endlessAppetite.catalogExhaustStrength == 1
                && happyFlower != null && happyFlower.catalogTurnGateInterval == 3
                && happyFlower.catalogTurnGateEnergy == 1
                && pendulum != null && pendulum.catalogTurnGateInterval == 3
                && pendulum.catalogTurnGateDraw == 1
                && eternalFeather != null && eternalFeather.catalogRestHealPerFive == 3
                && regalPillow != null && regalPillow.catalogRestHealBonus == 15
                && tinyMailbox != null && tinyMailbox.catalogRestPotionCount == 2
                && metronome != null && metronome.catalogChannelThreshold == 7
                && metronome.catalogChannelDamageAll == 30,
                "catalog exhaust, rest, interval and orb relic parser batch");
        require(amethystAubergine != null && amethystAubergine.catalogEnemyGoldBonus == 15
                && blackStar != null && blackStar.catalogEliteRelicReward == 1
                && whiteStar != null && whiteStar.catalogEliteCardReward == 1
                && prayerWheel != null && prayerWheel.catalogNormalCardReward == 1
                && boomingConch != null && boomingConch.catalogEliteCombatDraw == 2
                && boomingConch.catalogEliteCombatEnergy == 1
                && bigHat != null && bigHat.catalogStartCombatEtherealCards == 2
                && bellows != null && bellows.catalogStartCombatUpgradeHand
                && boneTea != null && boneTea.catalogNextCombatUpgradeHand
                && chosenCheese != null && chosenCheese.catalogEndCombatMaxHp == 1
                && meatOnTheBone != null && meatOnTheBone.catalogEndCombatHealThresholdPercent == 50
                && meatOnTheBone.catalogEndCombatHeal == 12
                && ruinedHelmet != null && ruinedHelmet.catalogFirstStrengthDouble == 1
                && paperKrane != null && paperKrane.catalogWeakDamageTakenPercent == 40
                && sturdyClamp != null && sturdyClamp.catalogPersistBlock == 10
                && strikeDummy != null && strikeDummy.catalogStrikeDamageBonus == 3
                && miniatureCannon != null && miniatureCannon.catalogUpgradedAttackDamage == 3
                && undyingSigil != null && undyingSigil.catalogDoomDamageTakenPercent == 50
                && alchemicalCoffer != null && alchemicalCoffer.catalogPickupPotionCount == 4
                && arcaneScroll != null && arcaneScroll.catalogPickupRandomRareCard
                && cauldron != null && cauldron.catalogPickupPotionCount == 5
                && delicateFrond != null && delicateFrond.catalogCombatStartFillEmptyPotions
                && distinguishedCape != null && distinguishedCape.catalogPickupCurseCount == 2
                && distinguishedCape.catalogPickupApparitionCount == 3
                && largeCapsule != null && largeCapsule.catalogPickupRelicCount == 2
                && largeCapsule.catalogPickupAddStrikeDefend
                && beatingRemnant != null && beatingRemnant.catalogMaxHpLossPerTurn == 20
                && bowlerHat != null && bowlerHat.catalogGoldBonusPercent == 25
                && diamondDiadem != null && diamondDiadem.catalogFewCardsDamageReductionPercent == 50
                && diamondDiadem.catalogStartBlock == 0
                && paperPhrog != null && paperPhrog.catalogVulnerableDamageBonusPercent == 75
                && tungstenRod != null && tungstenRod.catalogFlatDamageReduction == 1
                && biiigHug != null && biiigHug.catalogSootOnShuffle,
                "new relic reward, combat and damage parser batch");
        require(electricShrymp != null
                && Enchantment.IMBUED.equals(electricShrymp.catalogPickupEnchantmentId)
                && electricShrymp.catalogPickupEnchantmentType == Card.TYPE_SKILL
                && nutritiousSoup != null
                && Enchantment.TEZCATARAS_EMBER.equals(nutritiousSoup.catalogPickupEnchantmentId)
                && nutritiousSoup.catalogPickupEnchantmentAllStrikes
                && paelsClaw != null && Enchantment.GOOPY.equals(paelsClaw.catalogPickupEnchantmentId)
                && paelsClaw.catalogPickupEnchantmentAllDefends
                && paelsGrowth != null && Enchantment.CLONE.equals(paelsGrowth.catalogPickupEnchantmentId)
                && paelsGrowth.catalogPickupEnchantmentType == -3
                && punchDagger != null && Enchantment.MOMENTUM.equals(punchDagger.catalogPickupEnchantmentId)
                && punchDagger.catalogPickupEnchantmentType == Card.TYPE_ATTACK
                && punchDagger.catalogPickupEnchantmentLevel == 5
                && triBoomerang != null && Enchantment.INSTINCT.equals(triBoomerang.catalogPickupEnchantmentId)
                && triBoomerang.catalogPickupEnchantmentType == Card.TYPE_ATTACK
                && triBoomerang.catalogPickupEnchantmentCount == 3
                && glitter != null && Enchantment.GLAM.equals(glitter.catalogRewardEnchantmentId)
                && glitter.catalogRewardEnchantmentAll
                && silkenTress != null && silkenTress.catalogRewardEnchantmentFirstOnly
                && wingCharm != null && Enchantment.SWIFT.equals(wingCharm.catalogRewardEnchantmentId)
                && wingCharm.catalogRewardEnchantmentLevel == 1
                && mysticLighter != null && mysticLighter.catalogEnchantedAttackDamage == 9,
                "enchantment-target and card-reward relic parser batch");
        Player newRelicPlayer = new Player();
        newRelicPlayer.addRelic(ruinedHelmet);
        newRelicPlayer.gainStrength(2);
        newRelicPlayer.gainStrength(1);
        require(newRelicPlayer.strength == 5, "Ruined Helmet doubles first Strength gain");
        newRelicPlayer.addRelic(paperKrane);
        Enemy damageTest = new Enemy("Paper Test", 100);
        damageTest.weak = 2;
        require(newRelicPlayer.enemyAttackDamage(damageTest, 10) == 6,
                "Paper Krane changes Weak damage reduction");
        damageTest.weak = 0;
        damageTest.doom = 100;
        newRelicPlayer.addRelic(undyingSigil);
        require(newRelicPlayer.enemyAttackDamage(damageTest, 10) == 5,
                "Undying Sigil reduces high-Doom enemy damage");
        Player phrogPlayer = new Player();
        phrogPlayer.addRelic(paperPhrog);
        Enemy phrogEnemy = new Enemy("Paper Phrog Test", 100);
        new Combat(phrogPlayer, new Enemy[]{phrogEnemy});
        phrogEnemy.vulnerable = 1;
        phrogEnemy.takeDamage(10);
        require(phrogEnemy.hp == 83,
                "Paper Phrog raises Vulnerable damage to 75 percent");
        Player rodPlayer = new Player();
        rodPlayer.addRelic(tungstenRod);
        int rodHp = rodPlayer.hp;
        rodPlayer.takeDamage(1);
        require(rodPlayer.hp == rodHp,
                "Tungsten Rod prevents one HP of loss");
        Player remnantPlayer = new Player();
        remnantPlayer.initDeck(CardLibrary.starterDeck());
        remnantPlayer.addRelic(beatingRemnant);
        remnantPlayer.hp = remnantPlayer.maxHp = 100;
        new Combat(remnantPlayer, new Enemy[]{new Enemy("Remnant Test", 100)});
        remnantPlayer.takeDamage(15);
        remnantPlayer.takeDamage(15);
        require(remnantPlayer.hp == 80,
                "Beating Remnant caps HP loss at 20 per turn");
        remnantPlayer.startTurn();
        remnantPlayer.takeDamage(10);
        require(remnantPlayer.hp == 70,
                "Beating Remnant resets its cap on the next turn");
        Player diademPlayer = new Player();
        diademPlayer.addRelic(diamondDiadem);
        Enemy diademEnemy = new Enemy("Diadem Test", 100);
        new Combat(diademPlayer, new Enemy[]{diademEnemy});
        require(diademPlayer.enemyAttackDamage(diademEnemy, 10) == 5,
                "Diamond Diadem halves enemy damage at two cards or fewer");
        diademPlayer.cardsPlayedThisTurn = 3;
        require(diademPlayer.enemyAttackDamage(diademEnemy, 10) == 10,
                "Diamond Diadem stops reducing damage after the third card");
        Player sootPlayer = new Player();
        sootPlayer.initDeck(CardLibrary.starterDeck());
        sootPlayer.addRelic(biiigHug);
        new Combat(sootPlayer, new Enemy[]{new Enemy("Soot Test", 100)});
        boolean sootFound = false;
        for (int i = 0; i < sootPlayer.drawPile.size(); i++) {
            Card c = (Card) sootPlayer.drawPile.elementAt(i);
            if ("soot-status".equals(c.catalogId)) sootFound = true;
        }
        require(sootFound, "Biiig Hug adds Soot when the draw pile shuffles");
        Player openingPlayer = new Player();
        Card[] eliteOpeningDeck = new Card[10];
        for (int i = 0; i < eliteOpeningDeck.length; i++)
            eliteOpeningDeck[i] = new Card("opening-" + i, Card.TYPE_SKILL, 0);
        openingPlayer.initDeck(eliteOpeningDeck);
        openingPlayer.addRelic(boomingConch);
        openingPlayer.combatIsElite = true;
        new Combat(openingPlayer, new Enemy[]{new Enemy("Elite Opening Test", 100)});
        require(openingPlayer.energy == 4 && openingPlayer.hand.size() == 7,
                "elite combat opening draw and energy relic");
        Player persistPlayer = new Player();
        persistPlayer.addRelic(sturdyClamp);
        new Combat(persistPlayer, new Enemy[]{new Enemy("Clamp Test", 100)});
        persistPlayer.block = 15;
        persistPlayer.startTurn();
        require(persistPlayer.block == 10, "Sturdy Clamp preserves capped Block");
        Player exhaustRelicPlayer = new Player();
        exhaustRelicPlayer.addRelic(charonsAshes);
        exhaustRelicPlayer.addRelic(endlessAppetite);
        Combat exhaustRelicCombat = new Combat(exhaustRelicPlayer, new Enemy[]{new Enemy("Ash Test", 100)});
        Card exhaustTrigger = new Card("exhaust-trigger", Card.TYPE_SKILL, 0);
        exhaustTrigger.exhaust = true;
        exhaustRelicPlayer.hand.addElement(exhaustTrigger);
        exhaustRelicPlayer.playCard(0, null);
        Enemy ashTarget = (Enemy) exhaustRelicCombat.enemies.elementAt(0);
        require(ashTarget.hp == 97 && exhaustRelicPlayer.strength == 1,
                "Charon's Ashes and Endless Appetite exhaust triggers");
        Player restRelicPlayer = new Player();
        Card[] restDeck = new Card[10];
        for (int i = 0; i < restDeck.length; i++) restDeck[i] = new Card("rest-" + i, Card.TYPE_SKILL, 0);
        restRelicPlayer.initDeck(restDeck);
        restRelicPlayer.hp = 1;
        restRelicPlayer.addRelic(eternalFeather);
        restRelicPlayer.addRelic(regalPillow);
        restRelicPlayer.addRelic(tinyMailbox);
        restRelicPlayer.notifyRestSite();
        require(restRelicPlayer.hp == 22 && restRelicPlayer.potions.size() == 2,
                "Rest Site relic healing and potion triggers");
        Player firstTriggerPlayer = new Player();
        Card[] firstTriggerDeck = new Card[12];
        for (int i = 0; i < firstTriggerDeck.length; i++)
            firstTriggerDeck[i] = new Card("first-trigger-" + i, Card.TYPE_SKILL, 0);
        firstTriggerPlayer.initDeck(firstTriggerDeck);
        firstTriggerPlayer.addRelic(centennialPuzzle);
        firstTriggerPlayer.addRelic(demonTongue);
        int firstTriggerHp = firstTriggerPlayer.hp;
        new Combat(firstTriggerPlayer, new Enemy[]{new Enemy("First Trigger Test", 100)});
        firstTriggerPlayer.takeDamage(2);
        require(firstTriggerPlayer.hp == firstTriggerHp && firstTriggerPlayer.hand.size() >= 8,
                "first combat damage relic triggers");
        Player powerRelicPlayer = new Player();
        powerRelicPlayer.addRelic(permafrost);
        Combat powerRelicCombat = new Combat(powerRelicPlayer, new Enemy[]{new Enemy("Power Test", 100)});
        powerRelicPlayer.hand.addElement(new Card("power-test", Card.TYPE_POWER, 0));
        powerRelicPlayer.playCard(powerRelicPlayer.hand.size() - 1, null);
        require(powerRelicPlayer.block == 7, "Permafrost first Power block");
        Player tuningPlayer = new Player();
        tuningPlayer.addRelic(tuningFork);
        Combat tuningCombat = new Combat(tuningPlayer, new Enemy[]{new Enemy("Tuning Test", 100)});
        for (int i = 0; i < 10; i++)
            tuningPlayer.hand.addElement(new Card("skill-test-" + i, Card.TYPE_SKILL, 0));
        for (int i = 0; i < 10; i++) tuningPlayer.playCard(0, null);
        require(tuningPlayer.block == 7, "Tuning Fork tenth Skill block");
        Player sourceRelicPlayer = new Player();
        sourceRelicPlayer.addRelic(burningSticks);
        sourceRelicPlayer.addRelic(vambrace);
        Combat sourceRelicCombat = new Combat(sourceRelicPlayer, new Enemy[]{new Enemy("Source Test", 100)});
        Card exhaustingSkill = new Card("exhausting-skill", Card.TYPE_SKILL, 0);
        exhaustingSkill.exhaust = true;
        exhaustingSkill.block = 3;
        sourceRelicPlayer.hand.addElement(exhaustingSkill);
        sourceRelicPlayer.playCard(sourceRelicPlayer.hand.size() - 1, null);
        require(sourceRelicPlayer.block == 6 && sourceRelicPlayer.hand.size() >= 1,
                "Burning Sticks copy and Vambrace card block");
        Player abacusPlayer = new Player();
        Card[] abacusDeck = new Card[5];
        for (int i = 0; i < abacusDeck.length; i++) abacusDeck[i] = new Card("abacus-" + i, Card.TYPE_SKILL, 0);
        abacusPlayer.initDeck(abacusDeck);
        abacusPlayer.addRelic(theAbacus);
        new Combat(abacusPlayer, new Enemy[]{new Enemy("Abacus Test", 100)});
        int abacusBlock = abacusPlayer.block;
        abacusPlayer.discardPile.addElement(new Card("reshuffle", Card.TYPE_SKILL, 0));
        abacusPlayer.drawCards(1);
        require(abacusPlayer.block == abacusBlock + 6, "The Abacus draw-pile shuffle block");
        Player potionRewardPlayer = new Player();
        potionRewardPlayer.addRelic(whiteBeastStatue);
        require(potionRewardPlayer.grantGuaranteedCombatPotion()
                && potionRewardPlayer.potions.size() == 1,
                "White Beast Statue guaranteed potion reward");
        Player regalitePlayer = new Player();
        regalitePlayer.addRelic(regalite);
        new Combat(regalitePlayer, new Enemy[]{new Enemy("Regalite Test", 100)});
        int regaliteBefore = regalitePlayer.block;
        Card creator = new Card("regalite-creator", Card.TYPE_SKILL, 0);
        creator.createCardCount = 1;
        creator.createCardType = Card.TYPE_SKILL;
        regalitePlayer.hand.addElement(creator);
        regalitePlayer.playCard(regalitePlayer.hand.size() - 1, null);
        require(regalitePlayer.block == regaliteBefore + 4,
                "Regalite first created card block");
        int regaliteAfterFirst = regalitePlayer.block;
        regalitePlayer.notifyCardCreated();
        require(regalitePlayer.block == regaliteAfterFirst,
                "Regalite only once per turn");
        regalitePlayer.startTurn();
        int regaliteAfterReset = regalitePlayer.block;
        regalitePlayer.notifyCardCreated();
        require(regalitePlayer.block == regaliteAfterReset + 4,
                "Regalite resets each turn");
        Card deathsDoor = ContentCatalog.cardById("deaths-door-necrobinder");
        require(deathsDoor != null && deathsDoor.bonusBlockIfDoomApplied == 2,
                "Deaths Door conditional block parser");
        Player doomCardPlayer = new Player();
        Combat doomCardCombat = new Combat(doomCardPlayer, new Enemy[]{new Enemy("Doom Test", 100)});
        Enemy doomTarget = (Enemy) doomCardCombat.enemies.elementAt(0);
        Card doomSource = new Card("doom-source", Card.TYPE_SKILL, 0);
        doomSource.doomAdd = 1;
        doomCardPlayer.hand.addElement(doomSource);
        doomCardPlayer.playCard(0, doomTarget);
        doomCardPlayer.hand.addElement(deathsDoor);
        doomCardPlayer.playCard(0, doomTarget);
        require(doomCardPlayer.block == 8, "Deaths Door gains conditional Doom block");
        Player openingRelicPlayer = new Player();
        Card[] openingDeck = new Card[12];
        for (int i = 0; i < openingDeck.length; i++) openingDeck[i] = new Card("opening-" + i, Card.TYPE_SKILL, 0);
        openingRelicPlayer.initDeck(openingDeck);
        int hpBeforeOpening = openingRelicPlayer.hp;
        openingRelicPlayer.addRelic(bagPreparation);
        openingRelicPlayer.addRelic(fakeBloodVial);
        openingRelicPlayer.addRelic(divineDestiny);
        openingRelicPlayer.addRelic(fencingManual);
        openingRelicPlayer.addRelic(ninjaScroll);
        openingRelicPlayer.addRelic(vexingPuzzlebox);
        Combat openingRelicCombat = new Combat(openingRelicPlayer, new Enemy[]{new Enemy("Opening Test", 100)});
        require(openingRelicPlayer.hand.size() == 10
                && openingRelicPlayer.hp == hpBeforeOpening
                && openingRelicPlayer.stars == 7
                && openingRelicPlayer.forge == 10,
                "catalog combat-opening relic execution");
        openingRelicCombat.endPlayerTurn();
        require(openingRelicPlayer.hand.size() <= 7,
                "catalog combat-opening draw bonus is not repeated every turn");
        Player eggPlayer = new Player();
        eggPlayer.addRelic(frozenEgg);
        Card eggPower = new Card("Egg Power", Card.TYPE_POWER, 1);
        eggPlayer.addCardToDeck(eggPower);
        require(((Card) eggPlayer.deck.elementAt(0)).upgraded,
                "Frozen Egg upgrades added Power");
        Player moltenPlayer = new Player();
        moltenPlayer.addRelic(moltenEgg);
        Card eggAttack = new Card("Egg Attack", Card.TYPE_ATTACK, 1);
        moltenPlayer.addCardToDeck(eggAttack);
        require(((Card) moltenPlayer.deck.elementAt(0)).upgraded,
                "Molten Egg upgrades added Attack");
        Player toxicPlayer = new Player();
        toxicPlayer.addRelic(toxicEgg);
        Card eggSkill = new Card("Egg Skill", Card.TYPE_SKILL, 1);
        toxicPlayer.addCardToDeck(eggSkill);
        require(((Card) toxicPlayer.deck.elementAt(0)).upgraded,
                "Toxic Egg upgrades added Skill");
        Player periaptPlayer = new Player();
        periaptPlayer.addRelic(darkstonePeriapt);
        int periaptMaxHp = periaptPlayer.maxHp;
        periaptPlayer.addCardToDeck(Card.makeCurseNormality());
        require(periaptPlayer.maxHp == periaptMaxHp + 6,
                "Darkstone Periapt raises Max HP on Curse");
        Player bingPlayer = new Player();
        bingPlayer.addRelic(bingBong);
        bingPlayer.addCardToDeck(new Card("Bing Card", Card.TYPE_SKILL, 1));
        require(bingPlayer.deck.size() == 2, "Bing Bong duplicates added card");
        Player handRelicPlayer = new Player();
        handRelicPlayer.addRelic(mummifiedHand);
        handRelicPlayer.startCombat();
        handRelicPlayer.energy = 1;
        handRelicPlayer.hand.addElement(ContentCatalog.cardById("defragment-defect"));
        Card freeCandidate = new Card("Free Candidate", Card.TYPE_SKILL, 1);
        handRelicPlayer.hand.addElement(freeCandidate);
        handRelicPlayer.playCard(0, null);
        require(freeCandidate.costZero, "Mummified Hand makes a hand card free");
        Player watchPlayer = new Player();
        watchPlayer.addRelic(pocketwatch);
        watchPlayer.startCombat();
        watchPlayer.endTurn();
        require(watchPlayer.drawNextTurn == 3, "Pocketwatch delayed draw");
        Player iceCreamPlayer;
        Relic iceCream = null;
        for (int i = 0; i < ContentCatalog.relicCount(); i++) {
            Relic candidate = ContentCatalog.relicAt(i);
            if (candidate != null && "ice-cream".equals(candidate.catalogId)) {
                iceCream = candidate;
                break;
            }
        }
        iceCreamPlayer = new Player();
        iceCreamPlayer.addRelic(iceCream);
        iceCreamPlayer.startCombat();
        iceCreamPlayer.energy = 2;
        iceCreamPlayer.startTurn();
        require(iceCream != null && iceCream.catalogConserveEnergy
                && iceCreamPlayer.energy == Constants.START_ENERGY + 2,
                "Ice Cream conserves unused energy between turns");
        Player triggerRelicPlayer = new Player();
        triggerRelicPlayer.addRelic(reptileTrinket);
        triggerRelicPlayer.notifyPotionUsed();
        require(triggerRelicPlayer.strength == 3, "Reptile Trinket potion trigger");
        Player mawPlayer = new Player();
        mawPlayer.addRelic(mawBank);
        int mawGold = mawPlayer.gold;
        mawPlayer.notifyFloorClimbed();
        require(mawPlayer.gold == mawGold + 12, "Maw Bank floor gold");
        mawPlayer.notifyShopGoldSpent();
        mawPlayer.notifyFloorClimbed();
        require(mawPlayer.gold == mawGold + 12, "Maw Bank disables after shop spend");
        Player relicTriggerPlayer = new Player();
        relicTriggerPlayer.addRelic(letterOpener);
        relicTriggerPlayer.addRelic(daughterWind);
        Combat relicTriggerCombat = new Combat(relicTriggerPlayer, new Enemy[]{new Enemy("Relic Trigger Test", 100)});
        Enemy relicTriggerEnemy = (Enemy) relicTriggerCombat.enemies.elementAt(0);
        relicTriggerPlayer.energy = 10;
        for (int i = 0; i < 3; i++) {
            Card skill = new Card("relic-skill", Card.TYPE_SKILL, 0);
            relicTriggerPlayer.hand.addElement(skill);
            relicTriggerPlayer.playCard(relicTriggerPlayer.hand.size() - 1, relicTriggerEnemy);
        }
        require(relicTriggerEnemy.hp == 95, "letter opener skill threshold execution");
        Card attackForRelic = new Card("relic-attack", Card.TYPE_ATTACK, 0);
        attackForRelic.damage = 1;
        relicTriggerPlayer.hand.addElement(attackForRelic);
        relicTriggerPlayer.playCard(relicTriggerPlayer.hand.size() - 1, relicTriggerEnemy);
        require(relicTriggerPlayer.block == 1, "daughter of the wind attack block execution");
        Player hornPlayer = new Player();
        hornPlayer.addRelic(gremlinHorn);
        Combat hornCombat = new Combat(hornPlayer, new Enemy[]{new Enemy("Horn Test", 5)});
        hornPlayer.energy = 1;
        Card hornAttack = new Card("horn-attack", Card.TYPE_ATTACK, 1);
        hornAttack.damage = 5;
        hornPlayer.hand.addElement(hornAttack);
        hornPlayer.playCard(0, (Enemy) hornCombat.enemies.elementAt(0));
        require(hornPlayer.energy == 1, "gremlin horn enemy-death energy execution");
        Player discardRelicPlayer = new Player();
        discardRelicPlayer.addRelic(tingsha);
        discardRelicPlayer.addRelic(toughBandages);
        Combat discardRelicCombat = new Combat(discardRelicPlayer, new Enemy[]{new Enemy("Discard Test", 50)});
        discardRelicPlayer.hand.addElement(new Card("discard-me", Card.TYPE_SKILL, 0));
        discardRelicPlayer.endTurn();
        require(((Enemy)discardRelicCombat.enemies.elementAt(0)).hp == 47
                && discardRelicPlayer.block == 3,
                "discard relic trigger execution");
        Player clayPlayer = new Player();
        clayPlayer.addRelic(selfFormingClay);
        new Combat(clayPlayer, new Enemy[]{new Enemy("Clay Test", 50)});
        clayPlayer.takeDamage(1);
        require(clayPlayer.nextTurnBlock == 3, "self-forming clay delayed block");
        clayPlayer.startTurn();
        require(clayPlayer.block == 3, "self-forming clay delayed block timing");
        Player startRelicPlayer = new Player();
        startRelicPlayer.addRelic(mercuryHourglass);
        startRelicPlayer.addRelic(brimstone);
        Combat startRelicCombat = new Combat(startRelicPlayer, new Enemy[]{new Enemy("Start Test", 50)});
        Enemy startRelicEnemy = (Enemy)startRelicCombat.enemies.elementAt(0);
        require(startRelicEnemy.hp == 47 && startRelicPlayer.strength == 2
                && startRelicEnemy.strength == 1,
                "start-turn relic trigger execution");
        Player endRelicPlayer = new Player();
        endRelicPlayer.addRelic(cloakClasp);
        endRelicPlayer.addRelic(lunarPastry);
        Combat endRelicCombat = new Combat(endRelicPlayer, new Enemy[]{new Enemy("End Test", 50)});
        endRelicPlayer.hand.addElement(new Card("held-1", Card.TYPE_SKILL, 0));
        endRelicPlayer.hand.addElement(new Card("held-2", Card.TYPE_SKILL, 0));
        endRelicPlayer.endTurn();
        require(endRelicPlayer.block == 2 && endRelicPlayer.stars == 1
                && endRelicPlayer.hand.size() == 0,
                "end-turn relic trigger execution");
        Player pyramidPlayer = new Player();
        pyramidPlayer.addRelic(runicPyramid);
        new Combat(pyramidPlayer, new Enemy[]{new Enemy("Pyramid Test", 50)});
        pyramidPlayer.hand.addElement(new Card("retained", Card.TYPE_SKILL, 0));
        pyramidPlayer.endTurn();
        require(pyramidPlayer.hand.size() == 1 && pyramidPlayer.discardPile.size() == 0,
                "runic pyramid hand retention");
        System.out.println("assert ok: generic relic rules");
        Potion blockPotion = null;
        Potion bronzePotion = null;
        for (int i = 0; i < ContentCatalog.potionCount(); i++) {
            Potion candidate = ContentCatalog.potionAt(i);
            if ("block-potion".equals(candidate.catalogId)) blockPotion = candidate;
            if ("liquid-bronze".equals(candidate.catalogId)) bronzePotion = candidate;
        }
        Player potionRulesPlayer = new Player();
        Combat potionRulesCombat = new Combat(potionRulesPlayer, new Enemy[]{new Enemy("Potion Test", 50)});
        ContentCatalog.applyPotion(blockPotion, potionRulesPlayer, potionRulesCombat);
        require(blockPotion != null && blockPotion.catalogDescriptionEn != null && potionRulesPlayer.block > 0, "generic potion block rule");
        ContentCatalog.applyPotion(bronzePotion, potionRulesPlayer, potionRulesCombat);
        require(bronzePotion != null && potionRulesPlayer.thorns > 0, "liquid bronze thorns rule");
        Potion heartOfIron = null;
        for (int i = 0; i < ContentCatalog.potionCount(); i++) {
            Potion candidate = ContentCatalog.potionAt(i);
            if ("heart-of-iron".equals(candidate.catalogId)) heartOfIron = candidate;
        }
        ContentCatalog.applyPotion(heartOfIron, potionRulesPlayer, potionRulesCombat);
        require(heartOfIron != null && potionRulesPlayer.plating == heartOfIron.potency,
                "plating potion rule");
        System.out.println("assert ok: generic potion rules");
        Card neutron = ContentCatalog.cardById("neutron-aegis-the-regent");
        require(neutron != null && neutron.platingAmount == 8,
                "neutron plating parse");
        Card neutronUpgraded = neutron.copy();
        neutronUpgraded.upgrade();
        require(neutronUpgraded.platingAmount == 11,
                "neutron plating upgrade");
        Card bulwark = ContentCatalog.cardById("bulwark-the-regent");
        Card spoils = ContentCatalog.cardById("spoils-of-battle-the-regent");
        Card furnace = ContentCatalog.cardById("furnace-the-regent");
        Card summonForth = ContentCatalog.cardById("summon-forth-the-regent");
        Card parry = ContentCatalog.cardById("parry-the-regent");
        Card seekingEdge = ContentCatalog.cardById("seeking-edge-the-regent");
        Card conqueror = ContentCatalog.cardById("conqueror-the-regent");
        Card swordSage = ContentCatalog.cardById("sword-sage-the-regent");
        Card sovereignBlade = ContentCatalog.cardById("sovereign-blade-token");
        Card bladeSymphony = ContentCatalog.cardById("blade-symphony-silent");
        require(bulwark != null && bulwark.forgeAmount == 10 && bulwark.upgradeForgeAmount == 13
                && spoils != null && spoils.forgeAmount == 6 && furnace != null
                && furnace.startTurnForge && furnace.forgeAmount == 5
                && summonForth != null && summonForth.summonSovereignBlade
                && parry != null && parry.sovereignBladeBlock == 10
                && seekingEdge != null && seekingEdge.sovereignBladeAllEnemies
                && conqueror != null && conqueror.sovereignBladeDoubleDamage
                && swordSage != null && swordSage.sovereignBladeReplay == 1
                && sovereignBlade != null && sovereignBlade.sovereignBladeToken
                && bladeSymphony != null && bladeSymphony.shivCount == 2,
                "Regent Forge/Sovereign Blade parser batch");
        Player forgePlayer = new Player();
        Combat forgeCombat = new Combat(forgePlayer, new Enemy[]{new Enemy("Forge Test", 200)});
        forgePlayer.energy = 3;
        forgePlayer.hand.addElement(bulwark.copy());
        forgePlayer.playCard(0, null);
        Card forgedBlade = null;
        for (int i = 0; i < forgePlayer.hand.size(); i++) {
            Card candidate = (Card) forgePlayer.hand.elementAt(i);
            if ("sovereign-blade-token".equals(candidate.catalogId)) forgedBlade = candidate;
        }
        require(forgePlayer.forge == 10 && forgedBlade != null && forgedBlade.damage == 20,
                "first Forge creates scaled Sovereign Blade");
        forgePlayer.energy = 1;
        forgePlayer.hand.addElement(spoils.copy());
        forgePlayer.playCard(forgePlayer.hand.size() - 1, null);
        require(forgedBlade.damage == 26, "later Forge grows existing blade");
        forgePlayer.energy = 1;
        forgePlayer.hand.addElement(parry.copy());
        forgePlayer.playCard(forgePlayer.hand.size() - 1, null);
        require(forgedBlade.block == 10, "Parry modifies Sovereign Blade");
        forgePlayer.energy = 2;
        forgePlayer.hand.addElement(swordSage.copy());
        forgePlayer.playCard(forgePlayer.hand.size() - 1, null);
        require(forgedBlade.hits == 2, "Sword Sage adds Blade replay");
        forgePlayer.energy = 1;
        forgePlayer.hand.addElement(seekingEdge.copy());
        forgePlayer.playCard(forgePlayer.hand.size() - 1, null);
        require(forgedBlade.hitAll, "Seeking Edge makes Blade hit all");
        forgePlayer.energy = 1;
        forgePlayer.hand.addElement(conqueror.copy());
        forgePlayer.playCard(forgePlayer.hand.size() - 1, null);
        require(forgePlayer.sovereignBladeDoubleDamage, "Conqueror doubles Blade damage");
        forgePlayer.startTurn();
        require(!forgePlayer.sovereignBladeDoubleDamage, "Conqueror double damage expires next turn");
        System.out.println("assert ok: Regent Forge/Sovereign Blade runtime batch");
        Card accuracy = ContentCatalog.cardById("accuracy-silent");
        Card inkBlade = ContentCatalog.cardById("blade-of-ink-silent");
        Card fan = ContentCatalog.cardById("fan-of-knives-silent");
        require(accuracy != null && accuracy.shivDamageBonus == 4
                && accuracy.upgradeShivDamageBonus == 6
                && inkBlade != null && Enchantment.INKY.equals(inkBlade.shivEnchantmentId)
                && fan != null && fan.shivCount == 4 && fan.grantsShivHitAll,
                "site Shiv card rule parser");
        Card defragment = ContentCatalog.cardById("defragment-defect");
        Card ftl = ContentCatalog.cardById("ftl-defect");
        Card haze = ContentCatalog.cardById("haze-silent");
        Card flashSteel = ContentCatalog.cardById("flash-of-steel-colorless");
        require(defragment != null && defragment.focusAmount == 1
                && defragment.upgradeFocus == 2
                && ftl != null && ftl.damage == 5 && ftl.drawIfFirstCard
                && ftl.upgradeDamage == 6
                && haze != null && haze.hitAll && haze.poisonAllAmount == 4
                && haze.weakAllAmount == 1
                && flashSteel != null && flashSteel.damage == 5
                && flashSteel.drawAmount == 1 && flashSteel.upgradeDamage == 8,
                "site Defect/Silent/Colorless card parser batch");
        Card begone = ContentCatalog.cardById("begone-the-regent");
        Card charge = ContentCatalog.cardById("charge-the-regent");
        Card consumingShadow = ContentCatalog.cardById("consuming-shadow-defect");
        Card dualcast = ContentCatalog.cardById("dualcast-defect");
        Card entropy = ContentCatalog.cardById("entropy-colorless");
        Card guards = ContentCatalog.cardById("guards-the-regent");
        Card multiCast = ContentCatalog.cardById("multi-cast-defect");
        Card quadCast = ContentCatalog.cardById("quadcast-defect");
        Card shatter = ContentCatalog.cardById("shatter-defect");
        Card thunder = ContentCatalog.cardById("thunder-defect");
        Card graveblast = ContentCatalog.cardById("graveblast-necrobinder");
        Card allForOne = ContentCatalog.cardById("all-for-one-defect");
        Card cosmicIndifference = ContentCatalog.cardById("cosmic-indifference-the-regent");
        Card fightThrough = ContentCatalog.cardById("fight-through-defect");
        Card turbo = ContentCatalog.cardById("turbo-defect");
        Card drainPower = ContentCatalog.cardById("drain-power-necrobinder");
        Card foregone = ContentCatalog.cardById("foregone-conclusion-the-regent");
        Card severance = ContentCatalog.cardById("severance-necrobinder");
        Card havoc = ContentCatalog.cardById("havoc-ironclad");
        Card cascade = ContentCatalog.cardById("cascade-ironclad");
        Card catastrophe = ContentCatalog.cardById("catastrophe-colorless");
        Card beatDown = ContentCatalog.cardById("beat-down-colorless");
        Card uproar = ContentCatalog.cardById("uproar-defect");
        Card bundleJoy = ContentCatalog.cardById("bundle-of-joy-the-regent");
        Card discovery = ContentCatalog.cardById("discovery-colorless");
        Card metamorphosis = ContentCatalog.cardById("metamorphosis-event");
        Card creativeAi = ContentCatalog.cardById("creative-ai-defect");
        Card jackpot = ContentCatalog.cardById("jackpot-colorless");
        Card spectrumShift = ContentCatalog.cardById("spectrum-shift-the-regent");
        Card adaptiveStrike = ContentCatalog.cardById("adaptive-strike-defect");
        Card heirloomHammer = ContentCatalog.cardById("heirloom-hammer-the-regent");
        require(graveblast != null && graveblast.fromDiscard && graveblast.drawAmount == 1
                && allForOne != null && allForOne.fromDiscardAll && allForOne.fromDiscardCost == 0
                && cosmicIndifference != null && cosmicIndifference.putDiscardOnDrawTop
                && fightThrough != null && "wound-status".equals(fightThrough.addToDiscardCardId)
                && fightThrough.addToDiscardCount == 2
                && turbo != null && "void-status".equals(turbo.addToDiscardCardId)
                && drainPower != null && drainPower.upgradeDiscard
                && foregone != null && foregone.nextTurnDraw == 2
                && severance != null && "soul-token".equals(severance.addToDrawCardId)
                && severance.addToDrawCount == 1 && "soul-token".equals(severance.addToHandCardId)
                && severance.addToHandCount == 1 && "soul-token".equals(severance.addToDiscardCardId)
                && severance.addToDiscardCount == 1
                && havoc != null && havoc.playFromDrawCount == 1 && havoc.playFromDrawExhaust
                && cascade != null && cascade.playFromDrawX
                && catastrophe != null && catastrophe.playFromDrawCount == 2
                && catastrophe.playFromDrawRandom
                && beatDown != null && beatDown.playFromDiscardCount == 3
                && beatDown.playFromDiscardRandom && beatDown.playFromDiscardAttackOnly
                && uproar != null && uproar.playFromDrawCount == 1
                && uproar.playFromDrawRandom && uproar.playFromDrawAttackOnly
                && bundleJoy != null && bundleJoy.createCardCount == 3
                && bundleJoy.createCardColorlessOnly && bundleJoy.upgradeCreateCardCount == 4
                && discovery != null && discovery.createCardCount == 1
                && metamorphosis != null && metamorphosis.createCardCount == 3
                && metamorphosis.createCardToDrawPile
                && creativeAi != null && creativeAi.startTurnCreateCount == 1
                && creativeAi.startTurnCreateType == Card.TYPE_POWER
                && jackpot != null && jackpot.createCardCount == 3
                && jackpot.createCardCostZero
                && spectrumShift != null && spectrumShift.startTurnCreateColorlessOnly
                && adaptiveStrike != null && adaptiveStrike.copyToDiscard
                && heirloomHammer != null && heirloomHammer.copyHandCount == 1
                && heirloomHammer.copyHandColorlessOnly,
                "discard/draw-pile card parser batch");
        Player gravePlayer = new Player();
        gravePlayer.startCombat();
        gravePlayer.energy = 1;
        Card graveSource = new Card("Discard Source", Card.TYPE_SKILL, 0);
        gravePlayer.discardPile.addElement(graveSource);
        gravePlayer.hand.addElement(graveblast.copy());
        gravePlayer.playCard(0, null);
        require(gravePlayer.hand.size() == 1 && gravePlayer.hand.elementAt(0) == graveSource,
                "Discard-pile retrieval execution");
        Player statusPilePlayer = new Player();
        statusPilePlayer.startCombat();
        statusPilePlayer.energy = 1;
        statusPilePlayer.hand.addElement(fightThrough.copy());
        statusPilePlayer.playCard(0, null);
        require(statusPilePlayer.discardPile.size() == 3
                && "wound-status".equals(((Card) statusPilePlayer.discardPile.elementAt(0)).catalogId),
                "Generated discard status execution");
        Player topPilePlayer = new Player();
        topPilePlayer.startCombat();
        topPilePlayer.energy = 1;
        Card topSource = new Card("Top Source", Card.TYPE_SKILL, 0);
        topPilePlayer.discardPile.addElement(topSource);
        topPilePlayer.hand.addElement(cosmicIndifference.copy());
        topPilePlayer.playCard(0, null);
        require(topPilePlayer.drawPile.size() == 1 && topPilePlayer.drawPile.elementAt(0) == topSource,
                "Discard-to-draw-top execution");
        Player havocPlayer = new Player();
        havocPlayer.startCombat();
        havocPlayer.energy = 1;
        Enemy havocEnemy = new Enemy("Havoc Test", 20);
        Card havocSource = new Card("Draw Attack", Card.TYPE_ATTACK, 2);
        havocSource.damage = 5;
        havocPlayer.drawPile.addElement(havocSource);
        havocPlayer.hand.addElement(havoc.copy());
        havocPlayer.playCard(0, havocEnemy);
        require(havocEnemy.hp == 15 && havocPlayer.exhaustPile.size() == 1,
                "Play-from-draw exhaust execution");
        Player createPilePlayer = new Player();
        createPilePlayer.startCombat();
        createPilePlayer.energy = 2;
        createPilePlayer.hand.addElement(metamorphosis.copy());
        createPilePlayer.playCard(0, null);
        require(createPilePlayer.drawPile.size() == 3,
                "Random draw-pile creation execution");
        for (int i = 0; i < createPilePlayer.drawPile.size(); i++) {
            Card made = (Card) createPilePlayer.drawPile.elementAt(i);
            require(made.type == Card.TYPE_ATTACK && made.costZero,
                    "Generated attack free-play flag");
        }
        Player copyDiscardPlayer = new Player();
        copyDiscardPlayer.startCombat();
        copyDiscardPlayer.energy = 2;
        Enemy copyEnemy = new Enemy("Copy Test", 30);
        copyDiscardPlayer.hand.addElement(adaptiveStrike.copy());
        copyDiscardPlayer.playCard(0, copyEnemy);
        boolean copiedToDiscard = false;
        for (int i = 0; i < copyDiscardPlayer.discardPile.size(); i++) {
            Card copied = (Card) copyDiscardPlayer.discardPile.elementAt(i);
            if ("adaptive-strike-defect".equals(copied.catalogId)) copiedToDiscard = true;
        }
        require(copiedToDiscard, "Copy-this-card discard execution");
        Player copyHandPlayer = new Player();
        copyHandPlayer.startCombat();
        copyHandPlayer.energy = 2;
        Card colorlessSource = new Card("Colorless Source", Card.TYPE_SKILL, 0);
        colorlessSource.catalogCharacter = "Colorless";
        copyHandPlayer.hand.addElement(colorlessSource);
        copyHandPlayer.hand.addElement(heirloomHammer.copy());
        copyHandPlayer.playCard(1, null);
        require(copyHandPlayer.hand.size() == 2
                && ((Card) copyHandPlayer.hand.elementAt(1)).catalogId == null,
                "Copy-selected-colorless hand execution");
        require(begone != null && "minion-strike-token".equals(begone.transformCardId)
                && begone.transformHandCount == 1
                && charge != null && "minion-dive-bomb-token".equals(charge.transformCardId)
                && charge.transformDrawCount == 2
                && consumingShadow != null && consumingShadow.channelOrb == 3
                && consumingShadow.evokeLeftmostAtEndTurn
                && dualcast != null && dualcast.evokeRightmostCount == 2
                && entropy != null && entropy.startTurnTransformHandCount == 1
                && guards != null && guards.transformAllHand
                && multiCast != null && multiCast.evokeRightmostX
                && quadCast != null && quadCast.evokeRightmostCount == 4
                && shatter != null && shatter.evokeAllCount == 2
                && thunder != null && thunder.triggerDamageOnEvokeLightning == 8,
                "evoke/transform card parser batch");
        Player orbPlayer = new Player();
        orbPlayer.startCombat();
        Enemy orbEnemy = new Enemy("Orb Test", 60);
        orbPlayer.combatEnemies = new Enemy[]{orbEnemy};
        orbPlayer.orbs.addElement(new Orb(Orb.T_LIGHTNING));
        orbPlayer.energy = 1;
        orbPlayer.hand.addElement(dualcast.copy());
        orbPlayer.playCard(0, null);
        require(orbPlayer.orbs.size() == 0 && orbEnemy.hp == 44,
                "Dualcast rightmost orb execution");
        Player thunderPlayer = new Player();
        thunderPlayer.startCombat();
        Enemy thunderEnemy = new Enemy("Thunder Test", 60);
        thunderPlayer.combatEnemies = new Enemy[]{thunderEnemy};
        thunderPlayer.energy = 1;
        thunderPlayer.hand.addElement(thunder.copy());
        thunderPlayer.playCard(0, null);
        thunderPlayer.orbs.addElement(new Orb(Orb.T_LIGHTNING));
        thunderPlayer.energy = 1;
        thunderPlayer.hand.addElement(dualcast.copy());
        thunderPlayer.playCard(0, null);
        require(thunderEnemy.hp == 28, "Thunder evoke trigger execution");
        Player transformPlayer = new Player();
        transformPlayer.startCombat();
        transformPlayer.energy = 1;
        transformPlayer.hand.addElement(new Card("Transform Source", Card.TYPE_SKILL, 0));
        transformPlayer.hand.addElement(begone.copy());
        transformPlayer.playCard(1, null);
        require(transformPlayer.hand.size() == 1
                && "minion-strike-token".equals(((Card) transformPlayer.hand.elementAt(0)).catalogId),
                "Transform hand token execution");
        Player selectableTransformPlayer = new Player();
        selectableTransformPlayer.startCombat();
        selectableTransformPlayer.energy = 1;
        Card selectableSource = new Card("Selectable Source", Card.TYPE_SKILL, 0);
        selectableTransformPlayer.hand.addElement(selectableSource);
        selectableTransformPlayer.hand.addElement(begone.copy());
        selectableTransformPlayer.deferHandTransformSelection = true;
        selectableTransformPlayer.playCard(1, null);
        require(selectableTransformPlayer.pendingTransformCount == 1
                && selectableTransformPlayer.hand.size() == 1
                && selectableTransformPlayer.hand.elementAt(0) == selectableSource,
                "Transform hand selection pending bridge");
        selectableTransformPlayer.transformHandIndex(0, "minion-strike-token", false);
        require("minion-strike-token".equals(((Card) selectableTransformPlayer.hand.elementAt(0)).catalogId),
                "Transform hand selected target execution");
        Player drawTransformPlayer = new Player();
        drawTransformPlayer.startCombat();
        drawTransformPlayer.energy = 1;
        drawTransformPlayer.drawPile.addElement(new Card("Draw Source", Card.TYPE_SKILL, 0));
        drawTransformPlayer.hand.addElement(charge.copy());
        drawTransformPlayer.playCard(0, null);
        require(drawTransformPlayer.drawPile.size() == 1
                && "minion-dive-bomb-token".equals(((Card) drawTransformPlayer.drawPile.elementAt(0)).catalogId),
                "Transform draw-pile token execution");
        Player selectableDrawPlayer = new Player();
        selectableDrawPlayer.startCombat();
        selectableDrawPlayer.energy = 1;
        selectableDrawPlayer.drawPile.addElement(new Card("Draw Select 1", Card.TYPE_SKILL, 0));
        selectableDrawPlayer.drawPile.addElement(new Card("Draw Select 2", Card.TYPE_SKILL, 0));
        selectableDrawPlayer.hand.addElement(charge.copy());
        selectableDrawPlayer.deferDrawTransformSelection = true;
        selectableDrawPlayer.playCard(0, null);
        require(selectableDrawPlayer.pendingTransformFromDraw
                && selectableDrawPlayer.pendingTransformCount == 2,
                "Transform draw selection pending bridge");
        selectableDrawPlayer.transformDrawIndex(1, "minion-dive-bomb-token", false);
        require("minion-dive-bomb-token".equals(((Card) selectableDrawPlayer.drawPile.elementAt(1)).catalogId),
                "Transform draw selected target execution");
        Card hazeUpgraded = haze.copy();
        hazeUpgraded.upgrade();
        require(hazeUpgraded.poisonAllAmount == 6 && hazeUpgraded.weakAllAmount == 2,
                "area status upgrade execution");
        Player shivPlayer = new Player();
        shivPlayer.startCombat();
        shivPlayer.energy = 1;
        shivPlayer.hand.addElement(accuracy.copy());
        shivPlayer.playCard(0, null);
        require(shivPlayer.shivDamageBonus == 4, "Accuracy combat Shiv bonus");
        shivPlayer.hand.addElement(ContentCatalog.cardById("shiv-token"));
        shivPlayer.energy = 1;
        Enemy shivEnemy = new Enemy("Shiv Test", 20);
        shivPlayer.playCard(0, shivEnemy);
        require(shivEnemy.hp == 12, "Accuracy bonus damage execution");
        Player fanPlayer = new Player();
        fanPlayer.startCombat();
        fanPlayer.energy = 2;
        fanPlayer.hand.addElement(fan.copy());
        fanPlayer.playCard(0, null);
        require(fanPlayer.shivHitsAll && fanPlayer.hand.size() == 4
                && ((Card)fanPlayer.hand.elementAt(0)).hitAll,
                "Fan of Knives all-enemy Shiv execution");
        Player inkPlayer = new Player();
        inkPlayer.startCombat();
        inkPlayer.energy = 1;
        inkPlayer.hand.addElement(inkBlade.copy());
        inkPlayer.playCard(0, null);
        require(inkPlayer.hand.size() == 2
                && Enchantment.INKY.equals(((Card)inkPlayer.hand.elementAt(0)).enchantmentId),
                "Blade of Ink enchantment execution");
        Player platingPlayer = new Player();
        platingPlayer.startCombat();
        platingPlayer.startTurn();
        platingPlayer.energy = 1;
        platingPlayer.hand.addElement(neutron.copy());
        platingPlayer.playCard(0, null);
        require(platingPlayer.plating == 8, "plating card gain");
        platingPlayer.endTurn();
        require(platingPlayer.block == 8, "plating end-turn block");
        platingPlayer.startTurn();
        require(platingPlayer.plating == 7 && platingPlayer.block == 0,
                "plating start-turn decay");
        Card protector = ContentCatalog.cardById("protector-necrobinder");
        require(protector != null && protector.damage == 10 && protector.block == 0
                && protector.damageEqualMinionMaxHp,
                "protector Osty damage rule");
        Player protectorPlayer = new Player();
        protectorPlayer.energy = 1;
        protectorPlayer.minions.addElement(new Minion("Osty", 20, 3));
        protectorPlayer.hand.addElement(protector.copy());
        Enemy protectorEnemy = new Enemy("Protector Test", 100);
        protectorPlayer.playCard(0, protectorEnemy);
        require(protectorEnemy.hp == 70, "protector Osty max-HP damage");
        Card sharp = new Card("sharp-test", Card.TYPE_ATTACK, 1);
        sharp.damage = 10;
        Enchantment.apply(sharp, Enchantment.SHARP, 2);
        Player enchantPlayer = new Player();
        Combat enchantCombat = new Combat(enchantPlayer, new Enemy[]{new Enemy("Enchant Test", 50)});
        enchantPlayer.energy = 1;
        enchantPlayer.hand.addElement(sharp);
        Enemy enchantEnemy = (Enemy) enchantCombat.enemies.elementAt(0);
        enchantPlayer.playCard(0, enchantEnemy);
        require(sharp.enchantDamageBonus == 2 && enchantEnemy.hp == 38, "sharp damage enchantment");
        Card royal = new Card("royal-test", Card.TYPE_SKILL, 0);
        Enchantment.apply(royal, Enchantment.ROYALLY_APPROVED, 1);
        require(royal.innate && royal.retain, "royally approved innate retain");
        require(Enchantment.catalogDescription(Enchantment.IMBUED).indexOf("自动打出") >= 0
                && Enchantment.catalogDescription(Enchantment.PERFECT_FIT).indexOf("抽牌堆顶") >= 0,
                "embedded localized enchantment descriptions");
        Card imbued = new Card("imbued-test", Card.TYPE_SKILL, 2);
        imbued.block = 7;
        Enchantment.apply(imbued, Enchantment.IMBUED, 1);
        Player imbuedPlayer = new Player();
        imbuedPlayer.deck.addElement(imbued);
        new Combat(imbuedPlayer, new Enemy[]{new Enemy("Imbued Test", 50)});
        require(imbuedPlayer.block == 7 && imbuedPlayer.discardPile.size() == 1,
                "imbued auto-plays at combat start");
        Card perfect = new Card("perfect-fit-test", Card.TYPE_SKILL, 0);
        Enchantment.apply(perfect, Enchantment.PERFECT_FIT, 1);
        Card ordinary = new Card("ordinary-test", Card.TYPE_SKILL, 0);
        Player perfectPlayer = new Player();
        perfectPlayer.deck.addElement(ordinary);
        perfectPlayer.deck.addElement(perfect);
        perfectPlayer.startCombat();
        require(perfectPlayer.drawPile.size() == 2
                && ((Card) perfectPlayer.drawPile.elementAt(0)).enchantPerfectFit,
                "perfect fit places shuffled card on top");
        Card clone = new Card("clone-test", Card.TYPE_SKILL, 0);
        Enchantment.apply(clone, Enchantment.CLONE, 1);
        require(clone.enchantClone && clone.copy().enchantClone,
                "clone enchantment persists through deck copies");
        Card slither = new Card("slither-test", Card.TYPE_SKILL, 2);
        Enchantment.apply(slither, Enchantment.SLITHER, 1);
        Player slitherPlayer = new Player();
        slitherPlayer.deck.addElement(slither);
        new Combat(slitherPlayer, new Enemy[]{new Enemy("Slither Test", 50)});
        require(slitherPlayer.hand.size() > 0
                && ((Card) slitherPlayer.hand.elementAt(0)).enchantCostRandomOnDraw,
                "slither draw cost rule");
        Card momentum = new Card("momentum-test", Card.TYPE_ATTACK, 0);
        momentum.damage = 10;
        Enchantment.apply(momentum, Enchantment.MOMENTUM, 2);
        Player momentumPlayer = new Player();
        Enemy momentumEnemy = new Enemy("Momentum Test", 50);
        new Combat(momentumPlayer, new Enemy[]{momentumEnemy});
        momentumPlayer.energy = 2;
        momentumPlayer.hand.addElement(momentum);
        momentumPlayer.playCard(0, momentumEnemy);
        momentumPlayer.hand.addElement(momentum);
        momentumPlayer.playCard(0, momentumEnemy);
        require(momentum.enchantMomentumBonus == 4 && momentumEnemy.hp == 28,
                "momentum gains attack damage on every play");
        Card slumbering = new Card("slumbering-test", Card.TYPE_SKILL, 2);
        Enchantment.apply(slumbering, Enchantment.SLUMBERING_ESSENCE, 1);
        Player slumberingPlayer = new Player();
        slumberingPlayer.hand.addElement(slumbering);
        slumberingPlayer.retainHandThisTurn = true;
        slumberingPlayer.endTurn();
        require(slumbering.cost == 1,
                "slumbering essence decays while hand is retained");
        ContentCatalog.EventRecord flower = null;
        for (int i = 0; i < ContentCatalog.eventCount(); i++) {
            ContentCatalog.EventRecord candidate = (ContentCatalog.EventRecord) ContentCatalog.allEvents().elementAt(i);
            if ("colossal-flower".equals(candidate.id)) flower = candidate;
        }
        require(flower != null && ContentCatalog.eventHasFollowUp(flower, "REACH_DEEPER_1")
                && ContentCatalog.eventFollowUpOptionCount(flower, "REACH_DEEPER_1") == 2
                && "REACH_DEEPER_2".equals(ContentCatalog.eventFollowUpOption(flower, "REACH_DEEPER_1", 1, "id")),
                "scraped event follow-up parser");
        Player gamePlayer = (Player) getField("player");
        int followUpHp = gamePlayer.hp;
        setField("activeEvent", flower);
        setField("activeFollowUpId", null);
        setField("eventChoices", new String[]{"", ""});
        invoke("resolveCatalogEvent", new Class[]{int.class}, new Object[]{new Integer(1)});
        require("REACH_DEEPER_1".equals(getField("activeFollowUpId")) && gamePlayer.hp == followUpHp - 5,
                "scraped event follow-up runtime");
        setField("activeEvent", null);
        setField("activeFollowUpId", null);
        ContentCatalog.EventRecord riderAttack = null;
        ContentCatalog.EventRecord riderPower = null;
        for (int i = 0; i < ContentCatalog.eventCount(); i++) {
            ContentCatalog.EventRecord candidate = (ContentCatalog.EventRecord) ContentCatalog.allEvents().elementAt(i);
            if ("CHOOSE_RIDER_ATTACK".equals(candidate.id)) riderAttack = candidate;
            if ("CHOOSE_RIDER_POWER".equals(candidate.id)) riderPower = candidate;
        }
        require(riderAttack != null && riderPower != null, "rider event records");
        setField("activeEvent", riderAttack);
        setField("eventChoices", new String[]{"削弱", "暴力", "扼杀"});
        invoke("resolveCatalogEvent", new Class[]{int.class}, new Object[]{new Integer(0)});
        setField("activeEvent", riderAttack);
        invoke("resolveCatalogEvent", new Class[]{int.class}, new Object[]{new Integer(1)});
        setField("activeEvent", riderAttack);
        invoke("resolveCatalogEvent", new Class[]{int.class}, new Object[]{new Integer(2)});
        require(gamePlayer.nextCombatWeak == 2 && gamePlayer.nextCombatVulnerable == 2
                && gamePlayer.nextCombatAttackBonusHits == 2 && gamePlayer.nextCombatChokeDamage == 6,
                "rider attack effects persist");
        setField("activeEvent", riderPower);
        setField("eventChoices", new String[]{"专长", "好奇", "精进"});
        invoke("resolveCatalogEvent", new Class[]{int.class}, new Object[]{new Integer(1)});
        setField("activeEvent", riderPower);
        invoke("resolveCatalogEvent", new Class[]{int.class}, new Object[]{new Integer(2)});
        require(gamePlayer.nextCombatPowerCostReduction == 1 && gamePlayer.upgradeRandomCardAfterCombat,
                "rider power effects persist");
        Player riderPlayer = new Player();
        riderPlayer.nextCombatWeak = 2;
        riderPlayer.nextCombatVulnerable = 2;
        riderPlayer.nextCombatAttackBonusHits = 2;
        riderPlayer.nextCombatChokeDamage = 6;
        Combat riderCombat = new Combat(riderPlayer, new Enemy[]{new Enemy("Rider Test", 100)});
        Enemy riderEnemy = (Enemy) riderCombat.enemies.elementAt(0);
        require(riderEnemy.weak == 2 && riderEnemy.vulnerable == 2,
                "sapping next-combat debuffs");
        riderPlayer.energy = 1;
        Card riderAttackCard = new Card("rider-attack", Card.TYPE_ATTACK, 1);
        riderAttackCard.damage = 1;
        riderPlayer.hand.addElement(riderAttackCard);
        riderPlayer.playCard(0, riderEnemy);
        require(riderEnemy.hp == 91, "violence and choking execution");
        Player curiousPlayer = new Player();
        curiousPlayer.nextCombatPowerCostReduction = 1;
        Combat curiousCombat = new Combat(curiousPlayer, new Enemy[]{new Enemy("Curious Test", 20)});
        curiousPlayer.energy = 1;
        Card curiousPower = new Card("curious-power", Card.TYPE_POWER, 2);
        curiousPlayer.hand.addElement(curiousPower);
        curiousPlayer.playCard(0, null);
        require(curiousPlayer.energy == 0 && curiousPlayer.discardPile.size() == 0,
                "curious power discount execution");
        setField("activeEvent", null);
        setField("activeFollowUpId", null);
        Card reboot = ContentCatalog.cardById("reboot-defect");
        Card dualWield = ContentCatalog.cardById("dual-wield-event");
        Card scythe = ContentCatalog.cardById("the-scythe-necrobinder");
        require(reboot != null && reboot.shuffleHandIntoDraw && reboot.drawAmount == 4,
                "reboot hand shuffle rule");
        require(dualWield != null && dualWield.copyHandCount == 1 && dualWield.upgradeCopyHandCount == 2,
                "dual-wield copy rule");
        require(scythe != null && scythe.permanentDamageGain == 5 && scythe.exhaust,
                "scythe permanent damage rule");
        Player scythePlayer = new Player();
        scythePlayer.energy = 2;
        scythePlayer.hand.addElement(scythe.copy());
        Enemy scytheEnemy = new Enemy("Scythe Test", 100);
        scythePlayer.playCard(0, scytheEnemy);
        require(scythePlayer.exhaustPile.size() == 1
                && ((Card) scythePlayer.exhaustPile.elementAt(0)).damage == 18,
                "scythe permanent damage execution");
        Card bouncingFlask = ContentCatalog.cardById("bouncing-flask-silent");
        Card breakthrough = ContentCatalog.cardById("breakthrough-ironclad");
        Card darkness = ContentCatalog.cardById("darkness-defect");
        Card fade = ContentCatalog.cardById("fade-silent");
        Card peck = ContentCatalog.cardById("peck-event");
        Card intercept = ContentCatalog.cardById("intercept-colorless");
        Card pullAggro = ContentCatalog.cardById("pull-aggro-necrobinder");
        require(bouncingFlask != null && bouncingFlask.hits == 3 && bouncingFlask.upgradeHits == 4
                && breakthrough != null && breakthrough.hitAll && breakthrough.upgradeDamage == 13
                && darkness != null && darkness.channelOrb == 3 && darkness.triggerDarkPassiveCount == 1
                && darkness.upgradeTriggerDarkPassiveCount == 2
                && fade != null && fade.retain
                && peck != null && peck.hits == 3 && peck.upgradeHits == 4
                && intercept != null && intercept.upgradeBlock == 13
                && pullAggro != null && pullAggro.upgradeBlock == 9,
                "current-site card override audit");
        Card stampede = ContentCatalog.cardById("stampede-ironclad");
        Card stampedeUpgraded = stampede == null ? null : stampede.copy();
        if (stampedeUpgraded != null) stampedeUpgraded.upgrade();
        require(stampede != null && stampede.endTurnPlayRandomAttackCount == 1
                && stampedeUpgraded != null && stampedeUpgraded.cost == 1,
                "Stampede catalog parser and upgrade");
        Player stampedePlayer = new Player();
        stampedePlayer.startCombat();
        Enemy stampedeEnemy = new Enemy("Stampede Test", 30);
        stampedePlayer.combatEnemies = new Enemy[]{stampedeEnemy};
        stampedePlayer.energy = 2;
        stampedePlayer.hand.addElement(stampede.copy());
        stampedePlayer.playCard(0, null);
        Card stampedeAttack = new Card("Stampede Attack", Card.TYPE_ATTACK, 2);
        stampedeAttack.damage = 7;
        stampedePlayer.hand.addElement(stampedeAttack);
        stampedePlayer.endTurn();
        require(stampedeEnemy.hp == 23 && stampedePlayer.hand.size() == 0,
                "Stampede plays a random hand Attack at turn end");
        Card burst = ContentCatalog.cardById("burst-silent");
        require(burst != null && burst.repeatNextType == Card.TYPE_SKILL,
                "catalog next-skill replay rule");
        Player replayPlayer = new Player();
        replayPlayer.energy = 10;
        replayPlayer.hand.addElement(burst.copy());
        Card replaySkill = new Card("replay-skill", Card.TYPE_SKILL, 1);
        replaySkill.block = 5;
        replayPlayer.hand.addElement(replaySkill);
        Enemy replayEnemy = new Enemy("Replay Test", 30);
        replayPlayer.playCard(0, replayEnemy);
        replayPlayer.playCard(0, replayEnemy);
        require(replayPlayer.block == 10, "next-skill replay execution");
        Card bansheesCry = ContentCatalog.cardById("banshees-cry-necrobinder");
        Card pullFromBelow = ContentCatalog.cardById("pull-from-below-necrobinder");
        Card stomp = ContentCatalog.cardById("stomp-ironclad");
        Card goldAxe = ContentCatalog.cardById("gold-axe-colorless");
        Card kinglyKick = ContentCatalog.cardById("kingly-kick-the-regent");
        require(bansheesCry != null && bansheesCry.costReductionPerEtherealCombat == 2,
                "ethereal combat cost reduction parse");
        require(pullFromBelow != null && pullFromBelow.damagePerEtherealCombat == 5,
                "ethereal combat damage scaling parse");
        require(stomp != null && stomp.costReductionPerTurnType == Card.TYPE_ATTACK
                && stomp.costReductionPerTurn == 1, "attack-per-turn cost reduction parse");
        require(goldAxe != null && goldAxe.damagePerCombatCard == 1,
                "combat card-count damage parse");
        require(kinglyKick != null && kinglyKick.costReductionOnDraw == 1,
                "draw cost reduction parse");
        Card rage = ContentCatalog.cardById("rage-ironclad");
        Card darkEmbrace = ContentCatalog.cardById("dark-embrace-ironclad");
        Card feelNoPain = ContentCatalog.cardById("feel-no-pain-ironclad");
        Card envenom = ContentCatalog.cardById("envenom-silent");
        Card juggernaut = ContentCatalog.cardById("juggernaut-ironclad");
        Card serpentForm = ContentCatalog.cardById("serpent-form-silent");
        Card subroutine = ContentCatalog.cardById("subroutine-defect");
        Card rupture = ContentCatalog.cardById("rupture-ironclad");
        Card vicious = ContentCatalog.cardById("vicious-ironclad");
        Card danse = ContentCatalog.cardById("danse-macabre-necrobinder");
        require(rage != null && rage.triggerBlockOnAttack == 3
                && darkEmbrace != null && darkEmbrace.triggerDrawOnExhaust == 1
                && feelNoPain != null && feelNoPain.triggerBlockOnExhaust == 3,
                "exhaust/attack trigger parse");
        require(envenom != null && envenom.triggerPoisonOnAttack == 1
                && juggernaut != null && juggernaut.triggerDamageOnBlock == 6
                && serpentForm != null && serpentForm.triggerDamageOnCard == 4,
                "attack/block trigger parse");
        require(subroutine != null && subroutine.triggerEnergyOnPower == 1
                && rupture != null && rupture.triggerStrengthOnLoseHp == 1
                && vicious != null && vicious.triggerDrawOnVulnerable == 1
                && danse != null && danse.triggerBlockOnExpensiveCard == 4
                && danse.triggerExpensiveCardCost == 2,
                "power trigger parse");
        Player triggerPlayer = new Player();
        triggerPlayer.energy = 10;
        Enemy triggerEnemy = new Enemy("Trigger Test", 100);
        triggerPlayer.combatEnemies = new Enemy[]{triggerEnemy};
        triggerPlayer.hand.addElement(rage.copy());
        Card triggerAttack = new Card("trigger-attack", Card.TYPE_ATTACK, 0);
        triggerAttack.damage = 1;
        triggerPlayer.hand.addElement(triggerAttack);
        triggerPlayer.playCard(0, triggerEnemy);
        triggerPlayer.playCard(0, triggerEnemy);
        require(triggerPlayer.block == 3, "attack trigger execution");
        Player exhaustTriggerPlayer = new Player();
        exhaustTriggerPlayer.energy = 10;
        exhaustTriggerPlayer.combatEnemies = new Enemy[]{new Enemy("Exhaust Test", 100)};
        exhaustTriggerPlayer.hand.addElement(darkEmbrace.copy());
        Card exhaustSkill = new Card("exhaust-skill", Card.TYPE_SKILL, 0);
        exhaustSkill.exhaust = true;
        exhaustTriggerPlayer.hand.addElement(exhaustSkill);
        exhaustTriggerPlayer.drawPile.addElement(new Card("drawn", Card.TYPE_SKILL, 0));
        exhaustTriggerPlayer.playCard(0, (Enemy) exhaustTriggerPlayer.combatEnemies[0]);
        exhaustTriggerPlayer.playCard(0, (Enemy) exhaustTriggerPlayer.combatEnemies[0]);
        require(exhaustTriggerPlayer.hand.size() == 1, "exhaust trigger execution");
        Card chargeBattery = ContentCatalog.cardById("charge-battery-defect");
        require(chargeBattery != null && chargeBattery.block == 7 && chargeBattery.nextTurnEnergy == 1 && chargeBattery.energyAmount == 0, "next-turn energy timing");
        Card machineLearning = ContentCatalog.cardById("machine-learning-defect");
        System.out.println("machine-learning fields draw=" + machineLearning.drawAmount + " startDraw=" + machineLearning.startTurnDraw + " desc=" + machineLearning.catalogDescription);
        require(machineLearning != null && machineLearning.startTurnDraw == 1 && machineLearning.drawAmount == 0, "start-turn draw timing");
        Card infiniteBlades = ContentCatalog.cardById("infinite-blades-silent");
        require(infiniteBlades != null && infiniteBlades.startTurnShivCount == 1,
                "start-turn shiv timing parse");
        Card royalties = ContentCatalog.cardById("royalties-the-regent");
        require(royalties != null && royalties.endCombatGold == 30,
                "end-combat gold timing parse");
        Player endCombatCardPlayer = new Player();
        endCombatCardPlayer.energy = 10;
        endCombatCardPlayer.hand.addElement(royalties.copy());
        endCombatCardPlayer.playCard(0, null);
        require(endCombatCardPlayer.endCombatGold == 30,
                "end-combat gold timing execution");
        Card midnight = ContentCatalog.cardById("midnight-ironclad");
        require(midnight != null && midnight.damage == 60 && !midnight.exhaust
                && midnight.costReductionPerExhaustCombat == 1,
                "exhaust-count cost reduction parse");
        Player midnightPlayer = new Player();
        midnightPlayer.energy = 20;
        Card exhaustForMidnight = new Card("exhaust-for-midnight", Card.TYPE_SKILL, 0);
        exhaustForMidnight.exhaust = true;
        midnightPlayer.hand.addElement(exhaustForMidnight);
        midnightPlayer.hand.addElement(midnight.copy());
        midnightPlayer.playCard(0, null);
        midnightPlayer.playCard(0, null);
        require(midnightPlayer.cardsExhaustedThisCombat == 1 && midnightPlayer.energy == 9,
                "exhaust-count cost reduction execution");
        Card automation = ContentCatalog.cardById("automation-colorless");
        Card bombardment = ContentCatalog.cardById("bombardment-the-regent");
        Card howl = ContentCatalog.cardById("howl-from-beyond-ironclad");
        Card kinglyPunch = ContentCatalog.cardById("kingly-punch-the-regent");
        Card murder = ContentCatalog.cardById("murder-silent");
        Card shiningStrike = ContentCatalog.cardById("shining-strike-the-regent");
        Card tesla = ContentCatalog.cardById("tesla-coil-defect");
        require(automation != null && automation.drawEnergyThreshold == 10
                && bombardment != null && bombardment.startTurnPlayFromExhaust
                && howl != null && howl.endTurnPlayFromExhaust,
                "draw/end-turn card rule parse");
        require(kinglyPunch != null && kinglyPunch.damagePerDraw == 1
                && murder != null && murder.damagePerDraw == 1,
                "draw-scaling damage parse");
        require(shiningStrike != null && shiningStrike.returnToDrawTop
                && tesla != null && tesla.triggerLightningPassiveCount == 1
                && tesla.upgradeTriggerLightningPassiveCount == 2,
                "draw-pile/lightning rule parse");
        Player drawRulePlayer = new Player();
        drawRulePlayer.energy = 1;
        drawRulePlayer.hand.addElement(automation.copy());
        for (int i = 0; i < 10; i++) drawRulePlayer.drawPile.addElement(new Card("draw-" + i, Card.TYPE_SKILL, 0));
        drawRulePlayer.playCard(0, null);
        drawRulePlayer.drawCards(10);
        require(drawRulePlayer.energy == 1, "draw-threshold energy execution");
        Card burn = ContentCatalog.cardById("burn-status");
        require(burn != null && burn.endTurnDamage == 2 && burn.selfDamageAmount == 0, "end-turn status timing");
        Player endTurnPlayer = new Player();
        endTurnPlayer.hp = 50;
        endTurnPlayer.hand.addElement(burn.copy());
        endTurnPlayer.endTurn();
        require(endTurnPlayer.hp == 48 && endTurnPlayer.discardPile.size() == 1,
                "end-turn status execution");
        Card debt = ContentCatalog.cardById("debt-curse");
        Player debtPlayer = new Player();
        debtPlayer.gold = 20;
        debtPlayer.hand.addElement(debt.copy());
        debtPlayer.endTurn();
        require(debtPlayer.gold == 10, "end-turn gold-loss execution");
        Card blur = ContentCatalog.cardById("blur-silent");
        System.out.println("blur fields block=" + blur.block + " retainNext=" + blur.retainBlockNextTurn + " nextBlock=" + blur.nextTurnBlock + " desc=" + blur.catalogDescription);
        require(blur != null && blur.retainBlockNextTurn && blur.block == 5, "next-turn block retention");
        Card barrage = ContentCatalog.cardById("barrage-defect");
        require(barrage != null && barrage.damage == 0 && barrage.damagePerOrb == 5, "orb damage scaling");
        Card ashen = ContentCatalog.cardById("ashen-strike-ironclad");
        require(ashen != null && ashen.damage == 6 && ashen.damagePerExhaust == 3, "exhaust damage scaling");
        Card knockout = ContentCatalog.cardById("knockout-blow-the-regent");
        require(knockout != null && knockout.starsOnKill == 5 && knockout.starGain == 0, "kill reward condition");
        setField("titleMenuCursor", new Integer(3));
        key('5'); paint("ancient-viewer"); key('#');
        setField("titleMenuCursor", new Integer(4));
        key('5'); paint("timeline-viewer"); key('#');
        setField("titleMenuCursor", new Integer(0));
        game.paint(g);
        key('5'); key(Canvas.RIGHT); key(Canvas.RIGHT); key(Canvas.RIGHT);
        key('5'); key('5'); // -> MAP (Regent)
        paint("map-act1");

        // Normal combat + star key + cards
        key('5');
        paint("combat1");
        Vector potionCatalog = ContentCatalog.allPotions();
        Potion powerPotion = null;
        for (int i = 0; i < potionCatalog.size(); i++) {
            Potion candidate = ContentCatalog.potionAt(i);
            if ("power-potion".equals(candidate.catalogId)) { powerPotion = candidate; break; }
        }
        if (powerPotion != null) {
            Player potionPlayer = (Player) getField("player");
            potionPlayer.potions.addElement(powerPotion);
            invoke("usePotion", new Class[]{int.class}, new Object[]{new Integer(potionPlayer.potions.size() - 1)});
            paint("power-potion-pick");
            key('5');
            paint("power-potion-done");
        }
        key('7'); // star convert, no stars -> flash
        key('5'); key('5'); key('5');
        key('0');
        Thread.sleep(1200);
        paint("combat1-turn2");
        winCombat();
        // CARD_PICK reward or VICTORY reward screen
        for (int i = 0; i < 3; i++) { key('5'); Thread.sleep(150); paint("reward-step" + i); }

        // Force every node type for paint coverage
        forceNode(MapNode.T_CAMPFIRE, "campfire"); key('5'); paint("rest-done");
        forceNode(MapNode.T_SHOP, "shop"); key('#'); paint("shop-exit");
        invoke("beginEnchantmentPick", new Class[]{String.class, int.class, int.class, int.class},
               new Object[]{Enchantment.SHARP, new Integer(2), new Integer(Card.TYPE_ATTACK), new Integer(1)});
        paint("enchant-pick"); key('5'); paint("enchant-done");
        invoke("beginEventCardReward", new Class[]{int.class}, new Object[]{new Integer(5)});
        paint("five-card-reward"); key('5'); paint("five-card-reward-done");
        Vector events = ContentCatalog.allEvents();
        for (int i = 0; i < events.size(); i++) {
            ContentCatalog.EventRecord er = (ContentCatalog.EventRecord) events.elementAt(i);
            if ("field-of-man-sized-holes".equals(er.id)) {
                setField("activeEvent", er);
                setField("eventChoices", new String[]{"进入你的洞", "抵抗诱惑"});
                invoke("resolveCatalogEvent", new Class[]{int.class}, new Object[]{new Integer(1)});
                paint("event-remove-two"); key('5'); key('5'); paint("event-remove-done");
                break;
            }
        }
        forceNode(MapNode.T_EVENT, "event"); key('5'); paint("event-done");
        forceNode(MapNode.T_TREASURE, "treasure"); key('5'); paint("treasure-done");
        forceNode(MapNode.T_ELITE, "elite"); winCombat(); key('5'); Thread.sleep(200); paint("elite-done");

        // Act 1 boss
        forceNode(MapNode.T_BOSS, "boss1");
        winCombat();
        require(((Boolean) getField("ancientPick")).booleanValue()
                && getField("activeAncient") != null
                && getField("relicOffers") != null,
                "boss transitions into Ancient reward");
        key('5'); Thread.sleep(200); paint("boss1-relic");
        key('5'); Thread.sleep(200); paint("boss-win-screen");
        key('5'); Thread.sleep(200); paint("act2-map");

        // Act 2 boss
        forceNode(MapNode.T_BOSS, "boss2");
        winCombat();
        key('5'); Thread.sleep(200); paint("boss2-relic");
        key('5'); Thread.sleep(200); paint("act3-map");

        // Act 3 final boss -> VICTORY
        forceNode(MapNode.T_BOSS, "boss3");
        winCombat();
        Thread.sleep(300);
        paint("final-victory");
        System.out.println("ALL DONE");
        System.exit(0);
    }
}
