package sts2;

public class Relic {
    public static final int CATALOG_BASE_ID = 1000;
    public static final int R_BURNING_BLOOD   = 0;  // Ironclad: heal 6 after combat
    public static final int R_RING_OF_SNAKE   = 1;  // Silent: +1 card draw on turn start
    public static final int R_IRON            = 2;  // +1 strength permanently
    public static final int R_RED_STONE       = 3;  // +1 energy (but -1 card draw)
    public static final int R_GOLD_KEY        = 4;  // +15% gold from combats
    public static final int R_TORCH           = 5;  // floor 1-3 damage +25%
    public static final int R_DRUMSTICK       = 6;  // heals 50% more
    public static final int R_GOLD_SCYTHE     = 7;  // +25% gold
    public static final int R_WIND_BOOTS      = 8;  // +1 dexterity on floor start
    public static final int R_SOUL_BELL       = 9;  // event gold x2
    public static final int R_HEART_SHARD     = 10; // +10 max HP, +1 orb slot
    public static final int R_LOOT_BAG        = 11; // +1 reward card option
    // Tier-2 relics (added in content audit)
    public static final int R_GOLDEN_IDOL     = 12; // +25% gold, take +1 dmg per hit
    public static final int R_FEED            = 13; // +1 max HP after killing enemy
    public static final int R_PEN_NIB         = 14; // every 10th attack deals double
    public static final int R_SHURIKEN        = 15; // every 3 attacks: +1 strength
    public static final int R_DATA_DISK       = 16; // start combat with 1 lightning orb (Defect)
    public static final int R_NECKLACE        = 17; // remove 1 card at start (free removal)
    public static final int R_BLOOD_VIAL      = 18; // heal 2 HP at end of every combat
    public static final int R_MEAL_TICKET     = 19; // +5 HP entering shop
    public static final int R_SILK            = 20; // +1 dexterity permanently
    public static final int R_AKABEKO         = 21; // first attack each combat deals +8 dmg
    public static final int R_WAR_DRUM        = 22; // +1 energy on first turn of combat
    public static final int R_CRACKED_CORE    = 23; // Defect starting relic
    public static final int R_DIVINE_RIGHT    = 24; // Regent starting relic
    public static final int R_BOUND_PHYLACTERY = 25; // Necrobinder starting relic

    public static final int COUNT = 26;

