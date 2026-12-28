package sts2;

import java.util.Vector;

public class Player {
    public CombatVfx vfx;
    public static final int CHAR_IRONCLAD = 0;
    public static final int CHAR_SILENT   = 1;
    public static final int CHAR_DEFECT   = 2;
    public static final int CHAR_REGENT   = 3;
    public static final int CHAR_NECRO    = 4;

    public int hp;
    public int maxHp;
    public int gold;
    public int energy;
    public int block;
    /** Plating power: gain that many block at end of turn, lose one at start. */
    public int plating;
    public int strength;
    public int dexterity;
    public int vulnerable;
    public int weak;
    public int frail;
    public int poison;
    public int focus;
    public int charId;
    public int stars;
    /** Stacking buff consumed by the next Attack; each hit receives it. */
    public int vigor;
    /** Permanent orb-slot increases from catalog potions/relics. */
    public int bonusOrbSlots;
    public int doom;
    public int forge;
    /** Cosmetic Byrdpip companion granted by hatching Byrdonis Egg. */
    public boolean byrdpipActive;
    /** Combat-wide Sovereign Blade modifiers from Regent cards. */
    public int sovereignBladeBlock;
    public int sovereignBladeReplay;
    public boolean sovereignBladeAllEnemies;
    public boolean sovereignBladeDoubleDamage;

    // Per-combat counters for relics
    public boolean firstAttackPending;
    public int turnAttacks;
    public int cardsPlayedThisTurn;
    public int combatTurnNumber;
    /** Set by Game for elite-only relic rules before Combat is constructed. */
    public boolean combatIsElite;
    public int cardsPlayedThisCombat;
    public int skillsPlayedThisCombat;
    public int cardsExhaustedThisCombat;
    public int orbsChanneledThisCombat;
    public int cardsDrawnThisCombat;
    public int attacksPlayedThisTurn;
    public int skillsPlayedThisTurn;
    public int powersPlayedThisTurn;
    public int etherealCardsPlayedThisCombat;
    public int triggerBlockOnAttack;
    public int triggerStrengthOnCard;
    public int triggerBlockOnExpensiveCard;
    public int triggerExpensiveCardCost;
    public int triggerDrawOnVulnerable;
    public int triggerDrawOnExhaust;
    public int triggerBlockOnExhaust;
    public int triggerPoisonOnAttack;
    public int triggerDamageOnBlock;
    public int triggerDamageOnCard;
    public int triggerDamageOnDebuff;
    public int triggerDamageOnStatus;
    public int triggerDamageOnDrawThreshold;
    public int triggerDamageOnDrawAmount;
    public int drawOnShuffle;
    public boolean playStrikeOnDraw;
    public int endCombatRemoveCharges;
    public int endTurnPlayRandomAttackCount;
    public int triggerDamageOnEvokeLightning;
    public int triggerEnergyOnPower;
    public int triggerStrengthOnLoseHp;
    public int triggerCreateAttackOnAttack;
    public boolean copyThirdAttackOnThirdAttack;
    public int triggerLightningOnPower;
    public int penNibCounter;
    public boolean ghostActive;
    public int thorns;
    /** Set by Combat while a specific enemy is resolving its turn. */
    public Enemy thornSource;
    public int strengthPerTurn;
    public int dexterityPerTurn;
    public int poisonPerTurn;
    public int energyPerTurn;
    public int drawPerTurn;
    public int blockPerTurn;
    public int doomPerTurn;
    public int channelOrbPerTurn;
    public int channelCountPerTurn;
    public int createPerTurn;
    public int createTypePerTurn;
    public boolean createPerTurnColorlessOnly;
    public boolean createPerTurnUpgraded;
    public int shivPerTurn;
    /** Combat-wide modifiers applied to generated Shiv tokens. */
    public int shivDamageBonus;
    public boolean shivHitsAll;
    public int discardPerTurn;
    public int transformPerTurn;
    public String transformPerTurnTargetId;
    public boolean evokeLeftmostAtEndTurn;
    public int startTurnForge;
    public int startTurnVigor;
    public int endCombatGold;
    public int drawEnergyThreshold;
    public int drawEnergyAmount;
    public int catalogCombatStartBlock;
    public int catalogCombatStartEnergy;
    public int catalogPotionSlots;
    public boolean startTurnDiscardAttack;
    public int drawNextTurn;
    public int nextTurnEnergy;
    public int nextTurnBlock;
    public int nextTurnStars;
    public Card returnCardNextTurn;
    public boolean retainHandThisTurn;
    public boolean blockPersistNextTurn;
    public boolean barricade;
    public int nextCombatOpeningUpgrade;
    public int nextCombatDazed;
    public int nextCombatEnergy;
    public int nextCombatDraw;
    public int nextCombatStrength;
    public int nextCombatDexterity;
    public int nextCombatStrengthCombats;
    public int nextCombatWeak;
    public int nextCombatVulnerable;
    public int nextCombatAttackBonusHits;
    public int nextCombatChokeDamage;
    public int nextCombatPowerCostReduction;
    public boolean upgradeRandomCardAfterCombat;
    /** Dowsing quest progress: after five question rooms, the quest becomes Abundance. */
    public int dowsingRoomsRemaining;
    /** Effects consumed into the currently active combat. */
    public int attackBonusHits;
    public int powerCostReduction;
    public int chokeDamageThisTurn;
    /** Cost paid by the card currently being resolved (needed by X effects). */
    public int currentCardPaidCost;
    /** One-shot bridge used by the Game picker for cards that choose a hand card to transform. */
    public boolean deferHandTransformSelection;
    public int pendingTransformCount;
    public String pendingTransformTargetId;
    public boolean pendingTransformTargetUpgraded;
    public boolean pendingTransformFromDraw;
    public boolean deferDrawTransformSelection;
    private boolean addingDeckBonusCard;
    /** Card type whose next play is automatically repeated. */
    public int repeatNextType = -1;
    /** Echo-Form style effect active for the first card of every turn. */
    public boolean repeatFirstCardEachTurn;
    public boolean slySkills;
    private boolean resolvingSly;
    private boolean resolvingReplay;
    private boolean combatOpeningHandled;
    private boolean catalogLostHpThisCombat;
    private boolean catalogLostHpThisTurn;
    private int catalogHpLostThisTurn;
    private boolean catalogFirstPowerTriggered;
    private boolean catalogFirstExhaustSkillTriggered;
    private boolean catalogFirstCardBlockTriggered;
    private boolean catalogChannelTriggered;
    private boolean catalogStrengthDoubled;
    private boolean doomAppliedThisTurn;
    private boolean catalogCreatedCardThisTurn;
    /** Short render-only hurt reaction, measured in 50 ms ticks. */
    public int hurtFlash;

    public Vector deck;
    public Vector drawPile;
    public Vector hand;
    public Vector discardPile;
    public Vector exhaustPile;
    public Vector potions;
    public Vector relics;
    public Vector orbs;
    public Vector minions;

    public Player() {
        maxHp = Constants.START_HP;
        hp = maxHp;
        gold = Constants.START_GOLD;
        deck = new Vector();
        drawPile = new Vector();
        hand = new Vector();
        discardPile = new Vector();
        exhaustPile = new Vector();
        potions = new Vector();
        relics = new Vector();
        orbs = new Vector();
        minions = new Vector();
        dowsingRoomsRemaining = 0;
        deferHandTransformSelection = false;
        pendingTransformCount = 0;
        pendingTransformTargetId = null;
        pendingTransformTargetUpgraded = false;
        pendingTransformFromDraw = false;
        slySkills = false;
        resolvingSly = false;
        deferDrawTransformSelection = false;
        addingDeckBonusCard = false;
        combatIsElite = false;
    }

    public void initDeck(Card[] cards) {
        deck.removeAllElements();
        dowsingRoomsRemaining = 0;
        for (int i = 0; i < cards.length; i++) addCardToDeck(cards[i]);
    }

    public void addCardToDeck(Card c) {
        if (c == null) return;
        Card copy = c.copy();
        if (hasCatalogRelic("frozen-egg") && copy.type == Card.TYPE_POWER) copy.upgrade();
        if (hasCatalogRelic("molten-egg") && copy.type == Card.TYPE_ATTACK) copy.upgrade();
        if (hasCatalogRelic("toxic-egg") && copy.type == Card.TYPE_SKILL) copy.upgrade();
        if (copy.type == Card.TYPE_CURSE && hasCatalogRelic("darkstone-periapt")) {
            maxHp += 6;
            hp += 6;
        }
        if (hasCatalogRelic("fresnel-lens") && copy.block > 0)
            Enchantment.apply(copy, Enchantment.NIMBLE, 2);
        deck.addElement(copy);
        if ("dowsing-quest".equals(copy.catalogId) && dowsingRoomsRemaining <= 0)
            dowsingRoomsRemaining = 5;
        if (!addingDeckBonusCard && hasCatalogRelic("bing-bong")) {
            addingDeckBonusCard = true;
            addCardToDeck(c);
            addingDeckBonusCard = false;
        }
    }

    public boolean addPotion(Potion p) {
        if (p == null || hasCatalogRelic("sozu")) return false;
        if (potions.size() >= maxPotionSlots()) return false;
        potions.addElement(p);
        return true;
    }

