package sts2;

import java.util.Vector;

/**
 * Runtime catalog backed by the scraped public StS2 wiki data in res/data.
 * The JSON files are kept for audits; the compact TSV files are used by the
 * MIDlet so the old CLDC runtime does not need a JSON parser.
 */
public final class ContentCatalog {
    public static final class CardRecord {
        public String id, name, character, cardType, rarity, description, descriptionUpgraded,
                descriptionEn, descriptionUpgradedEn, localizationKey, dataSource;
        public int energy;
        public boolean costsX, costsStarX;
    }

    public static final class PotionRecord {
        public String id, name, rarity, usage, description, descriptionEn, dataSource;
    }

    public static final class CharacterRecord {
        public String id, name, description, startingRelicId, startingRelic, startingDeck, dataSource;
        public int startingHp, startingGold, maxEnergy, baseOrbSlotCount;
    }

    public static final class EnemyRecord {
        public String id, nameZh, nameEn, moves, powers, notes;
        public int hpMin, hpMax;
    }

    public static final class EventRecord {
        public String id, title, description, descriptionPlain, image, options, followUps, patchNotes;
    }

    public static final class RelicRecord {
        public String id, name, rarity, description, descriptionEn, relicPools, dataSource;
    }

    public static final class EncounterRecord {
        public String id, nameZh, nameEn, act, section, tier, monsterIds, moves, powers, note;
        public int hpMin, hpMax;
    }

    public static final class AncientRecord {
        public String id, label, slug, avatar, visits, dataSource;
    }

    /** Ancient encounter data exposed by the public ancient option page. */
    public static final class AncientChoice {
        public String id, name;
        public String[] optionIds;
        private AncientChoice(String id, String name, String[] optionIds) {
            this.id = id;
            this.name = name;
            this.optionIds = optionIds;
        }
    }

    private static final AncientChoice[] ANCIENT_CHOICES = {
        new AncientChoice("darv", "达弗", new String[]{
            "dusty-tome", "astrolabe", "black-star", "calling-bell", "empty-cage",
            "pandoras-box", "runic-pyramid", "snecko-eye", "ectoplasm", "sozu",
            "philosophers-stone", "velvet-choker"}),
        new AncientChoice("neow", "涅奥", new String[]{
            "arcane-scroll", "booming-conch", "pomander", "golden-pearl", "lead-paperweight",
            "new-leaf", "neows-torment", "precise-scissors", "lost-coffer", "nutritious-oyster",
            "stone-humidifier", "massive-scroll", "lava-rock", "small-capsule", "silver-crucible",
            "cursed-pearl", "large-capsule", "leafy-poultice", "precarious-shears", "scroll-boxes",
            "neows-talisman"}),
        new AncientChoice("nonupeipe", "诺奴佩普", new String[]{
            "blessed-antler", "brilliant-scarf", "delicate-frond", "diamond-diadem", "fur-coat",
            "glitter", "jewelry-box", "looming-fruit", "signet-ring", "beautiful-bracelet"}),
        new AncientChoice("orobas", "欧洛巴斯", new String[]{
            "electric-shrymp", "glass-eye", "sand-castle", "alchemical-coffer", "driftwood",
            "radiant-pearl", "prismatic-gem", "sea-glass", "touch-of-orobas", "archaic-tooth"}),
        new AncientChoice("tezcatara", "特卡塔拉", new String[]{
            "nutritious-soup", "very-hot-cocoa", "yummy-cookie", "biiig-hug", "storybook",
            "seal-of-gold", "toasty-mittens", "golden-compass", "pumpkin-candle", "toy-box"}),
        new AncientChoice("pael", "佩尔", new String[]{
            "paels-claw", "paels-tooth", "paels-growth", "paels-legion", "paels-flesh",
            "paels-horn", "paels-tears", "paels-wing", "paels-eye", "paels-blood"}),
        new AncientChoice("tanx", "坦克斯", new String[]{
            "claws", "crossbow", "iron-club", "meat-cleaver", "sai", "spiked-gauntlets",
            "tanxs-whistle", "throwing-axe", "war-hammer", "tri-boomerang"}),
        new AncientChoice("architect", "建筑师", new String[0]),
        new AncientChoice("vakuu", "瓦库", new String[]{
            "blood-soaked-rose", "whispering-earring", "fiddle", "preserved-fog", "sere-talon",
            "distinguished-cape", "choices-paradox", "music-box", "lords-parasol", "jeweled-mask"})
    };

    public static final class TimelineRecord {
        public String id, category, name, title, description, year, eraKey, storyId, unlockSummary, unlockRequirement;
        public int scoreRequirement;
        public String unlocks;
    }

    private static boolean loaded;
    private static Vector cards;
    private static Vector potions;
    private static Vector characters;
    private static Vector enemies;
    private static Vector events;
    private static Vector relics;
    private static Vector encounters;
    private static Vector ancients;
    private static Vector timeline;

    private ContentCatalog() {}

    public static synchronized void load() {
        if (loaded) return;
        cards = new Vector();
        potions = new Vector();
        characters = new Vector();
        enemies = new Vector();
        events = new Vector();
        relics = new Vector();
        encounters = new Vector();
        ancients = new Vector();
        timeline = new Vector();
        readCards();
        readPotions();
        readCharacters();
        readEnemies();
        readEvents();
        readRelics();
        readEncounters();
        readAncients();
        readTimeline();
        loaded = true;
    }

    public static boolean isLoaded() {
        load();
        return cards.size() > 0 && potions.size() > 0 && enemies.size() > 0;
    }

    public static int cardCount() { load(); return cards.size(); }
    public static int potionCount() { load(); return potions.size(); }
    public static int characterCount() { load(); return characters.size(); }
    public static int enemyCount() { load(); return enemies.size(); }
    public static int eventCount() { load(); return events.size(); }
    public static int relicCount() { load(); return relics.size(); }
    public static int encounterCount() { load(); return encounters.size(); }
    public static int ancientCount() { load(); return ancients.size(); }
    public static int timelineCount() { load(); return timeline.size(); }

    public static Vector allCards() { load(); return cards; }
    public static Vector allPotions() { load(); return potions; }
    public static Vector allCharacters() { load(); return characters; }
    public static Vector allEnemies() { load(); return enemies; }
    public static Vector allEvents() { load(); return events; }
    public static Vector allRelics() { load(); return relics; }
    public static Vector allEncounters() { load(); return encounters; }
    public static Vector allAncients() { load(); return ancients; }
    public static Vector allTimeline() { load(); return timeline; }

    public static AncientRecord ancientAt(int index) {
        load();
        if (index < 0 || index >= ancients.size()) return null;
        return (AncientRecord)ancients.elementAt(index);
    }

    public static int ancientChoiceCount() { return ANCIENT_CHOICES.length; }

    public static AncientChoice ancientChoiceAt(int index) {
        if (index < 0 || index >= ANCIENT_CHOICES.length) return null;
        return ANCIENT_CHOICES[index];
    }

    /** Roll the Ancient presented after an act boss; Architect is dialogue-only. */
    public static AncientChoice rollAncientChoice() {
        int index = RNG.nextInt(ANCIENT_CHOICES.length - 1);
        if (index >= 7) index++;
        return ANCIENT_CHOICES[index];
    }

    /** Return three unique options from an Ancient's public option pool. */
    public static Relic[] ancientRelicOffers(AncientChoice ancient, Vector owned) {
        load();
        Relic[] out = new Relic[3];
        if (ancient == null || ancient.optionIds == null || ancient.optionIds.length == 0) return out;
        Vector used = new Vector();
        for (int i = 0; i < owned.size(); i++) {
            Relic r = (Relic) owned.elementAt(i);
            if (r != null && r.catalogId != null) used.addElement(r.catalogId);
        }
        for (int slot = 0; slot < out.length; slot++) {
            for (int tries = 0; tries < 50 && out[slot] == null; tries++) {
                String id = ancient.optionIds[RNG.nextInt(ancient.optionIds.length)];
                if (used.indexOf(id) >= 0) continue;
                Relic candidate = relicById(id);
                if (candidate == null) candidate = ancientSyntheticRelic(id);
                if (candidate != null) {
                    out[slot] = candidate;
                    used.addElement(id);
                }
            }
        }
        return out;
    }

    private static Relic relicById(String id) {
        if (id == null) return null;
        for (int i = 0; i < relics.size(); i++) {
            RelicRecord r = (RelicRecord) relics.elementAt(i);
            if (id.equals(r.id)) return makeRelic(r, i);
        }
        return null;
    }

    /** Resolve an Ancient option for the runtime and for deterministic audits. */
    public static Relic ancientOptionRelic(String id) {
        load();
        Relic out = relicById(id);
        return out == null ? ancientSyntheticRelic(id) : out;
    }

    /** Seven Ancient options are not present in the current relic page feed. */
    private static Relic ancientSyntheticRelic(String id) {
        String name = id;
        String desc = "Ancient option.";
        if ("dusty-tome".equals(id)) { name = "尘封魔典"; desc = "Upon pickup, obtain an Ancient Card."; }
        else if ("astrolabe".equals(id)) { name = "星盘"; desc = "Upon pickup, Transform 3 cards, then Upgrade them."; }
        else if ("signet-ring".equals(id)) { name = "信物戒指"; desc = "Upon pickup, gain 999 Gold."; }
        else if ("yummy-cookie".equals(id)) { name = "美味曲奇"; desc = "Upon pickup, Upgrade 4 cards."; }
        else if ("paels-tooth".equals(id)) { name = "佩尔之牙"; desc = "Upon pickup, remove 5 cards from your Deck. After each combat, randomly add 1 back Upgraded."; }
        else if ("preserved-fog".equals(id)) { name = "腌制活雾"; desc = "Upon pickup, remove 5 cards from your Deck. Add Folly to your Deck."; }
        else if ("choices-paradox".equals(id)) { name = "选择悖论"; desc = "At the start of each combat, add 1 of 5 random cards into your Hand. Add Retain to the chosen card."; }
        else return null;
        Relic r = new Relic(Relic.CATALOG_BASE_ID + 5000 + Math.abs(id.hashCode() % 1000));
        r.catalogOnly = true;
        r.catalogId = id;
        r.catalogRarity = "Ancient";
        r.name = name;
        r.desc = desc;
        r.catalogDescriptionEn = desc;
        if ("signet-ring".equals(id)) r.catalogPickupGold = 999;
        if ("dusty-tome".equals(id)) r.catalogPickupRandomCard = true;
        if ("astrolabe".equals(id)) r.catalogPickupTransformUpgradeCards = 3;
        if ("yummy-cookie".equals(id)) r.catalogPickupUpgradeCards = 4;
        if ("paels-tooth".equals(id)) r.catalogPickupRemoveCards = 5;
        if ("preserved-fog".equals(id)) {
            r.catalogPickupRemoveCards = 5;
            r.catalogPickupAddCardId = "folly-curse";
        }
        if ("choices-paradox".equals(id)) r.catalogCombatStartRandomRetain = true;
        return r;
    }

    public static TimelineRecord timelineAt(int index) {
        load();
        if (index < 0 || index >= timeline.size()) return null;
        return (TimelineRecord)timeline.elementAt(index);
    }

    public static boolean isTimelineUnlocked(TimelineRecord record, int score) {
        if (record == null) return false;
        if (record.scoreRequirement > 0 && score < record.scoreRequirement) return false;
        // These are the non-score requirements exposed by the site's current
        // timeline payload. They must be based on completed runs, not merely
        // on a character or ascension being available in the menu.
        if ("DAILY_RUN_EPOCH".equals(record.id)) return SaveData.hasCompletedAllCharacters();
        if ("REGENT7_EPOCH".equals(record.id))
            return SaveData.hasCompletedAscension(Player.CHAR_REGENT, 1);
        if ("SILENT7_EPOCH".equals(record.id))
            return SaveData.hasCompletedAscension(Player.CHAR_SILENT, 1);
        return true;
    }

    /** True when a scraped event is currently eligible for the run. */
    public static boolean isCatalogEventUnlocked(String eventId, int score) {
        load();
        if (eventId == null || eventId.length() == 0) return true;
        boolean found = false;
        for (int i = 0; i < timeline.size(); i++) {
            TimelineRecord r = (TimelineRecord)timeline.elementAt(i);
            if (r.unlocks != null && r.unlocks.indexOf("\"id\":\"" + eventId + "\"") >= 0) {
                found = true;
                if (isTimelineUnlocked(r, score)) return true;
            }
        }
        return !found;
    }

    /** True when a scraped card is currently eligible for normal rewards. */
    public static boolean isCatalogCardUnlocked(String cardId) {
        load();
        if (cardId == null || cardId.length() == 0) return true;
        boolean found = false;
        for (int i = 0; i < timeline.size(); i++) {
            TimelineRecord r = (TimelineRecord)timeline.elementAt(i);
            if (r.unlocks != null && r.unlocks.indexOf("\"id\":\"" + cardId + "\"") >= 0) {
                found = true;
                if (isTimelineUnlocked(r, SaveData.getTimelineScore())) return true;
            }
        }
        return !found;
    }

    public static int timelineUnlockedCount(int score) {
        load();
        int count = 0;
        for (int i = 0; i < timeline.size(); i++) {
            if (isTimelineUnlocked((TimelineRecord)timeline.elementAt(i), score)) count++;
        }
        return count;
    }

    public static Relic relicAt(int index) {
        load();
        if (index < 0 || index >= relics.size()) return null;
        return makeRelic((RelicRecord) relics.elementAt(index), index);
    }

