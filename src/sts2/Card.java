package sts2;

public class Card {
    public static final int TYPE_ATTACK = 0;
    public static final int TYPE_SKILL = 1;
    public static final int TYPE_POWER = 2;
    public static final int TYPE_STATUS = 3;   // unplayable junk (Wound, Dazed, Slimed, Burn, Void)
    public static final int TYPE_CURSE = 4;    // unplayable curses (Decay, Doubt, Normality, Pain)

    public static final int RARITY_BASIC    = 0; // starter deck
    public static final int RARITY_COMMON   = 1; // grey/white border
    public static final int RARITY_UNCOMMON = 2; // blue border
    public static final int RARITY_RARE     = 3; // gold border
    public static final int RARITY_SPECIAL  = 4; // status/curse cards

    public String name;
    /** Canonical id and localized metadata from the public StS2 catalog. */
    public String catalogId;
    public String catalogCharacter;
    public String catalogDescription;
    public String catalogDescriptionUpgraded;
    /** Localized display text; catalogDescription remains the rules source. */
    public String catalogDescriptionZh;
    public String catalogDescriptionUpgradedZh;
    public String catalogRarity;
    public boolean catalogCostX;
    public boolean catalogCostStarX;
    /** Explicit upgraded energy cost when the site changes cost (e.g. 2->1). */
    public int upgradeCost = -1;
    public int type;
    public int cost;
    public int damage;
    public int block;
    public int vulnerableAmount;
    public int weakAmount;
    public int strengthAmount;
    /** Adds to the damage of the next Attack, then is consumed. */
    public int vigorAmount;
    public int upgradeVigor;
    public boolean exhaust;
    public boolean ethereal;