    public int id;
    public int counter;
    public String name;
    public String desc;
    /** Site-backed identity; ids below CATALOG_BASE_ID are legacy mechanics. */
    public String catalogId;
    public String catalogRarity;
    public String catalogDescriptionEn;
    public boolean catalogOnly;
    public int catalogPickupMaxHp;
    public int catalogPickupHeal;
    public int catalogStartBlock;
    public int catalogStartPlating;
    public int catalogStartEnergy;
    /** Focus granted at the start of each combat by site relics such as Data Disk. */
    public int catalogCombatStartFocus;
    /** Vigor granted at combat start (for example Akabeko). */
    public int catalogCombatStartVigor;
    /** Draw bonus that applies only on the opening turn of a combat. */
    public int catalogCombatStartDraw;
    /** Draw bonus that applies at the start of every turn. */
    public int catalogStartDraw;
    public int catalogStartStrength;
    public int catalogStartDexterity;
    public int catalogCombatStartHeal;
    /** Thorns granted at the start of combat by relics such as Bronze Scales. */
    public int catalogCombatStartThorns;
    public int catalogCombatStartStars;
    public int catalogCombatStartForge;
    public int catalogCombatStartShivs;
    public int catalogCombatStartDazed;
    public int catalogCombatStartColorless;
    public boolean catalogCombatStartRandomCard;
    public int catalogFirstLoseHpDraw;
    public int catalogFirstLoseHpHeal;
    public int catalogFirstPowerBlock;
    public int catalogPlaySkillCombatThreshold;
    public int catalogPlaySkillBlock;
    public boolean catalogFirstExhaustSkillCopy;
    public boolean catalogFirstCardBlockDouble;
    public int catalogShuffleBlock;
    public boolean catalogGuaranteedCombatPotion;
    public int catalogCreateCardBlock;
    public int catalogNoAttackNextTurnEnergy;
    public int catalogNoAttackEndTurnBlock;
    public int catalogFreeCardTurnThreshold;
    public int catalogMaxCardsPerTurn;
    public int catalogTurnGate;
    public int catalogTurnGateInterval;
    public int catalogTurnGateEnergy;
    public int catalogTurnGateDraw;
    public int catalogTurnGateBlock;
    public int catalogTurnGateStrength;
    public int catalogTurnGateDexterity;
    public boolean catalogTurnGateRepeats;
    public int catalogCombatHeal;
    public int catalogCombatGold;
    public int catalogPickupGold;
    public int catalogPickupPotionSlots;
    public int catalogPickupUpgradeCards;
    public int catalogPickupTransformUpgradeCards;
    public int catalogPickupRemoveCards;
    public String catalogPickupAddCardId;
    public boolean catalogPickupRandomCard;
    /** One-shot deck enchantment applied when this relic is picked up. */
    public String catalogPickupEnchantmentId;
    public int catalogPickupEnchantmentLevel;
    public int catalogPickupEnchantmentCount;
    /** -2 means Attack or Skill; -1 means any card. */
    public int catalogPickupEnchantmentType = -1;
    public boolean catalogPickupEnchantmentRandom;
    public boolean catalogPickupEnchantmentAllStrikes;
    public boolean catalogPickupEnchantmentAllDefends;
    public String catalogRewardEnchantmentId;
    public int catalogRewardEnchantmentLevel;
    public boolean catalogRewardEnchantmentAll;
    public boolean catalogRewardEnchantmentFirstOnly;
    public boolean catalogRewardEnchantmentUsed;
    public int catalogEnchantedAttackDamage;
    public boolean catalogPickupLoseAllGold;
    public boolean catalogCombatStartRandomRetain;
    public int catalogShopHeal;
    public int catalogPotionStrength;
    public int catalogFloorGold;
    public boolean catalogFloorGoldDisabled;
    public int catalogStartTurnEnergy;
    public int catalogStartTurnDraw;
    public int catalogStartTurnBlock;
    public int catalogStartTurnStrength;
    public int catalogStartTurnDexterity;
    public int catalogCombatStartVulnerable;
    public int catalogCombatStartWeak;
    public int catalogCombatStartPoison;
    public int catalogCombatStartDamage;
    public int catalogCombatStartChannelOrb;
    public int catalogCombatStartChannelCount;
    public int catalogPlayPowerDraw;
    public int catalogPlayPowerDamage;
    public int catalogPlayPowerFreeHand;
    public int catalogPlayAttackBlock;
    public int catalogPlaySkillDamage;
    public int catalogPlaySkillThreshold;
    public int catalogPlayCostThreshold;
    public int catalogPlayCostBlock;
    public int catalogPlayCostEnergy;
    public int catalogEnemyDeathEnergy;
    public int catalogEnemyDeathDraw;
    public int catalogPlayCardThreshold;
    public int catalogPlayCardDraw;
    public int catalogDrawNextTurnIfPlayedAtMost;
    public int catalogDrawNextTurnAmount;
    public int catalogExhaustThreshold;
    public int catalogExhaustDraw;
    public int catalogExhaustDamageAll;
    public int catalogExhaustStrength;
    public int catalogPlayShivDexterity;
    public int catalogPlayAttackRandomDamage;
    public int catalogPlayAttackThreshold;
    public int catalogDiscardDamage;
    public int catalogAttackThresholdBlock;
    public int catalogAttackThresholdEnergy;
    public int catalogMinUnblockedAttackDamage;
    public int catalogDeathHealPercent;
    public boolean catalogDeathHealUsed;
    public int catalogLowHpStrength;
    public int catalogOrbSlots;
    public int catalogRightmostOrbPassiveRepeats;
    public int catalogXEffectBonus;
    public int catalogDiscardBlock;
    public int catalogLoseHpNextBlock;
    public int catalogStartTurnDamage;
    public int catalogStartTurnAllEnemyStrength;
    public boolean catalogStartTurnRandomAttack;
    public int catalogEndTurnBlockPerCard;
    public int catalogEndTurnStars;
    public boolean catalogEndTurnRetainHand;
    public int catalogQuestionHeal;
    public int catalogRestMaxHp;
    public int catalogRestHealBonus;
    public int catalogRestHealPerFive;
    public int catalogRestPotionCount;
    public int catalogChannelThreshold;
    public int catalogChannelDamageAll;
    /** Additional site rules covered by the generic catalog adapter. */
    public int catalogEnemyGoldBonus;
    public int catalogEliteRelicReward;
    public int catalogEliteCardReward;
    public int catalogNormalCardReward;
    public int catalogEliteCombatDraw;
    public int catalogEliteCombatEnergy;
    public int catalogEliteCombatStrength;
    public int catalogStartCombatEtherealCards;
    public boolean catalogStartCombatUpgradeHand;
    public boolean catalogNextCombatUpgradeHand;
    public int catalogEndCombatMaxHp;
    public int catalogEndCombatHealThresholdPercent;
    public int catalogEndCombatHeal;
    public int catalogFirstStrengthDouble;
    public int catalogWeakDamageTakenPercent;
    public int catalogPersistBlock;
    public int catalogStrikeDamageBonus;
    public int catalogUpgradedAttackDamage;
    public int catalogDoomDamageTakenPercent;
    /** Per-turn cap on HP lost after Block (Beating Remnant). */
    public int catalogMaxHpLossPerTurn;
    /** Flat reduction to HP loss after Block (Tungsten Rod). */
    public int catalogFlatDamageReduction;
    /** Vulnerable damage bonus override, expressed as a percent (Paper Phrog). */
    public int catalogVulnerableDamageBonusPercent;
    /** Incoming enemy damage reduction when the player played few cards (Diadem). */
    public int catalogFewCardsDamageReductionPercent;
    /** Multiplier for combat gold rewards (Bowler Hat and similar). */
    public int catalogGoldBonusPercent;
    /** Preserve unused energy between turns (Ice Cream). */
    public boolean catalogConserveEnergy;
    /** Percentage discount applied to every merchant product. */
    public int catalogShopDiscountPercent;
    /** Prevent all later gold gains (Ectoplasm). */
    public boolean catalogNoGold;
    /** Prevent all later potion gains (Sozu). */
    public boolean catalogNoPotions;
    /** Include cards from every character in future card rewards (Prismatic Gem). */
    public boolean catalogCrossColorRewards;
    /** Add a Soot status whenever the draw pile is shuffled (Biiig Hug). */
    public boolean catalogSootOnShuffle;
    public int catalogPickupPotionCount;
    public int catalogPickupRelicCount;
    public int catalogPickupCurseCount;
    public int catalogPickupApparitionCount;
    public boolean catalogPickupRandomRareCard;
    public boolean catalogPickupAddStrikeDefend;
    public boolean catalogCombatStartFillEmptyPotions;