    private static Relic makeRelic(RelicRecord r, int index) {
        Relic out = new Relic(Relic.CATALOG_BASE_ID + index);
        out.catalogOnly = true;
        out.catalogId = r.id;
        out.catalogRarity = r.rarity;
        out.catalogDescriptionEn = r.descriptionEn;
        out.name = r.name;
        out.desc = r.description;
        if ("byrdpip".equals(r.id)) out.catalogPickupAddCardId = "byrd-swoop-event";
        if ("white-beast-statue".equals(r.id)) out.catalogGuaranteedCombatPotion = true;
        if ("regalite".equals(r.id)) out.catalogCreateCardBlock = 4;
        if ("dusty-tome".equals(r.id)) out.catalogPickupRandomCard = true;
        if ("signet-ring".equals(r.id)) out.catalogPickupGold = 888;
        if ("astrolabe".equals(r.id)) out.catalogPickupTransformUpgradeCards = 3;
        if ("yummy-cookie".equals(r.id) || "yummy-cookie-ironclad".equals(r.id))
            out.catalogPickupUpgradeCards = 4;
        if ("vine-bracelet".equals(r.id)) out.catalogPickupMaxHp = 5;
        if ("choices-paradox".equals(r.id)) out.catalogCombatStartRandomRetain = true;
        if ("preserved-fog".equals(r.id)) {
            out.catalogPickupRemoveCards = 3;
            out.catalogPickupAddCardId = "folly-curse";
        }
        String d = r.descriptionEn == null ? "" : r.descriptionEn.toLowerCase();
        String plainD = stripCatalogMarkup(r.descriptionEn == null ? "" : r.descriptionEn).toLowerCase();
        String flatD = flattenCatalogMarkup(r.descriptionEn == null ? "" : r.descriptionEn).toLowerCase();
        String visibleD = visibleCatalogText(r.descriptionEn == null ? "" : r.descriptionEn).toLowerCase();
        boolean combatStart = d.indexOf("at the start of each combat") >= 0
                || d.indexOf("at the start of combat") >= 0
                || d.indexOf("start each combat") >= 0
                || d.indexOf("start combat") >= 0;
        if (d.indexOf("upon pickup") >= 0 || d.indexOf("when picked up") >= 0) {
            if (d.indexOf("max hp") >= 0) out.catalogPickupMaxHp = numberNear(r.descriptionEn, "Max HP");
            if (d.indexOf("heal") >= 0) out.catalogPickupHeal = numberNear(r.descriptionEn, "HP");
            if (d.indexOf("gold") >= 0) out.catalogPickupGold = numberNearInsensitive(r.descriptionEn, "gold");
            if (d.indexOf("potion slots") >= 0) out.catalogPickupPotionSlots = numberNearInsensitive(r.descriptionEn, "potion slots");
            if (d.indexOf("upgrade") >= 0 && d.indexOf("card") >= 0)
                out.catalogPickupUpgradeCards = numberNearInsensitive(r.descriptionEn, "card");
            if (d.indexOf("transform") >= 0 && d.indexOf("card") >= 0)
                out.catalogPickupTransformUpgradeCards = numberNearInsensitive(r.descriptionEn, "card");
            if (d.indexOf("remove") >= 0 && d.indexOf("card") >= 0)
                out.catalogPickupRemoveCards = numberNearInsensitive(r.descriptionEn, "card");
            if (d.indexOf("enchant") >= 0) {
                if (d.indexOf("swift") >= 0) out.catalogPickupEnchantmentId = Enchantment.SWIFT;
                else if (d.indexOf("royally approved") >= 0) out.catalogPickupEnchantmentId = Enchantment.ROYALLY_APPROVED;
                else if (d.indexOf("nimble") >= 0) out.catalogPickupEnchantmentId = Enchantment.NIMBLE;
                else if (d.indexOf("sharp") >= 0) out.catalogPickupEnchantmentId = Enchantment.SHARP;
                else if (d.indexOf("imbued") >= 0) out.catalogPickupEnchantmentId = Enchantment.IMBUED;
                else if (d.indexOf("tezcatara") >= 0) out.catalogPickupEnchantmentId = Enchantment.TEZCATARAS_EMBER;
                else if (d.indexOf("goopy") >= 0) out.catalogPickupEnchantmentId = Enchantment.GOOPY;
                else if (d.indexOf("clone") >= 0) out.catalogPickupEnchantmentId = Enchantment.CLONE;
                else if (d.indexOf("momentum") >= 0) out.catalogPickupEnchantmentId = Enchantment.MOMENTUM;
                else if (d.indexOf("instinct") >= 0) out.catalogPickupEnchantmentId = Enchantment.INSTINCT;
                else if (d.indexOf("perfect fit") >= 0) out.catalogPickupEnchantmentId = Enchantment.PERFECT_FIT;
                else if (d.indexOf("souls power") >= 0) out.catalogPickupEnchantmentId = Enchantment.SOULS_POWER;
                else if (d.indexOf("sown") >= 0) out.catalogPickupEnchantmentId = Enchantment.SOWN;
                else if (d.indexOf("vigorous") >= 0) out.catalogPickupEnchantmentId = Enchantment.VIGOROUS;
                else if (d.indexOf("corrupted") >= 0) out.catalogPickupEnchantmentId = Enchantment.CORRUPTED;
                else if (d.indexOf("slither") >= 0) out.catalogPickupEnchantmentId = Enchantment.SLITHER;
                else if (d.indexOf("steady") >= 0) out.catalogPickupEnchantmentId = Enchantment.STEADY;
                if (out.catalogPickupEnchantmentId != null) {
                    out.catalogPickupEnchantmentLevel = numberNearInsensitive(r.descriptionEn,
                            out.catalogPickupEnchantmentId.equals(Enchantment.ROYALLY_APPROVED)
                                    ? "approved" : out.catalogPickupEnchantmentId);
                    if (out.catalogPickupEnchantmentLevel <= 0) out.catalogPickupEnchantmentLevel = 1;
                    out.catalogPickupEnchantmentCount = numberNearInsensitive(r.descriptionEn, "card");
                    if (out.catalogPickupEnchantmentCount <= 0)
                        out.catalogPickupEnchantmentCount = numberNearInsensitive(r.descriptionEn, "attack");
                    if (out.catalogPickupEnchantmentCount <= 0) out.catalogPickupEnchantmentCount = 1;
                    if (visibleD.indexOf("random") >= 0) {
                        out.catalogPickupEnchantmentRandom = true;
                        out.catalogPickupEnchantmentType = -1;
                    } else if (visibleD.indexOf("attack or skill") >= 0) {
                        out.catalogPickupEnchantmentType = -2;
                    } else if (visibleD.indexOf("an attack") >= 0
                            || visibleD.indexOf("attacks") >= 0) {
                        out.catalogPickupEnchantmentType = Card.TYPE_ATTACK;
                    } else if (visibleD.indexOf("a skill") >= 0
                            || visibleD.indexOf("skills") >= 0) {
                        out.catalogPickupEnchantmentType = Card.TYPE_SKILL;
                    } else if (visibleD.indexOf("choose") >= 0
                            || visibleD.indexOf("select") >= 0) {
                        out.catalogPickupEnchantmentType = -3;
                    }
                    if (visibleD.indexOf("all strikes") >= 0) {
                        out.catalogPickupEnchantmentAllStrikes = true;
                        out.catalogPickupEnchantmentType = -3;
                    }
                    if (visibleD.indexOf("all defends") >= 0) {
                        out.catalogPickupEnchantmentAllDefends = true;
                        out.catalogPickupEnchantmentType = -3;
                    }
                }
            }
            // Pickup bundles from the current site catalog.  Keep these
            // separate from the generic deck-choice effects above because
            // they resolve immediately and do not open a picker.
            if (visibleD.indexOf("random potions") >= 0 && visibleD.indexOf("potion slots") >= 0)
                out.catalogPickupPotionCount = numberNearInsensitive(r.descriptionEn, "potion slots");
            else if (visibleD.indexOf("brews") >= 0 && visibleD.indexOf("random potions") >= 0)
                out.catalogPickupPotionCount = numberNearInsensitive(r.descriptionEn, "potions");
            if (visibleD.indexOf("random relics") >= 0 && visibleD.indexOf("wax relics") < 0)
                out.catalogPickupRelicCount = numberNearInsensitive(r.descriptionEn, "relics");
            else if (visibleD.indexOf("unique curse") >= 0 && visibleD.indexOf("relics") >= 0)
                out.catalogPickupRelicCount = numberNearInsensitive(r.descriptionEn, "relics");
            if (visibleD.indexOf("random curses") >= 0)
                out.catalogPickupCurseCount = numberNearInsensitive(r.descriptionEn, "curses");
            else if (visibleD.indexOf("unique curse") >= 0)
                out.catalogPickupCurseCount = 1;
            if (d.indexOf("apparitions") >= 0)
                out.catalogPickupApparitionCount = numberNearInsensitive(r.descriptionEn, "apparitions");
            if (d.indexOf("random potion") >= 0 && out.catalogPickupPotionCount == 0)
                out.catalogPickupPotionCount = numberNearInsensitive(r.descriptionEn, "potion");
            if (d.indexOf("random") >= 0 && d.indexOf("rare card") >= 0)
                out.catalogPickupRandomRareCard = true;
            if (d.indexOf("additional") >= 0 && d.indexOf("strike") >= 0
                    && d.indexOf("defend") >= 0)
                out.catalogPickupAddStrikeDefend = true;
        }
        // Reward modifiers and combat-opening rules introduced by the new
        // encyclopedia.  These predicates intentionally use the English
        // auxiliary field: it is the stable machine-readable payload even
        // when the Chinese prose is exported with markup placeholders.
        if (d.indexOf("enemies drop") >= 0 && d.indexOf("additional") >= 0
                && d.indexOf("gold") >= 0)
            out.catalogEnemyGoldBonus = numberNearInsensitive(r.descriptionEn, "gold");
        if (visibleD.indexOf("elites drop an additional relic") >= 0)
            out.catalogEliteRelicReward = 1;
        if (visibleD.indexOf("elites drop an additional") >= 0 && visibleD.indexOf("card reward") >= 0)
            out.catalogEliteCardReward = 1;
        if (visibleD.indexOf("normal enemies drop an additional card reward") >= 0)
            out.catalogNormalCardReward = 1;
        if (visibleD.indexOf("at the start of elite combats") >= 0) {
            out.catalogEliteCombatDraw = numberAfterInsensitive(r.descriptionEn, "draw");
            out.catalogEliteCombatEnergy = d.indexOf("energy:") >= 0 ? 1 : 0;
            out.catalogEliteCombatStrength = numberNearInsensitive(r.descriptionEn, "strength");
        }
        if (visibleD.indexOf("random") >= 0 && visibleD.indexOf("ethereal") >= 0
                && visibleD.indexOf("into your hand") >= 0)
            out.catalogStartCombatEtherealCards = numberNearInsensitive(r.descriptionEn, "ethereal");
        if (visibleD.indexOf("first hand you draw each combat") >= 0
                && visibleD.indexOf("upgraded") >= 0)
            out.catalogStartCombatUpgradeHand = true;
        if (visibleD.indexOf("start of the next combats") >= 0
                && visibleD.indexOf("upgrade") >= 0 && visibleD.indexOf("starting hand") >= 0)
            out.catalogNextCombatUpgradeHand = true;
        if (visibleD.indexOf("at the end of combat") >= 0
                && visibleD.indexOf("gain") >= 0 && visibleD.indexOf("max hp") >= 0)
            out.catalogEndCombatMaxHp = numberNearInsensitive(r.descriptionEn, "max hp");
        if (visibleD.indexOf("at or below") >= 0 && visibleD.indexOf("at the end of combat") >= 0
                && visibleD.indexOf("heal") >= 0) {
            out.catalogEndCombatHealThresholdPercent = numberNearInsensitive(r.descriptionEn, "%");
            out.catalogEndCombatHeal = numberAfterInsensitive(r.descriptionEn, "heal");
        }
        if (visibleD.indexOf("first time you gain") >= 0
                && visibleD.indexOf("strength") >= 0 && visibleD.indexOf("double") >= 0)
            out.catalogFirstStrengthDouble = 1;
        if (visibleD.indexOf("weak") >= 0 && visibleD.indexOf("less damage to you") >= 0)
            out.catalogWeakDamageTakenPercent = numberNearInsensitive(r.descriptionEn, "%");
        if (visibleD.indexOf("block persists across turns") >= 0)
            out.catalogPersistBlock = numberNearInsensitive(r.descriptionEn, "block");
        if (visibleD.indexOf("cards containing") >= 0 && visibleD.indexOf("strike") >= 0
                && visibleD.indexOf("additional damage") >= 0)
            out.catalogStrikeDamageBonus = numberNearInsensitive(r.descriptionEn, "damage");
        if (visibleD.indexOf("upgraded attacks") >= 0 && visibleD.indexOf("additional damage") >= 0)
            out.catalogUpgradedAttackDamage = numberNearInsensitive(r.descriptionEn, "damage");
        if (visibleD.indexOf("doom") >= 0 && visibleD.indexOf("less damage") >= 0)
            out.catalogDoomDamageTakenPercent = numberNearInsensitive(r.descriptionEn, "%");
        if (visibleD.indexOf("gain") >= 0 && visibleD.indexOf("additional") >= 0
                && visibleD.indexOf("gold") >= 0)
            out.catalogGoldBonusPercent = numberNearInsensitive(r.descriptionEn, "%");
        if (visibleD.indexOf("would lose hp") >= 0 && visibleD.indexOf("lose 1 less") >= 0)
            out.catalogFlatDamageReduction = 1;
        if (visibleD.indexOf("cannot lose more than") >= 0 && visibleD.indexOf("hp") >= 0
                && visibleD.indexOf("single turn") >= 0)
            out.catalogMaxHpLossPerTurn = numberNearInsensitive(r.descriptionEn, "hp");
        if (visibleD.indexOf("vulnerable") >= 0 && visibleD.indexOf("75% more damage") >= 0)
            out.catalogVulnerableDamageBonusPercent = 75;
        if (visibleD.indexOf("play 2 or fewer cards") >= 0
                && visibleD.indexOf("half damage from enemies") >= 0)
            out.catalogFewCardsDamageReductionPercent = 50;
        if (visibleD.indexOf("add a soot") >= 0 && visibleD.indexOf("shuffle") >= 0)
            out.catalogSootOnShuffle = true;
        if (visibleD.indexOf("energy is now conserved between turns") >= 0)
            out.catalogConserveEnergy = true;
        if (visibleD.indexOf("discount on all products") >= 0)
            out.catalogShopDiscountPercent = numberNearInsensitive(r.descriptionEn, "%");
        if (visibleD.indexOf("no longer gain gold") >= 0)
            out.catalogNoGold = true;
        if (visibleD.indexOf("no longer obtain potions") >= 0)
            out.catalogNoPotions = true;
        if (visibleD.indexOf("card rewards now contain cards from other colors") >= 0)
            out.catalogCrossColorRewards = true;
        if (visibleD.indexOf("fill all empty potion slots") >= 0
                && (visibleD.indexOf("start of each combat") >= 0
                    || visibleD.indexOf("start of combat") >= 0))
            out.catalogCombatStartFillEmptyPotions = true;
        if (visibleD.indexOf("all card rewards") >= 0
                && visibleD.indexOf("glam") >= 0) {
            out.catalogRewardEnchantmentId = Enchantment.GLAM;
            out.catalogRewardEnchantmentLevel = 1;
            out.catalogRewardEnchantmentAll = true;
        } else if (visibleD.indexOf("first card reward") >= 0
                && visibleD.indexOf("glam") >= 0) {
            out.catalogRewardEnchantmentId = Enchantment.GLAM;
            out.catalogRewardEnchantmentLevel = 1;
            out.catalogRewardEnchantmentFirstOnly = true;
        } else if (visibleD.indexOf("random card in each card reward") >= 0
                && visibleD.indexOf("swift") >= 0) {
            out.catalogRewardEnchantmentId = Enchantment.SWIFT;
            out.catalogRewardEnchantmentLevel = numberNearInsensitive(r.descriptionEn, "swift");
            if (out.catalogRewardEnchantmentLevel <= 0) out.catalogRewardEnchantmentLevel = 1;
        }
        if (visibleD.indexOf("enchanted attacks deal") >= 0
                && visibleD.indexOf("additional damage") >= 0)
            out.catalogEnchantedAttackDamage = numberNearInsensitive(r.descriptionEn, "damage");
        // Keep these two high-impact current relics correct if the localized
        // export changes the English auxiliary field in a future snapshot.
        if ("beautiful-bracelet".equals(r.id)) {
            out.catalogPickupEnchantmentId = Enchantment.SWIFT;
            out.catalogPickupEnchantmentLevel = 3;
            out.catalogPickupEnchantmentCount = 3;
            // -3 is the explicit picker sentinel; -1 is reserved for the
            // generic/random-any-card adapter.
            out.catalogPickupEnchantmentType = -3;
            // The site says "choose 3 cards in your Deck", so this must open
            // the picker instead of silently selecting random cards.
            out.catalogPickupEnchantmentRandom = false;
        } else if ("royal-stamp".equals(r.id)) {
            out.catalogPickupEnchantmentId = Enchantment.ROYALLY_APPROVED;
            out.catalogPickupEnchantmentLevel = 1;
            out.catalogPickupEnchantmentCount = 1;
            out.catalogPickupEnchantmentType = -2;
            out.catalogPickupEnchantmentRandom = false;
        }
        // These records use a reward/target sentence rather than the usual
        // "Upon pickup" prefix, so keep their target semantics explicit.
        if ("paels-growth".equals(r.id)) {
            out.catalogPickupEnchantmentId = Enchantment.CLONE;
            out.catalogPickupEnchantmentLevel = 1;
            out.catalogPickupEnchantmentCount = 1;
            out.catalogPickupEnchantmentType = -3;
            out.catalogPickupEnchantmentRandom = false;
        } else if ("tri-boomerang".equals(r.id)) {
            out.catalogPickupEnchantmentId = Enchantment.INSTINCT;
            out.catalogPickupEnchantmentLevel = 1;
            out.catalogPickupEnchantmentCount = 3;
            out.catalogPickupEnchantmentType = Card.TYPE_ATTACK;
            out.catalogPickupEnchantmentRandom = false;
        }
        if ("silken-tress".equals(r.id)) out.catalogPickupLoseAllGold = true;
        // These current records have either no English auxiliary text or a
        // stale localized description in the public snapshot. Keep their
        // verified current rules explicit instead of inheriting old values.
        if ("beating-remnant".equals(r.id)) {
            out.catalogMaxHpLossPerTurn = 20;
        } else if ("diamond-diadem".equals(r.id)) {
            out.catalogStartBlock = 0;
            out.catalogPersistBlock = 0;
            out.catalogFewCardsDamageReductionPercent = 50;
        } else if ("paper-phrog".equals(r.id)) {
            out.catalogVulnerableDamageBonusPercent = 75;
        } else if ("tungsten-rod".equals(r.id)) {
            out.catalogFlatDamageReduction = 1;
        } else if ("bowler-hat".equals(r.id)) {
            out.catalogGoldBonusPercent = 25;
        } else if ("biiig-hug".equals(r.id)) {
            out.catalogSootOnShuffle = true;
        }
        if (d.indexOf("at the start of each combat") >= 0
                && d.indexOf("random card") >= 0 && d.indexOf("retain") >= 0)
            out.catalogCombatStartRandomRetain = true;
        if (combatStart) {
            out.catalogStartBlock = numberNear(r.descriptionEn, "Block");
            out.catalogStartPlating = numberNearInsensitive(r.descriptionEn, "Plating");
            out.catalogStartEnergy = numberNear(r.descriptionEn, "Energy");
            if (out.catalogStartEnergy <= 0) out.catalogStartEnergy = numberAfterInsensitive(r.descriptionEn, "energy");
            out.catalogCombatStartFocus = numberNearInsensitive(r.descriptionEn, "focus");
            out.catalogCombatStartVigor = numberNearInsensitive(r.descriptionEn, "vigor");
            out.catalogCombatStartDraw = numberNear(r.descriptionEn, "draw");
            out.catalogStartStrength = numberNear(r.descriptionEn, "Strength");
            out.catalogStartDexterity = numberNear(r.descriptionEn, "Dexterity");
            if (d.indexOf("heal") >= 0 && d.indexOf("hp") >= 0)
                out.catalogCombatStartHeal = numberNear(r.descriptionEn, "HP");
            if (d.indexOf("thorns") >= 0)
                out.catalogCombatStartThorns = numberNearInsensitive(r.descriptionEn, "thorns");
            // Search the token, not the substring in "start".
            if (d.indexOf("[star:") >= 0)
                out.catalogCombatStartStars = numberAfterInsensitive(r.descriptionEn, "star:");
            if (d.indexOf("forge") >= 0)
                out.catalogCombatStartForge = numberNearInsensitive(r.descriptionEn, "forge");
            if (plainD.indexOf("shivs") >= 0 && plainD.indexOf("hand") >= 0)
                out.catalogCombatStartShivs = numberNearInsensitive(r.descriptionEn, "shivs");
            if (plainD.indexOf("dazed") >= 0 && plainD.indexOf("draw pile") >= 0)
                out.catalogCombatStartDazed = numberNearInsensitive(r.descriptionEn, "dazed");
            if (plainD.indexOf("random colorless cards") >= 0 && plainD.indexOf("hand") >= 0)
                out.catalogCombatStartColorless = numberNearInsensitive(r.descriptionEn, "colorless");
            if (plainD.indexOf("add a random card into your hand") >= 0)
                out.catalogCombatStartRandomCard = true;
            if (d.indexOf("apply") >= 0 && d.indexOf("vulnerable") >= 0) out.catalogCombatStartVulnerable = numberNearInsensitive(r.descriptionEn, "vulnerable");
            if (d.indexOf("apply") >= 0 && d.indexOf("weak") >= 0) out.catalogCombatStartWeak = numberNearInsensitive(r.descriptionEn, "weak");
            if (d.indexOf("apply") >= 0 && d.indexOf("poison") >= 0) out.catalogCombatStartPoison = numberNearInsensitive(r.descriptionEn, "poison");
            if (d.indexOf("deal") >= 0 && d.indexOf("damage") >= 0 && d.indexOf("all enemies") >= 0)
                out.catalogCombatStartDamage = numberNearInsensitive(r.descriptionEn, "damage");
            if (d.indexOf("channel") >= 0) {
                if (d.indexOf("frost") >= 0) out.catalogCombatStartChannelOrb = 1;
                else if (d.indexOf("lightning") >= 0) out.catalogCombatStartChannelOrb = 2;
                else if (d.indexOf("dark") >= 0) out.catalogCombatStartChannelOrb = 3;
                else if (d.indexOf("plasma") >= 0) out.catalogCombatStartChannelOrb = 4;
                out.catalogCombatStartChannelCount = numberNearInsensitive(r.descriptionEn, "channel");
                if (out.catalogCombatStartChannelCount <= 0) out.catalogCombatStartChannelCount = 1;
            }
        }
        // A small number of current Chinese entries omit the English payload;
        // preserve their keyword effect instead of silently dropping it.
        if (out.catalogStartPlating == 0 && r.description != null
                && r.description.indexOf("覆甲") >= 0
                && (r.description.indexOf("战斗开始") >= 0 || r.description.indexOf("每场战斗") >= 0)) {
            out.catalogStartPlating = numberNearInsensitive(r.description, "覆甲");
        }
        if (d.indexOf("at the start of your turn") >= 0 || d.indexOf("at the start of each turn") >= 0) {
            out.catalogStartTurnEnergy = numberAfterInsensitive(r.descriptionEn, "energy");
            out.catalogStartTurnDraw = numberNearInsensitive(r.descriptionEn, "draw");
            out.catalogStartTurnBlock = numberNearInsensitive(r.descriptionEn, "block");
            out.catalogStartTurnStrength = numberNearInsensitive(r.descriptionEn, "strength");
            out.catalogStartTurnDexterity = numberNearInsensitive(r.descriptionEn, "dexterity");
            if (d.indexOf("deal") >= 0 && d.indexOf("damage") >= 0 && d.indexOf("all enemies") >= 0)
                out.catalogStartTurnDamage = numberNearInsensitive(r.descriptionEn, "damage");
            if (d.indexOf("all enemies gain") >= 0 && d.indexOf("strength") >= 0) {
                int allEnemiesAt = d.indexOf("all enemies gain");
                String allEnemiesText = r.descriptionEn.substring(allEnemiesAt);
                out.catalogStartTurnAllEnemyStrength = numberNearInsensitive(allEnemiesText, "strength");
            }
            if (d.indexOf("add a random") >= 0 && d.indexOf("attack") >= 0)
                out.catalogStartTurnRandomAttack = true;
        }
        // High-confidence per-card/per-counter relic triggers from the site.
        if (d.indexOf("whenever you play a power") >= 0) {
            if (d.indexOf("draw") >= 0) out.catalogPlayPowerDraw = numberNearInsensitive(r.descriptionEn, "draw");
            if (d.indexOf("deal") >= 0 && d.indexOf("damage") >= 0) out.catalogPlayPowerDamage = numberNearInsensitive(r.descriptionEn, "damage");
            if (plainD.indexOf("random card in your hand") >= 0 && plainD.indexOf("free") >= 0)
                out.catalogPlayPowerFreeHand = 1;
        }
        if (plainD.indexOf("first time you lose hp each combat") >= 0)
            out.catalogFirstLoseHpDraw = numberNearInsensitive(r.descriptionEn, "draw");
        if (d.indexOf("card you play from your hand each turn is free") >= 0)
            out.catalogFreeCardTurnThreshold = numberNearInsensitive(r.descriptionEn, "card");
        if (d.indexOf("cannot play more than") >= 0 && d.indexOf("cards per turn") >= 0)
            out.catalogMaxCardsPerTurn = numberNearInsensitive(r.descriptionEn, "cards per turn");
        if (flatD.indexOf("start of your 2nd turn") >= 0
                || flatD.indexOf("start of your 3rd turn") >= 0
                || flatD.indexOf("start of your 4th turn") >= 0) {
            out.catalogTurnGate = numberNearInsensitive(r.descriptionEn, "turn");
            out.catalogTurnGateEnergy = numberNearInsensitive(r.descriptionEn, "energy");
            out.catalogTurnGateBlock = numberNearInsensitive(r.descriptionEn, "block");
            out.catalogTurnGateStrength = numberNearInsensitive(r.descriptionEn, "strength");
            out.catalogTurnGateDexterity = numberNearInsensitive(r.descriptionEn, "dexterity");
            out.catalogTurnGateRepeats = flatD.indexOf("every turn after") >= 0;
        }
        if (d.indexOf("every") >= 0 && d.indexOf("turns") >= 0) {
            int interval = numberNearInsensitive(r.descriptionEn, "turns");
            if (interval > 0) {
                out.catalogTurnGate = interval;
                out.catalogTurnGateInterval = interval;
                out.catalogTurnGateEnergy = d.indexOf("energy") >= 0 ? 1 : 0;
                out.catalogTurnGateDraw = d.indexOf("draw") >= 0
                        ? numberAfterInsensitive(r.descriptionEn, "draw") : 0;
            }
        }
        if (d.indexOf("do not play any attacks during your turn") >= 0
                && d.indexOf("next turn") >= 0
                && d.indexOf("energy") >= 0)
            out.catalogNoAttackNextTurnEnergy = numberNearInsensitive(r.descriptionEn, "energy");
        if (d.indexOf("did not play any attacks during your turn") >= 0
                && d.indexOf("block") >= 0)
            out.catalogNoAttackEndTurnBlock = numberNearInsensitive(r.descriptionEn, "block");
        if (plainD.indexOf("first time you lose hp on your turn") >= 0)
            out.catalogFirstLoseHpHeal = 1;
        if (plainD.indexOf("first time you play a power each combat") >= 0)
            out.catalogFirstPowerBlock = numberNearInsensitive(r.descriptionEn, "block");
        if (plainD.indexOf("every time you play") >= 0 && plainD.indexOf("skills") >= 0
                && plainD.indexOf("block") >= 0) {
            out.catalogPlaySkillCombatThreshold = numberNearInsensitive(r.descriptionEn, "skills");
            out.catalogPlaySkillBlock = numberNearInsensitive(r.descriptionEn, "block");
        }
        if (plainD.indexOf("first time each combat") >= 0
                && plainD.indexOf("exhaust") >= 0 && plainD.indexOf("skill") >= 0
                && plainD.indexOf("copy") >= 0)
            out.catalogFirstExhaustSkillCopy = true;
        if (plainD.indexOf("first time you gain block from a card each combat") >= 0)
            out.catalogFirstCardBlockDouble = true;
        if (plainD.indexOf("whenever you shuffle your draw pile") >= 0
                && plainD.indexOf("block") >= 0)
            out.catalogShuffleBlock = numberNearInsensitive(r.descriptionEn, "block");
        if (plainD.indexOf("enter a shop room") >= 0 && plainD.indexOf("heal") >= 0)
            out.catalogShopHeal = numberNearInsensitive(r.descriptionEn, "heal");
        if (plainD.indexOf("whenever you use a potion") >= 0 && plainD.indexOf("strength") >= 0)
            out.catalogPotionStrength = numberNearInsensitive(r.descriptionEn, "strength");
        if (plainD.indexOf("whenever you climb a floor") >= 0 && plainD.indexOf("gold") >= 0)
            out.catalogFloorGold = numberNearInsensitive(r.descriptionEn, "gold");
        if (d.indexOf("whenever you play an attack") >= 0 && d.indexOf("gain") >= 0 && d.indexOf("block") >= 0)
            out.catalogPlayAttackBlock = numberNearInsensitive(r.descriptionEn, "block");
        if ((d.indexOf("whenever you play") >= 0 || d.indexOf("every time you play") >= 0)
                && d.indexOf("skill") >= 0 && d.indexOf("damage") >= 0) {
            out.catalogPlaySkillThreshold = numberNearInsensitive(r.descriptionEn, "skill");
            out.catalogPlaySkillDamage = numberNearInsensitive(r.descriptionEn, "damage");
        }
        if (d.indexOf("whenever you play a card that costs") >= 0) {
            out.catalogPlayCostThreshold = numberAfterInsensitive(r.descriptionEn, "costs");
            if (out.catalogPlayCostThreshold <= 0) out.catalogPlayCostThreshold = numberNearInsensitive(r.descriptionEn, "energy");
            if (d.indexOf("block") >= 0) out.catalogPlayCostBlock = numberNearInsensitive(r.descriptionEn, "block");
            if (d.indexOf("energy") >= 0 && d.indexOf("gain") >= 0) {
                out.catalogPlayCostEnergy = numberAfterInsensitive(r.descriptionEn, "gain");
                if (out.catalogPlayCostEnergy <= 0) out.catalogPlayCostEnergy = numberNearInsensitive(r.descriptionEn, "energy");
            }
        }
        if (d.indexOf("whenever an enemy dies") >= 0) {
            out.catalogEnemyDeathEnergy = d.indexOf("energy") >= 0 ? numberNearInsensitive(r.descriptionEn, "energy") : 0;
            out.catalogEnemyDeathDraw = d.indexOf("draw") >= 0 ? numberNearInsensitive(r.descriptionEn, "draw") : 0;
        }
        if (d.indexOf("every time you play") >= 0 && d.indexOf("cards") >= 0 && d.indexOf("draw") >= 0) {
            out.catalogPlayCardThreshold = numberNearInsensitive(r.descriptionEn, "cards");
            out.catalogPlayCardDraw = numberNearInsensitive(r.descriptionEn, "draw");
        }
        if (plainD.indexOf("play 3 or fewer cards") >= 0 && plainD.indexOf("next turn") >= 0) {
            out.catalogDrawNextTurnIfPlayedAtMost = 3;
            out.catalogDrawNextTurnAmount = numberNearInsensitive(r.descriptionEn, "draw");
            if (out.catalogDrawNextTurnAmount <= 0) out.catalogDrawNextTurnAmount = 3;
        }
        if (d.indexOf("every") >= 0 && d.indexOf("exhaust") >= 0 && d.indexOf("draw") >= 0) {
            out.catalogExhaustThreshold = numberNearInsensitive(r.descriptionEn, "exhaust");
            out.catalogExhaustDraw = numberNearInsensitive(r.descriptionEn, "draw");
        }
        if (plainD.indexOf("whenever you exhaust a card") >= 0) {
            if (d.indexOf("damage") >= 0 && d.indexOf("all enemies") >= 0)
                out.catalogExhaustDamageAll = numberNearInsensitive(r.descriptionEn, "damage");
            if (d.indexOf("gain") >= 0 && d.indexOf("strength") >= 0)
                out.catalogExhaustStrength = numberNearInsensitive(r.descriptionEn, "strength");
        }
        if (d.indexOf("whenever you play") >= 0 && d.indexOf("shiv") >= 0)
            out.catalogPlayShivDexterity = numberNearInsensitive(r.descriptionEn, "dexterity");
        if (d.indexOf("every time you play") >= 0 && d.indexOf("attacks") >= 0 && d.indexOf("random enemy") >= 0) {
            out.catalogPlayAttackThreshold = numberNearInsensitive(r.descriptionEn, "attacks");
            out.catalogPlayAttackRandomDamage = numberNearInsensitive(r.descriptionEn, "damage");
        }
        if (d.indexOf("every time you play") >= 0 && d.indexOf("attacks") >= 0) {
            int attackThreshold = numberNearInsensitive(r.descriptionEn, "attacks");
            if (d.indexOf("gain") >= 0 && d.indexOf("block") >= 0)
                out.catalogAttackThresholdBlock = numberNearInsensitive(r.descriptionEn, "block");
            if (d.indexOf("gain") >= 0 && d.indexOf("energy") >= 0) {
                out.catalogAttackThresholdEnergy = numberAfterInsensitive(r.descriptionEn, "energy");
                if (out.catalogAttackThresholdEnergy <= 0)
                    out.catalogAttackThresholdEnergy = numberNearInsensitive(r.descriptionEn, "energy");
            }
            if (out.catalogAttackThresholdBlock > 0 || out.catalogAttackThresholdEnergy > 0)
                out.catalogPlayAttackThreshold = attackThreshold;
        }
        if (d.indexOf("would deal") >= 0 && d.indexOf("unblocked attack damage") >= 0
                && d.indexOf("increase it to") >= 0)
            out.catalogMinUnblockedAttackDamage = numberAfterInsensitive(r.descriptionEn, "increase it to");
        if (d.indexOf("when your hp would be reduced to") >= 0
                && d.indexOf("heal to") >= 0 && d.indexOf("max hp") >= 0) {
            out.catalogDeathHealPercent = numberAfterInsensitive(r.descriptionEn, "heal to");
            out.catalogDeathHealUsed = false;
        }
        if (d.indexOf("while your hp is at or below") >= 0
                && d.indexOf("additional") >= 0 && d.indexOf("strength") >= 0)
            out.catalogLowHpStrength = numberNearInsensitive(r.descriptionEn, "strength");
        if (flatD.indexOf("additional orb slots") >= 0)
            out.catalogOrbSlots = numberNearInsensitive(r.descriptionEn, "orb slots");
        if (d.indexOf("rightmost orb triggers its passive") >= 0
                && d.indexOf("additional time") >= 0)
            out.catalogRightmostOrbPassiveRepeats = 1;
        if (d.indexOf("effects of your cost") >= 0 && d.indexOf("cards") >= 0
                && d.indexOf("increased by") >= 0 && d.indexOf("x") >= 0)
            out.catalogXEffectBonus = numberAfterInsensitive(r.descriptionEn, "increased by");
        if (d.indexOf("whenever you discard a card") >= 0) {
            if (d.indexOf("deal") >= 0 && d.indexOf("damage") >= 0)
                out.catalogDiscardDamage = numberNearInsensitive(r.descriptionEn, "damage");
            if (d.indexOf("gain") >= 0 && d.indexOf("block") >= 0)
                out.catalogDiscardBlock = numberNearInsensitive(r.descriptionEn, "block");
        }
        if (d.indexOf("whenever you lose hp") >= 0 && d.indexOf("next turn") >= 0
                && d.indexOf("block") >= 0)
            out.catalogLoseHpNextBlock = numberNearInsensitive(r.descriptionEn, "block");
        if (plainD.indexOf("at the end of your turn") >= 0) {
            if (plainD.indexOf("for each card in your hand") >= 0 && plainD.indexOf("block") >= 0)
                out.catalogEndTurnBlockPerCard = numberNearInsensitive(r.descriptionEn, "block");
            if (d.indexOf("star") >= 0)
                out.catalogEndTurnStars = numberNearInsensitive(r.descriptionEn, "star");
            if (plainD.indexOf("no longer discard your hand") >= 0)
                out.catalogEndTurnRetainHand = true;
        }
        if (d.indexOf("after combat") >= 0 || d.indexOf("at the end of combat") >= 0) {
            if (d.indexOf("heal") >= 0) out.catalogCombatHeal = numberNear(r.descriptionEn, "HP");
            if (d.indexOf("gold") >= 0) out.catalogCombatGold = numberNear(r.descriptionEn, "gold");
        }
        if (plainD.indexOf("whenever you enter a") >= 0 && plainD.indexOf("room") >= 0
                && plainD.indexOf("heal") >= 0 && plainD.indexOf("?") >= 0)
            out.catalogQuestionHeal = numberNearInsensitive(r.descriptionEn, "heal");
        if (plainD.indexOf("whenever you rest") >= 0 && plainD.indexOf("max hp") >= 0)
            out.catalogRestMaxHp = numberNearInsensitive(r.descriptionEn, "max hp");
        if (plainD.indexOf("whenever you rest") >= 0 || plainD.indexOf("enter a rest site") >= 0) {
            if (plainD.indexOf("heal an additional") >= 0)
                out.catalogRestHealBonus = numberNearInsensitive(r.descriptionEn, "HP");
            if (plainD.indexOf("for every 5 cards") >= 0 && plainD.indexOf("heal") >= 0)
                out.catalogRestHealPerFive = numberNearInsensitive(r.descriptionEn, "HP");
            if (plainD.indexOf("procure") >= 0 && plainD.indexOf("potions") >= 0)
                out.catalogRestPotionCount = numberNearInsensitive(r.descriptionEn, "potions");
        }
        if (plainD.indexOf("first time you channel") >= 0
                && plainD.indexOf("orbs") >= 0 && plainD.indexOf("all enemies") >= 0) {
            out.catalogChannelThreshold = numberNearInsensitive(r.descriptionEn, "orbs");
            out.catalogChannelDamageAll = numberNearInsensitive(r.descriptionEn, "damage");
        }
        // Apply the current-ID corrections after all broad text adapters so
        // stale auxiliary descriptions cannot reintroduce old values.
        if ("diamond-diadem".equals(r.id)) {
            out.catalogStartBlock = 0;
            out.catalogPersistBlock = 0;
            out.catalogFewCardsDamageReductionPercent = 50;
        }
        return out;
    }