    public int poisonAmount;
    public int dexterityAmount;
    public int drawAmount;
    public int energyAmount;
    public int healAmount;
    public int maxHpAmount;
    public int discardAmount;
    public int upgradeAmount;
    public int selfDamageAmount;
    public int retainAmount;
    public int vulnerableAllAmount;
    public int weakAllAmount;
    public int poisonAllAmount;
    public int enemyStrengthLoss;
    public int enemyFocusLoss;
    public boolean upgradeHand;
    public boolean upgradeDeck;
    public boolean removeFromCombat;
    public boolean randomTarget;
    public boolean retain;
    public boolean costZero;
    public int freeOnTurn = -1; // Potion discount follows this combat copy across piles.
    public int shivCount;
    public int shivDamageBonus;
    public int upgradeShivDamageBonus;
    public boolean grantsShivHitAll;
    public boolean shivHitAll;
    public String shivEnchantmentId;
    public int channelOrb; // 0=none, 1=ice, 2=lightning, 3=dark, 4=plasma
    public int channelCount;
    public int upgradeChannelCount;
    public int evokeBonus; // bonus damage on evoke this turn
    /** Explicit orb actions from the catalog (rightmost/all/turn-end). */
    public int evokeRightmostCount;
    public boolean evokeRightmostX;
    public int evokeAllCount;
    public boolean evokeLeftmostAtEndTurn;
    /** Cards that replace hand/draw-pile cards with a catalog token. */
    public int transformHandCount;
    public int transformDrawCount;
    public boolean transformAllHand;
    public int startTurnTransformHandCount;
    public String transformCardId;
    public boolean transformTargetUpgraded;
    public boolean upgradeTransformTargetUpgraded;
    public boolean sacrificeMinion;
    public int triggerDamageOnEvokeLightning;
    public int starGain;   // stars gained (Regent)
    public int starCost;   // stars consumed when played; +3 damage each (Regent)
    public int doomAdd;    // doom counter added (Regent)
    public int bonusBlockIfDoomApplied;
    public int upgradeBonusBlockIfDoomApplied;
    /** Regent Forge keyword and modifiers on the generated Sovereign Blade. */
    public int forgeAmount;
    public int forgePerHit;
    public boolean startTurnForge;
    public boolean sovereignBladeToken;
    public boolean summonSovereignBlade;
    public boolean sovereignBladeAllEnemies;
    public boolean sovereignBladeDoubleDamage;
    public int sovereignBladeBlock;
    public int sovereignBladeReplay;
    public int minionAdd;  // summons minion (Necrobinder)
    public int focusAmount; // Defect focus
    public boolean doubleBlock;
    public boolean drawAll;
    public boolean xChannel;
    public boolean channelPerEnemy;
    public boolean fromDiscard;
    public boolean fromDiscardAll;
    public int fromDiscardCost = -1;
    public boolean putDiscardOnDrawTop;
    public boolean putHandOnDrawTop;
    public boolean upgradeDiscard;
    public String addToDiscardCardId;
    public int addToDiscardCount;
    public String addToDrawCardId;
    public int addToDrawCount;
    public String addToHandCardId;
    public int addToHandCount;
    public int playFromDrawCount;
    public boolean playFromDrawX;
    public boolean playFromDrawRandom;
    public boolean playFromDrawAttackOnly;
    public boolean playFromDrawExhaust;
    public int playFromDiscardCount;
    public boolean playFromDiscardRandom;
    public boolean playFromDiscardAttackOnly;
    public int createCardCount;
    public int createCardType;
    public boolean createCardColorlessOnly;
    public boolean createCardUpgraded;
    public boolean createCardToDrawPile;
    public boolean createCardCostZero;
    public int upgradeCreateCardCount;
    public boolean copyToDiscard;
    public boolean shuffleHandIntoDraw;
    public int copyHandCount;
    public int copyHandType;
    public boolean copyHandColorlessOnly;
    public int upgradeCopyHandCount;
    public int upgradeDamagePerMinion;
    /** Temporary replay granted to a following card by catalog text. */
    public int repeatNextType = -1;
    /** Persistent Echo-Form style replay for the first card of each turn. */
    public boolean repeatFirstCardEachTurn;
    /** Sly: discard this card from hand before turn end to play it free. */
    public boolean sly;
    public boolean slyTemporary;
    public boolean grantSlyToSkill;
    public boolean makeSkillsSly;
    /** Dynamic costs based on cards played in the current turn/combat. */
    public int costReductionPerTurnType = -1;
    public int costReductionPerTurn;
    public int costReductionPerEtherealCombat;
    public int costReductionPerExhaustCombat;
    public int costReductionOnDraw;
    public int drawEnergyThreshold;
    public int drawEnergyAmount;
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
    /** Damage when a debuff is applied to an enemy (Sleight of Flesh). */
    public int triggerDamageOnDebuff;
    public int upgradeTriggerDamageOnDebuff;
    /** Damage to all enemies when a Status card is created (Smokestack). */
    public int triggerDamageOnStatus;
    public int upgradeTriggerDamageOnStatus;
    /** Every N cards drawn, deal damage to a random enemy (Cacophony). */
    public int triggerDamageOnDrawThreshold;
    public int triggerDamageOnDrawAmount;
    public int upgradeTriggerDamageOnDrawAmount;
    /** Draw one card from the shuffled pile (Stratagem). */
    public int drawOnShuffle;
    /** Automatically play drawn cards whose text contains Strike (Tracking). */
    public boolean playStrikeOnDraw;
    /** End-of-combat deck removal charge (Forbidden Grimoire). */
    public boolean endCombatRemoveCard;
    /** Multiplayer-only Forge propagation power (Hammer Time). */
    public boolean forgeAllies;
    public int triggerEnergyOnPower;
    public int triggerStrengthOnLoseHp;
    /** Calamity: create a random Attack whenever an Attack is played. */
    public int triggerCreateAttackOnAttack;
    /** Juggling: copy the third Attack played each turn. */
    public boolean copyThirdAttackOnThirdAttack;
    /** Storm: channel Lightning whenever a Power is played. */
    public int triggerLightningOnPower;
    public int upgradeTriggerLightningOnPower;
    public boolean startTurnEnergy;
    public boolean startTurnDiscardAttack;
    public boolean hitAll;  // Whirlwind/Cleave: hit ALL enemies
    public int hits = 1;    // fixed repeat count for multi-hit attacks
    public boolean xRepeat; // repeat count is the paid X cost
    /** Extra channels added by an upgraded X-channel card (e.g. Tempest+). */
    public int xChannelBonus;
    public boolean doubleStrength;  // Limit Break: double current strength
    public int strengthBonusMult;  // Heavy Blade: extra damage = mult * strength (default 0)
    public int damagePerExhaust;
    public int damagePerOrb;
    public int damagePerMinion;
    public int damagePerEtherealCombat;
    public int damagePerCombatCard;
    public int upgradeDamagePerEtherealCombat;
    public int damagePerVulnerable;
    public int damagePerSoul;
    public int damagePerDraw;
    public int upgradeDamagePerDraw;
    /** Plating gained immediately; it grants block at end of turn and decays at start. */
    public int platingAmount;
    public int upgradePlating;
    /** Ancient Necrobinder attack: add the first Osty's max HP as damage. */
    public boolean damageEqualMinionMaxHp;
    public int permanentDamageGain;
    public int upgradePermanentDamageGain;
    public boolean damageEqualEnemyDoom;
    public int starsOnKill;
    public boolean drawIfFirstCard;
    public boolean bodySlam;  // Body Slam: damage = current block
    public boolean lifesteal;  // Reaper: heal HP equal to unblocked damage dealt
    public boolean barricade;  // Block is not removed at the start of turn

    // Delayed and turn-bound catalog effects. These are kept explicit so a
    // description containing "next turn" is never applied immediately.
    public int nextTurnEnergy;
    public int nextTurnDraw;
    public int nextTurnBlock;
    public int nextTurnStars;
    public boolean retainBlockNextTurn;
    public boolean returnToHandNextTurn;
    public boolean returnToDrawTop;
    public boolean startTurnPlayFromExhaust;
    public boolean endTurnPlayFromExhaust;
    public int triggerLightningPassiveCount;
    public int upgradeTriggerLightningPassiveCount;
    public int triggerDarkPassiveCount;
    public int upgradeTriggerDarkPassiveCount;
    public boolean retainHandThisTurn;
    public int startTurnDraw;
    public int startTurnBlock;
    public int startTurnDoom;
    public int startTurnPoison;
    public int startTurnVigor;
    public int upgradeStartTurnVigor;
    public int startTurnChannelOrb;
    public int startTurnChannelCount;
    public int startTurnCreateCount;
    public int startTurnCreateType;
    public boolean startTurnCreateColorlessOnly;
    public boolean startTurnCreateUpgraded;
    public int startTurnShivCount;
    public int startTurnDiscardCount;
    public int endTurnDamage;
    public int endTurnGoldLoss;
    public int endTurnWeak;
    public int endTurnFrail;
    public boolean endTurnPerCard;
    /** Stampede-style power: play this many random Attacks from hand at turn end. */
    public int endTurnPlayRandomAttackCount;
    public int endCombatGold;