    public Relic(int id) {
        this.id = id;
        counter = 0;
        switch (id) {
            case R_BURNING_BLOOD: name="燃烧之血"; desc="战斗结束 回6血"; break;
            case R_RING_OF_SNAKE: name="蛇之指环"; desc="回合开始 多抽1牌"; break;
            case R_IRON:          name="钢铁";     desc="永久+1力量"; break;
            case R_RED_STONE:     name="红石";     desc="+1能量 -1抽牌"; break;
            case R_GOLD_KEY:      name="黄金钥匙"; desc="战斗金币+15%"; break;
            case R_TORCH:         name="火炬";     desc="前3层 伤害+25%"; break;
            case R_DRUMSTICK:     name="鸡腿";     desc="治疗+50%"; break;
            case R_GOLD_SCYTHE:   name="黄金镰";   desc="金币+25%"; break;
            case R_WIND_BOOTS:    name="风之靴";   desc="每层开始 +1敏捷"; break;
            case R_SOUL_BELL:     name="灵魂铃";   desc="事件金币翻倍"; break;
            case R_HEART_SHARD:   name="心之碎片"; desc="+10最大生命 +1球槽"; break;
            case R_LOOT_BAG:      name="战利品袋"; desc="卡牌奖励+1选项"; break;
            case R_GOLDEN_IDOL:   name="金像";     desc="金币+25% 受到伤害+1"; break;
            case R_FEED:          name="吞噬";     desc="击杀敌人 +1最大生命"; break;
            case R_PEN_NIB:       name="笔尖";     desc="每第10次攻击 双倍伤害"; break;
            case R_SHURIKEN:      name="手里剑";   desc="每回合第3次攻击 +1力量"; break;
            case R_DATA_DISK:     name="数据盘";   desc="战斗开始 引导闪电球"; break;
            case R_NECKLACE:      name="项链";     desc="开始时移除1张牌"; break;
            case R_BLOOD_VIAL:    name="血瓶";     desc="战斗结束 +2生命"; break;
            case R_MEAL_TICKET:   name="餐券";     desc="进入商店 +5生命"; break;
            case R_SILK:          name="丝绸";     desc="永久+1敏捷"; break;
            case R_AKABEKO:       name="阿卡贝科"; desc="每场战斗 首攻+8伤害"; break;
            case R_WAR_DRUM:      name="战鼓";     desc="首回合 +1能量"; break;
            case R_CRACKED_CORE:  name="破损核心"; desc="战斗开始 引导闪电球"; break;
            case R_DIVINE_RIGHT:  name="神圣权利"; desc="战斗开始获得1星辰"; break;
            case R_BOUND_PHYLACTERY: name="束缚遗物"; desc="战斗开始召唤骷髅"; break;
        }
    }