    /** Illustration only: card lettering is rendered at device font size. */
    public static String cardArtResource(String catalogId) {
        if (catalogId == null || catalogId.length() == 0) return null;
        return "/res/cards/pck-art/" + catalogId.toLowerCase() + ".png";
    }

    public static Card cardAt(int index) {
        load();
        if (index < 0 || index >= cards.size()) return null;
        return makeCard((CardRecord) cards.elementAt(index));
    }

    public static Card cardById(String id) {
        load();
        for (int i = 0; i < cards.size(); i++) {
            CardRecord r = (CardRecord) cards.elementAt(i);
            if (id != null && id.equals(r.id)) return makeCard(r);
        }
        // Quest/event cards are present in the English mechanics snapshot and
        // in the site's art manifest, but are intentionally outside the 606
        // collectible PCK title boundary. Keep them as runtime-only cards so
        // relics and quest transformations still resolve without changing the
        // audited collectible count.
        if ("dowsing-quest".equals(id)) {
            Card dowsing = new Card("探寻", Card.TYPE_SKILL, -1);
            dowsing.catalogId = id;
            dowsing.catalogCharacter = "Quest";
            dowsing.catalogRarity = "Quest";
            dowsing.catalogDescription = "Unplayable. After entering 5 more ? rooms, transforms into Abundance.";
            dowsing.catalogDescriptionUpgraded = dowsing.catalogDescription;
            dowsing.catalogDescriptionZh = "无法打出。再进入5个问号房后，变形为丰饶。";
            dowsing.catalogDescriptionUpgradedZh = dowsing.catalogDescriptionZh;
            dowsing.rarity = Card.RARITY_SPECIAL;
            dowsing.unplayable = true;
            return dowsing;
        }
        if ("abundance-event".equals(id)) {
            Card abundance = new Card("丰饶", Card.TYPE_SKILL, 1);
            abundance.catalogId = id;
            abundance.catalogCharacter = "Event";
            abundance.catalogRarity = "Ancient";
            abundance.catalogDescription = "Choose 1 of 3 Upgraded Powers to add into your Hand. It's free to play this turn. Exhaust.";
            abundance.catalogDescriptionUpgraded = abundance.catalogDescription;
            abundance.catalogDescriptionZh = "从3张升级过的能力牌中选择1张加入手牌。本回合免费打出。消耗。";
            abundance.catalogDescriptionUpgradedZh = abundance.catalogDescriptionZh;
            abundance.rarity = Card.RARITY_SPECIAL;
            abundance.createCardCount = 3;
            abundance.createCardType = Card.TYPE_POWER;
            abundance.createCardUpgraded = true;
            abundance.createCardCostZero = true;
            abundance.exhaust = true;
            return abundance;
        }
        // This token is generated by an event and is intentionally not part
        // of the fixed collectible PCK title boundary.
        if ("blade-symphony-silent".equals(id)) {
            Card symphony = new Card("刀刃交响", Card.TYPE_SKILL, 1);
            symphony.catalogId = id;
            symphony.catalogCharacter = "Silent";
            symphony.catalogRarity = "Special";
            symphony.catalogDescription = "Add 2 Shivs to ALL player's Hands.";
            symphony.catalogDescriptionUpgraded = symphony.catalogDescription;
            symphony.catalogDescriptionZh = "将2张小刀加入所有玩家的手牌。";
            symphony.catalogDescriptionUpgradedZh = symphony.catalogDescriptionZh;
            symphony.rarity = Card.RARITY_SPECIAL;
            symphony.shivCount = 2;
            return symphony;
        }
        if ("fade-silent".equals(id)) {
            Card fade = new Card("消影", Card.TYPE_SKILL, 1);
            fade.catalogId = id;
            fade.catalogCharacter = "Silent";
            fade.catalogRarity = "Special";
            fade.catalogDescription = "Retain.";
            fade.catalogDescriptionUpgraded = fade.catalogDescription;
            fade.catalogDescriptionZh = "保留。";
            fade.catalogDescriptionUpgradedZh = fade.catalogDescriptionZh;
            fade.rarity = Card.RARITY_SPECIAL;
            fade.retain = true;
            return fade;
        }
        if ("midnight-ironclad".equals(id)) {
            Card midnight = new Card("午夜", Card.TYPE_ATTACK, 12);
            midnight.catalogId = id;
            midnight.catalogCharacter = "Ironclad";
            midnight.catalogRarity = "Rare";
            midnight.catalogDescription = "Deal 60 damage. For each card exhausted this combat, this card costs 1 less.";
            midnight.catalogDescriptionUpgraded = "Deal 72 damage. For each card exhausted this combat, this card costs 1 less.";
            midnight.catalogDescriptionZh = "造成60点伤害。每当本场战斗消耗一张牌，此牌耗能减少1。";
            midnight.catalogDescriptionUpgradedZh = "造成72点伤害。每当本场战斗消耗一张牌，此牌耗能减少1。";
            midnight.rarity = Card.RARITY_RARE;
            midnight.damage = 60;
            midnight.costReductionPerExhaustCombat = 1;
            midnight.exactUpgrade = true;
            midnight.upgradeDamage = 72;
            return midnight;
        }
        // The public card index exposes this quest card, while the current
        // localized behavior feed omits its detailed record. Keep the real
        // quest semantics and let the downloaded Chinese face render it.
        if ("byrdonis-egg-quest".equals(id)) {
            Card egg = new Card("多尼斯异鸟蛋", Card.TYPE_SKILL, -1);
            egg.catalogId = id;
            egg.catalogCharacter = "Quest";
            egg.catalogRarity = "Quest";
            egg.catalogDescription = "可在营地孵化。";
            egg.catalogDescriptionUpgraded = egg.catalogDescription;
            egg.rarity = Card.RARITY_SPECIAL;
            egg.unplayable = true;
            return egg;
        }
        return null;
    }

    /** All normal cards for a character plus colorless cards from the site.
     * A negative character id means every character color (Prismatic Gem). */
    public static Card[] rewardPoolForChar(int charId) {
        load();
        String character = characterName(charId);
        boolean allCharacters = charId < 0;
        Vector matches = new Vector();
        for (int i = 0; i < cards.size(); i++) {
            CardRecord r = (CardRecord) cards.elementAt(i);
            if (!allCharacters && !character.equals(r.character) && !"Colorless".equals(r.character)) continue;
            if (allCharacters && ("Status".equals(r.character) || "Curse".equals(r.character)
                    || "Quest".equals(r.character))) continue;
            if ("Status".equals(r.cardType) || "Curse".equals(r.cardType) || isCatalogPlaceholder(r.id) || referenceOnly(r.id)) continue;
            if (!("Basic".equals(r.rarity) || "Common".equals(r.rarity) || "Uncommon".equals(r.rarity) || "Rare".equals(r.rarity))) continue;
            if (!isCatalogCardUnlocked(r.id)) continue;
            matches.addElement(makeCard(r));
        }
        if (matches.size() == 0) return null;
        Card[] result = new Card[matches.size()];
        for (int i = 0; i < result.length; i++) result[i] = (Card) matches.elementAt(i);
        return result;
    }

    public static Card[] starterDeckForChar(int charId) {
        load();
        String id = charId == Player.CHAR_SILENT ? "silent" : charId == Player.CHAR_DEFECT ? "defect" :
                charId == Player.CHAR_REGENT ? "the-regent" : charId == Player.CHAR_NECRO ? "necrobinder" : "ironclad";
        for (int i = 0; i < characters.size(); i++) {
            CharacterRecord r = (CharacterRecord) characters.elementAt(i);
            if (!id.equals(r.id)) continue;
            Vector deck = new Vector();
            String raw = r.startingDeck;
            int at = 0;
            while (raw != null && at >= 0 && at < raw.length()) {
                int cardAt = raw.indexOf("\"cardId\":\"", at);
                if (cardAt < 0) break;
                int start = cardAt + 10;
                int end = raw.indexOf('"', start);
                if (end < 0) break;
                String cardId = raw.substring(start, end);
                int countAt = raw.indexOf("\"count\":", end);
                int count = countAt < 0 ? 1 : intValueBetween(raw, countAt + 8);
                Card card = cardById(cardId);
                if (card != null) for (int n = 0; n < count; n++) deck.addElement(card.copy());
                at = end + 1;
            }
            if (deck.size() == 0) return null;
            Card[] result = new Card[deck.size()];
            for (int n = 0; n < result.length; n++) result[n] = (Card) deck.elementAt(n);
            return result;
        }
        return null;
    }

    public static void applyCharacterProfile(Player player, int charId) {
        load();
        String id = charId == Player.CHAR_SILENT ? "silent" : charId == Player.CHAR_DEFECT ? "defect" :
                charId == Player.CHAR_REGENT ? "the-regent" : charId == Player.CHAR_NECRO ? "necrobinder" : "ironclad";
        for (int i = 0; i < characters.size(); i++) {
            CharacterRecord r = (CharacterRecord) characters.elementAt(i);
            if (id.equals(r.id)) {
                if (r.startingHp > 0) player.maxHp = r.startingHp;
                player.hp = player.maxHp;
                if (r.startingGold > 0) player.gold = r.startingGold;
                return;
            }
        }
    }

    public static Potion potionAt(int index) {
        load();
        if (index < 0 || index >= potions.size()) return null;
        return makePotion((PotionRecord) potions.elementAt(index));
    }

    public static Potion potionById(String id) {
        load();
        if (id == null) return null;
        for (int i = 0; i < potions.size(); i++) {
            PotionRecord r = (PotionRecord) potions.elementAt(i);
            if (id.equals(r.id)) return makePotion(r);
        }
        return null;
    }

    public static Enemy enemyAt(int index) {
        load();
        if (index < 0 || index >= enemies.size()) return null;
        return makeEnemy((EnemyRecord) enemies.elementAt(index));
    }

    /** Returns the local PNG converted from the wiki's enemy WebP, if present. */
    public static String enemyArtResource(String catalogId) {
        if (catalogId == null || catalogId.length() == 0) return null;
        String slug = catalogId.toLowerCase().replace('_', '-');
        if ("the-arm".equals(slug)) slug = "the-arm";
        return "/res/monsters/site/" + slug + ".png";
    }

    public static Enemy randomEnemy() {
        load();
        if (enemies.size() == 0) return null;
        return enemyAt(RNG.nextInt(enemies.size()));
    }