    /** Apply the catalog's "Weak deals less damage" override to enemy hits. */
    public int enemyAttackDamage(Enemy source, int amount) {
        if (source != null && source.weak > 0) {
            int percent = 25;
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly && r.catalogWeakDamageTakenPercent > percent)
                    percent = r.catalogWeakDamageTakenPercent;
            }
            amount = amount * (100 - percent) / 100;
        }
        if (source != null && source.doom >= source.hp) {
            int percent = 0;
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly && r.catalogDoomDamageTakenPercent > percent)
                    percent = r.catalogDoomDamageTakenPercent;
            }
            if (percent > 0) amount = amount * (100 - percent) / 100;
        }
        int fewCardReduction = 0;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogFewCardsDamageReductionPercent > fewCardReduction
                    && cardsPlayedThisTurn <= 2)
                fewCardReduction = r.catalogFewCardsDamageReductionPercent;
        }
        if (fewCardReduction > 0)
            amount = amount * (100 - fewCardReduction) / 100;
        return amount;
    }

    /** Strength gain funnel used by Ruined Helmet and similar relics. */
    public void gainStrength(int amount) {
        if (amount <= 0) return;
        int gained = amount;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogFirstStrengthDouble > 0 && !catalogStrengthDoubled) {
                gained *= 2;
                catalogStrengthDoubled = true;
                break;
            }
        }
        strength += gained;
    }

    /** Resolve catalog relics that react when the player enters a Rest Site. */
    public void notifyRestSite() {
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            if (r.catalogRestHealBonus > 0) heal(r.catalogRestHealBonus);
            if (r.catalogRestHealPerFive > 0)
                heal((deck.size() / 5) * r.catalogRestHealPerFive);
            for (int j = 0; j < r.catalogRestPotionCount; j++) addPotion(Potion.roll());
        }
    }

    public int maxPotionSlots() { return 5 + catalogPotionSlots; }

    /** Apply relics that react after a potion is consumed. */
    public void notifyPotionUsed() {
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogPotionStrength > 0) gainStrength(r.catalogPotionStrength);
        }
    }

    /** Floor-enter reward for Maw Bank and similar catalog relics. */
    public void notifyFloorClimbed() {
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogFloorGold > 0 && !r.catalogFloorGoldDisabled)
                gainGold(r.catalogFloorGold);
        }
    }

    /** Maw Bank stops paying out after any shop purchase. */
    public void notifyShopGoldSpent() {
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogFloorGold > 0) r.catalogFloorGoldDisabled = true;
        }
    }

    /** White Beast Statue: ensure a winning combat has a potion reward slot. */
    public boolean grantGuaranteedCombatPotion() {
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogGuaranteedCombatPotion) {
                if (potions.size() >= maxPotionSlots()) return false;
                return addPotion(Potion.roll());
            }
        }
        return false;
    }

    /** Regalite: the first card created each turn grants its catalog block. */
    public void notifyCardCreated() {
        if (catalogCreatedCardThisTurn) return;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogCreateCardBlock > 0) {
                catalogCreatedCardThisTurn = true;
                block += r.catalogCreateCardBlock;
                onBlockGained(r.catalogCreateCardBlock);
                return;
            }
        }
    }

    public Potion removePotion(int idx) {
        if (idx < 0 || idx >= potions.size()) return null;
        Potion p = (Potion) potions.elementAt(idx);
        potions.removeElementAt(idx);
        return p;
    }

    public boolean hasRelic(int relicId) {
        for (int i = 0; i < relics.size(); i++) {
            if (((Relic) relics.elementAt(i)).id == relicId) return true;
        }
        return false;
    }

    public boolean hasCatalogRelic(String catalogId) {
        if (catalogId == null) return false;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (catalogId.equals(r.catalogId)) return true;
        }
        return false;
    }

    public boolean hasCatalogCrossColorRewards() {
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogCrossColorRewards) return true;
        }
        return false;
    }

    /** Apply the strongest catalog merchant discount using integer prices. */
    public int catalogShopPrice(int basePrice) {
        if (basePrice < 0) basePrice = 0;
        int discount = 0;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogShopDiscountPercent > discount)
                discount = r.catalogShopDiscountPercent;
        }
        if (discount <= 0) return basePrice;
        int price = basePrice * (100 - discount) / 100;
        return price < 1 && basePrice > 0 ? 1 : price;
    }

    /** Add gold through the relic-aware economy funnel. */
    public void gainGold(int amount) {
        if (amount <= 0 || hasCatalogRelic("ectoplasm")) return;
        gold += amount;
    }

    public void addRelic(Relic r) {
        addRelic(r, true);
    }

    /**
     * Add a relic, optionally deferring pickup effects that require a UI
     * choice.  The normal API keeps the deterministic/runtime fallback used
     * by events and tests; Game uses false for Ancient deck pickers.
     */
    public void addRelic(Relic r, boolean resolveCatalogPickup) {
        if (hasRelic(r.id)) return;
        relics.addElement(r);
        if ("byrdpip".equals(r.catalogId)) byrdpipActive = true;
        if (r.catalogOnly && resolveCatalogPickup) {
            if (r.catalogPickupMaxHp > 0) {
                maxHp += r.catalogPickupMaxHp;
                hp += r.catalogPickupMaxHp;
            }
            if (r.catalogPickupHeal > 0) heal(r.catalogPickupHeal);
            if (r.catalogPickupGold > 0) gainGold(r.catalogPickupGold);
            if (r.catalogPickupLoseAllGold) gold = 0;
            if (r.catalogPickupPotionSlots > 0) catalogPotionSlots += r.catalogPickupPotionSlots;
            for (int i = 0; i < r.catalogPickupPotionCount; i++) addPotion(Potion.roll());
            for (int i = 0; i < r.catalogPickupRelicCount; i++) {
                Relic[] offered = Relic.rollSet(1, relics);
                if (offered.length > 0 && offered[0] != null) addRelic(offered[0]);
            }
            for (int i = 0; i < r.catalogPickupCurseCount; i++) addCardToDeck(Card.rollCurse());
            for (int i = 0; i < r.catalogPickupApparitionCount; i++) {
                Card apparition = ContentCatalog.cardById("apparition-event");
                if (apparition != null) addCardToDeck(apparition);
            }
            if (r.catalogPickupRandomRareCard) {
                Card rare = CardLibrary.rollRewardForChar(charId, Card.RARITY_RARE);
                if (rare != null) addCardToDeck(rare);
            }
            if (r.catalogPickupAddStrikeDefend) {
                Card strike = ContentCatalog.cardById("strike-ironclad");
                Card defend = ContentCatalog.cardById("defend-ironclad");
                if (strike == null) strike = CardLibrary.makeStrike();
                if (defend == null) defend = CardLibrary.makeDefend();
                addCardToDeck(strike);
                addCardToDeck(defend);
            }
            if (r.catalogPickupRandomCard) {
                Card ancientCard = ContentCatalog.randomCardOfType(-1);
                if (ancientCard != null) addCardToDeck(ancientCard);
            }
            if (r.catalogPickupTransformUpgradeCards > 0)
                transformRandomDeckCards(r.catalogPickupTransformUpgradeCards, true);
            for (int i = 0; i < r.catalogPickupUpgradeCards; i++) upgradeRandomDeckCard();
            for (int i = 0; i < r.catalogPickupRemoveCards && deck.size() > 0; i++)
                deck.removeElementAt(RNG.nextInt(deck.size()));
            if (r.catalogPickupAddCardId != null) {
                Card added = ContentCatalog.cardById(r.catalogPickupAddCardId);
                if (added != null) addCardToDeck(added);
            }
            if ("paels-tooth".equals(r.catalogId)) upgradeRandomCardAfterCombat = true;
            if ("dowsing-rod".equals(r.catalogId)) {
                Card dowsing = ContentCatalog.cardById("dowsing-quest");
                if (dowsing != null) addCardToDeck(dowsing);
            }
        }
        // Apply immediate effects
        if (r.id == Relic.R_HEART_SHARD) {
            maxHp += 10;
            hp += 10;
        } else if (r.id == Relic.R_IRON) {
            gainStrength(1);
        } else if (r.id == Relic.R_SILK) {
            dexterity += 1;
        }
    }

    public void startCombat() {
        drawPile.removeAllElements();
        hand.removeAllElements();
        discardPile.removeAllElements();
        exhaustPile.removeAllElements();
        orbs.removeAllElements();
        minions.removeAllElements();
        stars = 0;
        vigor = 0;
        doom = 0;
        forge = 0;
        sovereignBladeBlock = 0;
        sovereignBladeReplay = 0;
        sovereignBladeAllEnemies = false;
        sovereignBladeDoubleDamage = false;
        block = 0;
        plating = 0;
        strength = 0;
        dexterity = 0;
        strengthPerTurn = 0;
        dexterityPerTurn = 0;
        poisonPerTurn = 0;
        energyPerTurn = 0;
        drawPerTurn = 0;
        blockPerTurn = 0;
        doomPerTurn = 0;
        channelOrbPerTurn = 0;
        channelCountPerTurn = 0;
        createPerTurn = 0;
        createTypePerTurn = -1;
        createPerTurnColorlessOnly = false;
        createPerTurnUpgraded = false;
        shivPerTurn = 0;
        shivDamageBonus = 0;
        shivHitsAll = false;
        discardPerTurn = 0;
        transformPerTurn = 0;
        transformPerTurnTargetId = null;
        deferHandTransformSelection = false;
        deferDrawTransformSelection = false;
        pendingTransformCount = 0;
        pendingTransformTargetId = null;
        pendingTransformTargetUpgraded = false;
        pendingTransformFromDraw = false;
        evokeLeftmostAtEndTurn = false;
        startTurnForge = 0;
        startTurnVigor = 0;
        slySkills = false;
        resolvingSly = false;
        endCombatGold = 0;
        drawEnergyThreshold = 0;
        drawEnergyAmount = 0;
        catalogCombatStartBlock = 0;
        catalogCombatStartEnergy = 0;
        startTurnDiscardAttack = false;
        drawNextTurn = 0;
        nextTurnEnergy = 0;
        nextTurnBlock = 0;
        nextTurnStars = 0;
        returnCardNextTurn = null;
        retainHandThisTurn = false;
        blockPersistNextTurn = false;
        vulnerable = 0;
        weak = 0;
        frail = 0;
        poison = 0;
        energy = 0;
        firstAttackPending = true;
        turnAttacks = 0;
        cardsPlayedThisCombat = 0;
        skillsPlayedThisCombat = 0;
        cardsExhaustedThisCombat = 0;
        orbsChanneledThisCombat = 0;
        cardsDrawnThisCombat = 0;
        attacksPlayedThisTurn = 0;
        skillsPlayedThisTurn = 0;
        powersPlayedThisTurn = 0;
        catalogLostHpThisTurn = false;
        etherealCardsPlayedThisCombat = 0;
        triggerBlockOnAttack = 0;
        triggerStrengthOnCard = 0;
        triggerBlockOnExpensiveCard = 0;
        triggerExpensiveCardCost = 0;
        triggerDrawOnVulnerable = 0;
        triggerDrawOnExhaust = 0;
        triggerBlockOnExhaust = 0;
        triggerPoisonOnAttack = 0;
        triggerDamageOnBlock = 0;
        triggerDamageOnCard = 0;
        triggerDamageOnDebuff = 0;
        triggerDamageOnStatus = 0;
        triggerDamageOnDrawThreshold = 0;
        triggerDamageOnDrawAmount = 0;
        drawOnShuffle = 0;
        playStrikeOnDraw = false;
        endCombatRemoveCharges = 0;
        endTurnPlayRandomAttackCount = 0;
        triggerDamageOnEvokeLightning = 0;
        triggerEnergyOnPower = 0;
        triggerStrengthOnLoseHp = 0;
        triggerCreateAttackOnAttack = 0;
        copyThirdAttackOnThirdAttack = false;
        triggerLightningOnPower = 0;
        ghostActive = false;
        thorns = 0;
        thornSource = null;
        strengthPerTurn = 0;
        dexterityPerTurn = 0;
        poisonPerTurn = 0;
        drawNextTurn = 0;
        combatOpeningHandled = false;
        catalogLostHpThisCombat = false;
        catalogLostHpThisTurn = false;
        catalogHpLostThisTurn = 0;
        catalogFirstPowerTriggered = false;
        catalogFirstExhaustSkillTriggered = false;
        catalogFirstCardBlockTriggered = false;
        catalogChannelTriggered = false;
        catalogStrengthDoubled = false;
        doomAppliedThisTurn = false;
        catalogCreatedCardThisTurn = false;
        combatTurnNumber = 0;
        if (combatEnemies != null) {
            for (int i = 0; i < combatEnemies.length; i++) {
                if (combatEnemies[i] != null) {
                    combatEnemies[i].deathRewardProcessed = false;
                    combatEnemies[i].vulnerableDamageBonusPercent = 50;
                    for (int j = 0; j < relics.size(); j++) {
                        Relic r = (Relic) relics.elementAt(j);
                        if (r.catalogOnly && r.catalogVulnerableDamageBonusPercent > 0)
                            combatEnemies[i].vulnerableDamageBonusPercent =
                                    r.catalogVulnerableDamageBonusPercent;
                    }
                }
            }
        }
        attackBonusHits = nextCombatAttackBonusHits;
        nextCombatAttackBonusHits = 0;
        powerCostReduction = nextCombatPowerCostReduction;
        nextCombatPowerCostReduction = 0;
        chokeDamageThisTurn = nextCombatChokeDamage;
        nextCombatChokeDamage = 0;
        if (nextCombatWeak > 0 || nextCombatVulnerable > 0) {
            if (combatEnemies != null) {
                for (int i = 0; i < combatEnemies.length; i++) {
                    Enemy e = combatEnemies[i];
                    if (e == null || e.isDead()) continue;
                    e.weak += nextCombatWeak;
                    e.vulnerable += nextCombatVulnerable;
                }
            }
            nextCombatWeak = 0;
            nextCombatVulnerable = 0;
        }
        // Apply relic start-of-combat effects
        if (hasRelic(Relic.R_SILK)) dexterity += 1;
        if (hasRelic(Relic.R_IRON)) gainStrength(1);
        if (hasRelic(Relic.R_DATA_DISK)) channelOrb(1); // lightning
        if (hasRelic(Relic.R_CRACKED_CORE)) channelOrb(1);
        if (hasRelic(Relic.R_DIVINE_RIGHT)) stars = 1;
        if (hasRelic(Relic.R_AKABEKO)) vigor += 8;
        if (hasRelic(Relic.R_BOUND_PHYLACTERY)) minions.addElement(new Minion("骷髅", 6, 3));
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            catalogCombatStartBlock += r.catalogStartBlock;
            plating += r.catalogStartPlating;
            thorns += r.catalogCombatStartThorns;
            catalogCombatStartEnergy += r.catalogStartEnergy;
            focus += r.catalogCombatStartFocus;
            vigor += r.catalogCombatStartVigor;
            gainStrength(r.catalogStartStrength);
            dexterity += r.catalogStartDexterity;
            if (r.catalogCombatStartHeal > 0) heal(r.catalogCombatStartHeal);
            if (r.catalogCombatStartStars > 0) {
                stars += r.catalogCombatStartStars;
                if (stars > 10) stars = 10;
            }
            if (r.catalogCombatStartForge > 0) forge += r.catalogCombatStartForge;
            for (int j = 0; j < r.catalogCombatStartShivs && hand.size() < 10; j++)
                addCreatedCard(hand, makeShiv(false, null));
            for (int j = 0; j < r.catalogCombatStartDazed; j++)
                addCreatedCard(drawPile, Card.makeStatusDazed());
            for (int j = 0; j < r.catalogCombatStartColorless && hand.size() < 10; j++) {
                Card made = ContentCatalog.randomCardOfType(-1, true);
                if (made != null) { made.costZero = true; addCreatedCard(hand, made); }
            }
            if (r.catalogCombatStartRandomCard && hand.size() < 10) {
                Card made = ContentCatalog.randomCardOfType(-1);
                if (made != null) { made.costZero = true; addCreatedCard(hand, made); }
            }
            if (r.catalogCombatStartRandomRetain && hand.size() < 10) {
                Card made = ContentCatalog.randomCardOfType(-1);
                if (made != null) { made.retain = true; addCreatedCard(hand, made); }
            }
            for (int j = 0; j < r.catalogStartCombatEtherealCards && hand.size() < 10; j++) {
                Card made = ContentCatalog.randomCardOfType(-1);
                if (made != null) { made.ethereal = true; addCreatedCard(hand, made); }
            }
            if (combatEnemies != null) {
                for (int j = 0; j < combatEnemies.length; j++) {
                    Enemy e = combatEnemies[j];
                    if (e == null || e.isDead()) continue;
                    e.vulnerable += r.catalogCombatStartVulnerable;
                    e.weak += r.catalogCombatStartWeak;
                    e.poison += r.catalogCombatStartPoison;
                    if (r.catalogCombatStartDamage > 0) e.takeDamage(r.catalogCombatStartDamage);
                }
            }
            if (r.catalogCombatStartFillEmptyPotions) {
                while (potions.size() < maxPotionSlots()) addPotion(Potion.roll());
            }
            if (r.catalogCombatStartChannelOrb > 0) {
                int count = r.catalogCombatStartChannelCount > 0 ? r.catalogCombatStartChannelCount : 1;
                for (int j = 0; j < count; j++) channelOrb(r.catalogCombatStartChannelOrb - 1);
            }
        }
        if (nextCombatStrengthCombats > 0) {
            gainStrength(nextCombatStrength);
            dexterity += nextCombatDexterity;
            nextCombatStrengthCombats--;
        }
        for (int i = 0; i < deck.size(); i++) {
            Card c = (Card) deck.elementAt(i);
            Card copy = c.copy();
            copy.enchantPlayedThisCombat = false;
            copy.enchantMomentumBonus = 0;
            drawPile.addElement(copy);
        }
        shuffleDrawPile();
        for (int i = drawPile.size() - 1; i >= 0; i--) {
            Card c = (Card) drawPile.elementAt(i);
            if (c.innate) {
                drawPile.removeElementAt(i);
                drawPile.insertElementAt(c, 0);
            }
        }
    }

    private static void shuffle(Vector v) {
        for (int i = v.size() - 1; i > 0; i--) {
            int j = RNG.nextInt(i + 1);
            Object tmp = v.elementAt(i);
            v.setElementAt(v.elementAt(j), i);
            v.setElementAt(tmp, j);
        }
    }

    private void shuffleDrawPile() {
        shuffle(drawPile);
        // Perfect Fit cards are placed on top whenever they are shuffled into
        // the draw pile.  All current callers have just moved cards into this
        // pile (opening deck, discard reshuffle, or hand shuffle), so moving
        // the marked cards after the randomization preserves the site rule.
        Vector perfectFit = new Vector();
        for (int i = drawPile.size() - 1; i >= 0; i--) {
            Card marked = (Card) drawPile.elementAt(i);
            if (marked.enchantPerfectFit) {
                perfectFit.addElement(marked);
                drawPile.removeElementAt(i);
            }
        }
        for (int i = perfectFit.size() - 1; i >= 0; i--)
            drawPile.insertElementAt(perfectFit.elementAt(i), 0);
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogShuffleBlock > 0) {
                block += r.catalogShuffleBlock;
                onBlockGained(r.catalogShuffleBlock);
            }
            if (r.catalogOnly && r.catalogSootOnShuffle)
                addCreatedCard(drawPile, Card.makeStatusSoot());
        }
        if (drawOnShuffle > 0 && !drawPile.isEmpty()) {
            int count = drawOnShuffle;
            drawOnShuffle = 0;
            drawCards(count);
        }
    }

    public void drawCards(int n) {
        for (int i = 0; i < n; i++) {
            if (hand.size() >= 10) return;
            if (drawPile.isEmpty()) {
                if (discardPile.isEmpty()) return;
                while (!discardPile.isEmpty()) {
                    drawPile.addElement(discardPile.elementAt(0));
                    discardPile.removeElementAt(0);
                }
                shuffleDrawPile();
            }
            Card c = (Card) drawPile.elementAt(0);
            drawPile.removeElementAt(0);
            cardsDrawnThisCombat++;
            if (c.damagePerDraw > 0) c.damage += c.damagePerDraw;
            if (drawEnergyThreshold > 0 && (cardsDrawnThisCombat % drawEnergyThreshold) == 0) {
                energy += drawEnergyAmount;
            }
            if (c.enchantCostRandomOnDraw && !c.catalogCostX && c.starCost == 0) {
                c.cost = RNG.nextInt(4);
            }
            if (c.costReductionOnDraw > 0 && c.cost > 0) c.cost -= c.costReductionOnDraw;
            hand.addElement(c);
            if (triggerDamageOnDrawThreshold > 0
                    && (cardsDrawnThisCombat % triggerDamageOnDrawThreshold) == 0)
                damageRandomEnemy(triggerDamageOnDrawAmount);
            // Status on-draw effects
            if (c.selfDamageOnDraw > 0) {
                takeDamage(c.selfDamageOnDraw);
            }
            if (c.energyLossOnDraw > 0) {
                energy -= c.energyLossOnDraw;
                if (energy < 0) energy = 0;
            }
            if (playStrikeOnDraw && cardContainsStrike(c) && hand.indexOf(c) >= 0) {
                Enemy target = randomLivingEnemy();
                if (target != null) playCard(hand.indexOf(c), target);
            }
        }
    }

    private boolean cardContainsStrike(Card c) {
        if (c == null) return false;
        String text = c.catalogDescription == null ? c.name : c.catalogDescription;
        return text != null && text.toLowerCase().indexOf("strike") >= 0;
    }

    private Enemy randomLivingEnemy() {
        if (combatEnemies == null) return null;
        int count = 0;
        for (int i = 0; i < combatEnemies.length; i++)
            if (combatEnemies[i] != null && !combatEnemies[i].isDead()) count++;
        if (count == 0) return null;
        int pick = RNG.nextInt(count);
        for (int i = 0; i < combatEnemies.length; i++) {
            Enemy e = combatEnemies[i];
            if (e == null || e.isDead()) continue;
            if (pick-- == 0) return e;
        }
        return null;
    }

    private void drawFromDiscard(int n) {
        while (n-- > 0 && !discardPile.isEmpty() && hand.size() < 10) {
            Card c = (Card) discardPile.elementAt(discardPile.size() - 1);
            discardPile.removeElementAt(discardPile.size() - 1);
            hand.addElement(c);
        }
    }

    /** Progress the Dowsing quest when the run enters a question-mark room. */
    public void enterQuestionRoom() {
        if (dowsingRoomsRemaining <= 0) return;
        dowsingRoomsRemaining--;
        if (dowsingRoomsRemaining == 0) {
            for (int i = 0; i < deck.size(); i++) {
                Card old = (Card) deck.elementAt(i);
                if ("dowsing-quest".equals(old.catalogId)) {
                    Card abundance = ContentCatalog.cardById("abundance-event");
                    if (abundance != null) {
                        if (old.upgraded) abundance.upgrade();
                        deck.setElementAt(abundance, i);
                    }
                    break;
                }
            }
        }
    }

    private void drawAllMatchingFromDiscard(int cost) {
        for (int i = discardPile.size() - 1; i >= 0 && hand.size() < 10; i--) {
            Card c = (Card) discardPile.elementAt(i);
            if (cost >= 0 && c.cost != cost) continue;
            discardPile.removeElementAt(i);
            hand.addElement(c);
        }
    }

    private void putDiscardCardOnDrawTop() {
        if (discardPile.isEmpty()) return;
        Card c = (Card) discardPile.elementAt(discardPile.size() - 1);
        discardPile.removeElementAt(discardPile.size() - 1);
        drawPile.insertElementAt(c, 0);
    }

    private void putHandCardOnDrawTop() {
        if (hand.isEmpty()) return;
        Card c = (Card) hand.elementAt(hand.size() - 1);
        hand.removeElementAt(hand.size() - 1);
        drawPile.insertElementAt(c, 0);
    }

    private Card generatedCard(String id) {
        Card c = ContentCatalog.cardById(id);
        if (c != null) return c;
        if ("dazed-status".equals(id)) return Card.makeStatusDazed();
        if ("wound-status".equals(id)) return Card.makeStatusWound();
        if ("burn-status".equals(id)) return Card.makeStatusBurn();
        if ("void-status".equals(id)) return Card.makeStatusVoid();
        if ("slimed-status".equals(id)) return Card.makeStatusSlimed();
        return null;
    }

    private void addCreatedCard(Vector pile, Card c) {
        if (c == null) return;
        pile.addElement(c);
        notifyCardCreated();
        if (c.type == Card.TYPE_STATUS && triggerDamageOnStatus > 0)
            damageAllEnemies(triggerDamageOnStatus);
    }

    private void addGenerated(Vector pile, String id, int count) {
        for (int i = 0; i < count; i++) {
            Card c = generatedCard(id);
            addCreatedCard(pile, c);
        }
    }

    private void upgradeDiscard(int count) {
        for (int i = discardPile.size() - 1; i >= 0 && count > 0; i--) {
            Card c = (Card) discardPile.elementAt(i);
            if (c.unplayable || c.upgraded) continue;
            c.upgrade();
            count--;
        }
    }

    private int pileIndex(Vector pile, boolean random, boolean attackOnly) {
        int matches = 0;
        for (int i = 0; i < pile.size(); i++) {
            Card c = (Card) pile.elementAt(i);
            if (!attackOnly || c.type == Card.TYPE_ATTACK) matches++;
        }
        if (matches == 0) return -1;
        int wanted = random ? RNG.nextInt(matches) : 0;
        for (int i = 0; i < pile.size(); i++) {
            Card c = (Card) pile.elementAt(i);
            if (!attackOnly || c.type == Card.TYPE_ATTACK) {
                if (wanted-- == 0) return i;
            }
        }
        return -1;
    }

    private void playCardsFromPile(Vector pile, int count, boolean random,
                                   boolean attackOnly, Enemy target, boolean exhaustOverride) {
        for (int i = 0; i < count; i++) {
            if (hand.size() >= 10) return;
            int index = pileIndex(pile, random, attackOnly);
            if (index < 0) return;
            Card played = (Card) pile.elementAt(index);
            pile.removeElementAt(index);
            boolean oldCostZero = played.costZero;
            boolean oldExhaust = played.exhaust;
            played.costZero = true;
            if (exhaustOverride) played.exhaust = true;
            hand.addElement(played);
            playCard(hand.size() - 1, target);
            played.costZero = oldCostZero;
            played.exhaust = oldExhaust;
        }
    }

    public int calculateCardDamage(Card c, Enemy target) {
        if (c == null) return 0;
        int lowHpStrength = 0;
        if (hp * 2 <= maxHp) {
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly && r.catalogLowHpStrength > lowHpStrength)
                    lowHpStrength = r.catalogLowHpStrength;
            }
        }
        int baseDamage = c.bodySlam ? block : c.damage + strength * c.strengthBonusMult;
        int value = baseDamage + c.enchantDamageBonus + c.enchantMomentumBonus
                + strength + lowHpStrength + c.starCost * 3;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            if (r.catalogEnchantedAttackDamage > 0 && c.enchantmentId != null
                    && c.type == Card.TYPE_ATTACK)
                value += r.catalogEnchantedAttackDamage;
            if (r.catalogStrikeDamageBonus > 0 && c.catalogId != null
                    && c.catalogId.indexOf("strike") >= 0)
                value += r.catalogStrikeDamageBonus;
            if (r.catalogUpgradedAttackDamage > 0 && c.upgraded && c.type == Card.TYPE_ATTACK)
                value += r.catalogUpgradedAttackDamage;
        }
        if (c.enchantFirstPlayDamage > 0 && !c.enchantPlayedThisCombat) {
            value += c.enchantFirstPlayDamage;
        }
        if (c.damagePerExhaust > 0) value += c.damagePerExhaust * exhaustPile.size();
        if (c.damagePerOrb > 0) value += c.damagePerOrb * orbs.size();
        if (c.damagePerMinion > 0) value += c.damagePerMinion * minions.size();
        if (c.damagePerEtherealCombat > 0) value += c.damagePerEtherealCombat * etherealCardsPlayedThisCombat;
        if (c.damagePerCombatCard > 0) value += c.damagePerCombatCard * cardsPlayedThisCombat;
        if (c.damagePerVulnerable > 0 && target != null) value += c.damagePerVulnerable * target.vulnerable;
        if (c.damagePerSoul > 0) {
            int souls = 0;
            for (int i = 0; i < exhaustPile.size(); i++) {
                Card exhausted = (Card)exhaustPile.elementAt(i);
                String id = exhausted.catalogId;
                if (id != null && id.indexOf("soul") >= 0) souls++;
            }
            value += c.damagePerSoul * souls;
        }
        if (c.damageEqualEnemyDoom && target != null) value = target.doom;
        if (c.enchantMultiplierPercent > 0) {
            value = value * c.enchantMultiplierPercent / 100;
        }
        if (isSovereignBlade(c) && sovereignBladeDoubleDamage) value *= 2;
        return value;
    }

    /** The Boot raises small unblocked attack hits to its catalog minimum. */
    public int applyCatalogAttackDamageFloor(int amount) {
        int minimum = 0;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogMinUnblockedAttackDamage > minimum)
                minimum = r.catalogMinUnblockedAttackDamage;
        }
        return amount > 0 && amount < minimum ? minimum : amount;
    }

    public int catalogXEffectValue(int paidCost) {
        int bonus = 0;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogXEffectBonus > bonus) bonus = r.catalogXEffectBonus;
        }
        return paidCost + bonus;
    }

    private void resolveFirstPlayEnchantment(Card c, Enemy target) {
        if (c == null) return;
        // Momentum is explicitly a per-play combat bonus, unlike Swift,
        // Sown, Vigor and Corrupted which only resolve on the first play.
        if (c.enchantMomentumGain > 0)
            c.enchantMomentumBonus += c.enchantMomentumGain;
        if (c.enchantPlayedThisCombat) return;
        c.enchantPlayedThisCombat = true;
        if (c.enchantFirstPlayDraw > 0) drawCards(c.enchantFirstPlayDraw);
        if (c.enchantFirstPlayEnergy > 0) energy += c.enchantFirstPlayEnergy;
        if (c.enchantSelfDamage > 0) takeDamage(c.enchantSelfDamage);
        if (c.enchantWeak > 0 && target != null) {
            target.weak += c.enchantWeak;
            onEnemyDebuffApplied(target);
        }
    }

    /** Replays the ordinary, deterministic portion of a Glam/Spiral card.
     *  It deliberately does not charge energy or create another replay. */
    public void replayEnchantedCard(Card c, Enemy target, Enemy[] foes) {
        if (c == null || c.enchantReplayCount <= 0) return;
        c.enchantReplayCount = 0;
        if (c.hitAll && foes != null) {
            for (int i = 0; i < foes.length; i++) {
                Enemy e = foes[i];
                if (e != null && !e.isDead() && c.type == Card.TYPE_ATTACK) {
                    int repeat = c.hits < 1 ? 1 : c.hits;
                    for (int h = 0; h < repeat; h++)
                        e.takeDamage(applyCatalogAttackDamageFloor(calculateCardDamage(c, e)));
                }
            }
        } else if (target != null && c.type == Card.TYPE_ATTACK) {
            int repeat = c.hits < 1 ? 1 : c.hits;
            for (int h = 0; h < repeat; h++)
                target.takeDamage(applyCatalogAttackDamageFloor(calculateCardDamage(c, target)));
        }
        if (c.block > 0 || c.enchantBlockBonus > 0) {
            int b = c.block + c.enchantBlockBonus + dexterity;
            if (isSovereignBlade(c)) b *= c.hits;
            if (frail > 0) b = b * 3 / 4;
            if (doomAppliedThisTurn) b += c.bonusBlockIfDoomApplied;
            b = applyCardBlockRelic(b);
            block += b;
            feedback(CombatVfx.SHIELD, null, b);
            onBlockGained(b);
        }
        if (c.platingAmount > 0) plating += c.platingAmount;
        if (target != null) {
            if (c.vulnerableAmount > 0) {
                target.vulnerable += c.vulnerableAmount;
            feedback(CombatVfx.EXPOSE, target, c.vulnerableAmount);
                onEnemyDebuffApplied(target);
                if (triggerDrawOnVulnerable > 0) drawCards(triggerDrawOnVulnerable);
            }
            if (c.weakAmount > 0) {
                target.weak += c.weakAmount;
            feedback(CombatVfx.WEAK, target, c.weakAmount);
                onEnemyDebuffApplied(target);
            }
            if (c.poisonAmount > 0) {
                target.poison += c.poisonAmount * (c.hits < 1 ? 1 : c.hits);
                onEnemyDebuffApplied(target);
            }
            if (c.doomAdd > 0) {
                target.doom += c.doomAdd;
                onEnemyDebuffApplied(target);
                doomAppliedThisTurn = true;
            }
        }
        if (c.strengthAmount > 0) gainStrength(c.strengthAmount);
        if (c.dexterityAmount > 0) dexterity += c.dexterityAmount;
        if (c.energyAmount > 0) energy += c.energyAmount;
        if (c.drawAmount > 0) drawCards(c.drawAmount);
        if (c.healAmount > 0) heal(c.healAmount);
        if (c.selfDamageAmount > 0) takeDamage(c.selfDamageAmount);
        if (c.channelOrb > 0) channelOrb(c.channelOrb - 1);
        if (c.starGain > 0) gainStars(c.starGain);
    }

    public int shivDamageFor(Card card) {
        if (card == null || !isShivCard(card)) return 0;
        return shivDamageBonus;
    }

    private boolean isShivCard(Card card) {
        if (card == null) return false;
        if ("shiv-token".equals(card.catalogId)) return true;
        return card.shivHitAll || (card.name != null
                && (card.name.indexOf("小刀") >= 0 || "Shiv".equalsIgnoreCase(card.name)));
    }

    private Card makeShiv(boolean hitAll, String enchantmentId) {
        Card shiv = new Card("小刀", Card.TYPE_ATTACK, 0);
        shiv.catalogId = "shiv-token";
        shiv.damage = 4;
        shiv.exhaust = true;
        shiv.rarity = Card.RARITY_COMMON;
        shiv.shivHitAll = hitAll;
        shiv.hitAll = hitAll;
        if (enchantmentId != null && enchantmentId.length() > 0)
            Enchantment.apply(shiv, enchantmentId, 1);
        return shiv;
    }

    private boolean isSovereignBlade(Card card) {
        return card != null && (card.sovereignBladeToken
                || "sovereign-blade-token".equals(card.catalogId));
    }

    private Card makeSovereignBlade() {
        Card blade = new Card("君王之剑", Card.TYPE_ATTACK, 2);
        blade.catalogId = "sovereign-blade-token";
        blade.catalogDescription = "保留。造成10点伤害。";
        blade.catalogDescriptionUpgraded = blade.catalogDescription;
        blade.sovereignBladeToken = true;
        blade.retain = true;
        blade.damage = 10;
        updateSovereignBladeModifiers(blade);
        return blade;
    }

    private void updateSovereignBladeModifiers(Card blade) {
        if (blade == null) return;
        blade.sovereignBladeToken = true;
        blade.retain = true;
        blade.block = sovereignBladeBlock;
        blade.hits = 1 + sovereignBladeReplay;
        blade.hitAll = sovereignBladeAllEnemies;
    }

    private void updateAllSovereignBlades() {
        Vector[] piles = new Vector[]{hand, drawPile, discardPile, exhaustPile};
        for (int p = 0; p < piles.length; p++) {
            Vector pile = piles[p];
            for (int i = 0; i < pile.size(); i++) {
                Card card = (Card) pile.elementAt(i);
                if (isSovereignBlade(card)) updateSovereignBladeModifiers(card);
            }
        }
    }

    /** Apply Forge: create the first blade, or grow the existing copy in every pile. */
    public void applyForge(int amount) {
        if (amount <= 0) return;
        boolean found = false;
        Vector[] piles = new Vector[]{hand, drawPile, discardPile, exhaustPile};
        for (int p = 0; p < piles.length; p++) {
            Vector pile = piles[p];
            for (int i = 0; i < pile.size(); i++) {
                Card card = (Card) pile.elementAt(i);
                if (isSovereignBlade(card)) {
                    found = true;
                    card.damage += amount;
                    updateSovereignBladeModifiers(card);
                }
            }
        }
        forge += amount;
        if (!found && hand.size() < 10) {
            Card blade = makeSovereignBlade();
            blade.damage += amount;
            addCreatedCard(hand, blade);
        }
    }

    /** Retrieve the existing Sovereign Blade from any combat pile. */
    public boolean retrieveSovereignBlade() {
        for (int i = 0; i < hand.size(); i++)
            if (isSovereignBlade((Card) hand.elementAt(i))) return true;
        Vector[] piles = new Vector[]{drawPile, discardPile, exhaustPile};
        for (int p = 0; p < piles.length; p++) {
            Vector pile = piles[p];
            for (int i = pile.size() - 1; i >= 0; i--) {
                Card card = (Card) pile.elementAt(i);
                if (isSovereignBlade(card)) {
                    if (hand.size() >= 10) return false;
                    pile.removeElementAt(i);
                    hand.addElement(card);
                    return true;
                }
            }
        }
        return false;
    }

    public void playCard(int handIdx, Enemy target) {
        if(vfx==null) {playCardImpl(handIdx,target);return;}
        if(handIdx<0 || handIdx>=hand.size())return;
        Card card=(Card)hand.elementAt(handIdx);
        int context=vfx.push(CombatVfx.cardKind(card,charId),CombatVfx.PLAYER);
        int before=vfx.size(),played=cardsPlayedThisTurn;
        try {
            playCardImpl(handIdx,target);
            if(cardsPlayedThisTurn>played && before==vfx.size())
                vfx.emit(vfx.kind,CombatVfx.PLAYER,target==null?CombatVfx.PLAYER:target.vfxIndex,0,0,CombatVfx.STATUS);
        } finally {vfx.pop(context);}
    }

    /** Pure quote shared by the hand, inspector and resolver. */
    public int energyCost(Card c) {
        if (c.freeOnTurn == combatTurnNumber) return 0;
        boolean freeByCatalogRelic = false;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogFreeCardTurnThreshold > 0
                    && cardsPlayedThisTurn + 1 == r.catalogFreeCardTurnThreshold) {
                freeByCatalogRelic = true;
                break;
            }
        }
        int paidCost = (c.costZero || freeByCatalogRelic) ? 0
                : (c.catalogCostX ? energy : c.cost);
        if (!c.costZero && !c.catalogCostX) {
            if (c.costReductionPerTurn > 0) {
                int count = c.costReductionPerTurnType == Card.TYPE_ATTACK ? attacksPlayedThisTurn
                        : c.costReductionPerTurnType == Card.TYPE_SKILL ? skillsPlayedThisTurn
                        : c.costReductionPerTurnType == Card.TYPE_POWER ? powersPlayedThisTurn : 0;
                paidCost -= count * c.costReductionPerTurn;
            }
            if (c.costReductionPerEtherealCombat > 0) {
                paidCost -= etherealCardsPlayedThisCombat * c.costReductionPerEtherealCombat;
            }
            if (c.costReductionPerExhaustCombat > 0) {
                paidCost -= cardsExhaustedThisCombat * c.costReductionPerExhaustCombat;
            }
            if (c.type == Card.TYPE_POWER && powerCostReduction > 0) {
                paidCost -= powerCostReduction;
            }
            if (paidCost < 0) paidCost = 0;
        }
        return paidCost;
    }

    public String playRestriction(Card c) {
        if (c.unplayable) return "这张牌无法打出";
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogMaxCardsPerTurn > 0
                    && cardsPlayedThisTurn >= r.catalogMaxCardsPerTurn) return "已达到本回合出牌上限";
        }
        if (energyCost(c) > energy) return "能量不足";
        if (c.starCost > stars) return "星辰不足";
        return null;
    }

    private void playCardImpl(int handIdx, Enemy target) {
        if (handIdx < 0 || handIdx >= hand.size() || playRestriction((Card)hand.elementAt(handIdx)) != null) {
            deferHandTransformSelection = false;
            deferDrawTransformSelection = false;
            return;
        }
        Card c = (Card)hand.elementAt(handIdx);
        if (c.hitAll || c.randomHits()) target = null;
        int paidCost = energyCost(c);
        int effectX = c.catalogCostStarX ? stars : c.catalogCostX ? catalogXEffectValue(energy) : paidCost;
        energy -= paidCost;
        currentCardPaidCost = paidCost;
        stars -= c.catalogCostStarX ? stars : c.starCost;
        hand.removeElementAt(handIdx);
        if (slySkills && c.type == Card.TYPE_SKILL) c.sly = true;
        int cardOrder = cardsPlayedThisTurn;
        cardsPlayedThisTurn++;
        cardsPlayedThisCombat++;
        if (c.type == Card.TYPE_ATTACK) attacksPlayedThisTurn++;
        else if (c.type == Card.TYPE_SKILL) {
            skillsPlayedThisTurn++;
            skillsPlayedThisCombat++;
        }
        else if (c.type == Card.TYPE_POWER) powersPlayedThisTurn++;
        if (c.type == Card.TYPE_ATTACK && copyThirdAttackOnThirdAttack
                && attacksPlayedThisTurn == 3 && hand.size() < 10) {
            addCreatedCard(hand, c.copy());
        }
        if (c.ethereal) etherealCardsPlayedThisCombat++;
        applyCatalogRelicCardTriggers(c, paidCost);
        int replayCount = 0;
        if (!resolvingReplay) {
            if (repeatNextType >= 0 && c.type == repeatNextType) {
                replayCount = 1;
                repeatNextType = -1;
            } else if (repeatFirstCardEachTurn && cardOrder == 0) {
                replayCount = 1;
            }
        }
        if (c.shuffleHandIntoDraw) {
            while (!hand.isEmpty()) {
                drawPile.addElement(hand.elementAt(0));
                hand.removeElementAt(0);
            }
            shuffleDrawPile();
        }
        if (c.copyHandCount > 0) {
            Card source = null;
            for (int i = 0; i < hand.size(); i++) {
                Card candidate = (Card) hand.elementAt(i);
                if (c.copyHandColorlessOnly && "Colorless".equals(candidate.catalogCharacter)) {
                    source = candidate; break;
                }
                if (!c.copyHandColorlessOnly && c.copyHandType < 0
                        && (candidate.type == Card.TYPE_ATTACK || candidate.type == Card.TYPE_POWER)) {
                    source = candidate; break;
                }
                if (!c.copyHandColorlessOnly && c.copyHandType >= 0 && candidate.type == c.copyHandType) {
                    source = candidate; break;
                }
            }
            if (source != null) {
                for (int i = 0; i < c.copyHandCount && hand.size() < 10; i++)
                    addCreatedCard(hand, source.copy());
            }
        }

        int attackVigor = c.type == Card.TYPE_ATTACK ? vigor : 0;
        if (c.type == Card.TYPE_ATTACK) vigor = 0;
        if (c.doubleStrength) {
            int gain = strength;
            strength += gain;
            feedback(CombatVfx.MIGHT, null, gain);
        }
        if (c.dealsAttackDamage()) {
            int repeat = c.xRepeat ? effectX : Math.max(1, c.hits);
            if ("heavenly-drill-the-regent".equals(c.catalogId) && repeat >= 4) repeat *= 2;
            repeat += attackBonusHits;
            int drained = 0;
            if (c.hitAll && combatEnemies != null) {
                for (int i=0; i<combatEnemies.length; i++)
                    drained += strike(c, combatEnemies[i], repeat, attackVigor);
            } else if (c.randomHits()) {
                for (int i=0; i<repeat; i++) {
                    Enemy victim = randomLivingEnemy();
                    if (victim == null) break;
                    drained += strike(c, victim, 1, attackVigor);
                }
            } else drained = strike(c, target, repeat, attackVigor);
            if (c.lifesteal && drained > 0) heal(drained);
        }
        if ("malaise-silent".equals(c.catalogId) && target != null) {
            int loss = effectX + (c.upgraded ? 1 : 0);
            if (loss > 0) {
                target.strength -= loss;
                target.weak += loss;
                feedback(CombatVfx.WEAK, target, loss);
                onEnemyDebuffApplied(target);
            }
        }
        boolean firstEnchant = !c.enchantPlayedThisCombat;
        resolveFirstPlayEnchantment(c, target);
        if (c.block > 0 || c.enchantBlockBonus > 0) {
            int b = c.block + c.enchantBlockBonus + dexterity;
            if (isSovereignBlade(c)) b *= c.hits;
            if (frail > 0) b = b * 3 / 4;
            if (doomAppliedThisTurn) b += c.bonusBlockIfDoomApplied;
            b = applyCardBlockRelic(b);
            block += b;
            feedback(CombatVfx.SHIELD, null, b);
            onBlockGained(b);
        }
        if (c.platingAmount > 0) plating += c.platingAmount;
        if (c.vulnerableAmount > 0 && target != null) {
            target.vulnerable += c.vulnerableAmount;
            feedback(CombatVfx.EXPOSE, target, c.vulnerableAmount);
            onEnemyDebuffApplied(target);
            if (triggerDrawOnVulnerable > 0) drawCards(triggerDrawOnVulnerable);
        }
        if (c.weakAmount > 0 && target != null) {
            target.weak += c.weakAmount;
            feedback(CombatVfx.WEAK, target, c.weakAmount);
            onEnemyDebuffApplied(target);
        }
        if (c.poisonAmount > 0) {
            if (c.type == Card.TYPE_POWER) {
                poisonPerTurn += c.poisonAmount;
            } else if (target != null) {
                int poisonHits = c.hits < 1 ? 1 : c.hits;
                target.poison += c.poisonAmount * poisonHits;
                feedback(CombatVfx.POISON, target, c.poisonAmount * poisonHits);
                onEnemyDebuffApplied(target);
            }
        }
        if (c.strengthAmount > 0) {
            if (c.type == Card.TYPE_POWER) {
                strengthPerTurn += c.strengthAmount;
            } else {
                int oldStrength = strength;
                gainStrength(c.strengthAmount);
                feedback(CombatVfx.MIGHT, null, strength - oldStrength);
            }
        }
        if (c.dexterityAmount > 0) {
            dexterity += c.dexterityAmount;
            feedback(CombatVfx.AGILITY, null, c.dexterityAmount);
        }
        if (c.energyAmount > 0) {
            if (c.startTurnEnergy) energyPerTurn += c.energyAmount;
            else {
                energy += c.energyAmount;
                feedback(CombatVfx.ENERGY, null, c.energyAmount);
            }
        }
        if (c.nextTurnEnergy > 0) nextTurnEnergy += c.nextTurnEnergy;
        if (c.nextTurnBlock > 0) nextTurnBlock += c.nextTurnBlock;
        if (c.nextTurnDraw > 0) drawNextTurn += c.nextTurnDraw;
        if (c.nextTurnStars > 0) nextTurnStars += c.nextTurnStars;
        if (c.retainBlockNextTurn) blockPersistNextTurn = true;
        if (c.retainHandThisTurn) retainHandThisTurn = true;
        if (c.returnToHandNextTurn) returnCardNextTurn = c;
        if (c.startTurnDraw > 0) drawPerTurn += c.startTurnDraw;
        if (c.startTurnBlock > 0) blockPerTurn += c.startTurnBlock;
        if (c.startTurnDoom > 0) doomPerTurn += c.startTurnDoom;
        if (c.startTurnPoison > 0) poisonPerTurn += c.startTurnPoison;
        if (c.startTurnChannelOrb > 0) {
            channelOrbPerTurn = c.startTurnChannelOrb;
            channelCountPerTurn += c.startTurnChannelCount > 0 ? c.startTurnChannelCount : 1;
        }
        if (c.startTurnCreateCount > 0) {
            createPerTurn += c.startTurnCreateCount;
            createTypePerTurn = c.startTurnCreateType;
            createPerTurnColorlessOnly = c.startTurnCreateColorlessOnly;
            createPerTurnUpgraded = c.startTurnCreateUpgraded;
        }
        if (c.startTurnShivCount > 0) shivPerTurn += c.startTurnShivCount;
        if (c.startTurnDiscardCount > 0) discardPerTurn += c.startTurnDiscardCount;
        if (c.startTurnTransformHandCount > 0) {
            transformPerTurn += c.startTurnTransformHandCount;
            transformPerTurnTargetId = c.transformCardId;
        }
        if (c.evokeLeftmostAtEndTurn) evokeLeftmostAtEndTurn = true;
        if (c.endCombatGold > 0) endCombatGold += c.endCombatGold;
        if (c.drawEnergyThreshold > 0) {
            drawEnergyThreshold = c.drawEnergyThreshold;
            drawEnergyAmount = c.drawEnergyAmount;
        }
        if (c.drawAmount > 0) {
            if (!c.drawIfFirstCard || cardOrder == 0) {
                if (!c.fromDiscard) {
                    int beforeDraw = cardsDrawnThisCombat;
                    drawCards(c.drawAmount);
                    feedback(CombatVfx.DRAW, null, cardsDrawnThisCombat - beforeDraw);
                }
            }
        }
        if (c.createCardCount > 0) {
            for (int i = 0; i < c.createCardCount; i++) {
                if (!c.createCardToDrawPile && hand.size() >= 10) break;
                Card made = ContentCatalog.randomCardOfType(c.createCardType, c.createCardColorlessOnly);
                if (made != null) {
                    if (c.createCardUpgraded) made.upgrade();
                    if (c.createCardCostZero) made.costZero = true;
                    if (c.createCardToDrawPile) addCreatedCard(drawPile, made);
                    else addCreatedCard(hand, made);
                }
            }
        }
        if (c.copyToDiscard) discardPile.addElement(c.copy());
        if (c.barricade) barricade = true;
        if (c.startTurnForge) startTurnForge += c.forgeAmount;
        if (c.startTurnVigor > 0) startTurnVigor += c.startTurnVigor;
        if (c.makeSkillsSly) slySkills = true;
        if (c.grantSlyToSkill) {
            for (int i = 0; i < hand.size(); i++) {
                Card candidate = (Card) hand.elementAt(i);
                if (candidate.type == Card.TYPE_SKILL) {
                    candidate.sly = true;
                    candidate.slyTemporary = true;
                    break;
                }
            }
        }
        if (c.startTurnDiscardAttack) startTurnDiscardAttack = true;
        if (c.shivDamageBonus > 0) shivDamageBonus += c.shivDamageBonus;
        if (c.grantsShivHitAll) shivHitsAll = true;
        // Shiv: add shivCount copies of a 0-cost 4-damage attack to hand
        if (c.shivCount > 0) {
            for (int i = 0; i < c.shivCount && hand.size() < 10; i++) {
                addCreatedCard(hand, makeShiv(shivHitsAll, c.shivEnchantmentId));
            }
        }
        // Channel orb
        if (c.channelOrb > 0) {
            int orbType = c.channelOrb - 1; // 0=ice, 1=lightning, 2=dark, 3=plasma
            int channels = c.xChannel ? effectX + c.xChannelBonus
                    : c.channelPerEnemy && combatEnemies != null ? combatEnemies.length : Math.max(1, c.channelCount);
            for (int i = 0; i < channels; i++) channelOrb(orbType);
        }
        // Stars (Regent resource), capped at 10
        if (c.starGain > 0) gainStars(c.starGain);
        if (c.hitAll && combatEnemies != null) {
            for (int i=0; i<combatEnemies.length; i++) {
                Enemy foe = combatEnemies[i];
                if (foe == null || foe.isDead()) continue;
                if (c.doomAdd > 0) applyDoom(foe, c.doomAdd);
                if (firstEnchant && c.enchantWeak > 0) {
                    foe.weak += c.enchantWeak;
                    feedback(CombatVfx.WEAK, foe, c.enchantWeak);
                    onEnemyDebuffApplied(foe);
                }
            }
        } else if (c.doomAdd > 0) {
            if (target != null) applyDoom(target, c.doomAdd);
            else doom += c.doomAdd;
        }
        if (c.focusAmount > 0) {
            focus += c.focusAmount;
            feedback(CombatVfx.FOCUS, null, c.focusAmount);
        }
        // Summon minions (Necrobinder)
        boolean dirge = "dirge-necrobinder".equals(c.catalogId);
        int summons = dirge ? effectX * (c.upgraded ? 4 : 3) : c.minionAdd;
        if (summons > 0 && minions.size() < 4) {
            int oldCount = minions.size();
            for (int i = 0; i < summons && minions.size() < 4; i++) {
                minions.addElement(new Minion("骷髅", 6 + strength, 3 + strength));
            }
            feedback(CombatVfx.GHOST, null, minions.size()-oldCount);
        }
        if (dirge) {
            for (int i=0;i<effectX;i++) {
                Card soul=generatedCard("soul-token");
                if (soul!=null && c.upgraded) soul.upgrade();
                addCreatedCard(drawPile, soul);
            }
        }

        if (c.evokeRightmostX) {
            int times = effectX + (c.upgraded ? 1 : 0);
            if (times > 0) evokeRightmostAndResolve(times);
        }
        currentCardPaidCost = paidCost;
        applyCatalogUtilityEffects(c, target, combatEnemies, effectX);
        replayEnchantedCard(c, target, combatEnemies);

        applyActiveCardTriggers(c, target, paidCost);
        if (chokeDamageThisTurn > 0) {
            Enemy chokeTarget = target;
            if (chokeTarget == null && combatEnemies != null) {
                for (int i = 0; i < combatEnemies.length; i++) {
                    if (combatEnemies[i] != null && !combatEnemies[i].isDead()) {
                        chokeTarget = combatEnemies[i]; break;
                    }
                }
            }
            if (chokeTarget != null) {
                chokeTarget.loseHp(chokeDamageThisTurn,CombatVfx.DARK);
            }
        }
        if (c.triggerLightningPassiveCount > 0 && target != null) {
            for (int n = 0; n < c.triggerLightningPassiveCount; n++) {
                for (int i = 0; i < orbs.size(); i++) {
                    Orb orb = (Orb) orbs.elementAt(i);
                    if (orb.type == Orb.T_LIGHTNING && !target.isDead()) {
                        int context=vfx==null?0:vfx.push(CombatVfx.LIGHTNING,CombatVfx.ORB-i);
                        target.takeDamage(3 + focus);
                        if(vfx!=null)vfx.pop(context);
                    }
                }
            }
        }
        if (c.triggerDarkPassiveCount > 0) {
            for (int n = 0; n < c.triggerDarkPassiveCount; n++) {
                for (int i = 0; i < orbs.size(); i++) {
                    Orb orb = (Orb) orbs.elementAt(i);
                    if (orb.type == Orb.T_DARK) orb.applyPassive(this, combatEnemies);
                }
            }
        }
        activateCardTriggers(c);

        if (!resolvingReplay) {
            if (c.repeatNextType >= 0) repeatNextType = c.repeatNextType;
            if (c.repeatFirstCardEachTurn) repeatFirstCardEachTurn = true;
            // Reinsert a zero-cost copy so the ordinary card resolver handles
            // attacks, statuses, draw, channeling and discard consistently.
            // The guard prevents a replay from recursively consuming itself.
            if (replayCount > 0 && hand.size() < 10) {
                Card replay = c.copy();
                replay.costZero = true;
                replay.starCost = 0;
                addCreatedCard(hand, replay);
                resolvingReplay = true;
                playCard(hand.size() - 1, target);
                resolvingReplay = false;
            }
        }

        processEnemyDeathRewards();

        if (c.returnToDrawTop) {
            drawPile.insertElementAt(c, 0);
        } else if (c.eternal) {
            drawPile.addElement(c);
        } else if (c.exhaust) {
            onCardExhausted(c);
            exhaustPile.addElement(c);
        } else if (c.type == Card.TYPE_POWER || c.removeFromCombat) {
            // removed from play
        } else {
            discardPile.addElement(c);
        }
        if (c.barricade) barricade = true;
        if (c.enemyStrengthLoss > 0 && target != null) target.strength -= c.enemyStrengthLoss;
        if (c.enemyFocusLoss > 0 && target != null) target.focus -= c.enemyFocusLoss;
        if (c.permanentDamageGain > 0) c.damage += c.permanentDamageGain;
    }

    private void activateCardTriggers(Card c) {
        if (c == null) return;
        if (c.triggerBlockOnAttack > 0) triggerBlockOnAttack += c.triggerBlockOnAttack;
        if (c.triggerStrengthOnCard > 0) triggerStrengthOnCard += c.triggerStrengthOnCard;
        if (c.triggerBlockOnExpensiveCard > 0) {
            triggerBlockOnExpensiveCard += c.triggerBlockOnExpensiveCard;
            if (c.triggerExpensiveCardCost > triggerExpensiveCardCost) triggerExpensiveCardCost = c.triggerExpensiveCardCost;
        }
        if (c.triggerDrawOnVulnerable > 0) triggerDrawOnVulnerable += c.triggerDrawOnVulnerable;
        if (c.triggerDrawOnExhaust > 0) triggerDrawOnExhaust += c.triggerDrawOnExhaust;
        if (c.triggerBlockOnExhaust > 0) triggerBlockOnExhaust += c.triggerBlockOnExhaust;
        if (c.triggerPoisonOnAttack > 0) triggerPoisonOnAttack += c.triggerPoisonOnAttack;
        if (c.triggerDamageOnBlock > 0) triggerDamageOnBlock += c.triggerDamageOnBlock;
        if (c.triggerDamageOnCard > 0) triggerDamageOnCard += c.triggerDamageOnCard;
        if (c.triggerDamageOnDebuff > 0) triggerDamageOnDebuff += c.triggerDamageOnDebuff;
        if (c.triggerDamageOnStatus > 0) triggerDamageOnStatus += c.triggerDamageOnStatus;
        if (c.triggerDamageOnDrawThreshold > 0) {
            triggerDamageOnDrawThreshold = c.triggerDamageOnDrawThreshold;
            triggerDamageOnDrawAmount = c.triggerDamageOnDrawAmount;
        }
        if (c.drawOnShuffle > 0) drawOnShuffle += c.drawOnShuffle;
        if (c.playStrikeOnDraw) playStrikeOnDraw = true;
        if (c.endCombatRemoveCard) endCombatRemoveCharges++;
        if (c.endTurnPlayRandomAttackCount > 0)
            endTurnPlayRandomAttackCount += c.endTurnPlayRandomAttackCount;
        if (c.triggerDamageOnEvokeLightning > 0)
            triggerDamageOnEvokeLightning += c.triggerDamageOnEvokeLightning;
        if (c.triggerEnergyOnPower > 0) triggerEnergyOnPower += c.triggerEnergyOnPower;
        if (c.triggerStrengthOnLoseHp > 0) triggerStrengthOnLoseHp += c.triggerStrengthOnLoseHp;
        if (c.triggerCreateAttackOnAttack > 0) triggerCreateAttackOnAttack += c.triggerCreateAttackOnAttack;
        if (c.copyThirdAttackOnThirdAttack) copyThirdAttackOnThirdAttack = true;
        if (c.triggerLightningOnPower > 0) triggerLightningOnPower += c.triggerLightningOnPower;
    }

    private void applyActiveCardTriggers(Card c, Enemy target, int paidCost) {
        if (c == null) return;
        if (c.type == Card.TYPE_ATTACK) {
            if (triggerBlockOnAttack > 0) {
                block += triggerBlockOnAttack;
                onBlockGained(triggerBlockOnAttack);
            }
            if (triggerPoisonOnAttack > 0 && target != null && !target.isDead()) {
                target.poison += triggerPoisonOnAttack;
                onEnemyDebuffApplied(target);
            }
            if (triggerCreateAttackOnAttack > 0) {
                for (int i = 0; i < triggerCreateAttackOnAttack && hand.size() < 10; i++)
                    addCreatedCard(hand, ContentCatalog.randomCardOfType(Card.TYPE_ATTACK));
            }
        }
        if (triggerStrengthOnCard > 0) gainStrength(triggerStrengthOnCard);
        if (triggerBlockOnExpensiveCard > 0 && c.cost >= triggerExpensiveCardCost) {
            block += triggerBlockOnExpensiveCard;
            onBlockGained(triggerBlockOnExpensiveCard);
        }
        if (triggerEnergyOnPower > 0 && c.type == Card.TYPE_POWER) energy += triggerEnergyOnPower;
        if (triggerLightningOnPower > 0 && c.type == Card.TYPE_POWER) {
            for (int i = 0; i < triggerLightningOnPower; i++) channelOrb(1);
        }
        if (triggerDamageOnCard > 0) damageRandomEnemy(triggerDamageOnCard);
    }

    /** Resolve effects that fire once for each enemy debuff applied. */
    public void onEnemyDebuffApplied(Enemy target) {
        if (target != null && !target.isDead() && triggerDamageOnDebuff > 0)
            target.takeDamage(triggerDamageOnDebuff);
    }

    public void onCardExhausted(Card exhausted) {
        cardsExhaustedThisCombat++;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            if (r.catalogExhaustDamageAll > 0) damageAllEnemies(r.catalogExhaustDamageAll);
            if (r.catalogExhaustStrength > 0) gainStrength(r.catalogExhaustStrength);
        }
        if (triggerDrawOnExhaust > 0) drawCards(triggerDrawOnExhaust);
        if (triggerBlockOnExhaust > 0) onBlockGained(triggerBlockOnExhaust);
        if (!catalogFirstExhaustSkillTriggered && exhausted != null && exhausted.type == Card.TYPE_SKILL
                && hand.size() < 10) {
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly && r.catalogFirstExhaustSkillCopy) {
                    addCreatedCard(hand, exhausted.copy());
                    catalogFirstExhaustSkillTriggered = true;
                    break;
                }
            }
        }
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly || r.catalogExhaustThreshold <= 0) continue;
            if ((cardsExhaustedThisCombat % r.catalogExhaustThreshold) == 0)
                drawCards(r.catalogExhaustDraw > 0 ? r.catalogExhaustDraw : 1);
        }
    }

    private void notifyCardDiscarded() {
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            if (r.catalogDiscardDamage > 0) damageRandomEnemy(r.catalogDiscardDamage);
            if (r.catalogDiscardBlock > 0) {
                block += r.catalogDiscardBlock;
                onBlockGained(r.catalogDiscardBlock);
            }
        }
    }

    /** Discard a hand card and resolve its Sly keyword when appropriate. */
    private void discardCardFromHand(int index, Enemy target) {
        if (index < 0 || index >= hand.size()) return;
        Card discarded = (Card) hand.elementAt(index);
        hand.removeElementAt(index);
        discardPile.addElement(discarded);
        notifyCardDiscarded();
        if (discarded.sly && !resolvingSly) {
            discardPile.removeElementAt(discardPile.size() - 1);
            discarded.costZero = true;
            hand.addElement(discarded);
            resolvingSly = true;
            playCard(hand.size() - 1, target);
            resolvingSly = false;
        }
    }

    private void clearTemporarySly() {
        Vector[] piles = new Vector[]{hand, drawPile, discardPile, exhaustPile};
        for (int p = 0; p < piles.length; p++) {
            Vector pile = piles[p];
            for (int i = 0; i < pile.size(); i++) {
                Card c = (Card) pile.elementAt(i);
                if (c.slyTemporary) { c.sly = false; c.slyTemporary = false; }
            }
        }
    }

    /** Apply reliable site relic triggers driven by the card just played. */
    private void applyCatalogRelicCardTriggers(Card c, int paidCost) {
        if (c == null) return;
        boolean firstPower = c.type == Card.TYPE_POWER && !catalogFirstPowerTriggered;
        boolean shiv = (c.catalogId != null && c.catalogId.indexOf("shiv") >= 0)
                || (c.name != null && (c.name.indexOf("匕首") >= 0 || c.name.toLowerCase().indexOf("shiv") >= 0));
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            if (c.type == Card.TYPE_POWER) {
                if (r.catalogPlayPowerDraw > 0) drawCards(r.catalogPlayPowerDraw);
                if (r.catalogPlayPowerDamage > 0) damageAllEnemies(r.catalogPlayPowerDamage);
                if (r.catalogPlayPowerFreeHand > 0 && hand.size() > 0) {
                    Card free = (Card) hand.elementAt(RNG.nextInt(hand.size()));
                    free.costZero = true;
                }
                if (firstPower && r.catalogFirstPowerBlock > 0) {
                    block += r.catalogFirstPowerBlock;
                    onBlockGained(r.catalogFirstPowerBlock);
                }
            }
            if (c.type == Card.TYPE_ATTACK) {
                if (r.catalogPlayAttackBlock > 0) {
                    block += r.catalogPlayAttackBlock;
                    onBlockGained(r.catalogPlayAttackBlock);
                }
                if (r.catalogPlayAttackThreshold > 0 && r.catalogPlayAttackRandomDamage > 0
                        && (attacksPlayedThisTurn % r.catalogPlayAttackThreshold) == 0)
                    damageRandomEnemy(r.catalogPlayAttackRandomDamage);
                if (r.catalogPlayAttackThreshold > 0
                        && (attacksPlayedThisTurn % r.catalogPlayAttackThreshold) == 0) {
                    if (r.catalogAttackThresholdBlock > 0) {
                        block += r.catalogAttackThresholdBlock;
                        onBlockGained(r.catalogAttackThresholdBlock);
                    }
                    if (r.catalogAttackThresholdEnergy > 0)
                        energy += r.catalogAttackThresholdEnergy;
                }
            }
            if (c.type == Card.TYPE_SKILL && r.catalogPlaySkillThreshold > 0
                    && (skillsPlayedThisTurn % r.catalogPlaySkillThreshold) == 0)
                damageAllEnemies(r.catalogPlaySkillDamage);
            if (c.type == Card.TYPE_SKILL && r.catalogPlaySkillCombatThreshold > 0
                    && (skillsPlayedThisCombat % r.catalogPlaySkillCombatThreshold) == 0) {
                block += r.catalogPlaySkillBlock;
                onBlockGained(r.catalogPlaySkillBlock);
            }
            if (r.catalogPlayCostThreshold > 0 && c.cost >= r.catalogPlayCostThreshold) {
                if (r.catalogPlayCostBlock > 0) {
                    block += r.catalogPlayCostBlock;
                    onBlockGained(r.catalogPlayCostBlock);
                }
                if (r.catalogPlayCostEnergy > 0) energy += r.catalogPlayCostEnergy;
            }
            if (shiv && r.catalogPlayShivDexterity > 0) dexterity += r.catalogPlayShivDexterity;
            if (r.catalogPlayCardThreshold > 0 && (cardsPlayedThisCombat % r.catalogPlayCardThreshold) == 0)
                drawCards(r.catalogPlayCardDraw > 0 ? r.catalogPlayCardDraw : 1);
        }
        if (firstPower) catalogFirstPowerTriggered = true;
    }

    private void damageAllEnemies(int amount) {
        if (amount <= 0 || combatEnemies == null) return;
        for (int i = 0; i < combatEnemies.length; i++) {
            Enemy e = combatEnemies[i];
            if (e != null && !e.isDead()) e.takeDamage(amount);
        }
    }

    /** Resolve enemy-death relic triggers exactly once per enemy. */
    public void processEnemyDeathRewards() {
        if (combatEnemies == null) return;
        for (int i = 0; i < combatEnemies.length; i++) {
            Enemy e = combatEnemies[i];
            if (e == null || !e.isDead() || e.deathRewardProcessed) continue;
            e.deathRewardProcessed = true;
            for (int j = 0; j < relics.size(); j++) {
                Relic r = (Relic) relics.elementAt(j);
                if (!r.catalogOnly) continue;
                if (r.catalogEnemyDeathEnergy > 0) energy += r.catalogEnemyDeathEnergy;
                if (r.catalogEnemyDeathDraw > 0) drawCards(r.catalogEnemyDeathDraw);
            }
        }
    }

    private int applyCardBlockRelic(int amount) {
        if (amount <= 0 || catalogFirstCardBlockTriggered) return amount;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogFirstCardBlockDouble) {
                catalogFirstCardBlockTriggered = true;
                return amount * 2;
            }
        }
        return amount;
    }

    public void onBlockGained(int amount) {
        if (amount > 0 && triggerDamageOnBlock > 0) damageRandomEnemy(triggerDamageOnBlock);
    }

    private void damageRandomEnemy(int amount) {
        if (amount <= 0 || combatEnemies == null) return;
        int alive = 0;
        for (int i = 0; i < combatEnemies.length; i++) {
            if (combatEnemies[i] != null && !combatEnemies[i].isDead()) alive++;
        }
        if (alive == 0) return;
        int pick = RNG.nextInt(alive);
        for (int i = 0; i < combatEnemies.length; i++) {
            Enemy e = combatEnemies[i];
            if (e == null || e.isDead()) continue;
            if (pick-- == 0) { e.takeDamage(amount); return; }
        }
    }

    /** Executes catalog-only effects that do not fit the original compact fields. */
    public void applyCatalogUtilityEffects(Card c, Enemy target, Enemy[] foes) {
        applyCatalogUtilityEffects(c, target, foes, catalogXEffectValue(currentCardPaidCost));
    }

    private void applyCatalogUtilityEffects(Card c, Enemy target, Enemy[] foes, int effectX) {
        if (c.healAmount > 0) heal(c.healAmount);
        if (c.maxHpAmount > 0) { maxHp += c.maxHpAmount; hp += c.maxHpAmount; }
        if (c.selfDamageAmount > 0) takeDamage(c.selfDamageAmount);
        if (c.summonSovereignBlade) retrieveSovereignBlade();
        if (c.sovereignBladeAllEnemies) {
            sovereignBladeAllEnemies = true;
            updateAllSovereignBlades();
        }
        if (c.sovereignBladeDoubleDamage) sovereignBladeDoubleDamage = true;
        if (c.sovereignBladeBlock > 0) {
            sovereignBladeBlock += c.sovereignBladeBlock;
            updateAllSovereignBlades();
        }
        if (c.sovereignBladeReplay > 0) {
            sovereignBladeReplay += c.sovereignBladeReplay;
            updateAllSovereignBlades();
        }
        if (c.forgeAmount > 0 && !c.startTurnForge) {
            int forgeNow = c.forgeAmount;
            if (c.forgePerHit > 0 && attacksPlayedThisTurn > 0)
                forgeNow += c.forgePerHit * (attacksPlayedThisTurn - 1);
            applyForge(forgeNow);
        }
        if (c.discardAmount > 0) {
            int n = c.discardAmount;
            while (n-- > 0 && hand.size() > 0) {
                discardCardFromHand(hand.size() - 1, target);
            }
        }
        if (c.upgradeAmount > 0) {
            if (c.upgradeHand && hand.size() > 0) {
                for (int i = 0; i < hand.size() && i < c.upgradeAmount; i++) ((Card) hand.elementAt(i)).upgrade();
            } else if (c.upgradeDeck && deck.size() > 0) {
                for (int i = 0; i < deck.size() && i < c.upgradeAmount; i++) ((Card) deck.elementAt(i)).upgrade();
            }
        }
        if (c.doubleBlock) block *= 2;
        if (c.drawAll) drawCards(20);
        if (c.fromDiscardAll) drawAllMatchingFromDiscard(c.fromDiscardCost);
        else if (c.fromDiscard && c.drawAmount > 0) drawFromDiscard(c.drawAmount);
        if (c.putDiscardOnDrawTop) putDiscardCardOnDrawTop();
        if (c.putHandOnDrawTop) putHandCardOnDrawTop();
        if (c.upgradeDiscard && c.upgradeAmount > 0) upgradeDiscard(c.upgradeAmount);
        if (c.addToDiscardCardId != null && c.addToDiscardCount > 0)
            addGenerated(discardPile, c.addToDiscardCardId, c.addToDiscardCount);
        if (c.addToDrawCardId != null && c.addToDrawCount > 0 && !"dirge-necrobinder".equals(c.catalogId))
            addGenerated(drawPile, c.addToDrawCardId, c.addToDrawCount);
        if (c.addToHandCardId != null && c.addToHandCount > 0) {
            for (int i = 0; i < c.addToHandCount && hand.size() < 10; i++) {
                Card generated = generatedCard(c.addToHandCardId);
                addCreatedCard(hand, generated);
            }
        }
        Enemy playTarget = target;
        if (playTarget == null && foes != null) {
            for (int i = 0; i < foes.length; i++) {
                if (foes[i] != null && !foes[i].isDead()) { playTarget = foes[i]; break; }
            }
        }
        int utilityPaidCost = currentCardPaidCost;
        if (c.playFromDrawCount > 0) {
            int count = c.playFromDrawX ? effectX + (c.upgraded ? 1 : 0) : c.playFromDrawCount;
            playCardsFromPile(drawPile, count, c.playFromDrawRandom,
                    c.playFromDrawAttackOnly, playTarget, c.playFromDrawExhaust);
        }
        if (c.playFromDiscardCount > 0)
            playCardsFromPile(discardPile, c.playFromDiscardCount, c.playFromDiscardRandom,
                    c.playFromDiscardAttackOnly, playTarget, false);
        currentCardPaidCost = utilityPaidCost;
        if (c.evokeRightmostCount > 0 && !c.evokeRightmostX)
            evokeRightmostAndResolve(c.evokeRightmostCount);
        if (c.evokeAllCount > 0) evokeAllOrbsAndResolve(c.evokeAllCount);
        if (c.transformHandCount > 0 || c.transformAllHand) {
            if (deferHandTransformSelection && hand.size() > 0) {
                pendingTransformCount = c.transformAllHand ? -1 : c.transformHandCount;
                pendingTransformTargetId = c.transformCardId;
                pendingTransformTargetUpgraded = c.transformTargetUpgraded;
                deferHandTransformSelection = false;
            } else {
                transformHand(c.transformAllHand ? hand.size() : c.transformHandCount,
                        c.transformCardId, c.transformTargetUpgraded);
            }
        }
        if (c.transformDrawCount > 0) {
            if (deferDrawTransformSelection && drawPile.size() > 0) {
                pendingTransformCount = c.transformDrawCount;
                pendingTransformTargetId = c.transformCardId;
                pendingTransformTargetUpgraded = c.transformTargetUpgraded;
                pendingTransformFromDraw = true;
                deferDrawTransformSelection = false;
            } else {
                transformDrawPile(c.transformDrawCount, c.transformCardId, c.transformTargetUpgraded);
            }
        }
        if (c.sacrificeMinion && minions.size() > 0) {
            Minion sacrificed = (Minion) minions.elementAt(0);
            minions.removeElementAt(0);
            int gained = sacrificed.maxHp * 3;
            block += gained;
            onBlockGained(gained);
        }
        if (foes != null && c.hitAll) {
            for (int i = 0; i < foes.length; i++) {
                Enemy e = foes[i];
                if (e == null || e.isDead()) continue;
                if (c.vulnerableAllAmount > 0) {
                    e.vulnerable += c.vulnerableAllAmount;
                    feedback(CombatVfx.EXPOSE, e, c.vulnerableAllAmount);
                    onEnemyDebuffApplied(e);
                }
                if (c.weakAllAmount > 0) {
                    e.weak += c.weakAllAmount;
                    feedback(CombatVfx.WEAK, e, c.weakAllAmount);
                    onEnemyDebuffApplied(e);
                }
                if (c.poisonAllAmount > 0) {
                    e.poison += c.poisonAllAmount;
                    feedback(CombatVfx.POISON, e, c.poisonAllAmount);
                    onEnemyDebuffApplied(e);
                }
            }
        }
    }

    /** Return only actual HP lost, not damage absorbed by block or overkill. */
    private int strike(Card c, Enemy foe, int repeat, int attackVigor) {
        if (foe == null || foe.isDead()) return 0;
        int before = foe.hp;
        for (int hit = 0; hit < repeat && !foe.isDead(); hit++) {
            int dmg = calculateCardDamage(c, foe) + shivDamageFor(c) + attackVigor;
            if (weak > 0) dmg = dmg * 3 / 4;
            if (hasRelic(Relic.R_TORCH) && floorInEarly()) dmg = dmg * 5 / 4;
            if (hasRelic(Relic.R_PEN_NIB) && (penNibCounter % 10) == 9) dmg *= 2;
            foe.takeDamage(applyCatalogAttackDamageFloor(dmg));
            firstAttackPending = false;
            penNibCounter++;
            turnAttacks++;
            if (hasRelic(Relic.R_SHURIKEN) && (turnAttacks % 3) == 0) gainStrength(1);
        }
        if (c.damageEqualMinionMaxHp && minions.size() > 0 && !foe.isDead()) {
            Minion osty = (Minion)minions.elementAt(0);
            if (!osty.isDead()) foe.takeDamage(osty.maxHp);
        }
        if (foe.isDead() && c.starsOnKill > 0) gainStars(c.starsOnKill);
        return before - foe.hp;
    }

    private void applyDoom(Enemy foe, int amount) {
        foe.doom += amount;
        feedback(CombatVfx.DOOM, foe, amount);
        onEnemyDebuffApplied(foe);
        doomAppliedThisTurn = true;
    }

    private void gainStars(int amount) {
        int before = stars;
        stars = Math.min(10, stars + amount);
        feedback(CombatVfx.STAR, null, stars - before);
    }

    private void feedback(int type, Enemy foe, int amount) {
        if (vfx != null && amount > 0 && (foe == null || !foe.isDead()))
            vfx.emit(type, CombatVfx.PLAYER, foe == null ? CombatVfx.PLAYER : foe.vfxIndex,
                    amount, 0, foe == null ? CombatVfx.GAIN : CombatVfx.STATUS);
    }

    private boolean floorInEarly() {
        return true; // simplified; could check actual floor
    }

    public void takeDamage(int amount) {
        if (amount <= 0) return;
        int beforeHp=hp,beforeBlock=block;
        hurtFlash = 4;
        // Ghost potion: next hit deals 0
        if (ghostActive) {
            ghostActive = false;
            if(vfx!=null)vfx.emit(CombatVfx.SHIELD,vfx.source,CombatVfx.PLAYER,0,amount,CombatVfx.HIT);
            return;
        }
        int dmg = amount;
        // Golden Idol: take +1 damage
        if (hasRelic(Relic.R_GOLDEN_IDOL)) dmg += 1;
        if (block >= dmg) {
            block -= dmg;
            dmg = 0;
        } else {
            dmg -= block;
            block = 0;
        }
        int flatReduction = 0;
        int maxLoss = 0;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            if (r.catalogFlatDamageReduction > flatReduction)
                flatReduction = r.catalogFlatDamageReduction;
            if (r.catalogMaxHpLossPerTurn > maxLoss)
                maxLoss = r.catalogMaxHpLossPerTurn;
        }
        if (flatReduction > 0) {
            dmg -= flatReduction;
            if (dmg < 0) dmg = 0;
        }
        if (maxLoss > 0) {
            int remaining = maxLoss - catalogHpLostThisTurn;
            if (remaining <= 0) dmg = 0;
            else if (dmg > remaining) dmg = remaining;
        }
        hp -= dmg;
        if (hp < 0) hp = 0;
        if(vfx!=null)vfx.hit(CombatVfx.PLAYER,beforeHp-hp,beforeBlock-block);
        catalogHpLostThisTurn += dmg;
        if (hp <= 0) {
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly && r.catalogDeathHealPercent > 0 && !r.catalogDeathHealUsed) {
                    r.catalogDeathHealUsed = true;
                    hp = maxHp * r.catalogDeathHealPercent / 100;
                    if (hp < 1) hp = 1;
                    break;
                }
            }
        }
        if (dmg > 0) {
            if (!catalogLostHpThisCombat) {
                catalogLostHpThisCombat = true;
                for (int i = 0; i < relics.size(); i++) {
                    Relic r = (Relic) relics.elementAt(i);
                    if (r.catalogOnly && r.catalogFirstLoseHpDraw > 0)
                        drawCards(r.catalogFirstLoseHpDraw);
                }
            }
            if (!catalogLostHpThisTurn) {
                catalogLostHpThisTurn = true;
                int healAmount = 0;
                for (int i = 0; i < relics.size(); i++) {
                    Relic r = (Relic) relics.elementAt(i);
                    if (r.catalogOnly && r.catalogFirstLoseHpHeal > healAmount)
                        healAmount = r.catalogFirstLoseHpHeal;
                }
                if (healAmount > 0) heal(dmg);
            }
            if (triggerStrengthOnLoseHp > 0) gainStrength(triggerStrengthOnLoseHp);
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly && r.catalogLoseHpNextBlock > 0)
                    nextTurnBlock += r.catalogLoseHpNextBlock;
            }
        }
        if (thornSource != null && amount > 0 && thorns > 0 && !thornSource.isDead()) {
            int context=vfx==null?0:vfx.push(CombatVfx.THORN,CombatVfx.PLAYER);
            thornSource.takeDamage(thorns);
            if(vfx!=null)vfx.pop(context);
        }
    }

    public void heal(int n) {
        hp += n;
        if (hp > maxHp) hp = maxHp;
    }

    public void startTurn() {
        combatTurnNumber++;
        // Apply start-of-turn poison power before the next enemy phase.
        if (combatEnemies != null && poisonPerTurn > 0) {
            for (int i = 0; i < combatEnemies.length; i++) {
                Enemy e = combatEnemies[i];
                if (e != null && !e.isDead()) {
                    e.poison += poisonPerTurn;
                    onEnemyDebuffApplied(e);
                }
            }
        }
        // Ice Cream carries only the energy actually left at the end of the
        // previous turn.  The first combat turn starts from zero because
        // startCombat() clears energy before this method is first called.
        int preservedEnergy = energy;
        sovereignBladeDoubleDamage = false;
        // Combat-start plating is gained before the opening turn and should
        // survive that turn; later turn starts decay one stack.
        if (combatOpeningHandled && plating > 0) plating--;
        if (combatOpeningHandled) chokeDamageThisTurn = 0;
        processEnemyDeathRewards();
        if (!barricade && !blockPersistNextTurn) {
            int persist = 0;
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly && r.catalogPersistBlock > persist) persist = r.catalogPersistBlock;
            }
            if (block > persist) block = persist;
        }
        blockPersistNextTurn = false;
        energy = Constants.START_ENERGY;
        boolean conserveEnergy = false;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogConserveEnergy) {
                conserveEnergy = true;
                break;
            }
        }
        if (conserveEnergy && preservedEnergy > 0) energy += preservedEnergy;
        energy += nextTurnEnergy;
        nextTurnEnergy = 0;
        block += catalogCombatStartBlock;
        energy += catalogCombatStartEnergy;
        // Plasma passives trigger at the start of the player's turn.
        for (int i = 0; i < orbs.size(); i++) {
            if (((Orb) orbs.elementAt(i)).type == Orb.T_PLASMA) {
                energy++;
                if(vfx!=null)vfx.emit(CombatVfx.ENERGY,CombatVfx.ORB-i,CombatVfx.PLAYER,1,0,CombatVfx.GAIN);
            }
        }
        block += nextTurnBlock;
        nextTurnBlock = 0;
        if (nextTurnStars > 0) {
            stars += nextTurnStars;
            if (stars > 10) stars = 10;
            nextTurnStars = 0;
        }
        turnAttacks = 0;
        cardsPlayedThisTurn = 0;
        attacksPlayedThisTurn = 0;
        skillsPlayedThisTurn = 0;
        powersPlayedThisTurn = 0;
        catalogLostHpThisTurn = false;
        catalogHpLostThisTurn = 0;
        doomAppliedThisTurn = false;
        catalogCreatedCardThisTurn = false;
        // Apply per-turn power effects
        if (strengthPerTurn > 0) gainStrength(strengthPerTurn);
        if (dexterityPerTurn > 0) dexterity += dexterityPerTurn;
        if (energyPerTurn > 0) energy += energyPerTurn;
        if (startTurnVigor > 0) vigor += startTurnVigor;
        if (blockPerTurn > 0) block += blockPerTurn;
        if (startTurnForge > 0) applyForge(startTurnForge);
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            energy += r.catalogStartTurnEnergy;
            block += r.catalogStartTurnBlock;
            gainStrength(r.catalogStartTurnStrength);
            dexterity += r.catalogStartTurnDexterity;
            if (r.catalogTurnGate > 0 && combatTurnNumber >= r.catalogTurnGate
                    && ((r.catalogTurnGateInterval > 0
                            && (combatTurnNumber % r.catalogTurnGateInterval) == 0)
                        || (r.catalogTurnGateInterval == 0
                            && (r.catalogTurnGateRepeats || combatTurnNumber == r.catalogTurnGate)))) {
                energy += r.catalogTurnGateEnergy;
                if (r.catalogTurnGateDraw > 0) drawCards(r.catalogTurnGateDraw);
                block += r.catalogTurnGateBlock;
                gainStrength(r.catalogTurnGateStrength);
                dexterity += r.catalogTurnGateDexterity;
            }
        }
        if (doomPerTurn > 0) doom += doomPerTurn;
        if (channelOrbPerTurn > 0) {
            int channels = channelCountPerTurn > 0 ? channelCountPerTurn : 1;
            for (int i = 0; i < channels; i++) channelOrb(channelOrbPerTurn - 1);
        }
        if (createPerTurn > 0) {
            for (int i = 0; i < createPerTurn && hand.size() < 10; i++) {
                Card made = createTypePerTurn >= 0
                        ? ContentCatalog.randomCardOfType(createTypePerTurn, createPerTurnColorlessOnly)
                        : ContentCatalog.randomCardOfType(-1, createPerTurnColorlessOnly);
                if (made != null) {
                    if (createPerTurnUpgraded) made.upgrade();
                    addCreatedCard(hand, made);
                }
            }
        }
        for (int i = 0; i < shivPerTurn && hand.size() < 10; i++) {
            addCreatedCard(hand, makeShiv(shivHitsAll, null));
        }
        if (discardPerTurn > 0) {
            for (int i = 0; i < discardPerTurn && hand.size() > 0; i++)
                discardCardFromHand(hand.size() - 1, null);
        }
        if (startTurnDiscardAttack && hand.size() < 10) {
            for (int i = discardPile.size() - 1; i >= 0; i--) {
                Card drawn = (Card) discardPile.elementAt(i);
                if (drawn.type == Card.TYPE_ATTACK) {
                    discardPile.removeElementAt(i);
                    drawn.upgrade();
                    hand.addElement(drawn);
                    break;
                }
            }
        }
        if (transformPerTurn > 0) {
            transformHand(transformPerTurn, transformPerTurnTargetId, false);
        }
        replayExhaustCards(true);
        if (hasRelic(Relic.R_WAR_DRUM) && firstAttackPending) {
            energy += 1;
        }
        int drawN = Constants.HAND_SIZE;
        if (!combatOpeningHandled && combatIsElite) {
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (!r.catalogOnly) continue;
                energy += r.catalogEliteCombatEnergy;
                gainStrength(r.catalogEliteCombatStrength);
                drawN += r.catalogEliteCombatDraw;
            }
        }
        if (hasRelic(Relic.R_RING_OF_SNAKE)) drawN += 1;
        if (hasRelic(Relic.R_RED_STONE)) {
            energy += 1;
            drawN -= 1;
            if (drawN < 0) drawN = 0;
        }
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly) drawN += r.catalogStartDraw + r.catalogStartTurnDraw;
        }
        if (!combatOpeningHandled) {
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly) drawN += r.catalogCombatStartDraw;
            }
        }
        drawN += drawPerTurn;
        drawCards(drawN);
        if (drawNextTurn > 0) {
            drawCards(drawNextTurn);
            drawNextTurn = 0;
        }
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            if (r.catalogStartTurnDamage > 0) damageAllEnemies(r.catalogStartTurnDamage);
            if (r.catalogStartTurnAllEnemyStrength > 0 && combatEnemies != null) {
                for (int j = 0; j < combatEnemies.length; j++) {
                    if (combatEnemies[j] != null && !combatEnemies[j].isDead())
                        combatEnemies[j].strength += r.catalogStartTurnAllEnemyStrength;
                }
            }
            if (r.catalogStartTurnRandomAttack && hand.size() < 10) {
                Card attack = ContentCatalog.randomCardOfType(Card.TYPE_ATTACK);
                if (attack != null) {
                    attack.costZero = true;
                    addCreatedCard(hand, attack);
                }
            }
        }
        if (!combatOpeningHandled) {
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly && (r.catalogStartCombatUpgradeHand || r.catalogNextCombatUpgradeHand)) {
                    for (int j = 0; j < hand.size(); j++) {
                        Card opening = (Card) hand.elementAt(j);
                        if (opening != null && !opening.upgraded) opening.upgrade();
                    }
                    r.catalogNextCombatUpgradeHand = false;
                }
            }
            for (int i = 0; i < nextCombatOpeningUpgrade && i < hand.size(); i++) {
                ((Card) hand.elementAt(i)).upgrade();
            }
            if (nextCombatEnergy > 0) energy += nextCombatEnergy;
            if (nextCombatDraw > 0) drawCards(nextCombatDraw);
            for (int i = 0; i < nextCombatDazed; i++) addCreatedCard(drawPile, Card.makeStatusDazed());
            nextCombatOpeningUpgrade = 0;
            nextCombatDazed = 0;
            nextCombatEnergy = 0;
            nextCombatDraw = 0;
            autoPlayImbuedCards();
            combatOpeningHandled = true;
        }
        if (returnCardNextTurn != null) {
            for (int i = discardPile.size() - 1; i >= 0; i--) {
                if (discardPile.elementAt(i) == returnCardNextTurn) {
                    Card returned = (Card)discardPile.elementAt(i);
                    discardPile.removeElementAt(i);
                    if (hand.size() < 10) hand.addElement(returned);
                    break;
                }
            }
            returnCardNextTurn = null;
        }
    }

    /** Play every Imbued card drawn into the opening hand, without charging it. */
    private void autoPlayImbuedCards() {
        int guard = 0;
        while (guard++ < 20) {
            int found = -1;
            for (int i = 0; i < hand.size(); i++) {
                Card c = (Card) hand.elementAt(i);
                if (c != null && c.enchantImbued && !c.enchantPlayedThisCombat
                        && !c.unplayable) {
                    found = i;
                    break;
                }
            }
            if (found < 0) return;
            Card c = (Card) hand.elementAt(found);
            boolean oldFree = c.costZero;
            c.costZero = true;
            Enemy target = null;
            if (combatEnemies != null) {
                for (int i = 0; i < combatEnemies.length; i++) {
                    if (combatEnemies[i] != null && !combatEnemies[i].isDead()) {
                        target = combatEnemies[i];
                        break;
                    }
                }
            }
            playCard(found, target);
            c.costZero = oldFree;
        }
    }

    public void endTurn() {
        int handAtEnd = hand.size();
        playRandomAttacksAtEndTurn();
        boolean relicRetainHand = false;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogEndTurnRetainHand) relicRetainHand = true;
        }
        if (retainHandThisTurn || relicRetainHand) {
            for (int i = hand.size() - 1; i >= 0; i--) {
                Card c = (Card) hand.elementAt(i);
                applyEndTurnCardEffects(c, handAtEnd);
                if (c.enchantCostDecayAtEndTurn && c.cost > 0) c.cost--;
                if (c.ethereal) {
                    hand.removeElementAt(i);
                    onCardExhausted(c);
                    exhaustPile.addElement(c);
                }
            }
            retainHandThisTurn = false;
        } else {
            for (int i = hand.size() - 1; i >= 0; i--) {
                Card c = (Card) hand.elementAt(i);
                applyEndTurnCardEffects(c, handAtEnd);
                if (c.enchantCostDecayAtEndTurn && c.cost > 0) c.cost--;
                if (c.ethereal) {
                    hand.removeElementAt(i);
                    onCardExhausted(c);
                    exhaustPile.addElement(c);
                } else if (c.retain) {
                    continue;
                } else {
                    notifyCardDiscarded();
                    discardPile.addElement(c);
                    hand.removeElementAt(i);
                }
            }
        }
        if (evokeLeftmostAtEndTurn) evokeLeftmostAndResolve(1);
        clearTemporarySly();
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly && r.catalogDrawNextTurnIfPlayedAtMost > 0
                    && cardsPlayedThisTurn <= r.catalogDrawNextTurnIfPlayedAtMost)
                drawNextTurn += r.catalogDrawNextTurnAmount;
        }
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (!r.catalogOnly) continue;
            if (attacksPlayedThisTurn == 0 && r.catalogNoAttackNextTurnEnergy > 0)
                nextTurnEnergy += r.catalogNoAttackNextTurnEnergy;
            if (attacksPlayedThisTurn == 0 && r.catalogNoAttackEndTurnBlock > 0) {
                block += r.catalogNoAttackEndTurnBlock;
                onBlockGained(r.catalogNoAttackEndTurnBlock);
            }
            if (r.catalogEndTurnBlockPerCard > 0) {
                int amount = r.catalogEndTurnBlockPerCard * handAtEnd;
                block += amount;
                onBlockGained(amount);
            }
            if (r.catalogEndTurnStars > 0) {
                stars += r.catalogEndTurnStars;
                if (stars > 10) stars = 10;
            }
        }
        // Trigger orb passives (need access to enemies — handled via Combat caller).
        replayExhaustCards(false);
        if (plating > 0) block += plating;
        if (vulnerable > 0) vulnerable--;
        if (weak > 0) weak--;
        if (frail > 0) frail--;
    }

    /** Stampede: fire random Attack cards before the normal end-turn hand cleanup. */
    private void playRandomAttacksAtEndTurn() {
        int count = endTurnPlayRandomAttackCount;
        if (count <= 0) return;
        endTurnPlayRandomAttackCount = 0;
        for (int n = 0; n < count; n++) {
            int index = pileIndex(hand, true, true);
            Enemy target = randomLivingEnemy();
            if (index < 0 || target == null) return;
            Card attack = (Card) hand.elementAt(index);
            boolean oldCostZero = attack.costZero;
            attack.costZero = true;
            playCard(index, target);
            attack.costZero = oldCostZero;
        }
    }

    /** Resolve the rider's end-of-combat Improvement effect once. */
    public boolean upgradeRandomDeckCard() {
        Vector choices = new Vector();
        for (int i = 0; i < deck.size(); i++) {
            Card c = (Card) deck.elementAt(i);
            if (c != null && !c.upgraded && !c.unplayable) choices.addElement(c);
        }
        if (choices.isEmpty()) return false;
        Card picked = (Card) choices.elementAt(RNG.nextInt(choices.size()));
        picked.upgrade();
        return true;
    }

    /** Upgrade one exact deck slot selected by a picker. */
    public boolean upgradeDeckIndex(int index) {
        if (index < 0 || index >= deck.size()) return false;
        Card c = (Card) deck.elementAt(index);
        if (c == null || c.upgraded || c.unplayable) return false;
        c.upgrade();
        return true;
    }

    /** Ancient Astrolabe-style pickup: transform and upgrade distinct deck cards. */
    public int transformRandomDeckCards(int count, boolean upgrade) {
        if (count <= 0 || deck.size() == 0) return 0;
        boolean[] used = new boolean[deck.size()];
        int changed = 0;
        for (int n = 0; n < count; n++) {
            int available = 0;
            for (int i = 0; i < used.length; i++) if (!used[i]) available++;
            if (available == 0) break;
            int pick = RNG.nextInt(available);
            int index = -1;
            for (int i = 0; i < used.length; i++) {
                if (!used[i] && pick-- == 0) { index = i; break; }
            }
            if (index < 0) break;
            used[index] = true;
            Card old = (Card) deck.elementAt(index);
            Card replacement = ContentCatalog.randomCardOfType(old.type);
            if (replacement == null) replacement = old.copy();
            if (upgrade) replacement.upgrade();
            deck.setElementAt(replacement, index);
            changed++;
        }
        return changed;
    }

    /** Transform one exact deck slot selected by an Ancient reward picker. */
    public boolean transformDeckIndex(int index, boolean upgrade) {
        if (index < 0 || index >= deck.size()) return false;
        Card source = (Card) deck.elementAt(index);
        Card replacement = ContentCatalog.randomCardOfType(source.type);
        if (replacement == null) replacement = source.copy();
        if (upgrade) replacement.upgrade();
        deck.setElementAt(replacement, index);
        return true;
    }

    /** Replace one exact deck slot with a named event transform target. */
    public boolean transformDeckIndexTo(int index, String targetId, boolean upgrade) {
        if (index < 0 || index >= deck.size()) return false;
        Card source = (Card) deck.elementAt(index);
        Card replacement = makeTransformedCard(targetId, upgrade, source);
        if (replacement == null) return false;
        deck.setElementAt(replacement, index);
        return true;
    }

    /** Resolve status/curse and other delayed card text before hand cleanup. */
    private void applyEndTurnCardEffects(Card c, int handAtEnd) {
        if (c == null) return;
        if (c.endTurnDamage > 0) {
            int amount = c.endTurnPerCard ? c.endTurnDamage * handAtEnd : c.endTurnDamage;
            takeDamage(amount);
        }
        if (c.endTurnGoldLoss > 0) {
            gold -= c.endTurnGoldLoss;
            if (gold < 0) gold = 0;
        }
        if (c.endTurnWeak > 0) weak += c.endTurnWeak;
        if (c.endTurnFrail > 0) frail += c.endTurnFrail;
    }

    /** Play cards whose site text allows an exhausted copy to fire on a turn boundary. */
    private void replayExhaustCards(boolean atStart) {
        int original = exhaustPile.size();
        Enemy target = null;
        if (combatEnemies != null) {
            for (int i = 0; i < combatEnemies.length; i++) {
                if (combatEnemies[i] != null && !combatEnemies[i].isDead()) {
                    target = combatEnemies[i];
                    break;
                }
            }
        }
        for (int i = original - 1; i >= 0; i--) {
            Card c = (Card) exhaustPile.elementAt(i);
            if (c == null || (atStart ? !c.startTurnPlayFromExhaust : !c.endTurnPlayFromExhaust)) continue;
            exhaustPile.removeElementAt(i);
            if (hand.size() < 10) {
                c.costZero = true;
                hand.addElement(c);
                playCard(hand.size() - 1, target);
            } else {
                exhaustPile.addElement(c);
            }
        }
    }

    private Card makeTransformedCard(String targetId, boolean upgradedTarget, Card source) {
        Card transformed = targetId == null ? null : ContentCatalog.cardById(targetId);
        if (transformed == null && "minion-sacrifice-token".equals(targetId)) {
            transformed = new Card("仆从献祭", Card.TYPE_SKILL, 0);
            transformed.catalogId = targetId;
            transformed.catalogDescription = "消灭奥斯提。获得等同于其最大生命值3倍的格挡。\n耗尽。";
            transformed.exhaust = true;
            transformed.sacrificeMinion = true;
        }
        if (transformed == null && source != null)
            transformed = ContentCatalog.randomCardOfType(source.type);
        if (transformed == null && source != null) transformed = source.copy();
        if (transformed != null && upgradedTarget && !transformed.upgraded) transformed.upgrade();
        return transformed;
    }

    /** Replace a deterministic hand selection; the UI can later provide a picker. */
    public int transformHand(int count, String targetId, boolean upgradedTarget) {
        int changed = 0;
        int limit = Math.min(count, hand.size());
        for (int i = 0; i < limit; i++) {
            Card source = (Card) hand.elementAt(i);
            Card transformed = makeTransformedCard(targetId, upgradedTarget, source);
            if (transformed == null) continue;
            hand.setElementAt(transformed, i);
            changed++;
        }
        return changed;
    }

    /** Transform one exact hand slot, used after the UI has selected a card. */
    public boolean transformHandIndex(int index, String targetId, boolean upgradedTarget) {
        if (index < 0 || index >= hand.size()) return false;
        Card source = (Card) hand.elementAt(index);
        Card transformed = makeTransformedCard(targetId, upgradedTarget, source);
        if (transformed == null) return false;
        hand.setElementAt(transformed, index);
        return true;
    }

    public int transformDrawPile(int count, String targetId, boolean upgradedTarget) {
        int changed = 0;
        int limit = Math.min(count, drawPile.size());
        for (int i = 0; i < limit; i++) {
            Card source = (Card) drawPile.elementAt(i);
            Card transformed = makeTransformedCard(targetId, upgradedTarget, source);
            if (transformed == null) continue;
            drawPile.setElementAt(transformed, i);
            changed++;
        }
        return changed;
    }

    /** Transform one exact draw-pile slot, used by the target picker. */
    public boolean transformDrawIndex(int index, String targetId, boolean upgradedTarget) {
        if (index < 0 || index >= drawPile.size()) return false;
        Card source = (Card) drawPile.elementAt(index);
        Card transformed = makeTransformedCard(targetId, upgradedTarget, source);
        if (transformed == null) return false;
        drawPile.setElementAt(transformed, index);
        return true;
    }

    /** Maximum orb slots. */
    public int maxOrbs() {
        int base = 3 + bonusOrbSlots;
        if (hasRelic(Relic.R_HEART_SHARD)) base = 4;
        for (int i = 0; i < relics.size(); i++) {
            Relic r = (Relic) relics.elementAt(i);
            if (r.catalogOnly) base += r.catalogOrbSlots;
        }
        return base;
    }

    /** Channel an orb into the next slot. If full, evoke leftmost first. */
    /** Enemy array reference for evoke effects during channelOrb. */
    public Enemy[] combatEnemies;

    public void channelOrb(int orbType) {
        orbsChanneledThisCombat++;
        if (!catalogChannelTriggered) {
            for (int i = 0; i < relics.size(); i++) {
                Relic r = (Relic) relics.elementAt(i);
                if (r.catalogOnly && r.catalogChannelThreshold > 0
                        && orbsChanneledThisCombat >= r.catalogChannelThreshold) {
                    catalogChannelTriggered = true;
                    if (r.catalogChannelDamageAll > 0) damageAllEnemies(r.catalogChannelDamageAll);
                    break;
                }
            }
        }
        if (orbs.size() >= maxOrbs()) {
            Orb evoked = evokeOrb();
            resolveEvoke(evoked);
        }
        orbs.addElement(new Orb(orbType));
        if(vfx!=null)vfx.emit(CombatVfx.orbKind(orbType),CombatVfx.PLAYER,CombatVfx.ORB-(orbs.size()-1),0,0,CombatVfx.CHANNEL);
    }

    private void resolveEvoke(Orb evoked) {
        if (evoked == null) return;
        if (combatEnemies != null) evoked.applyEvoke(this, combatEnemies);
        int context=vfx==null?0:vfx.push(CombatVfx.LIGHTNING,CombatVfx.ORB-evoked.visualSlot);
        if (evoked.type == Orb.T_LIGHTNING && triggerDamageOnEvokeLightning > 0)
            damageAllEnemies(triggerDamageOnEvokeLightning);
        if(vfx!=null)vfx.pop(context);
    }

    public int evokeLeftmostAndResolve(int count) {
        int resolved = 0;
        for (int i = 0; i < count; i++) {
            Orb evoked = evokeOrb();
            if (evoked == null) break;
            resolveEvoke(evoked);
            resolved++;
        }
        return resolved;
    }

    /** Evoke the same rightmost orb repeatedly, as Dualcast/Multi-cast do. */
    public int evokeRightmostAndResolve(int count) {
        if (orbs.isEmpty()) return 0;
        Orb evoked = (Orb) orbs.elementAt(orbs.size() - 1);
        evoked.visualSlot=orbs.size()-1;
        orbs.removeElementAt(orbs.size() - 1);
        int resolved = 0;
        for (int i = 0; i < count; i++) {
            resolveEvoke(evoked);
            resolved++;
        }
        return resolved;
    }

    /** Resolve every currently slotted orb the requested number of times. */
    public int evokeAllOrbsAndResolve(int repetitions) {
        if (repetitions < 1) repetitions = 1;
        int resolved = 0;
        while (!orbs.isEmpty()) {
            Orb evoked = evokeOrb();
            for (int i = 0; i < repetitions; i++) {
                resolveEvoke(evoked);
                resolved++;
            }
        }
        return resolved;
    }

    /** Evoke leftmost orb, returning it (or null if empty). */
    public Orb evokeOrb() {
        if (orbs.isEmpty()) return null;
        Orb o = (Orb) orbs.elementAt(0);
        o.visualSlot=0;
        orbs.removeElementAt(0);
        return o;
    }

    public boolean isDead() {
        return hp <= 0;
    }
}