    public int upgradeNextTurnEnergy;
    public int upgradeNextTurnDraw;
    public int upgradeNextTurnBlock;
    public int upgradeNextTurnStars;
    public int upgradeForgeAmount;
    public int upgradeStartTurnDraw;
    public int upgradeStartTurnBlock;
    public int upgradeStartTurnDoom;
    public int upgradeStartTurnPoison;
    public int upgradeStartTurnChannelCount;
    public int upgradeStartTurnCreateCount;
    public int upgradeStartTurnDiscardCount;
    public int upgradeEndCombatGold;
    public int upgradeXChannelBonus;

    // Status/Curse side-effects
    public int selfDamageOnDraw;   // Burn: deal 2 damage when drawn
    public int energyLossOnDraw;   // Void: lose 1 energy when drawn
    public boolean unplayable;     // status/curse can't be activated

    // When the site supplies a full upgraded description, these values keep
    // numeric upgrades faithful instead of applying a blanket +3/+1 rule.
    public boolean exactUpgrade;
    /** Upgrade keyword removals such as Apparition losing Ethereal. */
    public boolean upgradeRemoveEthereal;
    public boolean upgradeRemoveExhaust;
    public int upgradeDamage;
    public int upgradeBlock;
    public int upgradeDraw;
    public int upgradeEnergy;
    public int upgradeStrength;
    public int upgradeDexterity;
    public int upgradePoison;
    public int upgradeVulnerable;
    public int upgradeWeak;
    public int upgradeHits;
    public int upgradeFocus;

    public boolean upgraded;
    public int shopPrice;
    public int rarity;

    /** Run-long site modifier, kept separate from the one-time card upgrade. */
    public String enchantmentId;
    public int enchantmentLevel;
    public int enchantDamageBonus;
    public int enchantBlockBonus;
    public int enchantWeak;
    public int enchantSelfDamage;
    public int enchantMultiplierPercent;
    public int enchantFirstPlayDraw;
    public int enchantFirstPlayEnergy;
    public int enchantFirstPlayDamage;
    public int enchantMomentumBonus;
    public int enchantMomentumGain;
    public int enchantReplayCount;
    public boolean enchantPlayedThisCombat;
    public boolean enchantCostRandomOnDraw;
    public boolean enchantCostDecayAtEndTurn;
    /** Enchantment hooks that are not numeric combat modifiers. */
    public boolean enchantImbued;
    public boolean enchantPerfectFit;
    public boolean enchantClone;
    public boolean eternal;
    public boolean innate;

    public Card(String name, int type, int cost) {
        this.name = name;
        this.type = type;
        this.cost = cost;
        this.rarity = RARITY_COMMON;
    }