    // Encounter order is act-aware in the site data. Do not draw from the
    // complete encyclopedia: that would put late-act monsters, placeholders,
    // and special encounters into the first hallway fights.
    // The site has four environments but the run has three boss acts: Act 1
    // chooses Overgrowth or Underdocks, followed by Hive and Glory. Keep the
    // environment split here; mixing all four pools was the source of the
    // earlier wrong monster-order bug.
    private static final String[] OVERGROWTH_EASY = {
        "LEAF_SLIME_S", "TWIG_SLIME_S", "ASSASSIN_RUBY_RAIDER", "CROSSBOW_RUBY_RAIDER"
    };
    private static final String[] OVERGROWTH_NORMAL = {
        "LEAF_SLIME_S", "TWIG_SLIME_S", "ASSASSIN_RUBY_RAIDER", "AXE_RUBY_RAIDER",
        "BRUTE_RUBY_RAIDER", "CROSSBOW_RUBY_RAIDER", "TRACKER_RUBY_RAIDER",
        "FAT_GREMLIN", "BYRDONIS", "PARAFRIGHT"
    };
    private static final String[] UNDERDOCKS_EASY = {
        "TWO_TAILED_RAT", "GUARDBOT", "FAT_GREMLIN", "SNEAKY_GREMLIN"
    };
    private static final String[] UNDERDOCKS_NORMAL = {
        "TWO_TAILED_RAT", "GUARDBOT", "CALCIFIED_CULTIST", "SEWER_CLAM",
        "SLUDGE_SPINNER", "HAUNTED_SHIP", "LIVING_FOG", "FAT_GREMLIN",
        "SNEAKY_GREMLIN"
    };
    private static final String[] HIVE_EASY = {
        "BOWLBUG_EGG", "NIBBIT", "SHRINKER_BEETLE", "FUZZY_WURM_CRAWLER"
    };
    private static final String[] HIVE_NORMAL = {
        "BOWLBUG_EGG", "BOWLBUG_NECTAR", "BOWLBUG_ROCK", "NIBBIT",
        "CHOMPER", "SHRINKER_BEETLE", "FUZZY_WURM_CRAWLER", "MAWLER",
        "SPINY_TOAD", "LOUSE_PROGENITOR"
    };
    private static final String[] GLORY_EASY = {
        "GUARDBOT", "EYE_WITH_TEETH", "ZAPBOT", "TURRET_OPERATOR"
    };
    private static final String[] GLORY_NORMAL = {
        "GUARDBOT", "EYE_WITH_TEETH", "ZAPBOT", "TURRET_OPERATOR",
        "GLOBE_HEAD", "CUBEX_CONSTRUCT", "PUNCH_CONSTRUCT", "FROG_KNIGHT",
        "FABRICATOR", "THE_FORGOTTEN"
    };

    /** Returns a normal enemy from the appropriate environment/easy-pool band.
     * The ordinal counts normal combats already seen in the current act, not
     * map rows; events, shops and campfires do not consume an easy-pool slot. */
    public static Enemy enemyForAct(int act, int biome, int normalOrdinal) {
        load();
        String[] pool;
        int easyLimit = act <= 0 ? 3 : 2;
        boolean easy = normalOrdinal < easyLimit;
        if (act <= 0) {
            boolean underdocks = biome == 3;
            pool = underdocks
                    ? (easy ? UNDERDOCKS_EASY : UNDERDOCKS_NORMAL)
                    : (easy ? OVERGROWTH_EASY : OVERGROWTH_NORMAL);
        } else if (act == 1) {
            pool = easy ? HIVE_EASY : HIVE_NORMAL;
        } else {
            pool = easy ? GLORY_EASY : GLORY_NORMAL;
        }
        for (int tries = 0; tries < pool.length * 2; tries++) {
            String wanted = pool[RNG.nextInt(pool.length)];
            Enemy found = enemyById(wanted);
            if (found != null) return found;
        }
        return randomEnemy();
    }

    /**
     * Selects a chapter encounter from the captured site encounter table.
     * Records without an act/section are enemy definitions, not encounters.
     * A complete group is required so a missing enemy never silently turns a
     * multi-enemy encounter into the wrong single-enemy fight.
     */
    public static Enemy[] encounterForAct(int act, int biome, int normalOrdinal) {
        int easyLimit = act <= 0 ? 3 : 2;
        if (normalOrdinal < 0) normalOrdinal = 0;
        boolean easy = normalOrdinal < easyLimit;
        return encounterForTier(act, biome, easy ? "weak" : "monster",
                easy ? normalOrdinal : normalOrdinal - easyLimit);
    }

    /** Select a stable encounter sequence entry for a map floor band. */
    public static Enemy[] encounterForTier(int act, int biome, String section, int ordinal) {
        load();
        String actName = act <= 0 ? (biome == 3 ? "UNDERDOCKS" : "OVERGROWTH")
                : (act == 1 ? "HIVE" : "GLORY");
        Vector matches = new Vector();
        for (int i = 0; i < encounters.size(); i++) {
            EncounterRecord r = (EncounterRecord) encounters.elementAt(i);
            if (!actName.equals(r.act) || !section.equals(r.section)) continue;
            String[] ids = encounterIds(r.monsterIds);
            if (ids.length == 0) continue;
            boolean complete = true;
            for (int j = 0; j < ids.length; j++) if (enemyById(ids[j]) == null) complete = false;
            if (complete) matches.addElement(r);
        }
        if (matches.size() == 0 && "weak".equals(section))
            return encounterForTier(act, biome, "monster", 0);
        if (matches.size() == 0) return null;
        if (ordinal < 0) ordinal = 0;
        EncounterRecord chosen = (EncounterRecord) matches.elementAt(ordinal % matches.size());
        String[] ids = encounterIds(chosen.monsterIds);
        Enemy[] out = new Enemy[ids.length];
        for (int i = 0; i < ids.length; i++) out[i] = enemyById(ids[i]);
        return out;
    }

    private static String[] encounterIds(String raw) {
        Vector found = new Vector();
        if (raw == null) return new String[0];
        int at = 0;
        while (at < raw.length()) {
            int open = raw.indexOf('"', at);
            if (open < 0) break;
            int close = raw.indexOf('"', open + 1);
            if (close < 0) break;
            String id = raw.substring(open + 1, close);
            if (id.length() > 0 && id.charAt(0) >= 'A' && id.charAt(0) <= 'Z') found.addElement(id);
            at = close + 1;
        }
        String[] out = new String[found.size()];
        for (int i = 0; i < out.length; i++) out[i] = (String) found.elementAt(i);
        return out;
    }

    /** Compatibility overload for callers that do not know the Act 1 biome. */
    public static Enemy enemyForAct(int act, int row) {
        return enemyForAct(act, 0, row);
    }

    private static Enemy enemyById(String wanted) {
        if (wanted == null) return null;
        for (int i = 0; i < enemies.size(); i++) {
            EnemyRecord r = (EnemyRecord) enemies.elementAt(i);
            if (wanted.equals(r.id) && r.hpMin > 0 && r.hpMin < 1000) return makeEnemy(r);
        }
        // The site encounter feed names the three non-lead Decimillipede
        // segments, while the public enemy index publishes one shared segment
        // behavior. Keep the encounter's four-body composition and reuse the
        // published segment behavior instead of collapsing the elite fight.
        if (wanted.startsWith("DECIMILLIPEDE_SEGMENT_")
                && !"DECIMILLIPEDE_SEGMENT".equals(wanted)) {
            Enemy segment = enemyById("DECIMILLIPEDE_SEGMENT");
            if (segment != null) {
                segment.catalogId = wanted;
                return segment;
            }
        }
        return null;
    }

    public static EventRecord randomEvent() {
        load();
        if (events.size() == 0) return null;
        int score = SaveData.getTimelineScore();
        Vector eligible = new Vector();
        for (int i = 0; i < events.size(); i++) {
            EventRecord event = (EventRecord)events.elementAt(i);
            if (isCatalogEventUnlocked(event.id, score)) eligible.addElement(event);
        }
        if (eligible.size() == 0) return (EventRecord) events.elementAt(RNG.nextInt(events.size()));
        return (EventRecord) eligible.elementAt(RNG.nextInt(eligible.size()));
    }

    public static String eventOption(EventRecord event, int index, String key) {
        if (event == null || event.options == null) return "";
        String marker = "\"" + key + "\":\"";
        int at = 0;
        for (int n = 0; n <= index; n++) {
            at = event.options.indexOf(marker, at);
            if (at < 0) return "";
            at += marker.length();
        }
        int end = event.options.indexOf('"', at);
        return end < 0 ? "" : event.options.substring(at, end);
    }

    public static int eventOptionCount(EventRecord event) {
        if (event == null || event.options == null || event.options.length() == 0) return 0;
        int count = 0;
        int at = 0;
        while ((at = event.options.indexOf("\"id\":\"", at)) >= 0) { count++; at += 7; }
        return count;
    }

    /** True when the scraped event has a follow-up object with this id. */
    public static boolean eventHasFollowUp(EventRecord event, String id) {
        return followUpStart(event, id) >= 0;
    }

    public static int eventFollowUpOptionCount(EventRecord event, String id) {
        String options = followUpOptions(event, id);
        if (options == null || options.length() == 0) return 0;
        int count = 0;
        int at = 0;
        while ((at = options.indexOf("\"id\":\"", at)) >= 0) { count++; at += 7; }
        return count;
    }

    public static String eventFollowUpField(EventRecord event, String id, String key) {
        String value = followUpField(event, id, key);
        return value == null ? "" : value;
    }

    public static String eventFollowUpOption(EventRecord event, String id, int index, String key) {
        String options = followUpOptions(event, id);
        if (options == null) return "";
        int at = 0;
        for (int i = 0; i <= index; i++) {
            at = options.indexOf("\"id\":\"", at);
            if (at < 0) return "";
            if (i == index) {
                int from = at;
                String marker = "\"" + key + "\":\"";
                int field = options.indexOf(marker, from);
                if (field < 0) return "";
                field += marker.length();
                int end = options.indexOf('"', field);
                return end < 0 ? "" : options.substring(field, end);
            }
            at += 7;
        }
        return "";
    }

    private static int followUpStart(EventRecord event, String id) {
        if (event == null || event.followUps == null || id == null) return -1;
        String marker = "\"id\":\"" + id + "\"";
        return event.followUps.indexOf(marker);
    }

    private static String followUpField(EventRecord event, String id, String key) {
        int start = followUpStart(event, id);
        if (start < 0 || key == null) return null;
        String marker = "\"" + key + "\":\"";
        int field = event.followUps.indexOf(marker, start);
        if (field < 0) return null;
        field += marker.length();
        int end = event.followUps.indexOf('"', field);
        return end < 0 ? null : event.followUps.substring(field, end);
    }

    private static String followUpOptions(EventRecord event, String id) {
        int start = followUpStart(event, id);
        if (start < 0) return null;
        int field = event.followUps.indexOf("\"options\":[", start);
        if (field < 0) return null;
        int open = event.followUps.indexOf('[', field);
        int depth = 0;
        for (int i = open; i < event.followUps.length(); i++) {
            char ch = event.followUps.charAt(i);
            if (ch == '[') depth++;
            else if (ch == ']') {
                depth--;
                if (depth == 0) return event.followUps.substring(open, i + 1);
            }
        }
        return null;
    }

    public static Card randomCardOfType(int type) {
        return randomCardOfType(type, false);
    }

    /** Random catalog card with optional Colorless-only filtering. */
    public static Card randomCardOfType(int type, boolean colorlessOnly) {
        load();
        String wanted = type == Card.TYPE_ATTACK ? "Attack" : type == Card.TYPE_POWER ? "Power" : type == Card.TYPE_SKILL ? "Skill" : null;
        Vector matches = new Vector();
        for (int i = 0; i < cards.size(); i++) {
            CardRecord r = (CardRecord) cards.elementAt(i);
            if (wanted != null && !wanted.equals(r.cardType)) continue;
            if ("Status".equals(r.cardType) || "Curse".equals(r.cardType) || isCatalogPlaceholder(r.id) || referenceOnly(r.id)) continue;
            if (colorlessOnly && !"Colorless".equals(r.character)) continue;
            matches.addElement(r);
        }
        if (matches.size() == 0) return null;
        return makeCard((CardRecord) matches.elementAt(RNG.nextInt(matches.size())));
    }

    static int potionChoiceType(String id) {
        if ("attack-potion".equals(id)) return Card.TYPE_ATTACK;
        if ("skill-potion".equals(id)) return Card.TYPE_SKILL;
        if ("power-potion".equals(id)) return Card.TYPE_POWER;
        if ("colorless-potion".equals(id)) return -1;
        return -2;
    }

    /** Draw up to three distinct, playable cards without reroll loops. */
    static Card[] potionChoices(int type) {
        load();
        String wanted = type == Card.TYPE_ATTACK ? "Attack" : type == Card.TYPE_SKILL ? "Skill" : "Power";
        Vector candidates = new Vector();
        for (int i=0; i<cards.size(); i++) {
            CardRecord r = (CardRecord) cards.elementAt(i);
            if (type < 0 ? !"Colorless".equals(r.character) : !wanted.equals(r.cardType)) continue;
            if (!("Common".equals(r.rarity) || "Uncommon".equals(r.rarity) || "Rare".equals(r.rarity))) continue;
            if (referenceOnly(r.id) || isCatalogPlaceholder(r.id) || !isCatalogCardUnlocked(r.id)) continue;
            candidates.addElement(r);
        }
        Vector choices = new Vector();
        while (!candidates.isEmpty() && choices.size()<3) {
            int index = RNG.nextInt(candidates.size());
            Card c = makeCard((CardRecord)candidates.elementAt(index));
            candidates.removeElementAt(index);
            if (!c.unplayable) choices.addElement(c);
        }
        Card[] result = new Card[choices.size()];
        choices.copyInto(result);
        return result;
    }

    /** Random obtainable card from one specific character's site pool. */
    public static Card randomCardForCharacter(String character) {
        load();
        if (character == null) return null;
        Vector matches = new Vector();
        for (int i = 0; i < cards.size(); i++) {
            CardRecord r = (CardRecord) cards.elementAt(i);
            if (!character.equals(r.character)) continue;
            if ("Status".equals(r.cardType) || "Curse".equals(r.cardType)
                    || isCatalogPlaceholder(r.id) || referenceOnly(r.id)) continue;
            if (!("Basic".equals(r.rarity) || "Common".equals(r.rarity)
                    || "Uncommon".equals(r.rarity) || "Rare".equals(r.rarity))) continue;
            if (!isCatalogCardUnlocked(r.id)) continue;
            matches.addElement(r);
        }
        if (matches.size() == 0) return null;
        return makeCard((CardRecord) matches.elementAt(RNG.nextInt(matches.size())));
    }

    /** Best-effort execution adapter for the complete potion catalog. */
    public static void applyPotion(Potion p, Player player, Combat combat) {
        if (p == null || p.catalogId == null) return;
        String id = p.catalogId;
        int n = p.potency > 0 ? p.potency : 1;
        if (id.equals("ambergris")) { player.heal(player.maxHp / 2); return; }
        int choice = potionChoiceType(id);
        if (choice != -2) {
            // Non-interactive callers take the first option. Game shows all three.
            Card[] offers = potionChoices(choice);
            if (offers.length > 0) {
                offers[0].freeOnTurn = player.combatTurnNumber;
                addCardToHand(player, offers[0]);
            }
            return;
        }
        if (id.equals("bottled-potential") || id.equals("blessing-of-the-forge")) { upgradeCards(player.hand, n); return; }
        if (id.equals("bone-brew") || id.equals("pot-of-ghouls")) { addMinions(player, n); return; }
        if (id.equals("ghost-in-a-jar")) { player.ghostActive = true; return; }
        if (id.equals("star-potion")) { player.stars += n; if (player.stars > 10) player.stars = 10; return; }
        if (id.equals("potion-of-doom")) { applyToEnemies(combat, 5, n); return; }
        if (id.equals("potion-of-capacity")) { return; }
        if (id.equals("poison-potion")) { applyToEnemies(combat, 0, n); return; }
        if (id.equals("potion-shaped-rock") || id.equals("fire-potion")) { applyToEnemy(combat, n); return; }
        if (id.equals("explosive-ampoule")) { applyToEnemies(combat, 1, n); return; }
        if (id.equals("liquid-memories")) { moveDiscardToHand(player); return; }
        if (id.equals("touch-of-insanity")) { for (int i = 0; i < player.hand.size(); i++) ((Card) player.hand.elementAt(i)).cost = 0; return; }
        if (id.equals("snecko-oil")) { player.drawCards(Math.max(1, n)); for (int i = 0; i < player.hand.size(); i++) ((Card) player.hand.elementAt(i)).cost = RNG.nextInt(4); return; }
        if (id.equals("fysh-oil")) { player.energy += 1; player.dexterity += 1; return; }
        if (id.equals("clarity")) { player.drawCards(Math.max(1, n)); player.energy += 1; return; }
        if (id.equals("radiant-tincture")) { player.energy += 1; player.drawCards(1); return; }
        if (id.equals("liquid-bronze")) { player.thorns += n; return; }
        if (id.equals("shackling-potion")) { applyToEnemies(combat, 2, n); return; }
        if (id.equals("vulnerable-potion")) { applyToEnemies(combat, 3, n); return; }
        if (id.equals("weak-potion")) { applyToEnemies(combat, 4, n); return; }
        if (id.equals("regen-potion") || id.equals("fruit-juice")) { player.heal(n); return; }
        if (applyGenericPotion(p, player, combat)) return;
        // Unknown early-access potions remain useful instead of becoming a no-op.
        player.drawCards(1);
    }

    /** Applies catalog potion text for entries without a hand-authored id rule. */
    private static boolean applyGenericPotion(Potion p, Player player, Combat combat) {
        String text = p.catalogDescriptionEn;
        if (text == null || text.length() == 0) return false;
        String d = stripCatalogMarkup(text).toLowerCase();
        int n = firstNumber(text);
        if (d.indexOf("removed from the game") >= 0) return true;
        if (d.indexOf("heal for") >= 0) {
            if (d.indexOf("%") >= 0) player.heal(player.maxHp * n / 100);
            else player.heal(n);
            return true;
        }
        if (d.indexOf("gain") >= 0 && d.indexOf("energy") >= 0) {
            player.energy += n > 0 ? n : 1;
            return true;
        }
        if (d.indexOf("draw") >= 0 && d.indexOf("card") >= 0 && d.indexOf("additional") < 0) {
            player.drawCards(n > 0 ? n : 1);
            return true;
        }
        if (d.indexOf("gain") >= 0 && d.indexOf("strength") >= 0) { player.strength += n; return true; }
        if (d.indexOf("gain") >= 0 && d.indexOf("dexterity") >= 0) { player.dexterity += n; return true; }
        if (d.indexOf("gain") >= 0 && d.indexOf("focus") >= 0) { player.focus += n; return true; }
        if (d.indexOf("gain") >= 0 && d.indexOf("block") >= 0) {
            player.block += n;
            if (d.indexOf("next turn") >= 0) player.nextTurnBlock += n;
            return true;
        }
        if (d.indexOf("gain") >= 0 && d.indexOf("plating") >= 0) {
            player.plating += n > 0 ? n : 1;
            return true;
        }
        if (d.indexOf("orb slots") >= 0) { player.bonusOrbSlots += n > 0 ? n : 1; return true; }
        if (d.indexOf("summon") >= 0) { addMinions(player, n > 0 ? n : 1); return true; }
        if (d.indexOf("channel") >= 0 && d.indexOf("dark") >= 0) {
            for (int i = 0; i < player.maxOrbs(); i++) player.channelOrb(2);
            return true;
        }
        if (d.indexOf("apply") >= 0 && d.indexOf("poison") >= 0) { applyToEnemies(combat, 0, n); return true; }
        if (d.indexOf("apply") >= 0 && d.indexOf("weak") >= 0) { applyToEnemies(combat, 4, n); return true; }
        if (d.indexOf("apply") >= 0 && d.indexOf("vulnerable") >= 0) { applyToEnemies(combat, 3, n); return true; }
        if (d.indexOf("apply") >= 0 && d.indexOf("doom") >= 0) { applyToEnemies(combat, 5, n); return true; }
        if (d.indexOf("deal") >= 0 && d.indexOf("damage") >= 0) {
            if (d.indexOf("all enemies") >= 0) applyToEnemies(combat, 1, n);
            else applyToEnemy(combat, n);
            return true;
        }
        if (d.indexOf("upgrade") >= 0 && d.indexOf("hand") >= 0) { upgradeCards(player.hand, player.hand.size()); return true; }
        if (d.indexOf("exhaust") >= 0 && d.indexOf("hand") >= 0) {
            while (!player.hand.isEmpty()) {
                Card c = (Card)player.hand.elementAt(player.hand.size() - 1);
                player.hand.removeElementAt(player.hand.size() - 1);
                player.exhaustPile.addElement(c);
            }
            return true;
        }
        if (d.indexOf("random attack") >= 0) { addCardToHand(player, randomCardOfType(Card.TYPE_ATTACK)); return true; }
        if (d.indexOf("random skill") >= 0) { addCardToHand(player, randomCardOfType(Card.TYPE_SKILL)); return true; }
        if (d.indexOf("random power") >= 0) { addCardToHand(player, randomCardOfType(Card.TYPE_POWER)); return true; }
        if (d.indexOf("intangible") >= 0) { player.ghostActive = true; return true; }
        return false;
    }