    public int glyphColor() {
        switch (id) {
            case R_BURNING_BLOOD: return 0xFF5A4A;
            case R_RING_OF_SNAKE: return 0x6FA8DC;
            case R_IRON:          return 0xC8C0B0;
            case R_RED_STONE:     return 0xFF5A5A;
            case R_GOLD_KEY:      return 0xFFD24A;
            case R_TORCH:         return 0xFFAA33;
            case R_DRUMSTICK:     return 0xE8C870;
            case R_GOLD_SCYTHE:   return 0xFFCC55;
            case R_WIND_BOOTS:    return 0xAEFFFF;
            case R_SOUL_BELL:     return 0xC8A0FF;
            case R_HEART_SHARD:   return 0x4CFF4C;
            case R_LOOT_BAG:      return 0xC8C8C8;
            case R_GOLDEN_IDOL:   return 0xFFD24A;
            case R_FEED:          return 0xC84030;
            case R_PEN_NIB:       return 0x8B7355;
            case R_SHURIKEN:      return 0xC8C8D8;
            case R_DATA_DISK:     return 0x6A8AC8;
            case R_NECKLACE:      return 0xE8E0C0;
            case R_BLOOD_VIAL:    return 0x6A4040;
            case R_MEAL_TICKET:   return 0xE8B870;
            case R_SILK:          return 0xC8A0D8;
            case R_AKABEKO:       return 0xC88040;
            case R_WAR_DRUM:      return 0x8B4513;
            case R_CRACKED_CORE:  return 0xA0D8FF;
            case R_DIVINE_RIGHT:  return 0xFFE080;
            case R_BOUND_PHYLACTERY: return 0xA080C0;
        }
        return 0xA0A0A0;
    }

    public String shortTag() {
        if (catalogOnly && name != null && name.length() > 0) return name.substring(0, 1);
        switch (id) {
            case R_BURNING_BLOOD: return "血";
            case R_RING_OF_SNAKE: return "蛇";
            case R_IRON:          return "铁";
            case R_RED_STONE:     return "石";
            case R_GOLD_KEY:      return "钥";
            case R_TORCH:         return "火";
            case R_DRUMSTICK:     return "鸡";
            case R_GOLD_SCYTHE:   return "镰";
            case R_WIND_BOOTS:    return "风";
            case R_SOUL_BELL:     return "铃";
            case R_HEART_SHARD:   return "心";
            case R_LOOT_BAG:      return "袋";
            case R_GOLDEN_IDOL:   return "像";
            case R_FEED:          return "吞";
            case R_PEN_NIB:       return "笔";
            case R_SHURIKEN:      return "剑";
            case R_DATA_DISK:     return "盘";
            case R_NECKLACE:      return "链";
            case R_BLOOD_VIAL:    return "瓶";
            case R_MEAL_TICKET:   return "券";
            case R_SILK:          return "丝";
            case R_AKABEKO:       return "科";
            case R_WAR_DRUM:      return "鼓";
            case R_CRACKED_CORE:  return "核";
            case R_DIVINE_RIGHT:  return "权";
            case R_BOUND_PHYLACTERY: return "缚";
        }
        return "?";
    }

    public static Relic roll(int excludeId) {
        int tries = 0;
        while (tries < 20) {
            int id = RNG.nextInt(COUNT);
            if (id != excludeId) return new Relic(id);
            tries++;
        }
        return new Relic(0);
    }

    public static Relic[] rollSet(int n, java.util.Vector owned) {
        Relic[] out = new Relic[n];
        if (ContentCatalog.relicCount() > 0 && RNG.chance(70)) {
            java.util.Vector usedCatalog = new java.util.Vector();
            for (int i = 0; i < owned.size(); i++) {
                Relic old = (Relic) owned.elementAt(i);
                if (old.catalogOnly && old.catalogId != null) usedCatalog.addElement(old.catalogId);
            }
            for (int i = 0; i < n; i++) {
                Relic picked = null;
                for (int tries = 0; tries < 40 && picked == null; tries++) {
                    int index = RNG.nextInt(ContentCatalog.relicCount());
                    Relic candidate = ContentCatalog.relicAt(index);
                    if (candidate == null || candidate.catalogId == null) continue;
                    boolean seen = false;
                    for (int j = 0; j < usedCatalog.size(); j++) {
                        if (candidate.catalogId.equals((String) usedCatalog.elementAt(j))) { seen = true; break; }
                    }
                    if (!seen) picked = candidate;
                }
                if (picked == null) picked = new Relic(0);
                else usedCatalog.addElement(picked.catalogId);
                out[i] = picked;
            }
            return out;
        }
        java.util.Vector used = new java.util.Vector();
        for (int i = 0; i < owned.size(); i++) used.addElement(new Integer(((Relic) owned.elementAt(i)).id));
        for (int i = 0; i < n; i++) {
            int tries = 0;
            int id = -1;
            while (tries < 30) {
                int cand = RNG.nextInt(COUNT);
                boolean seen = false;
                for (int j = 0; j < used.size(); j++) {
                    if (((Integer) used.elementAt(j)).intValue() == cand) { seen = true; break; }
                }
                if (!seen) { id = cand; break; }
                tries++;
            }
            if (id < 0) id = RNG.nextInt(COUNT);
            used.addElement(new Integer(id));
            out[i] = new Relic(id);
        }
        return out;
    }
}