    public Card copy() {
        Card c = new Card(name, type, cost);
        c.catalogId = catalogId;
        c.catalogCharacter = catalogCharacter;
        c.catalogDescription = catalogDescription;
        c.catalogDescriptionUpgraded = catalogDescriptionUpgraded;
        c.catalogDescriptionZh = catalogDescriptionZh;
        c.catalogDescriptionUpgradedZh = catalogDescriptionUpgradedZh;
        c.catalogRarity = catalogRarity;
        c.catalogCostX = catalogCostX;
        c.catalogCostStarX = catalogCostStarX;
        c.upgradeCost = upgradeCost;
        c.damage = damage;
        c.block = block;
        c.vulnerableAmount = vulnerableAmount;
        c.weakAmount = weakAmount;
        c.strengthAmount = strengthAmount;
        c.vigorAmount = vigorAmount;
        c.upgradeVigor = upgradeVigor;
        c.exhaust = exhaust;
        c.ethereal = ethereal;
        c.upgradeRemoveEthereal = upgradeRemoveEthereal;
        c.upgradeRemoveExhaust = upgradeRemoveExhaust;
        c.poisonAmount = poisonAmount;
        c.dexterityAmount = dexterityAmount;
        c.drawAmount = drawAmount;
        c.energyAmount = energyAmount;
        c.healAmount = healAmount;
        c.maxHpAmount = maxHpAmount;
        c.discardAmount = discardAmount;
        c.upgradeAmount = upgradeAmount;
        c.selfDamageAmount = selfDamageAmount;
        c.retainAmount = retainAmount;
        c.vulnerableAllAmount = vulnerableAllAmount;
        c.weakAllAmount = weakAllAmount;
        c.poisonAllAmount = poisonAllAmount;
        c.enemyStrengthLoss = enemyStrengthLoss;
        c.enemyFocusLoss = enemyFocusLoss;
        c.upgradeHand = upgradeHand;
        c.upgradeDeck = upgradeDeck;
        c.removeFromCombat = removeFromCombat;
        c.randomTarget = randomTarget;
        c.retain = retain;
        c.costZero = costZero;
        c.freeOnTurn = freeOnTurn;
        c.shivCount = shivCount;
        c.shivDamageBonus = shivDamageBonus;
        c.upgradeShivDamageBonus = upgradeShivDamageBonus;
        c.grantsShivHitAll = grantsShivHitAll;
        c.shivHitAll = shivHitAll;
        c.shivEnchantmentId = shivEnchantmentId;
        c.channelOrb = channelOrb;
        c.channelCount = channelCount;
        c.upgradeChannelCount = upgradeChannelCount;
        c.evokeBonus = evokeBonus;
        c.evokeRightmostCount = evokeRightmostCount;
        c.evokeRightmostX = evokeRightmostX;
        c.evokeAllCount = evokeAllCount;
        c.evokeLeftmostAtEndTurn = evokeLeftmostAtEndTurn;
        c.transformHandCount = transformHandCount;
        c.transformDrawCount = transformDrawCount;
        c.transformAllHand = transformAllHand;
        c.startTurnTransformHandCount = startTurnTransformHandCount;
        c.transformCardId = transformCardId;
        c.transformTargetUpgraded = transformTargetUpgraded;
        c.upgradeTransformTargetUpgraded = upgradeTransformTargetUpgraded;
        c.sacrificeMinion = sacrificeMinion;
        c.triggerDamageOnEvokeLightning = triggerDamageOnEvokeLightning;
        c.starGain = starGain;
        c.starCost = starCost;
        c.doomAdd = doomAdd;
        c.bonusBlockIfDoomApplied = bonusBlockIfDoomApplied;
        c.upgradeBonusBlockIfDoomApplied = upgradeBonusBlockIfDoomApplied;
        c.forgeAmount = forgeAmount;
        c.forgePerHit = forgePerHit;
        c.startTurnForge = startTurnForge;
        c.sovereignBladeToken = sovereignBladeToken;
        c.summonSovereignBlade = summonSovereignBlade;
        c.sovereignBladeAllEnemies = sovereignBladeAllEnemies;
        c.sovereignBladeDoubleDamage = sovereignBladeDoubleDamage;
        c.sovereignBladeBlock = sovereignBladeBlock;
        c.sovereignBladeReplay = sovereignBladeReplay;
        c.minionAdd = minionAdd;
        c.focusAmount = focusAmount;
        c.doubleBlock = doubleBlock;
        c.drawAll = drawAll;
        c.xChannel = xChannel;
        c.channelPerEnemy = channelPerEnemy;
        c.fromDiscard = fromDiscard;
        c.fromDiscardAll = fromDiscardAll;
        c.fromDiscardCost = fromDiscardCost;
        c.putDiscardOnDrawTop = putDiscardOnDrawTop;
        c.putHandOnDrawTop = putHandOnDrawTop;
        c.upgradeDiscard = upgradeDiscard;
        c.addToDiscardCardId = addToDiscardCardId;
        c.addToDiscardCount = addToDiscardCount;
        c.addToDrawCardId = addToDrawCardId;
        c.addToDrawCount = addToDrawCount;
        c.addToHandCardId = addToHandCardId;
        c.addToHandCount = addToHandCount;
        c.playFromDrawCount = playFromDrawCount;
        c.playFromDrawX = playFromDrawX;
        c.playFromDrawRandom = playFromDrawRandom;
        c.playFromDrawAttackOnly = playFromDrawAttackOnly;
        c.playFromDrawExhaust = playFromDrawExhaust;
        c.playFromDiscardCount = playFromDiscardCount;
        c.playFromDiscardRandom = playFromDiscardRandom;
        c.playFromDiscardAttackOnly = playFromDiscardAttackOnly;
        c.createCardCount = createCardCount;
        c.createCardType = createCardType;
        c.createCardColorlessOnly = createCardColorlessOnly;
        c.createCardUpgraded = createCardUpgraded;
        c.createCardToDrawPile = createCardToDrawPile;
        c.createCardCostZero = createCardCostZero;
        c.upgradeCreateCardCount = upgradeCreateCardCount;
        c.copyToDiscard = copyToDiscard;
        c.shuffleHandIntoDraw = shuffleHandIntoDraw;
        c.copyHandCount = copyHandCount;
        c.copyHandType = copyHandType;
        c.copyHandColorlessOnly = copyHandColorlessOnly;
        c.upgradeCopyHandCount = upgradeCopyHandCount;
        c.upgradeDamagePerMinion = upgradeDamagePerMinion;
        c.repeatNextType = repeatNextType;
        c.repeatFirstCardEachTurn = repeatFirstCardEachTurn;
        c.sly = sly;
        c.slyTemporary = slyTemporary;
        c.grantSlyToSkill = grantSlyToSkill;
        c.makeSkillsSly = makeSkillsSly;
        c.costReductionPerTurnType = costReductionPerTurnType;
        c.costReductionPerTurn = costReductionPerTurn;
        c.costReductionPerEtherealCombat = costReductionPerEtherealCombat;
        c.costReductionPerExhaustCombat = costReductionPerExhaustCombat;
        c.costReductionOnDraw = costReductionOnDraw;
        c.drawEnergyThreshold = drawEnergyThreshold;
        c.drawEnergyAmount = drawEnergyAmount;
        c.triggerBlockOnAttack = triggerBlockOnAttack;
        c.triggerStrengthOnCard = triggerStrengthOnCard;
        c.triggerBlockOnExpensiveCard = triggerBlockOnExpensiveCard;
        c.triggerExpensiveCardCost = triggerExpensiveCardCost;
        c.triggerDrawOnVulnerable = triggerDrawOnVulnerable;
        c.triggerDrawOnExhaust = triggerDrawOnExhaust;
        c.triggerBlockOnExhaust = triggerBlockOnExhaust;
        c.triggerPoisonOnAttack = triggerPoisonOnAttack;
        c.triggerDamageOnBlock = triggerDamageOnBlock;
        c.triggerDamageOnCard = triggerDamageOnCard;
        c.triggerDamageOnDebuff = triggerDamageOnDebuff;
        c.upgradeTriggerDamageOnDebuff = upgradeTriggerDamageOnDebuff;
        c.triggerDamageOnStatus = triggerDamageOnStatus;
        c.upgradeTriggerDamageOnStatus = upgradeTriggerDamageOnStatus;
        c.triggerDamageOnDrawThreshold = triggerDamageOnDrawThreshold;
        c.triggerDamageOnDrawAmount = triggerDamageOnDrawAmount;
        c.upgradeTriggerDamageOnDrawAmount = upgradeTriggerDamageOnDrawAmount;
        c.drawOnShuffle = drawOnShuffle;
        c.playStrikeOnDraw = playStrikeOnDraw;
        c.endCombatRemoveCard = endCombatRemoveCard;
        c.forgeAllies = forgeAllies;
        c.triggerEnergyOnPower = triggerEnergyOnPower;
        c.triggerStrengthOnLoseHp = triggerStrengthOnLoseHp;
        c.triggerCreateAttackOnAttack = triggerCreateAttackOnAttack;
        c.copyThirdAttackOnThirdAttack = copyThirdAttackOnThirdAttack;
        c.triggerLightningOnPower = triggerLightningOnPower;
        c.upgradeTriggerLightningOnPower = upgradeTriggerLightningOnPower;
        c.startTurnEnergy = startTurnEnergy;
        c.startTurnDiscardAttack = startTurnDiscardAttack;
        c.hitAll = hitAll;
        c.hits = hits;
        c.xRepeat = xRepeat;
        c.xChannelBonus = xChannelBonus;
        c.doubleStrength = doubleStrength;
        c.strengthBonusMult = strengthBonusMult;
        c.damagePerExhaust = damagePerExhaust;
        c.damagePerOrb = damagePerOrb;
        c.damagePerMinion = damagePerMinion;
        c.damagePerEtherealCombat = damagePerEtherealCombat;
        c.damagePerCombatCard = damagePerCombatCard;
        c.upgradeDamagePerEtherealCombat = upgradeDamagePerEtherealCombat;
        c.damagePerVulnerable = damagePerVulnerable;
        c.damagePerSoul = damagePerSoul;
        c.damagePerDraw = damagePerDraw;
        c.upgradeDamagePerDraw = upgradeDamagePerDraw;
        c.platingAmount = platingAmount;
        c.upgradePlating = upgradePlating;
        c.damageEqualMinionMaxHp = damageEqualMinionMaxHp;
        c.permanentDamageGain = permanentDamageGain;
        c.upgradePermanentDamageGain = upgradePermanentDamageGain;
        c.damageEqualEnemyDoom = damageEqualEnemyDoom;
        c.starsOnKill = starsOnKill;
        c.drawIfFirstCard = drawIfFirstCard;
        c.bodySlam = bodySlam;
        c.lifesteal = lifesteal;
        c.barricade = barricade;
        c.nextTurnEnergy = nextTurnEnergy;
        c.nextTurnDraw = nextTurnDraw;
        c.nextTurnBlock = nextTurnBlock;
        c.nextTurnStars = nextTurnStars;
        c.retainBlockNextTurn = retainBlockNextTurn;
        c.returnToHandNextTurn = returnToHandNextTurn;
        c.returnToDrawTop = returnToDrawTop;
        c.startTurnPlayFromExhaust = startTurnPlayFromExhaust;
        c.endTurnPlayFromExhaust = endTurnPlayFromExhaust;
        c.triggerLightningPassiveCount = triggerLightningPassiveCount;
        c.upgradeTriggerLightningPassiveCount = upgradeTriggerLightningPassiveCount;
        c.triggerDarkPassiveCount = triggerDarkPassiveCount;
        c.upgradeTriggerDarkPassiveCount = upgradeTriggerDarkPassiveCount;
        c.retainHandThisTurn = retainHandThisTurn;
        c.startTurnDraw = startTurnDraw;
        c.startTurnBlock = startTurnBlock;
        c.startTurnDoom = startTurnDoom;
        c.startTurnPoison = startTurnPoison;
        c.startTurnVigor = startTurnVigor;
        c.upgradeStartTurnVigor = upgradeStartTurnVigor;
        c.startTurnChannelOrb = startTurnChannelOrb;
        c.startTurnChannelCount = startTurnChannelCount;
        c.startTurnCreateCount = startTurnCreateCount;
        c.startTurnCreateType = startTurnCreateType;
        c.startTurnCreateColorlessOnly = startTurnCreateColorlessOnly;
        c.startTurnCreateUpgraded = startTurnCreateUpgraded;
        c.startTurnShivCount = startTurnShivCount;
        c.startTurnDiscardCount = startTurnDiscardCount;
        c.endTurnDamage = endTurnDamage;
        c.endTurnGoldLoss = endTurnGoldLoss;
        c.endTurnWeak = endTurnWeak;
        c.endTurnFrail = endTurnFrail;
        c.endTurnPerCard = endTurnPerCard;
        c.endTurnPlayRandomAttackCount = endTurnPlayRandomAttackCount;
        c.endCombatGold = endCombatGold;
        c.upgradeNextTurnEnergy = upgradeNextTurnEnergy;
        c.upgradeNextTurnDraw = upgradeNextTurnDraw;
        c.upgradeNextTurnBlock = upgradeNextTurnBlock;
        c.upgradeNextTurnStars = upgradeNextTurnStars;
        c.upgradeForgeAmount = upgradeForgeAmount;
        c.upgradeStartTurnDraw = upgradeStartTurnDraw;
        c.upgradeStartTurnBlock = upgradeStartTurnBlock;
        c.upgradeStartTurnDoom = upgradeStartTurnDoom;
        c.upgradeStartTurnPoison = upgradeStartTurnPoison;
        c.upgradeStartTurnChannelCount = upgradeStartTurnChannelCount;
        c.upgradeStartTurnCreateCount = upgradeStartTurnCreateCount;
        c.upgradeStartTurnDiscardCount = upgradeStartTurnDiscardCount;
        c.upgradeEndCombatGold = upgradeEndCombatGold;
        c.upgradeXChannelBonus = upgradeXChannelBonus;
        c.selfDamageOnDraw = selfDamageOnDraw;
        c.energyLossOnDraw = energyLossOnDraw;
        c.unplayable = unplayable;
        c.exactUpgrade = exactUpgrade;
        c.upgradeDamage = upgradeDamage;
        c.upgradeBlock = upgradeBlock;
        c.upgradeDraw = upgradeDraw;
        c.upgradeEnergy = upgradeEnergy;
        c.upgradeStrength = upgradeStrength;
        c.upgradeDexterity = upgradeDexterity;
        c.upgradePoison = upgradePoison;
        c.upgradeVulnerable = upgradeVulnerable;
        c.upgradeWeak = upgradeWeak;
        c.upgradeHits = upgradeHits;
        c.upgradeFocus = upgradeFocus;
        c.upgraded = upgraded;
        c.shopPrice = shopPrice;
        c.rarity = rarity;
        c.enchantmentId = enchantmentId;
        c.enchantmentLevel = enchantmentLevel;
        c.enchantDamageBonus = enchantDamageBonus;
        c.enchantBlockBonus = enchantBlockBonus;
        c.enchantWeak = enchantWeak;
        c.enchantSelfDamage = enchantSelfDamage;
        c.enchantMultiplierPercent = enchantMultiplierPercent;
        c.enchantFirstPlayDraw = enchantFirstPlayDraw;
        c.enchantFirstPlayEnergy = enchantFirstPlayEnergy;
        c.enchantFirstPlayDamage = enchantFirstPlayDamage;
        c.enchantMomentumBonus = enchantMomentumBonus;
        c.enchantMomentumGain = enchantMomentumGain;
        c.enchantReplayCount = enchantReplayCount;
        c.enchantPlayedThisCombat = enchantPlayedThisCombat;
        c.enchantCostRandomOnDraw = enchantCostRandomOnDraw;
        c.enchantCostDecayAtEndTurn = enchantCostDecayAtEndTurn;
        c.enchantImbued = enchantImbued;
        c.enchantPerfectFit = enchantPerfectFit;
        c.enchantClone = enchantClone;
        c.eternal = eternal;
        c.innate = innate;
        return c;
    }