    private static void applyToEnemy(Combat combat, int amount) {
        if (combat == null) return;
        for (int i = 0; i < combat.enemies.size(); i++) {
            Enemy e = (Enemy) combat.enemies.elementAt(i);
            if (!e.isDead()) { e.takeDamage(amount); return; }
        }
    }

    private static int firstNumber(String text) {
        if (text == null) return 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) >= '0' && text.charAt(i) <= '9') return intValueBetween(text, i);
        }
        return 0;
    }

    private static void addCardToHand(Player player, Card card) {
        if (card != null && player.hand.size() < 10) player.hand.addElement(card);
    }

    private static void upgradeCards(Vector cardsToUpgrade, int count) {
        for (int i = 0; i < cardsToUpgrade.size() && i < count; i++) ((Card) cardsToUpgrade.elementAt(i)).upgrade();
    }

    private static void addMinions(Player player, int count) {
        for (int i = 0; i < count && player.minions.size() < 4; i++) player.minions.addElement(new Minion("骷髅", 6 + player.strength, 3 + player.strength));
    }

    private static void moveDiscardToHand(Player player) {
        if (!player.discardPile.isEmpty() && player.hand.size() < 10) {
            Card c = (Card) player.discardPile.elementAt(player.discardPile.size() - 1);
            player.discardPile.removeElementAt(player.discardPile.size() - 1);
            player.hand.addElement(c);
        }
    }

    private static void applyToEnemies(Combat combat, int mode, int amount) {
        if (combat == null) return;
        for (int i = 0; i < combat.enemies.size(); i++) {
            Enemy e = (Enemy) combat.enemies.elementAt(i);
            if (e.isDead()) continue;
            if (mode == 0) e.poison += amount;
            else if (mode == 1) e.takeDamage(amount);
            else if (mode == 2) e.strength -= amount;
            else if (mode == 3) e.vulnerable += amount;
            else if (mode == 4) e.weak += amount;
            else if (mode == 5) e.doom += amount;
        }
    }

    private static String characterName(int charId) {
        if (charId == Player.CHAR_SILENT) return "Silent";
        if (charId == Player.CHAR_DEFECT) return "Defect";
        if (charId == Player.CHAR_REGENT) return "The Regent";
        if (charId == Player.CHAR_NECRO) return "Necrobinder";
        return "Ironclad";
    }

    private static Card makeCard(CardRecord r) {
        int type = Card.TYPE_SKILL;
        if ("Attack".equals(r.cardType)) type = Card.TYPE_ATTACK;
        else if ("Power".equals(r.cardType)) type = Card.TYPE_POWER;
        else if ("Status".equals(r.cardType)) type = Card.TYPE_STATUS;
        else if ("Curse".equals(r.cardType)) type = Card.TYPE_CURSE;
        int rarity = Card.RARITY_COMMON;
        if ("Basic".equals(r.rarity)) rarity = Card.RARITY_BASIC;
        else if ("Uncommon".equals(r.rarity)) rarity = Card.RARITY_UNCOMMON;
        else if ("Rare".equals(r.rarity)) rarity = Card.RARITY_RARE;
        else if (!("Common".equals(r.rarity))) rarity = Card.RARITY_SPECIAL;

        Card c = new Card(r.name, type, r.energy);
        c.catalogId = r.id;
        c.catalogCharacter = r.character;
        // Parse stable English rules while retaining Chinese as the display
        // source. This prevents a missing raster face from exposing English.
        c.catalogDescription = normalizeCardText(r.descriptionEn == null || r.descriptionEn.length() == 0
                ? r.description : r.descriptionEn);
        c.catalogDescriptionUpgraded = normalizeCardText(r.descriptionUpgradedEn == null || r.descriptionUpgradedEn.length() == 0
                ? r.descriptionUpgraded : r.descriptionUpgradedEn);
        c.catalogDescriptionZh = normalizeCardText(r.description);
        c.catalogDescriptionUpgradedZh = normalizeCardText(r.descriptionUpgraded);
        if (isCatalogPlaceholder(r.id)) {
            c.cost = -1;
            c.unplayable = true;
            c.catalogDescription = "Site placeholder entry; not obtainable.";
            c.catalogDescriptionUpgraded = c.catalogDescription;
            c.catalogDescriptionZh = "站点占位条目，不可获得。";
            c.catalogDescriptionUpgradedZh = c.catalogDescriptionZh;
        }
        c.catalogRarity = r.rarity;
        c.catalogCostX = r.costsX;
        c.catalogCostStarX = r.costsStarX;
        c.rarity = rarity;
        if (type == Card.TYPE_STATUS || type == Card.TYPE_CURSE) c.unplayable = true;
        applyCardHeuristics(c, c.catalogDescription);
        applyKnownCardOverride(c);
        if (c.catalogDescriptionUpgraded != null && c.catalogDescriptionUpgraded.length() > 0) {
            Card upgraded = new Card(r.name, type, r.energy);
            upgraded.hits = 0; // zero means the upgraded text leaves repeat count unchanged
            applyCardHeuristics(upgraded, c.catalogDescriptionUpgraded);
            c.exactUpgrade = true;
            c.upgradeDamage = upgraded.damage;
            c.upgradeBlock = upgraded.block;
            c.upgradeDraw = upgraded.drawAmount;
            c.upgradeEnergy = upgraded.energyAmount;
            c.upgradeStrength = upgraded.strengthAmount;
            c.upgradeDexterity = upgraded.dexterityAmount;
            c.upgradePoison = upgraded.poisonAmount;
            c.upgradeVulnerable = upgraded.vulnerableAmount;
            c.upgradeWeak = upgraded.weakAmount;
            c.upgradeHits = upgraded.hits;
            c.upgradeFocus = upgraded.focusAmount;
            if (upgraded.shivDamageBonus > 0) c.upgradeShivDamageBonus = upgraded.shivDamageBonus;
            c.upgradeNextTurnEnergy = upgraded.nextTurnEnergy;
            c.upgradeNextTurnDraw = upgraded.nextTurnDraw;
            c.upgradeNextTurnBlock = upgraded.nextTurnBlock;
            c.upgradeNextTurnStars = upgraded.nextTurnStars;
            c.upgradeForgeAmount = upgraded.forgeAmount;
            c.upgradeStartTurnDraw = upgraded.startTurnDraw;
            c.upgradeStartTurnBlock = upgraded.startTurnBlock;
            c.upgradeStartTurnDoom = upgraded.startTurnDoom;
            c.upgradeStartTurnPoison = upgraded.startTurnPoison;
            c.upgradeStartTurnVigor = upgraded.startTurnVigor;
            c.upgradeVigor = upgraded.vigorAmount;
            c.upgradeStartTurnChannelCount = upgraded.startTurnChannelCount;
            c.upgradeStartTurnCreateCount = upgraded.startTurnCreateCount;
            c.upgradeStartTurnDiscardCount = upgraded.startTurnDiscardCount;
            c.upgradeEndCombatGold = upgraded.endCombatGold;
            c.upgradeTransformTargetUpgraded = upgraded.transformTargetUpgraded;
            c.upgradeCreateCardCount = upgraded.createCardCount;
            if (upgraded.platingAmount > 0) c.upgradePlating = upgraded.platingAmount;
            if (upgraded.triggerLightningPassiveCount > 0) c.upgradeTriggerLightningPassiveCount = upgraded.triggerLightningPassiveCount;
            if (upgraded.triggerDarkPassiveCount > 0) c.upgradeTriggerDarkPassiveCount = upgraded.triggerDarkPassiveCount;
            c.upgradeDamagePerMinion = upgraded.damagePerMinion;
            c.upgradeDamagePerEtherealCombat = upgraded.damagePerEtherealCombat;
            if (upgraded.damagePerDraw > 0) c.upgradeDamagePerDraw = upgraded.damagePerDraw;
            if (upgraded.permanentDamageGain > 0) c.upgradePermanentDamageGain = upgraded.permanentDamageGain;
        }
        // The +1 in X+1 is not an additional fixed stack or player strength.
        if ("malaise-silent".equals(c.catalogId)) {
            c.upgradeWeak = c.upgradeStrength = c.weakAmount = c.strengthAmount = 0;
            c.enemyStrengthLoss = 0;
        }
        return c;
    }

    private static void applyCardHeuristics(Card c, String text) {
        if (text == null) return;
        String lower = text.toLowerCase();
        String plainLower = stripCatalogMarkup(text).toLowerCase();
        int nextAt = lower.indexOf("next turn");
        int startAt = lower.indexOf("at the start of your turn");
        int immediateEnd = text.length();
        if (nextAt >= 0 && nextAt < immediateEnd) immediateEnd = nextAt;
        if (startAt >= 0 && startAt < immediateEnd) immediateEnd = startAt;
        String immediate = text.substring(0, immediateEnd);
        String immediateLower = stripCatalogMarkup(immediate).toLowerCase();
        String next = nextAt >= 0 ? text.substring(nextAt) : "";
        String start = startAt >= 0 ? text.substring(startAt) : "";

        c.damage = numberNearInsensitive(immediate, "damage");
        c.block = numberNearInsensitive(immediate, "block");
        c.platingAmount = numberNearInsensitive(immediate, "plating");
        c.drawAmount = numberNearInsensitive(immediate, "draw");
        // "Draw Pile" is a zone name, not a draw instruction (notably on
        // Charge!!). Only suppress it when it is the first/only draw token;
        // real text such as "Draw 1 card from your Draw Pile" keeps its draw.
        int drawWord = immediateLower.indexOf("draw");
        int drawPileWord = immediateLower.indexOf("draw pile");
        if (drawWord >= 0 && drawWord == drawPileWord) c.drawAmount = 0;
        c.energyAmount = numberNearInsensitive(immediate, "energy");
        c.vulnerableAmount = numberNearInsensitive(immediate, "vulnerable");
        c.weakAmount = numberNearInsensitive(immediate, "weak");
        c.poisonAmount = numberNearInsensitive(immediate, "poison");
        c.strengthAmount = numberNearInsensitive(immediate, "strength");
        c.vigorAmount = numberNearInsensitive(immediate, "vigor");
        c.dexterityAmount = numberNearInsensitive(immediate, "dexterity");
        c.maxHpAmount = numberNearInsensitive(immediate, "max HP");
        c.selfDamageAmount = immediateLower.indexOf("lose") >= 0 ? numberNearInsensitive(immediate, "HP") : 0;
        c.healAmount = immediateLower.indexOf("heal") >= 0 ? numberNearInsensitive(immediate, "HP") : 0;
        if (c.healAmount == 0 && immediateLower.indexOf("gain") >= 0 && immediateLower.indexOf(" HP") >= 0) c.healAmount = numberNearInsensitive(immediate, "HP");
        c.discardAmount = numberNearInsensitive(immediate, "discard");
        c.upgradeAmount = immediateLower.indexOf("upgrade") >= 0 ? Math.max(1, numberNearInsensitive(immediate, "upgrade")) : 0;
        c.retainAmount = numberNearInsensitive(immediate, "retain");
        c.starGain = numberAfterInsensitive(immediate, "star");
        c.forgeAmount = numberAfterInsensitive(immediate, "forge");
        if (c.forgeAmount <= 0) c.forgeAmount = numberNearInsensitive(immediate, "forge");
        if (immediateLower.indexOf("for every other time") >= 0
                && immediateLower.indexOf("hit the enemy") >= 0)
            c.forgePerHit = numberAfterInsensitive(immediate, "additional");
        c.doomAdd = numberNearInsensitive(immediate, "doom");
        c.focusAmount = numberNearInsensitive(immediate, "focus");
        if (immediateLower.indexOf("additional damage for each card in your exhaust pile") >= 0) {
            c.damagePerExhaust = numberNearInsensitive(immediate, "additional damage");
        }
        if (immediateLower.indexOf("damage for each channeled orb") >= 0) {
            c.damagePerOrb = c.damage;
            c.damage = 0;
        }
        if (immediateLower.indexOf("additional damage for each minion") >= 0) {
            c.damagePerMinion = numberNearInsensitive(immediate, "additional damage");
        }
        if (immediateLower.indexOf("increase this card's damage by") >= 0
                && immediateLower.indexOf("for each minion") >= 0) {
            c.damagePerMinion = numberAfterInsensitive(immediate, "by");
        }
        if (immediateLower.indexOf("your next attack is played an extra time") >= 0
                || immediateLower.indexOf("the next attack you play is played an extra time") >= 0) {
            c.repeatNextType = Card.TYPE_ATTACK;
        } else if (immediateLower.indexOf("your next skill is played an extra time") >= 0
                || immediateLower.indexOf("the next skill you play is played an extra time") >= 0) {
            c.repeatNextType = Card.TYPE_SKILL;
        } else if (immediateLower.indexOf("your next power is played an extra time") >= 0
                || immediateLower.indexOf("the next power you play is played an extra time") >= 0) {
            c.repeatNextType = Card.TYPE_POWER;
        }
        if (immediateLower.indexOf("the first card you play each turn is played an extra time") >= 0
                || immediateLower.indexOf("the first card played each turn is played an extra time") >= 0) {
            c.repeatFirstCardEachTurn = true;
        }
        if (plainLower.indexOf("sly") >= 0) c.sly = true;
        if (plainLower.indexOf("add sly to a skill in your hand") >= 0)
            c.grantSlyToSkill = true;
        if (plainLower.indexOf("when you play a skill, it gains sly") >= 0)
            c.makeSkillsSly = true;
        if (immediateLower.indexOf("additional damage for each vulnerable") >= 0) {
            c.damagePerVulnerable = numberNearInsensitive(immediate, "additional damage");
        }
        if (immediateLower.indexOf("additional damage for each soul") >= 0) {
            c.damagePerSoul = numberNearInsensitive(immediate, "additional damage");
        }
        if (immediateLower.indexOf("for each card you draw") >= 0
                || immediateLower.indexOf("for each card drawn") >= 0
                || immediateLower.indexOf("each card you draw") >= 0) {
            c.damagePerDraw = 1;
        }
        if (immediateLower.indexOf("damage for each ethereal card played this combat") >= 0) {
            c.damagePerEtherealCombat = c.damage;
            c.damage = 0;
        }
        if (immediateLower.indexOf("damage equal to the number of cards played this combat") >= 0) {
            c.damagePerCombatCard = 1;
            c.damage = 0;
        }
        if (immediateLower.indexOf("costs ") >= 0 && immediateLower.indexOf(" less ") >= 0
                && immediateLower.indexOf("for each") >= 0 && immediateLower.indexOf("played this turn") >= 0) {
            int reduction = numberNearInsensitive(immediate, "less");
            if (reduction <= 0) reduction = 1;
            int eachAt = immediateLower.indexOf("for each");
            String each = immediateLower.substring(eachAt);
            c.costReductionPerTurn = reduction;
            if (each.indexOf("attack") >= 0) c.costReductionPerTurnType = Card.TYPE_ATTACK;
            else if (each.indexOf("skill") >= 0) c.costReductionPerTurnType = Card.TYPE_SKILL;
            else if (each.indexOf("power") >= 0) c.costReductionPerTurnType = Card.TYPE_POWER;
        }
        if (immediateLower.indexOf("whenever you draw this card, reduce its cost") >= 0) {
            c.costReductionOnDraw = Math.max(1, numberAfterInsensitive(immediate, "by"));
        }
        if (immediateLower.indexOf("draw 10 cards") >= 0 && immediateLower.indexOf("gain") >= 0
                && immediateLower.indexOf("energy") >= 0) {
            c.drawEnergyThreshold = 10;
            c.drawEnergyAmount = Math.max(1, numberNearInsensitive(immediate, "energy"));
        }
        if (immediateLower.indexOf("costs ") >= 0 && immediateLower.indexOf("less for each") >= 0
                && immediateLower.indexOf("ethereal") >= 0 && immediateLower.indexOf("played this combat") >= 0) {
            c.costReductionPerEtherealCombat = Math.max(1, numberNearInsensitive(immediate, "less"));
        }
        if (immediateLower.indexOf("cost") >= 0 && immediateLower.indexOf("less") >= 0
                && immediateLower.indexOf("exhausted this combat") >= 0) {
            c.costReductionPerExhaustCombat = Math.max(1, numberNearInsensitive(immediate, "less"));
        }
        if (immediateLower.indexOf("whenever you play an attack this turn") >= 0
                && immediateLower.indexOf("gain") >= 0 && immediateLower.indexOf("block") >= 0) {
            c.triggerBlockOnAttack = numberNearInsensitive(immediate, "block");
        }
        if (immediateLower.indexOf("whenever you play a card this turn") >= 0
                && immediateLower.indexOf("gain") >= 0 && immediateLower.indexOf("strength") >= 0) {
            c.triggerStrengthOnCard = numberNearInsensitive(immediate, "strength");
        }
        if (immediateLower.indexOf("whenever you play a card that costs") >= 0
                && immediateLower.indexOf("gain") >= 0 && immediateLower.indexOf("block") >= 0) {
            c.triggerBlockOnExpensiveCard = numberNearInsensitive(immediate, "block");
            c.triggerExpensiveCardCost = Math.max(2, numberNearInsensitive(immediate, "more"));
        }
        if (immediateLower.indexOf("whenever you apply vulnerable") >= 0
                && immediateLower.indexOf("draw") >= 0) {
            c.triggerDrawOnVulnerable = numberNearInsensitive(immediate, "draw");
        }
        if (immediateLower.indexOf("whenever a card is exhausted") >= 0
                && immediateLower.indexOf("draw") >= 0) {
            c.triggerDrawOnExhaust = numberNearInsensitive(immediate, "draw");
        }
        if (immediateLower.indexOf("whenever a card is exhausted") >= 0
                && immediateLower.indexOf("gain") >= 0 && immediateLower.indexOf("block") >= 0) {
            c.triggerBlockOnExhaust = numberNearInsensitive(immediate, "block");
        }
        if (immediateLower.indexOf("whenever an attack deals unblocked damage") >= 0
                && immediateLower.indexOf("poison") >= 0) {
            c.triggerPoisonOnAttack = numberNearInsensitive(immediate, "poison");
        }
        if (immediateLower.indexOf("whenever you gain block") >= 0
                && immediateLower.indexOf("deal") >= 0 && immediateLower.indexOf("damage") >= 0) {
            c.triggerDamageOnBlock = numberNearInsensitive(immediate, "damage");
        }
        if (immediateLower.indexOf("whenever you play a card") >= 0
                && immediateLower.indexOf("deal") >= 0 && immediateLower.indexOf("damage") >= 0) {
            c.triggerDamageOnCard = numberNearInsensitive(immediate, "damage");
        }
        if (immediateLower.indexOf("whenever you play a power") >= 0
                && immediateLower.indexOf("gain") >= 0 && immediateLower.indexOf("energy") >= 0) {
            c.triggerEnergyOnPower = numberNearInsensitive(immediate, "energy");
        }
        if (immediateLower.indexOf("trigger") >= 0 && immediateLower.indexOf("lightning") >= 0
                && immediateLower.indexOf("passive") >= 0) {
            c.triggerLightningPassiveCount = immediateLower.indexOf("twice") >= 0 ? 2 : 1;
        }
        if (immediateLower.indexOf("whenever you lose hp on your turn") >= 0
                && immediateLower.indexOf("gain") >= 0 && immediateLower.indexOf("strength") >= 0) {
            c.triggerStrengthOnLoseHp = numberNearInsensitive(immediate, "strength");
        }
        // Numeric extraction above intentionally scans the full immediate
        // sentence. For a power whose first clause is only a "Whenever ..."
        // trigger, those numbers are not immediate card effects (Rage's 3
        // Block is the canonical example). Preserve the trigger fields but
        // clear the accidentally inferred one-shot values.
        int wheneverAt = immediateLower.indexOf("whenever");
        if (wheneverAt == 0 || (wheneverAt > 0
                && stripCatalogMarkup(immediate.substring(0, wheneverAt)).trim().length() > 0
                && stripCatalogMarkup(immediate.substring(0, wheneverAt)).toLowerCase().indexOf("deal") < 0
                && stripCatalogMarkup(immediate.substring(0, wheneverAt)).toLowerCase().indexOf("gain") < 0
                && stripCatalogMarkup(immediate.substring(0, wheneverAt)).toLowerCase().indexOf("draw") < 0
                && stripCatalogMarkup(immediate.substring(0, wheneverAt)).toLowerCase().indexOf("apply") < 0)) {
            c.damage = 0;
            c.block = 0;
            c.vulnerableAmount = 0;
            c.weakAmount = 0;
            c.poisonAmount = 0;
            c.strengthAmount = 0;
            c.dexterityAmount = 0;
            c.drawAmount = 0;
            c.energyAmount = 0;
            c.healAmount = 0;
            c.maxHpAmount = 0;
            c.discardAmount = 0;
            c.upgradeAmount = 0;
            c.selfDamageAmount = 0;
            c.starGain = 0;
            c.doomAdd = 0;
            c.focusAmount = 0;
            c.minionAdd = 0;
            c.createCardCount = 0;
        }
        if (immediateLower.indexOf("damage equal to the enemy's doom") >= 0
                || immediateLower.indexOf("damage equal to the enemy's [gold]doom") >= 0) {
            c.damageEqualEnemyDoom = true;
            c.damage = 0;
        }
        if (immediateLower.indexOf("if this kills an enemy") >= 0 && immediateLower.indexOf("star") >= 0) {
            c.starsOnKill = numberAfterInsensitive(immediate, "star");
            c.starGain = 0;
        }
        if (immediateLower.indexOf("if this is the first card") >= 0
                || immediateLower.indexOf("if this is the first time this card") >= 0) {
            c.drawIfFirstCard = true;
            c.drawAmount = 0;
        }
        if (immediateLower.indexOf("lose strength") >= 0 || immediateLower.indexOf("reduce strength") >= 0
                || immediateLower.indexOf("lower strength") >= 0) c.strengthAmount = 0;
        if (immediateLower.indexOf("lose focus") >= 0 || immediateLower.indexOf("reduce focus") >= 0
                || immediateLower.indexOf("lower focus") >= 0) c.focusAmount = 0;

        if (nextAt >= 0) {
            c.nextTurnEnergy = numberNearInsensitive(next, "energy");
            c.nextTurnDraw = numberNearInsensitive(next, "draw");
            c.nextTurnBlock = numberNearInsensitive(next, "block");
            c.nextTurnStars = numberAfterInsensitive(next, "star");
            c.retainBlockNextTurn = plainLower.indexOf("block is not removed") >= 0;
            c.returnToHandNextTurn = plainLower.indexOf("return this to your hand") >= 0;
        }
        if (plainLower.indexOf("place this card") >= 0 && plainLower.indexOf("draw pile") >= 0) {
            c.returnToDrawTop = true;
        }
        if (plainLower.indexOf("retain your hand") >= 0) c.retainHandThisTurn = true;
        if (startAt >= 0) {
            String startLower = stripCatalogMarkup(start).toLowerCase();
            c.startTurnDraw = numberNearInsensitive(start, "draw");
            c.startTurnBlock = numberNearInsensitive(start, "block");
            c.startTurnDoom = numberNearInsensitive(start, "doom");
            c.startTurnPoison = numberNearInsensitive(start, "poison");
            c.startTurnVigor = numberNearInsensitive(start, "vigor");
            c.startTurnCreateCount = (startLower.indexOf("add") >= 0
                    && startLower.indexOf("hand") >= 0
                    && (startLower.indexOf("card") >= 0 || startLower.indexOf("random") >= 0))
                    ? Math.max(1, numberNearInsensitive(start, "card")) : 0;
            c.startTurnCreateType = startLower.indexOf("power") >= 0 ? Card.TYPE_POWER
                    : (startLower.indexOf("attack") >= 0 ? Card.TYPE_ATTACK : -1);
            c.startTurnCreateColorlessOnly = startLower.indexOf("colorless") >= 0;
            c.startTurnCreateUpgraded = startLower.indexOf("upgraded") >= 0;
            if (startLower.indexOf("add") >= 0 && startLower.indexOf("shiv") >= 0) {
                c.startTurnShivCount = Math.max(1, numberNearInsensitive(start, "shiv"));
            }
            if (startLower.indexOf("this card") >= 0 && startLower.indexOf("exhaust") >= 0
                    && startLower.indexOf("play") >= 0) c.startTurnPlayFromExhaust = true;
            c.startTurnDiscardCount = startLower.indexOf("exhaust") >= 0 ? Math.max(1, numberNearInsensitive(start, "exhaust")) : 0;
            if (startLower.indexOf("for each") >= 0 || startLower.indexOf("if ") >= 0) {
                // Conditional quantities require their own game-state query;
                // never silently convert them into unconditional rewards.
                c.startTurnBlock = 0;
            }
            if (startLower.indexOf("channel") >= 0) {
                if (startLower.indexOf("frost") >= 0) c.startTurnChannelOrb = 1;
                else if (startLower.indexOf("lightning") >= 0) c.startTurnChannelOrb = 2;
                else if (startLower.indexOf("dark") >= 0) c.startTurnChannelOrb = 3;
                else if (startLower.indexOf("plasma") >= 0) c.startTurnChannelOrb = 4;
                c.startTurnChannelCount = Math.max(1, numberNearInsensitive(start, "channel"));
            }
        }
        int endAt = lower.indexOf("at the end of your turn");
        if (endAt >= 0) {
            String end = text.substring(endAt);
            String endLower = stripCatalogMarkup(end).toLowerCase();
            if (endLower.indexOf("take") >= 0)
                c.endTurnDamage = numberNearInsensitive(end, "damage");
            else if (endLower.indexOf("lose") >= 0)
                c.endTurnDamage = numberNearInsensitive(end, "HP");
            c.endTurnGoldLoss = endLower.indexOf("gold") >= 0 ? numberNearInsensitive(end, "gold") : 0;
            c.endTurnWeak = endLower.indexOf("weak") >= 0 ? numberNearInsensitive(end, "weak") : 0;
            c.endTurnFrail = endLower.indexOf("frail") >= 0 ? numberNearInsensitive(end, "frail") : 0;
            c.endTurnPerCard = endLower.indexOf("for each card") >= 0;
            if (endLower.indexOf("in your hand") >= 0) c.unplayable = true;
            if (c.endTurnDamage > 0 || c.endTurnGoldLoss > 0 || c.endTurnWeak > 0 || c.endTurnFrail > 0) c.selfDamageAmount = 0;
            if (endLower.indexOf("this card") >= 0 && endLower.indexOf("exhaust") >= 0
                    && endLower.indexOf("play") >= 0) c.endTurnPlayFromExhaust = true;
        }
        int endCombatAt = lower.indexOf("at the end of combat");
        if (endCombatAt >= 0) {
            String endCombat = text.substring(endCombatAt);
            String endCombatLower = stripCatalogMarkup(endCombat).toLowerCase();
            if (endCombatLower.indexOf("gain") >= 0 && endCombatLower.indexOf("gold") >= 0) {
                c.endCombatGold = numberNearInsensitive(endCombat, "gold");
            }
        }
        // Only an instruction that exhausts this card (or explicitly exhausts
        // another card) marks the card as Exhaust.  A reference such as
        // "for each card exhausted this combat" is a cost/trigger condition,
        // not a property of the current card.
        c.exhaust = plainLower.startsWith("exhaust")
                || plainLower.indexOf(" exhaust.") >= 0
                || plainLower.indexOf(" exhaust this") >= 0
                || plainLower.indexOf(" exhaust a ") >= 0
                || plainLower.indexOf(" exhaust 1") >= 0;
        c.ethereal = lower.indexOf("ethereal") >= 0;
        c.retain = lower.indexOf("retain") >= 0;
        c.hitAll = lower.indexOf("all enemies") >= 0 || lower.indexOf("each enemy") >= 0
                || lower.indexOf("every enemy") >= 0 || lower.indexOf("all foes") >= 0;
        c.vulnerableAllAmount = c.hitAll ? c.vulnerableAmount : 0;
        c.weakAllAmount = c.hitAll ? c.weakAmount : 0;
        c.poisonAllAmount = c.hitAll ? c.poisonAmount : 0;
        c.upgradeHand = lower.indexOf("upgrade") >= 0 && lower.indexOf("hand") >= 0;
        c.upgradeDeck = lower.indexOf("upgrade") >= 0 && lower.indexOf("deck") >= 0;
        c.removeFromCombat = lower.indexOf("remove it from combat") >= 0 || lower.indexOf("remove from combat") >= 0;
        c.fromDiscard = plainLower.indexOf("from your discard pile") >= 0
                || plainLower.indexOf("from discard pile") >= 0;
        c.copyToDiscard = plainLower.indexOf("copy of this card") >= 0
                && plainLower.indexOf("discard pile") >= 0;
        if (plainLower.indexOf("copy of that card") >= 0
                && plainLower.indexOf("into your hand") >= 0) {
            c.copyHandCount = plainLower.indexOf("2 copies") >= 0 ? 2 : 1;
            c.copyHandType = -1;
            c.copyHandColorlessOnly = plainLower.indexOf("colorless") >= 0;
        }
        if (c.fromDiscard && plainLower.indexOf("into your hand") >= 0
                && c.drawAmount == 0) {
            c.drawAmount = cardCountNear(text, plainLower);
        }
        if (c.fromDiscard && plainLower.indexOf("all") >= 0
                && plainLower.indexOf("cards") >= 0) {
            c.fromDiscardAll = true;
            c.fromDiscardCost = (plainLower.indexOf("0 cards") >= 0
                    || plainLower.indexOf("all 0") >= 0) ? 0 : -1;
        }
        c.putDiscardOnDrawTop = plainLower.indexOf("discard pile") >= 0
                && plainLower.indexOf("on top of your draw pile") >= 0;
        c.putHandOnDrawTop = plainLower.indexOf("hand") >= 0
                && plainLower.indexOf("on top of your draw pile") >= 0
                && !c.putDiscardOnDrawTop;
        c.upgradeDiscard = plainLower.indexOf("upgrade") >= 0
                && plainLower.indexOf("discard pile") >= 0;
        if (c.upgradeDiscard && c.upgradeAmount <= 0) c.upgradeAmount = 1;
        if (plainLower.indexOf("add") >= 0 && plainLower.indexOf("discard pile") >= 0) {
            String generated = generatedCardId(plainLower);
            if (generated != null && !c.copyToDiscard) {
                c.addToDiscardCardId = generated;
                c.addToDiscardCount = Math.max(1, generatedCount(text, plainLower));
                if (c.addToDiscardCount == 0) c.addToDiscardCount = 1;
            }
        }
        if (plainLower.indexOf("add") >= 0 && plainLower.indexOf("draw pile") >= 0) {
            String generated = generatedCardId(plainLower);
            if (generated != null) {
                c.addToDrawCardId = generated;
                c.addToDrawCount = Math.max(1, generatedCount(text, plainLower));
                if (c.addToDrawCount == 0) c.addToDrawCount = 1;
            }
        }
        if (plainLower.indexOf("add") >= 0 && plainLower.indexOf("hand") >= 0) {
            String generated = generatedCardId(plainLower);
            if (generated != null) {
                c.addToHandCardId = generated;
                c.addToHandCount = Math.max(1, generatedCount(text, plainLower));
                if (c.addToHandCount == 0) c.addToHandCount = 1;
            }
        }
        if (plainLower.indexOf("add") >= 0 && plainLower.indexOf("hand") >= 0
                && plainLower.indexOf("random") >= 0
                && c.addToHandCardId == null) {
            c.createCardCount = creationCountNear(text, plainLower);
            c.createCardType = plainLower.indexOf("attack") >= 0 ? Card.TYPE_ATTACK
                    : (plainLower.indexOf("skill") >= 0 ? Card.TYPE_SKILL
                    : (plainLower.indexOf("power") >= 0 ? Card.TYPE_POWER : -1));
            c.createCardColorlessOnly = plainLower.indexOf("colorless") >= 0;
            c.createCardUpgraded = plainLower.indexOf("upgraded") >= 0;
            c.createCardCostZero = plainLower.indexOf("free to play") >= 0
                    || plainLower.indexOf("cost 0") >= 0
                    || plainLower.indexOf("0 cards") >= 0
                    || plainLower.indexOf("0{energy") >= 0;
        }
        if (plainLower.indexOf("add") >= 0 && plainLower.indexOf("draw pile") >= 0
                && plainLower.indexOf("random") >= 0 && c.addToDrawCardId == null) {
            c.createCardCount = creationCountNear(text, plainLower);
            c.createCardType = plainLower.indexOf("attack") >= 0 ? Card.TYPE_ATTACK
                    : (plainLower.indexOf("skill") >= 0 ? Card.TYPE_SKILL
                    : (plainLower.indexOf("power") >= 0 ? Card.TYPE_POWER : -1));
            c.createCardToDrawPile = true;
            c.createCardCostZero = plainLower.indexOf("free to play") >= 0
                    || plainLower.indexOf("cost 0") >= 0
                    || plainLower.indexOf("0 cards") >= 0
                    || plainLower.indexOf("0{energy") >= 0;
        }
        if (plainLower.indexOf("play") >= 0
                && (plainLower.indexOf("from your draw pile") >= 0
                    || plainLower.indexOf("of your draw pile") >= 0)) {
            c.playFromDrawCount = plainLower.indexOf("attack") >= 0
                    ? attackCountNear(text, plainLower)
                    : cardCountNear(text, plainLower);
            c.playFromDrawX = c.catalogCostX && plainLower.indexOf("top x") >= 0;
            c.playFromDrawRandom = plainLower.indexOf("random") >= 0;
            c.playFromDrawAttackOnly = plainLower.indexOf("attack") >= 0;
            c.playFromDrawExhaust = plainLower.indexOf("exhaust it") >= 0;
        }
        if (plainLower.indexOf("play") >= 0 && plainLower.indexOf("from your discard pile") >= 0) {
            c.playFromDiscardCount = plainLower.indexOf("attack") >= 0
                    ? attackCountNear(text, plainLower)
                    : cardCountNear(text, plainLower);
            c.playFromDiscardRandom = plainLower.indexOf("random") >= 0;
            c.playFromDiscardAttackOnly = plainLower.indexOf("attack") >= 0;
        }
        c.startTurnEnergy = startAt >= 0 && start.toLowerCase().indexOf("energy") >= 0;
        c.startTurnForge = startAt >= 0 && start.toLowerCase().indexOf("forge") >= 0;
        if (c.startTurnForge) {
            c.forgeAmount = numberAfterInsensitive(start, "forge");
            if (c.forgeAmount <= 0) c.forgeAmount = numberNearInsensitive(start, "forge");
        }
        c.startTurnDiscardAttack = startAt >= 0 && start.toLowerCase().indexOf("attack from your discard pile") >= 0;
        if (immediateLower.indexOf("add") >= 0 && immediateLower.indexOf("card") >= 0
                && immediateLower.indexOf("hand") >= 0 && !c.copyToDiscard
                && immediateLower.indexOf("copy of this card") < 0
                && immediateLower.indexOf("copy of that card") < 0
                && immediateLower.indexOf("random") < 0) {
            c.createCardCount = numberNearInsensitive(immediate, "card");
            if (c.createCardCount == 0) c.createCardCount = 1;
            if (immediateLower.indexOf("attack") >= 0) c.createCardType = Card.TYPE_ATTACK;
            else if (immediateLower.indexOf("skill") >= 0) c.createCardType = Card.TYPE_SKILL;
            else if (immediateLower.indexOf("power") >= 0) c.createCardType = Card.TYPE_POWER;
        }
        c.randomTarget = lower.indexOf("random") >= 0;
        c.costZero = lower.indexOf("free") >= 0 || lower.indexOf("cost 0") >= 0 || lower.indexOf("costs 0") >= 0;
        c.unplayable = c.unplayable || lower.indexOf("unplayable") >= 0 || lower.indexOf("cannot be played") >= 0;
        c.sovereignBladeToken = "sovereign-blade-token".equals(c.catalogId);
        c.summonSovereignBlade = lower.indexOf("sovereign blade") >= 0
                && (lower.indexOf("put") >= 0 || lower.indexOf("add") >= 0)
                && lower.indexOf("hand") >= 0;
        c.sovereignBladeAllEnemies = lower.indexOf("sovereign blade") >= 0
                && lower.indexOf("all enemies") >= 0;
        c.sovereignBladeDoubleDamage = lower.indexOf("sovereign blade") >= 0
                && lower.indexOf("double damage") >= 0;
        if (lower.indexOf("sovereign blade") >= 0 && lower.indexOf("block") >= 0)
            c.sovereignBladeBlock = numberNearInsensitive(text, "block");
        if (lower.indexOf("sovereign blade") >= 0 && lower.indexOf("replay") >= 0)
            c.sovereignBladeReplay = numberNearInsensitive(text, "replay");
        if (immediateLower.indexOf("frost orb") >= 0 || (immediateLower.indexOf("channel") >= 0 && immediateLower.indexOf("frost") >= 0)) c.channelOrb = 1;
        else if (immediateLower.indexOf("lightning orb") >= 0 || (immediateLower.indexOf("channel") >= 0 && immediateLower.indexOf("lightning") >= 0)) c.channelOrb = 2;
        else if (immediateLower.indexOf("dark orb") >= 0 || (immediateLower.indexOf("channel") >= 0 && immediateLower.indexOf("dark") >= 0)) c.channelOrb = 3;
        else if (immediateLower.indexOf("plasma orb") >= 0 || (immediateLower.indexOf("channel") >= 0 && immediateLower.indexOf("plasma") >= 0)) c.channelOrb = 4;
        if (immediateLower.indexOf("summon") >= 0) {
            c.minionAdd = numberNearInsensitive(immediate, "summon");
            if (c.minionAdd == 0) c.minionAdd = 1;
        }
        // Strip catalog markup first: tags around Block break the raw phrase.
        c.bodySlam = plainLower.indexOf("damage equal to your block") >= 0;
        c.doubleBlock = lower.indexOf("double your block") >= 0;
        c.drawAll = lower.indexOf("draw your entire") >= 0 || lower.indexOf("draw all") >= 0;
        c.doubleStrength = lower.indexOf("double your strength") >= 0 || lower.indexOf("double strength") >= 0;
        c.lifesteal = lower.indexOf("heal") >= 0 && (lower.indexOf("damage dealt") >= 0 || lower.indexOf("unblocked") >= 0);
        c.barricade = lower.indexOf("block is not removed") >= 0;
        if (lower.indexOf("another player") >= 0) c.unplayable = true;
        if ((lower.indexOf("reduce") >= 0 || lower.indexOf("lose") >= 0) && lower.indexOf("strength") >= 0)
            c.enemyStrengthLoss = numberNearInsensitive(text, "strength");
        if ((lower.indexOf("reduce") >= 0 || lower.indexOf("lose") >= 0) && lower.indexOf("focus") >= 0)
            c.enemyFocusLoss = numberNearInsensitive(text, "focus");
        if (lower.indexOf("add") >= 0 && lower.indexOf("shiv") >= 0) c.shivCount = numberNearInsensitive(text, "shiv");
        if (lower.indexOf("twice") >= 0) c.hits = 2;
        else if (lower.indexOf("three times") >= 0) c.hits = 3;
        else if (lower.indexOf("four times") >= 0) c.hits = 4;
        else if (lower.indexOf("times") >= 0) {
            int repeat = numberNearInsensitive(text, "times");
            if (repeat > 1 && repeat < 10) c.hits = repeat;
        }
        c.xRepeat = (c.catalogCostX || c.catalogCostStarX) && lower.indexOf("times") >= 0;
        c.xChannel = c.catalogCostX && lower.indexOf("channel") >= 0;
        c.channelPerEnemy = lower.indexOf("channel") >= 0 && lower.indexOf("each enemy") >= 0;
        // Orb actions are separate from Channel: they remove an orb and
        // resolve its passive, so keeping them explicit avoids treating an
        // Evoke card as a harmless text-only card.
        int evokeRepeats = 1;
        if (lower.indexOf("twice") >= 0) evokeRepeats = 2;
        else if (lower.indexOf("three times") >= 0) evokeRepeats = 3;
        else if (lower.indexOf("four times") >= 0) evokeRepeats = 4;
        else if (plainLower.indexOf("2 times") >= 0) evokeRepeats = 2;
        else if (plainLower.indexOf("3 times") >= 0) evokeRepeats = 3;
        else if (plainLower.indexOf("4 times") >= 0) evokeRepeats = 4;
        if (plainLower.indexOf("evoke all") >= 0 && plainLower.indexOf("orb") >= 0)
            c.evokeAllCount = evokeRepeats;
        if (plainLower.indexOf("evoke your rightmost orb") >= 0) {
            c.evokeRightmostCount = evokeRepeats;
            c.evokeRightmostX = c.catalogCostX && plainLower.indexOf("x times") >= 0;
        }
        c.evokeLeftmostAtEndTurn = plainLower.indexOf("at the end of your turn") >= 0
                && plainLower.indexOf("evoke") >= 0 && plainLower.indexOf("leftmost orb") >= 0;
        if (plainLower.indexOf("whenever you evoke lightning") >= 0
                && plainLower.indexOf("deal") >= 0 && plainLower.indexOf("damage") >= 0)
            c.triggerDamageOnEvokeLightning = numberNearInsensitive(plainLower, "damage");

        if (plainLower.indexOf("transform") >= 0) {
            c.transformCardId = transformTargetId(plainLower);
            boolean startTransform = plainLower.indexOf("at the start of your turn") >= 0;
            if (plainLower.indexOf("in your hand") >= 0) {
                if (plainLower.indexOf("any number") >= 0) c.transformAllHand = true;
                int count = numberNearInsensitive(text, "card");
                if (count <= 0) count = 1;
                if (startTransform) c.startTurnTransformHandCount = count;
                else c.transformHandCount = count;
            } else if (plainLower.indexOf("draw pile") >= 0) {
                c.transformDrawCount = Math.max(1, numberNearInsensitive(text, "card"));
            }
            c.transformTargetUpgraded = plainLower.indexOf("minion strike+") >= 0
                    || plainLower.indexOf("minion dive bombs+") >= 0
                    || plainLower.indexOf("minion sacrifice+") >= 0;
        }
        if (c.catalogCostX && c.type == Card.TYPE_ATTACK && c.damage == 0) c.damage = 1;
    }

    private static String transformTargetId(String lower) {
        if (lower.indexOf("minion strike") >= 0) return "minion-strike-token";
        if (lower.indexOf("minion dive bomb") >= 0) return "minion-dive-bomb-token";
        if (lower.indexOf("minion sacrifice") >= 0) return "minion-sacrifice-token";
        if (lower.indexOf("abundance") >= 0) return "abundance-event";
        return null;
    }

    private static String generatedCardId(String lower) {
        if (lower.indexOf("dazed") >= 0) return "dazed-status";
        if (lower.indexOf("wound") >= 0) return "wound-status";
        if (lower.indexOf("burn") >= 0) return "burn-status";
        if (lower.indexOf("void") >= 0) return "void-status";
        if (lower.indexOf("slimed") >= 0) return "slimed-status";
        if (lower.indexOf("soul") >= 0) return "soul-token";
        return null;
    }

    private static int generatedCount(String text, String lower) {
        if (lower.indexOf("dazed") >= 0) return lower.indexOf("a dazed") >= 0 ? 1 : numberNearInsensitive(text, "Dazed");
        if (lower.indexOf("wound") >= 0) return lower.indexOf("a wound") >= 0 ? 1 : numberNearInsensitive(text, "Wound");
        if (lower.indexOf("burn") >= 0) return lower.indexOf("a burn") >= 0 ? 1 : numberNearInsensitive(text, "Burn");
        if (lower.indexOf("void") >= 0) return lower.indexOf("a void") >= 0 ? 1 : numberNearInsensitive(text, "Void");
        if (lower.indexOf("slimed") >= 0) return lower.indexOf("a slimed") >= 0 ? 1 : numberNearInsensitive(text, "Slimed");
        if (lower.indexOf("soul") >= 0) return lower.indexOf("a soul") >= 0 ? 1 : numberNearInsensitive(text, "Soul");
        return 0;
    }

    private static int cardCountNear(String text, String lower) {
        if (lower.indexOf("a card") >= 0) return 1;
        int count = numberNearInsensitive(text, "card");
        return count > 0 ? count : 1;
    }

    private static int attackCountNear(String text, String lower) {
        if (lower.indexOf("a random attack") >= 0 || lower.indexOf("an attack") >= 0)
            return 1;
        int count = numberNearInsensitive(text, "attack");
        return count > 0 ? count : 1;
    }

    private static int creationCountNear(String text, String lower) {
        if (lower.indexOf("of 3 random") >= 0 || lower.indexOf("of three random") >= 0)
            return 1;
        if (lower.indexOf("a random") >= 0 || lower.indexOf("an random") >= 0)
            return 1;
        int randomCount = numberNearInsensitive(text, "random");
        if (randomCount > 0) return randomCount;
        if (lower.indexOf("attack") >= 0) return attackCountNear(text, lower);
        return cardCountNear(text, lower);
    }

    /**
     * A small locale repair table for cards whose zh payload contains broken
     * glyphs and therefore cannot be parsed from text. These are all keyed by
     * the site's stable card id; the table only fills missing semantics and
     * does not replace the scraped catalog.
     */
    private static void applyKnownCardOverride(Card c) {
        String id = c.catalogId;
        if ("apparition-event".equals(id)) {
            knownText(c, "Gain 1 Intangible. Ethereal. Exhaust.",
                    "Gain 1 Intangible. Exhaust.");
            c.exhaust = true;
            c.ethereal = true;
            c.exactUpgrade = true;
            c.upgradeRemoveEthereal = true;
            return;
        }
        if ("scare-silent".equals(id)) {
            knownText(c, "Apply 1 Weak to ALL enemies. Exhaust.",
                    "Apply 1 Weak to ALL enemies.");
            c.weakAmount = 1;
            c.hitAll = true;
            c.weakAllAmount = 1;
            c.exhaust = true;
            c.exactUpgrade = true;
            c.upgradeRemoveExhaust = true;
            return;
        }
        if ("soot-status".equals(id)) {
            knownText(c, "Unplayable.", "Unplayable.");
            c.unplayable = true;
            return;
        }
        if ("calamity-colorless".equals(id)) {
            knownText(c, "Whenever you play an Attack, add a random Attack into your Hand.",
                    "Whenever you play an Attack, add a random Attack into your Hand.");
            c.triggerCreateAttackOnAttack = 1;
            return;
        }
        if ("eternal-armor-colorless".equals(id)) {
            knownText(c, "Gain 9 Plating.", "Gain 12 Plating.");
            c.platingAmount = 9;
            c.upgradePlating = 12;
            c.exactUpgrade = true;
            return;
        }
        if ("juggling-ironclad".equals(id)) {
            knownText(c, "Add a copy of the third Attack you play each turn into your Hand. Innate.",
                    "Add a copy of the third Attack you play each turn into your Hand.");
            c.copyThirdAttackOnThirdAttack = true;
            c.innate = true;
            c.exactUpgrade = true;
            return;
        }
        if ("storm-defect".equals(id)) {
            knownText(c, "Whenever you play a Power, Channel 1 Lightning.",
                    "Whenever you play a Power, Channel 2 Lightning.");
            c.triggerLightningOnPower = 1;
            c.upgradeTriggerLightningOnPower = 2;
            c.exactUpgrade = true;
            return;
        }
        if ("up-my-sleeve-silent".equals(id)) {
            knownText(c, "Add 3 Shivs into your Hand. Reduce this card's cost by 1.",
                    "Add 4 Shivs into your Hand. Reduce this card's cost by 1.");
            c.shivCount = 3;
            return;
        }
        if ("shiny-strike-colorless".equals(id)) c.name = "闪亮打击";
        if ("accuracy-silent".equals(id)) {
            knownText(c, "Shivs deal 4 additional damage.", "Shivs deal 6 additional damage.");
            c.shivDamageBonus = 4;
            c.exactUpgrade = true;
            c.upgradeShivDamageBonus = 6;
            return;
        }
        if ("defragment-defect".equals(id)) {
            knownText(c, "Gain 1 Focus.", "Gain 2 Focus.");
            c.focusAmount = 1;
            c.exactUpgrade = true;
            c.upgradeFocus = 2;
            return;
        }
        if ("armaments-ironclad".equals(id)) { knownText(c, "Gain 5 Block. Upgrade a card in your Hand.", "Gain 5 Block. Upgrade ALL cards in your Hand."); c.block = 5; c.upgradeAmount = 1; c.upgradeHand = true; return; }
        if ("automation-colorless".equals(id)) { knownText(c, "Whenever you draw 10 cards, gain 1 Energy.", "Whenever you draw 10 cards, gain 1 Energy."); c.drawEnergyThreshold = 10; c.drawEnergyAmount = 1; return; }
        if ("ball-lightning-defect".equals(id)) { knownText(c, "Deal 7 damage. Channel 1 Lightning.", "Deal 10 damage. Channel 1 Lightning."); c.damage = 7; c.channelOrb = 2; return; }
        if ("blade-of-ink-silent".equals(id)) {
            knownText(c, "Add 2 Inky Shivs into your Hand.", "Add 3 Inky Shivs into your Hand.");
            c.shivCount = 2;
            c.shivEnchantmentId = Enchantment.INKY;
            c.exactUpgrade = true;
            return;
        }
        if ("blade-symphony-silent".equals(id)) {
            knownText(c, "Add 2 Shivs to ALL player's Hands.", "Add 2 Shivs to ALL player's Hands.");
            c.shivCount = 2;
            return;
        }
        if ("bombardment-the-regent".equals(id)) { knownText(c, "Deal 18 damage. At the start of your turn, if this card is in your Exhaust Pile, play it.", "Deal 24 damage. At the start of your turn, if this card is in your Exhaust Pile, play it."); c.damage = 18; c.exactUpgrade = true; c.upgradeDamage = 24; return; }
        if ("bouncing-flask-silent".equals(id)) { knownText(c, "Apply 3 Poison 3 times.", "Apply 3 Poison 4 times."); c.poisonAmount = 3; c.hits = 3; c.exactUpgrade = true; c.upgradePoison = 3; c.upgradeHits = 4; return; }
        if ("breakthrough-ironclad".equals(id)) { knownText(c, "Lose 1 HP. Deal 9 damage to ALL enemies.", "Lose 1 HP. Deal 13 damage to ALL enemies."); c.selfDamageAmount = 1; c.damage = 9; c.hitAll = true; c.exactUpgrade = true; c.upgradeDamage = 13; return; }
        if ("fan-of-knives-silent".equals(id)) {
            knownText(c, "Shivs now hit ALL enemies. Add 4 Shivs into your Hand.", "Shivs now hit ALL enemies. Add 5 Shivs into your Hand.");
            c.shivCount = 4;
            c.grantsShivHitAll = true;
            return;
        }
        if ("hand-trick-silent".equals(id)) {
            knownText(c, "Gain 7 Block. Add Sly to a Skill in your Hand this turn.",
                    "Gain 10 Block. Add Sly to a Skill in your Hand this turn.");
            c.block = 7;
            c.upgradeBlock = 10;
            c.grantSlyToSkill = true;
            return;
        }
        if ("master-planner-silent".equals(id)) {
            knownText(c, "When you play a Skill, it gains Sly.",
                    "When you play a Skill, it gains Sly.");
            c.makeSkillsSly = true;
            return;
        }
        if ("begone-the-regent".equals(id)) {
            knownText(c, "Choose a card in your Hand to Transform into Minion Strike.",
                    "Choose a card in your Hand to Transform into Minion Strike+.");
            c.transformHandCount = 1;
            c.transformCardId = "minion-strike-token";
            c.exactUpgrade = true;
            c.transformTargetUpgraded = true;
            return;
        }
        if ("burst-silent".equals(id)) {
            knownText(c, "This turn, your next Skill is played an extra time.",
                    "This turn, your next Skill is played an extra time.");
            c.repeatNextType = Card.TYPE_SKILL;
            return;
        }
        if ("echo-form-defect".equals(id)) {
            knownText(c, "Ethereal. The first card you play each turn is played an extra time.",
                    "Ethereal. The first card you play each turn is played an extra time.");
            c.ethereal = true;
            c.repeatFirstCardEachTurn = true;
            return;
        }
        if ("one-two-punch-ironclad".equals(id)) {
            knownText(c, "This turn, your next Attack is played an extra time.",
                    "This turn, your next Attack is played an extra time.");
            c.repeatNextType = Card.TYPE_ATTACK;
            return;
        }
        if ("royalties-the-regent".equals(id)) {
            knownText(c, "At the end of combat, gain 30 Gold.",
                    "At the end of combat, gain 40 Gold.");
            c.endCombatGold = 30;
            c.exactUpgrade = true;
            c.upgradeEndCombatGold = 40;
            return;
        }
        if ("stone-armor-ironclad".equals(id)) {
            knownText(c, "Gain 4 Plating.", "Gain 6 Plating.");
            c.platingAmount = 4;
            c.exactUpgrade = true;
            c.upgradePlating = 6;
            return;
        }
        if ("summon-forth-the-regent".equals(id)) {
            knownText(c, "Put Sovereign Blade into your Hand from anywhere. Forge 8.",
                    "Put Sovereign Blade into your Hand from anywhere. Forge 11.");
            c.summonSovereignBlade = true;
            c.forgeAmount = 8;
            c.exactUpgrade = true;
            c.upgradeForgeAmount = 11;
            return;
        }
        if ("sword-sage-the-regent".equals(id)) {
            knownText(c, "Sovereign Blade gains Replay 1.",
                    "Sovereign Blade gains Replay 1.");
            c.sovereignBladeReplay = 1;
            return;
        }
        if ("tempest-defect".equals(id)) {
            knownText(c, "Channel X Lightning.", "Channel X+1 Lightning.");
            c.channelOrb = 2;
            c.xChannel = true;
            c.exactUpgrade = true;
            c.upgradeXChannelBonus = 1;
            return;
        }
        if ("terraforming-the-regent".equals(id)) {
            knownText(c, "Gain 7 Vigor.", "Gain 10 Vigor.");
            c.vigorAmount = 7;
            c.exactUpgrade = true;
            c.upgradeVigor = 10;
            return;
        }
        if ("the-smith-the-regent".equals(id)) {
            knownText(c, "Forge 30.", "Forge 40.");
            c.forgeAmount = 30;
            c.exactUpgrade = true;
            c.upgradeForgeAmount = 40;
            return;
        }
        if ("zap-defect".equals(id)) {
            knownText(c, "Channel 1 Lightning.", "Channel 1 Lightning.");
            c.channelOrb = 2;
            return;
        }
        if ("cacophony-necrobinder".equals(id)) {
            knownText(c, "Every 33 cards drawn by ALL players, deal 66 damage to a random enemy.",
                    "Every 33 cards drawn by ALL players, deal 99 damage to a random enemy.");
            c.triggerDamageOnDrawThreshold = 33;
            c.triggerDamageOnDrawAmount = 66;
            c.exactUpgrade = true;
            c.upgradeTriggerDamageOnDrawAmount = 99;
            return;
        }
        if ("forbidden-grimoire-necrobinder".equals(id)) {
            knownText(c, "At the end of combat, you may remove a card from your Deck. Eternal.",
                    "At the end of combat, you may remove a card from your Deck. Eternal.");
            c.endCombatRemoveCard = true;
            c.eternal = true;
            c.upgradeCost = 1;
            c.exactUpgrade = true;
            return;
        }
        if ("glimpse-beyond-necrobinder".equals(id)) {
            knownText(c, "ALL players add 3 Souls into their Draw Pile. Exhaust.",
                    "ALL players add 4 Souls into their Draw Pile. Exhaust.");
            c.addToDrawCardId = "soul-token";
            c.addToDrawCount = 3;
            c.exhaust = true;
            c.exactUpgrade = true;
            c.upgradeCreateCardCount = 4;
            return;
        }
        if ("hammer-time-the-regent".equals(id)) {
            knownText(c, "Whenever you Forge, all allies Forge as well.",
                    "Whenever you Forge, all allies Forge as well.");
            c.forgeAllies = true;
            c.upgradeCost = 1;
            c.exactUpgrade = true;
            return;
        }
        if ("hibernate-defect".equals(id)) {
            knownText(c, "Channel 2 Frost. This turn, your Frost grants ALL allies Block.",
                    "Channel 3 Frost. This turn, your Frost grants ALL allies Block.");
            c.channelOrb = 1;
            c.channelCount = 2;
            c.exactUpgrade = true;
            c.upgradeChannelCount = 3;
            return;
        }
        if ("sacrifice-necrobinder".equals(id)) {
            knownText(c, "Retain. If Osty is alive, he dies and you gain Block equal to triple his Max HP.",
                    "Retain. If Osty is alive, he dies and you gain Block equal to triple his Max HP.");
            c.retain = true;
            c.sacrificeMinion = true;
            c.upgradeCost = 0;
            c.exactUpgrade = true;
            return;
        }
        if ("sleight-of-flesh-necrobinder".equals(id)) {
            knownText(c, "Whenever you apply a debuff to an enemy, they take 9 damage.",
                    "Whenever you apply a debuff to an enemy, they take 13 damage.");
            c.triggerDamageOnDebuff = 9;
            c.exactUpgrade = true;
            c.upgradeTriggerDamageOnDebuff = 13;
            return;
        }
        if ("smokestack-defect".equals(id)) {
            knownText(c, "Whenever you create a Status, deal 5 damage to ALL enemies.",
                    "Whenever you create a Status, deal 7 damage to ALL enemies.");
            c.triggerDamageOnStatus = 5;
            c.exactUpgrade = true;
            c.upgradeTriggerDamageOnStatus = 7;
            return;
        }
        if ("stratagem-colorless".equals(id)) {
            knownText(c, "Whenever you shuffle your Draw Pile, choose a card from it to put into your Hand.",
                    "Whenever you shuffle your Draw Pile, choose a card from it to put into your Hand.");
            c.drawOnShuffle = 1;
            return;
        }
        if ("tracking-silent".equals(id)) {
            knownText(c, "Whenever you draw a card containing Strike, it is played against a random enemy.",
                    "Whenever you draw a card containing Strike, it is played against a random enemy.");
            c.playStrikeOnDraw = true;
            return;
        }
        if ("tutor-the-regent".equals(id)) {
            knownText(c, "Another player chooses a card in their Draw Pile to add to their Hand.",
                    "Another player chooses a card in their Draw Pile to add to their Hand.");
            c.upgradeCost = 0;
            c.exactUpgrade = true;
            return;
        }
        if ("stampede-ironclad".equals(id)) {
            knownText(c, "At the end of your turn, 1 random Attack in your Hand is played against a random enemy.",
                    "At the end of your turn, 1 random Attack in your Hand is played against a random enemy.");
            c.endTurnPlayRandomAttackCount = 1;
            c.upgradeCost = 1;
            c.exactUpgrade = true;
            c.unplayable = false;
            return;
        }
        if ("flash-of-steel-colorless".equals(id)) {
            knownText(c, "Deal 5 damage. Draw 1 card.", "Deal 8 damage. Draw 1 card.");
            c.damage = 5;
            c.drawAmount = 1;
            c.exactUpgrade = true;
            c.upgradeDamage = 8;
            return;
        }
        if ("ftl-defect".equals(id)) {
            knownText(c, "Deal 5 damage. If this is the first card you play this turn, draw 1.",
                    "Deal 6 damage. If this is the first card you play this turn, draw 1.");
            c.damage = 5;
            c.drawAmount = 1;
            c.drawIfFirstCard = true;
            c.exactUpgrade = true;
            c.upgradeDamage = 6;
            return;
        }
        if ("chill-defect".equals(id)) { knownText(c, "For each enemy, Channel 1 Frost.", "For each enemy, Channel 1 Frost."); c.channelOrb = 1; c.channelPerEnemy = true; return; }
        if ("haze-silent".equals(id)) {
            knownText(c, "Apply 4 Poison and 1 Weak to ALL enemies.",
                    "Apply 6 Poison and 2 Weak to ALL enemies.");
            c.hitAll = true;
            c.poisonAmount = 4;
            c.weakAmount = 1;
            c.poisonAllAmount = 4;
            c.weakAllAmount = 1;
            c.exactUpgrade = true;
            c.upgradePoison = 6;
            c.upgradeWeak = 2;
            return;
        }
        if ("darkness-defect".equals(id)) { knownText(c, "Generate 1 Dark Orb. Trigger all Dark Orb passives.", "Generate 1 Dark Orb. Trigger all Dark Orb passives twice."); c.channelOrb = 3; c.triggerDarkPassiveCount = 1; c.exactUpgrade = true; c.upgradeTriggerDarkPassiveCount = 2; return; }
        if ("dark-shackles-colorless".equals(id)) { knownText(c, "An enemy loses all Strength this turn.", "An enemy loses 6 Strength this turn."); c.enemyStrengthLoss = 99; return; }
        if ("deaths-door-necrobinder".equals(id)) { knownText(c, "Gain 6 Block. If you applied Blight this turn, gain 2 additional Block.", "Gain 7 Block. If you applied Blight this turn, gain 2 additional Block."); c.block = 6; c.bonusBlockIfDoomApplied = 2; c.exactUpgrade = true; c.upgradeBlock = 7; c.upgradeBonusBlockIfDoomApplied = 2; return; }
        if ("dredge-necrobinder".equals(id)) { knownText(c, "Draw 3 cards from your Discard Pile.", "Draw 3 cards from your Discard Pile."); c.drawAmount = 3; return; }
        if ("dual-wield-event".equals(id)) { knownText(c, "Choose an Attack or Power card. Add a copy of that card into your Hand.", "Choose an Attack or Power card. Add 2 copies of that card into your Hand."); c.copyHandCount = 1; c.copyHandType = -1; c.upgradeCopyHandCount = 2; return; }
        if ("entrench-event".equals(id)) { knownText(c, "Double your Block.", "Double your Block."); c.doubleBlock = true; return; }
        if ("fade-silent".equals(id)) { knownText(c, "Retain.", "Retain."); c.retain = true; return; }
        if ("flash-of-steel-colorless".equals(id)) { knownText(c, "Deal 5 damage. Draw 1 card.", "Deal 8 damage. Draw 1 card."); c.damage = 5; c.drawAmount = 1; return; }
        if ("ftl-defect".equals(id)) { knownText(c, "Deal 5 damage. If this is the first card you play this turn, draw 1.", "Deal 6 damage. If this is the first card you play this turn, draw 1."); c.damage = 5; c.drawAmount = 1; return; }
        if ("howl-from-beyond-ironclad".equals(id)) { knownText(c, "Deal 18 damage to ALL enemies. At the end of your turn, if this card is in your Exhaust Pile, play it.", "Deal 24 damage to ALL enemies. At the end of your turn, if this card is in your Exhaust Pile, play it."); c.damage = 18; c.hitAll = true; c.exactUpgrade = true; c.upgradeDamage = 24; return; }
        if ("intercept-colorless".equals(id)) { knownText(c, "Gain 9 Block. Redirect attacks from another player to you this turn.", "Gain 13 Block. Redirect attacks from another player to you this turn."); c.block = 9; c.exactUpgrade = true; c.upgradeBlock = 13; return; }
        if ("kingly-punch-the-regent".equals(id)) { knownText(c, "Deal 8 damage. Whenever you draw this card, its damage increases this combat.", "Deal 10 damage. Whenever you draw this card, its damage increases by 2 this combat."); c.damage = 8; c.damagePerDraw = 1; c.exactUpgrade = true; c.upgradeDamage = 10; c.upgradeDamagePerDraw = 2; return; }
        if ("loop-defect".equals(id)) { knownText(c, "At the start of your turn, trigger the passive ability of your rightmost Orb.", "At the start of your turn, trigger it twice."); return; }
        if ("midnight-ironclad".equals(id)) { knownText(c, "Deal 60 damage. For each card exhausted this combat, this card costs 1 less.", "Deal 72 damage. For each card exhausted this combat, this card costs 1 less."); c.damage = 60; c.exactUpgrade = true; c.upgradeDamage = 72; return; }
        if ("murder-silent".equals(id)) { knownText(c, "Deal 1 damage. For each card you draw this combat, this card deals 1 additional damage.", "Deal 1 damage. For each card you draw this combat, this card deals 1 additional damage."); c.damage = 1; c.damagePerDraw = 1; c.exactUpgrade = true; c.upgradeDamage = 1; c.upgradeDamagePerDraw = 1; return; }
        if ("neutron-aegis-the-regent".equals(id)) { knownText(c, "Gain 8 Plating.", "Gain 11 Plating."); c.platingAmount = 8; c.exactUpgrade = true; c.upgradePlating = 11; return; }
        if ("peck-event".equals(id)) { knownText(c, "Deal 2 damage 3 times.", "Deal 2 damage 4 times."); c.damage = 2; c.hits = 3; c.exactUpgrade = true; c.upgradeDamage = 2; c.upgradeHits = 4; return; }
        if ("production-colorless".equals(id)) { knownText(c, "Gain 2 Energy.", "Gain 2 Energy."); c.energyAmount = 2; return; }
        if ("protector-necrobinder".equals(id)) { knownText(c, "Osty deals 10 damage. Additionally, deal damage equal to Osty's max HP.", "Osty deals 15 damage. Additionally, deal damage equal to Osty's max HP."); c.damage = 10; c.block = 0; c.damageEqualMinionMaxHp = true; c.exactUpgrade = true; c.upgradeDamage = 15; return; }
        if ("pull-aggro-necrobinder".equals(id)) { knownText(c, "Summon 4. Gain 7 Block.", "Summon 5. Gain 9 Block."); c.minionAdd = 4; c.block = 7; c.exactUpgrade = true; c.upgradeBlock = 9; return; }
        if ("reboot-defect".equals(id)) { knownText(c, "Shuffle your hand into your Draw Pile. Draw 4 cards.", "Shuffle your hand into your Draw Pile. Draw 6 cards."); c.shuffleHandIntoDraw = true; c.drawAmount = 4; return; }
        if ("scrawl-colorless".equals(id)) { knownText(c, "Draw your entire Draw Pile.", "Draw your entire Draw Pile."); c.drawAll = true; return; }
        if ("shining-strike-the-regent".equals(id)) { knownText(c, "Deal 8 damage. Gain 2 Stars. Place this card on top of your Draw Pile.", "Deal 11 damage. Gain 2 Stars. Place this card on top of your Draw Pile."); c.damage = 8; c.starGain = 2; c.returnToDrawTop = true; return; }
        if ("shiv-token".equals(id)) { knownText(c, "Deal 4 damage.", "Deal 6 damage."); c.damage = 4; return; }
        if ("snakebite-silent".equals(id)) { knownText(c, "Apply 7 Poison.", "Apply 7 Poison."); c.poisonAmount = 7; return; }
        if ("tesla-coil-defect".equals(id)) { knownText(c, "Deal 3 damage. Trigger all Lightning Orb passives on this enemy.", "Deal 4 damage. Trigger all Lightning Orb passives on this enemy twice."); c.damage = 3; c.triggerLightningPassiveCount = 1; c.exactUpgrade = true; c.upgradeDamage = 4; c.upgradeTriggerLightningPassiveCount = 2; return; }
        if ("the-scythe-necrobinder".equals(id)) { knownText(c, "Deal 13 damage. This card permanently gains 5 damage this run. Exhaust.", "Deal 13 damage. This card permanently gains 7 damage this run. Exhaust."); c.damage = 13; c.permanentDamageGain = 5; c.exhaust = true; c.exactUpgrade = true; c.upgradeDamage = 13; c.upgradePermanentDamageGain = 7; return; }
        if ("tremble-ironclad".equals(id)) { knownText(c, "Apply 3 Vulnerable.", "Apply 3 Vulnerable."); c.vulnerableAmount = 3; return; }
        if ("ultimate-defend-colorless".equals(id)) { knownText(c, "Gain 11 Block.", "Gain 15 Block."); c.block = 11; return; }
        if ("writhe-curse".equals(id) || "curse-of-the-bell-curse".equals(id)) { c.unplayable = true; return; }
    }

    private static void knownText(Card c, String base, String upgraded) {
        c.catalogDescription = base;
        c.catalogDescriptionUpgraded = upgraded;
        applyCardHeuristics(c, base);
    }

    private static boolean containsNonAscii(String value) {
        if (value == null) return false;
        for (int i = 0; i < value.length(); i++) if (value.charAt(i) > 127) return true;
        return false;
    }

    private static String humanizeCardId(String id) {
        if (id == null) return "Card";
        int cut = id.lastIndexOf('-');
        String raw = cut > 0 ? id.substring(0, cut) : id;
        StringBuffer out = new StringBuffer();
        int start = 0;
        while (start < raw.length()) {
            int end = raw.indexOf('-', start);
            if (end < 0) end = raw.length();
            if (out.length() > 0) out.append(' ');
            out.append(Character.toUpperCase(raw.charAt(start)));
            if (end > start + 1) out.append(raw.substring(start + 1, end));
            start = end + 1;
        }
        return out.toString();
    }

    private static String normalizeCardText(String value) {
        if (value == null) return "";
        StringBuffer out = new StringBuffer();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\\' && i + 1 < value.length() && value.charAt(i + 1) == 'n') {
                out.append('\n'); i++;
            } else out.append(ch);
        }
        return out.toString();
    }

    private static String stripCatalogMarkup(String value) {
        if (value == null) return "";
        StringBuffer out = new StringBuffer();
        boolean tag = false;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '[') tag = true;
            else if (ch == ']') tag = false;
            else if (!tag) out.append(ch);
        }
        return out.toString();
    }

    /**
     * Remove markup tokens while retaining the visible words between them.
     * This is used only for rule matching; stripCatalogMarkup intentionally
     * has the older token-removal semantics used by card parsing.
     */
    private static String visibleCatalogText(String value) {
        if (value == null) return "";
        StringBuffer out = new StringBuffer();
        boolean tag = false;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '[') tag = true;
            else if (ch == ']') tag = false;
            else if (!tag) out.append(ch);
        }
        return out.toString();
    }

    /** Remove markup brackets but preserve their visible text and icon names. */
    private static String flattenCatalogMarkup(String value) {
        if (value == null) return "";
        StringBuffer out = new StringBuffer();
        boolean tag = false;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '[') tag = true;
            else if (ch == ']') tag = false;
            else if (!tag) out.append(ch);
        }
        return out.toString();
    }

    private static int numberNear(String text, String marker) {
        int at = text.indexOf(marker);
        if (at < 0) return 0;
        for (int i = at - 1; i >= 0; i--) {
            if (text.charAt(i) >= '0' && text.charAt(i) <= '9') {
                int end = i + 1;
                while (i >= 0 && text.charAt(i) >= '0' && text.charAt(i) <= '9') i--;
                try { return Integer.parseInt(text.substring(i + 1, end)); } catch (Exception ignored) { return 0; }
            }
        }
        for (int i = at + marker.length(); i < text.length(); i++) {
            if (text.charAt(i) >= '0' && text.charAt(i) <= '9') {
                int start = i;
                while (i < text.length() && text.charAt(i) >= '0' && text.charAt(i) <= '9') i++;
                try { return Integer.parseInt(text.substring(start, i)); } catch (Exception ignored) { return 0; }
            }
        }
        return 0;
    }

    private static int numberNearInsensitive(String text, String marker) {
        if (text == null || marker == null) return 0;
        String lower = text.toLowerCase();
        String wanted = marker.toLowerCase();
        int at = lower.indexOf(wanted);
        if (at < 0) return 0;
        for (int i = at - 1; i >= 0; i--) {
            if (text.charAt(i) >= '0' && text.charAt(i) <= '9') {
                int end = i + 1;
                while (i >= 0 && text.charAt(i) >= '0' && text.charAt(i) <= '9') i--;
                try { return Integer.parseInt(text.substring(i + 1, end)); } catch (Exception ignored) { return 0; }
            }
        }
        for (int i = at + wanted.length(); i < text.length(); i++) {
            if (text.charAt(i) >= '0' && text.charAt(i) <= '9') {
                int start = i;
                while (i < text.length() && text.charAt(i) >= '0' && text.charAt(i) <= '9') i++;
                try { return Integer.parseInt(text.substring(start, i)); } catch (Exception ignored) { return 0; }
            }
        }
        return 0;
    }

    private static int numberAfterInsensitive(String text, String marker) {
        if (text == null || marker == null) return 0;
        String lower = text.toLowerCase();
        String wanted = marker.toLowerCase();
        int at = lower.indexOf(wanted);
        if (at < 0) return 0;
        for (int i = at + wanted.length(); i < text.length(); i++) {
            if (text.charAt(i) >= '0' && text.charAt(i) <= '9') {
                int start = i;
                while (i < text.length() && text.charAt(i) >= '0' && text.charAt(i) <= '9') i++;
                try { return Integer.parseInt(text.substring(start, i)); } catch (Exception ignored) { return 0; }
            }
        }
        return 0;
    }

    private static Potion makePotion(PotionRecord r) {
        int type = Potion.siteType(r.id);
        Potion p = new Potion(type);
        p.catalogId = r.id;
        p.catalogRarity = r.rarity;
        p.catalogUsage = r.usage;
        p.catalogDescriptionEn = r.descriptionEn;
        p.desc = r.description;
        p.name = r.name;
        int n = r.descriptionEn == null ? 0 : numberNear(r.descriptionEn, "");
        if (n == 0) n = r.description == null ? 0 : numberNear(r.description, "");
        if (n > 0) p.potency = n;
        return p;
    }

    private static Enemy makeEnemy(EnemyRecord r) {
        int hp = r.hpMin > 0 ? r.hpMin : 20;
        if (r.hpMax > hp) hp += RNG.nextInt(r.hpMax - hp + 1);
        Enemy e = new Enemy(r.nameZh, hp, Enemy.KIND_GENERIC, Enemy.SUB_SITE);
        e.catalogId = r.id;
        e.catalogNameEn = r.nameEn;
        e.catalogMoves = r.moves;
        e.catalogPowers = r.powers;
        e.catalogNotes = r.notes;
        e.catalogHpMin = r.hpMin;
        e.catalogHpMax = r.hpMax;
        return e;
    }

    private static void readCards() {
        Vector rows = readRows(ScrapedCatalogData.CARDS);
        for (int i = 1; i < rows.size(); i++) {
            String[] v = (String[]) rows.elementAt(i);
            if (v.length < 12) continue;
            CardRecord r = new CardRecord();
            r.id = v[0]; r.name = v[1]; r.character = v[2]; r.cardType = v[3]; r.rarity = v[4];
            r.energy = intValue(v[5]); r.costsX = boolValue(v[6]); r.costsStarX = boolValue(v[7]);
            r.description = v[8]; r.descriptionUpgraded = v[9];
            if (v.length >= 14) {
                r.descriptionEn = v[10]; r.descriptionUpgradedEn = v[11];
                r.localizationKey = v[12]; r.dataSource = v[13];
            } else {
                r.descriptionEn = v[8]; r.descriptionUpgradedEn = v[9];
                r.localizationKey = v[10]; r.dataSource = v[11];
            }
            cards.addElement(r);
        }
    }

    private static void readPotions() {
        Vector rows = readRows(ScrapedCatalogData.POTIONS);
        for (int i = 1; i < rows.size(); i++) {
            String[] v = (String[]) rows.elementAt(i);
            if (v.length < 7) continue;
            PotionRecord r = new PotionRecord();
            r.id = v[0]; r.name = v[1]; r.rarity = v[2]; r.usage = v[3]; r.description = v[4]; r.descriptionEn = v[5]; r.dataSource = v[6];
            potions.addElement(r);
        }
    }

    private static void readCharacters() {
        Vector rows = readRows(ScrapedCatalogData.CHARACTERS);
        for (int i = 1; i < rows.size(); i++) {
            String[] v = (String[]) rows.elementAt(i);
            if (v.length < 11) continue;
            CharacterRecord r = new CharacterRecord();
            r.id = v[0]; r.name = v[1]; r.description = v[2]; r.startingHp = intValue(v[3]); r.startingGold = intValue(v[4]);
            r.maxEnergy = intValue(v[5]); r.baseOrbSlotCount = intValue(v[6]); r.startingRelicId = v[7]; r.startingRelic = v[8];
            r.startingDeck = v[9]; r.dataSource = v[10]; characters.addElement(r);
        }
    }

    private static void readEnemies() {
        Vector rows = readRows(ScrapedCatalogData.ENEMIES);
        for (int i = 1; i < rows.size(); i++) {
            String[] v = (String[]) rows.elementAt(i);
            if (v.length < 8) continue;
            EnemyRecord r = new EnemyRecord();
            r.id = v[0]; r.nameZh = v[1]; r.nameEn = v[2];
            r.hpMin = intValue(v[3]);
            r.hpMax = intValue(v[4]);
            r.moves = v[5];
            r.powers = v[6];
            r.notes = v[7];
            // A few late-added bosses in the captured export carry empty
            // legacy columns before hpMin/hpMax, followed by moves/powers.
            // Accept both layouts so those encounters are not discarded.
            if (r.hpMin <= 0 && v.length > 8 && intValue(v[7]) > 0) {
                r.hpMin = intValue(v[7]);
                r.hpMax = intValue(v[8]);
                r.moves = v.length > 9 ? v[9] : "";
                r.powers = v.length > 10 ? v[10] : "";
                r.notes = v.length > 11 ? v[11] : "";
            }
            enemies.addElement(r);
        }
    }

    private static void readEvents() {
        Vector rows = readRows(ScrapedCatalogData.EVENTS);
        for (int i = 1; i < rows.size(); i++) {
            String[] v = (String[]) rows.elementAt(i);
            if (v.length < 8) continue;
            EventRecord r = new EventRecord();
            r.id = v[0]; r.title = v[1]; r.description = v[2]; r.descriptionPlain = v[3];
            r.image = v[4]; r.options = normalizeEventJson(v[5]); r.followUps = normalizeEventJson(v[6]); r.patchNotes = v[7];
            events.addElement(r);
        }
    }

    private static void readRelics() {
        Vector rows = readRows(ScrapedCatalogData.RELICS);
        for (int i = 1; i < rows.size(); i++) {
            String[] v = (String[]) rows.elementAt(i);
            if (v.length < 7) continue;
            RelicRecord r = new RelicRecord();
            r.id = v[0]; r.name = v[1]; r.rarity = v[2]; r.description = v[3]; r.descriptionEn = v[4];
            r.relicPools = v[5]; r.dataSource = v[6]; relics.addElement(r);
        }
    }

    private static void readEncounters() {
        Vector rows = readRows(ScrapedCatalogData.ENCOUNTERS);
        for (int i = 1; i < rows.size(); i++) {
            String[] v = (String[]) rows.elementAt(i);
            if (v.length < 12) continue;
            EncounterRecord r = new EncounterRecord();
            r.id = v[0]; r.nameZh = v[1]; r.nameEn = v[2]; r.act = v[3];
            r.section = v[4]; r.tier = v[5]; r.monsterIds = v[6];
            r.hpMin = intValue(v[7]); r.hpMax = intValue(v[8]);
            r.moves = v[9]; r.powers = v[10]; r.note = v[11]; encounters.addElement(r);
            // The export intentionally keeps some enemy definitions in the
            // encounter feed (empty act/section, but with hp and moves).
            // Promote those rows into the enemy index as well; otherwise a
            // valid boss such as Aeonglass cannot be resolved by its group.
            if (r.act.length() == 0 && r.section.length() == 0 && r.hpMin > 0) {
                boolean known = false;
                for (int j = 0; j < enemies.size(); j++) {
                    if (r.id.equals(((EnemyRecord) enemies.elementAt(j)).id)) {
                        known = true;
                        break;
                    }
                }
                if (!known) {
                    EnemyRecord enemy = new EnemyRecord();
                    enemy.id = r.id;
                    enemy.nameZh = r.nameZh;
                    enemy.nameEn = r.nameEn;
                    enemy.hpMin = r.hpMin;
                    enemy.hpMax = r.hpMax;
                    enemy.moves = r.moves;
                    enemy.powers = r.powers;
                    enemy.notes = r.note;
                    enemies.addElement(enemy);
                }
            }
        }
    }

    private static void readAncients() {
        Vector rows = readRows(ScrapedCatalogData.ANCIENTS);
        for (int i = 1; i < rows.size(); i++) {
            String[] v = (String[]) rows.elementAt(i);
            if (v.length < 6) continue;
            AncientRecord r = new AncientRecord();
            r.id = v[0]; r.label = v[1]; r.slug = v[2]; r.avatar = v[3];
            r.visits = v[4]; r.dataSource = v[5]; ancients.addElement(r);
        }
    }

    private static void readTimeline() {
        Vector rows = readRows(ScrapedCatalogData.TIMELINE);
        for (int i = 1; i < rows.size(); i++) {
            String[] v = (String[]) rows.elementAt(i);
            if (v.length < 10) continue;
            TimelineRecord r = new TimelineRecord();
            r.id = v[0]; r.category = v[1]; r.name = v[2]; r.title = v[3];
            r.description = v[4]; r.year = v[5]; r.eraKey = v[6]; r.storyId = v[7];
            r.unlockSummary = v[8]; r.unlockRequirement = v[9];
            r.scoreRequirement = v.length > 10 ? intValue(v[10]) : 0;
            r.unlocks = v.length > 11 ? v[11] : "";
            timeline.addElement(r);
        }
    }

    private static String normalizeEventJson(String value) {
        if (value == null || value.length() == 0) return value;
        StringBuffer out = new StringBuffer();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\\' && i + 1 < value.length() && value.charAt(i + 1) == '"') {
                out.append('"');
                i++;
            } else if (ch == '\\' && i + 1 < value.length() && value.charAt(i + 1) == '\\') {
                out.append('\\');
                i++;
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    private static Vector readRows(String[] source) {
        Vector rows = new Vector();
        for (int i = 0; i < source.length; i++) rows.addElement(split(source[i]));
        return rows;
    }

    private static String[] split(String line) {
        Vector values = new Vector();
        StringBuffer value = new StringBuffer();
        boolean escaped = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (escaped) { value.append(ch == 'n' ? '\n' : (ch == 'p' ? '|' : ch)); escaped = false; }
            else if (ch == '\\') escaped = true;
            else if (ch == '|') { values.addElement(value.toString()); value.setLength(0); }
            else value.append(ch);
        }
        if (escaped) value.append('\\');
        values.addElement(value.toString());
        String[] result = new String[values.size()];
        for (int i = 0; i < result.length; i++) result[i] = (String) values.elementAt(i);
        return result;
    }

    private static int intValue(String value) {
        if (value == null || value.length() == 0) return 0;
        try { return Integer.parseInt(value); } catch (Exception ignored) { return 0; }
    }

    private static int intValueBetween(String value, int start) {
        int end = start;
        while (end < value.length() && value.charAt(end) >= '0' && value.charAt(end) <= '9') end++;
        return intValue(value.substring(start, end));
    }

    private static boolean boolValue(String value) {
        return value != null && ("true".equals(value.toLowerCase()) || "1".equals(value));
    }

    /** Incomplete historical entries remain inspectable, never generated in play. */
    static boolean referenceOnly(String id) {
        return "chrysalis-colorless".equals(id) || "good-instincts-colorless".equals(id)
                || "immortality-colorless".equals(id) || "impale-colorless".equals(id)
                || "pity-colorless".equals(id) || "spiked-colorless".equals(id)
                || "star-blast-colorless".equals(id) || "star-shield-colorless".equals(id)
                || "swift-strike-colorless".equals(id) || "tank-ironclad".equals(id)
                || "tezcataras-might-colorless".equals(id) || "veteran-colorless".equals(id)
                || "visions-of-grandeur-colorless".equals(id);
    }

    private static boolean isCatalogPlaceholder(String id) {
        return id != null && id.indexOf("mock-") == 0;
    }
}