    public boolean randomHits() {
        return "volley-colorless".equals(catalogId) || "stardust-the-regent".equals(catalogId);
    }

    public boolean needsTarget() {
        if (unplayable || hitAll || randomHits()) return false;
        return dealsAttackDamage() || vulnerableAmount > 0 || weakAmount > 0
                || (poisonAmount > 0 && type != TYPE_POWER) || (doomAdd > 0 && type != TYPE_POWER)
                || enemyStrengthLoss > 0 || enemyFocusLoss > 0 || "malaise-silent".equals(catalogId);
    }

    public boolean dealsAttackDamage() {
        return type == TYPE_ATTACK && (damage > 0 || bodySlam || damagePerExhaust > 0 || damagePerOrb > 0
                || damagePerMinion > 0 || damagePerEtherealCombat > 0 || damagePerCombatCard > 0
                || damagePerVulnerable > 0 || damagePerSoul > 0 || damageEqualEnemyDoom || damageEqualMinionMaxHp);
    }

    /** Full site card text used by the enlarged card preview in combat. */
    public String description() {
        String displayBase = catalogDescriptionZh != null && catalogDescriptionZh.length() > 0
                ? catalogDescriptionZh : catalogDescription;
        String displayUpgraded = catalogDescriptionUpgradedZh != null && catalogDescriptionUpgradedZh.length() > 0
                ? catalogDescriptionUpgradedZh : catalogDescriptionUpgraded;
        if (displayBase != null && displayBase.length() > 0) {
            String text = upgraded && displayUpgraded != null && displayUpgraded.length() > 0
                    ? displayUpgraded : displayBase;
            String result = CardText.format(this, text);
            if (exhaust && result.indexOf("消耗") < 0) result += "\n消耗。";
            if (ethereal && result.indexOf("虚无") < 0) result += "\n虚无。";
            if (innate && result.indexOf("固有") < 0 && result.indexOf("先天") < 0) result += "\n固有。";
            if (enchantmentId != null) result = result + " [" + Enchantment.displayName(enchantmentId, enchantmentLevel) + "]";
            return result;
        }
        StringBuffer sb = new StringBuffer();
        if (unplayable) {
            if (type == TYPE_CURSE) sb.append("诅咒牌。");
            else if (type == TYPE_STATUS) sb.append("状态牌。");
            if (selfDamageOnDraw > 0) {
                sb.append("抽到时受到 ").append(selfDamageOnDraw).append(" 点伤害。");
            }
            if (energyLossOnDraw > 0) {
                sb.append("抽到时失去 ").append(energyLossOnDraw).append(" 点能量。");
            }
            sb.append("无法打出。");
            return sb.toString();
        }
        if (bodySlam) {
            sb.append("造成等同于格挡的伤害。");
        } else if (hitAll) {
            sb.append("对所有敌人造成 ").append(damage).append(" 点伤害。");
        } else if (damage > 0) {
            sb.append("造成 ").append(damage).append(" 点伤害。");
            if (strengthBonusMult > 0)
                sb.append(" 额外+").append(strengthBonusMult).append("×力量。");
        }
        if (doubleStrength) sb.append("力量翻倍。");
        if (lifesteal) sb.append("吸血。");
        if (block > 0) sb.append("获得 ").append(block).append(" 点格挡。");
        if (vulnerableAmount > 0) sb.append("施加 ").append(vulnerableAmount).append(" 层易伤。");
        if (weakAmount > 0) sb.append("施加 ").append(weakAmount).append(" 层虚弱。");
        if (poisonAmount > 0) sb.append("施加 ").append(poisonAmount).append(" 层中毒。");
        if (strengthAmount > 0) sb.append("获得 ").append(strengthAmount).append(" 点力量。");
        if (dexterityAmount > 0) sb.append("获得 ").append(dexterityAmount).append(" 点敏捷。");
        if (drawAmount > 0) sb.append("抽 ").append(drawAmount).append(" 张牌。");
        if (energyAmount > 0) sb.append("获得 ").append(energyAmount).append(" 点能量。");
        if (shivCount > 0) sb.append("将 ").append(shivCount).append(" 张小刀置入手牌。");
        if (channelOrb == 1) sb.append("充能 1 个冰球。");
        else if (channelOrb == 2) sb.append("充能 1 个闪电球。");
        else if (channelOrb == 3) sb.append("充能 1 个暗球。");
        else if (channelOrb == 4) sb.append("充能 1 个等离子球。");
        if (evokeBonus > 0) sb.append("触发多造成 ").append(evokeBonus).append(" 点伤害。");
        if (starCost > 0) sb.append("消耗 ").append(starCost).append(" 点星辰(每点+3伤害)。");
        if (starGain > 0) sb.append("获得 ").append(starGain).append(" 点星辰。");
        if (doomAdd > 0) sb.append("对目标附加 ").append(doomAdd).append(" 层末日。");
        if (platingAmount > 0) sb.append("获得 ").append(platingAmount).append(" 层覆甲。");
        if (minionAdd > 0) sb.append("召唤 ").append(minionAdd).append(" 个亡灵仆从。");
        if (exhaust) sb.append("消耗。");
        if (ethereal) sb.append("虚无。");
        if (upgraded) sb.append("(已升级)");
        if (enchantmentId != null) sb.append(" 附魔:").append(Enchantment.displayName(enchantmentId, enchantmentLevel));
        if (sb.length() == 0) sb.append("无效果。");
        return sb.toString();
    }

    private static String stripCatalogMarkup(String text) {
        StringBuffer out = new StringBuffer();
        boolean tag = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '[') tag = true;
            else if (ch == ']') tag = false;
            else if (!tag) out.append(ch);
        }
        return out.toString();
    }

    public boolean isStatus() { return type == TYPE_STATUS; }
    public boolean isCurse()  { return type == TYPE_CURSE; }

    public void upgrade() {
        if (upgraded) return;
        if (exactUpgrade) {
            if (upgradeDamage > 0) damage = upgradeDamage;
            if (upgradeBlock > 0) block = upgradeBlock;
            if (upgradeBonusBlockIfDoomApplied > 0)
                bonusBlockIfDoomApplied = upgradeBonusBlockIfDoomApplied;
            if (upgradeVulnerable > 0) vulnerableAmount = upgradeVulnerable;
            if (upgradeWeak > 0) weakAmount = upgradeWeak;
            if (upgradeStrength > 0) strengthAmount = upgradeStrength;
            if (upgradeVigor > 0) vigorAmount = upgradeVigor;
            if (upgradePoison > 0) poisonAmount = upgradePoison;
            if (upgradeDexterity > 0) dexterityAmount = upgradeDexterity;
            if (upgradeDraw > 0) drawAmount = upgradeDraw;
            if (upgradeEnergy > 0) energyAmount = upgradeEnergy;
            if (upgradeHits > 0) hits = upgradeHits;
            if (upgradeFocus > 0) focusAmount = upgradeFocus;
            if (upgradeShivDamageBonus > 0) shivDamageBonus = upgradeShivDamageBonus;
            if (upgradeCopyHandCount > 0) copyHandCount = upgradeCopyHandCount;
            if (upgradeCreateCardCount > 0) createCardCount = upgradeCreateCardCount;
            if (upgradeTransformTargetUpgraded) transformTargetUpgraded = true;
            if (upgradeDamagePerMinion > 0) damagePerMinion = upgradeDamagePerMinion;
            if (upgradeDamagePerEtherealCombat > 0) damagePerEtherealCombat = upgradeDamagePerEtherealCombat;
            if (upgradeDamagePerDraw > 0) damagePerDraw = upgradeDamagePerDraw;
            if (upgradePlating > 0) platingAmount = upgradePlating;
            if (upgradePermanentDamageGain > 0) permanentDamageGain = upgradePermanentDamageGain;
            if (poisonAllAmount > 0) poisonAllAmount = poisonAmount;
            if (weakAllAmount > 0) weakAllAmount = weakAmount;
            if (vulnerableAllAmount > 0) vulnerableAllAmount = vulnerableAmount;
            if (upgradeNextTurnEnergy > 0) nextTurnEnergy = upgradeNextTurnEnergy;
            if (upgradeNextTurnDraw > 0) nextTurnDraw = upgradeNextTurnDraw;
            if (upgradeNextTurnBlock > 0) nextTurnBlock = upgradeNextTurnBlock;
            if (upgradeNextTurnStars > 0) nextTurnStars = upgradeNextTurnStars;
            if (upgradeForgeAmount > 0) forgeAmount = upgradeForgeAmount;
            if (upgradeStartTurnDraw > 0) startTurnDraw = upgradeStartTurnDraw;
            if (upgradeStartTurnBlock > 0) startTurnBlock = upgradeStartTurnBlock;
            if (upgradeStartTurnDoom > 0) startTurnDoom = upgradeStartTurnDoom;
            if (upgradeStartTurnPoison > 0) startTurnPoison = upgradeStartTurnPoison;
            if (upgradeStartTurnVigor > 0) startTurnVigor = upgradeStartTurnVigor;
            if (upgradeStartTurnChannelCount > 0) startTurnChannelCount = upgradeStartTurnChannelCount;
            if (upgradeStartTurnCreateCount > 0) startTurnCreateCount = upgradeStartTurnCreateCount;
            if (upgradeStartTurnDiscardCount > 0) startTurnDiscardCount = upgradeStartTurnDiscardCount;
            if (upgradeEndCombatGold > 0) endCombatGold = upgradeEndCombatGold;
            if (upgradeXChannelBonus > 0) xChannelBonus = upgradeXChannelBonus;
            if (upgradeCost >= 0) cost = upgradeCost;
            if (upgradeTriggerDamageOnDebuff > 0) triggerDamageOnDebuff = upgradeTriggerDamageOnDebuff;
            if (upgradeTriggerDamageOnStatus > 0) triggerDamageOnStatus = upgradeTriggerDamageOnStatus;
            if (upgradeTriggerDamageOnDrawAmount > 0) triggerDamageOnDrawAmount = upgradeTriggerDamageOnDrawAmount;
            if (upgradeChannelCount > 0) channelCount = upgradeChannelCount;
            if (upgradeCreateCardCount > 0 && addToDrawCount > 0) addToDrawCount = upgradeCreateCardCount;
            if (upgradeTriggerLightningPassiveCount > 0) triggerLightningPassiveCount = upgradeTriggerLightningPassiveCount;
            if (upgradeTriggerDarkPassiveCount > 0) triggerDarkPassiveCount = upgradeTriggerDarkPassiveCount;
            if (upgradeTriggerLightningOnPower > 0) triggerLightningOnPower = upgradeTriggerLightningOnPower;
            if (upgradeRemoveEthereal) ethereal = false;
            if (upgradeRemoveExhaust) exhaust = false;
        } else {
            if (damage > 0) damage += 3;
            if (block > 0) block += 3;
            if (vulnerableAmount > 0) vulnerableAmount += 1;
            if (weakAmount > 0) weakAmount += 1;
            if (strengthAmount > 0) strengthAmount += 1;
            if (poisonAmount > 0) poisonAmount += 2;
            if (dexterityAmount > 0) dexterityAmount += 1;
            if (drawAmount > 0) drawAmount += 1;
        }
        if (shivCount > 0) shivCount += 1;
        name = name + "+";
        upgraded = true;
    }

    // === Status & Curse cards ===
    public static Card makeStatusWound() {
        Card c = new Card("伤口", TYPE_STATUS, -1);
        c.unplayable = true;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeStatusDazed() {
        Card c = new Card("迷茫", TYPE_STATUS, -1);
        c.unplayable = true;
        c.exhaust = true;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeStatusSlimed() {
        Card c = new Card("被粘", TYPE_STATUS, 1);
        c.unplayable = true;
        c.exhaust = true;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeStatusBurn() {
        Card c = new Card("灼烧", TYPE_STATUS, -1);
        c.unplayable = true;
        c.exhaust = true;
        c.selfDamageOnDraw = 2;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeStatusVoid() {
        Card c = new Card("虚空", TYPE_STATUS, -1);
        c.unplayable = true;
        c.exhaust = true;
        c.energyLossOnDraw = 1;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeStatusSoot() {
        Card c = new Card("\u7164\u7070", TYPE_STATUS, -1);
        c.catalogId = "soot-status";
        c.unplayable = true;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeCurseDecay() {
        Card c = new Card("衰朽", TYPE_CURSE, -1);
        c.unplayable = true;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeCurseDoubt() {
        Card c = new Card("疑虑", TYPE_CURSE, 0);
        c.unplayable = true;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeCurseNormality() {
        Card c = new Card("常态", TYPE_CURSE, 1);
        c.unplayable = true;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeCurseGuilty() {
        Card c = new Card("罪恶", TYPE_CURSE, -1);
        c.unplayable = true;
        c.rarity = RARITY_SPECIAL;
        return c;
    }
    public static Card makeCursePain() {
        Card c = new Card("痛苦", TYPE_CURSE, 1);
        c.unplayable = true;
        c.selfDamageOnDraw = 1;
        c.rarity = RARITY_SPECIAL;
        return c;
    }

    public static Card rollStatus() {
        int r = RNG.nextInt(5);
        switch (r) {
            case 0: return makeStatusWound();
            case 1: return makeStatusDazed();
            case 2: return makeStatusSlimed();
            case 3: return makeStatusBurn();
            default: return makeStatusVoid();
        }
    }

    public static Card rollCurse() {
        int r = RNG.nextInt(4);
        switch (r) {
            case 0: return makeCurseDecay();
            case 1: return makeCurseDoubt();
            case 2: return makeCurseNormality();
            default: return makeCursePain();
        }
    }
}
