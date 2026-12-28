package sts2;

public class CardLibrary {

    public static Card makeStrike() {
        Card c = new Card("打击", Card.TYPE_ATTACK, 1);
        c.damage = 6;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeDefend() {
        Card c = new Card("防御", Card.TYPE_SKILL, 1);
        c.block = 5;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeBash() {
        Card c = new Card("痛击", Card.TYPE_ATTACK, 2);
        c.damage = 8;
        c.vulnerableAmount = 2;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeAnger() {
        Card c = new Card("怒火", Card.TYPE_ATTACK, 0);
        c.damage = 6;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeIronWave() {
        Card c = new Card("铁浪", Card.TYPE_ATTACK, 1);
        c.damage = 5;
        c.block = 5;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makePommel() {
        Card c = new Card("柄击", Card.TYPE_ATTACK, 1);
        c.damage = 9;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeCleave() {
        Card c = new Card("劈砍", Card.TYPE_ATTACK, 1);
        c.damage = 8;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeShrug() {
        Card c = new Card("耸肩", Card.TYPE_SKILL, 1);
        c.block = 8;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeInflame() {
        Card c = new Card("燃烧", Card.TYPE_POWER, 1);
        c.strengthAmount = 3;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeHeavyBlade() {
        Card c = new Card("重刃", Card.TYPE_ATTACK, 2);
        c.damage = 14;
        c.strengthBonusMult = 3;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeBloodletting() {
        Card c = new Card("放血", Card.TYPE_SKILL, 0);
        c.strengthAmount = 2;
        c.exhaust = true;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeDisarm() {
        Card c = new Card("缴械", Card.TYPE_SKILL, 1);
        c.weakAmount = 2;
        c.exhaust = true;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeTrueGrit() {
        Card c = new Card("坚毅", Card.TYPE_SKILL, 1);
        c.block = 7;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeLimitBreak() {
        Card c = new Card("极限突破", Card.TYPE_SKILL, 1);
        c.doubleStrength = true;
        c.exhaust = true;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeBludgeon() {
        Card c = new Card("重击", Card.TYPE_ATTACK, 3);
        c.damage = 22;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeDemonForm() {
        Card c = new Card("恶魔形态", Card.TYPE_POWER, 3);
        c.strengthAmount = 2;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card[] starterDeck() {
        Card[] d = new Card[10];
        for (int i = 0; i < 5; i++) d[i] = makeStrike();
        for (int i = 5; i < 9; i++) d[i] = makeDefend();
        d[9] = makeBash();
        return d;
    }

    /** Pool for normal combat rewards (no basics). */
    public static Card[] rewardPool() {
        return new Card[] {
            makeAnger(),
            makeIronWave(),
            makePommel(),
            makeCleave(),
            makeShrug(),
            makeTrueGrit(),
            makeHeavyBlade(),
            makeInflame(),
            makeBloodletting(),
            makeDisarm(),
            makeLimitBreak(),
            makeBludgeon(),
            makeDemonForm(),
            makeWhirlwind(),
            makeReaper(),
            makeBodySlam(),
            makeHeadbutt(),
            makeSecondWind(),
            makeBattleTrance(),
            makeArmaments()
        };
    }

    // ===== Ironclad additional cards =====
    public static Card makeWhirlwind() {
        Card c = new Card("旋风", Card.TYPE_ATTACK, 1);
        c.damage = 5;
        c.hitAll = true;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
    public static Card makeReaper() {
        Card c = new Card("收割者", Card.TYPE_ATTACK, 2);
        c.damage = 8;
        c.hitAll = true;
        c.lifesteal = true;
        c.rarity = Card.RARITY_RARE;
        return c;
    }
    public static Card makeBodySlam() {
        Card c = new Card("身躯撞击", Card.TYPE_ATTACK, 1);
        c.damage = 6;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }
    public static Card makeHeadbutt() {
        Card c = new Card("头槌", Card.TYPE_ATTACK, 1);
        c.damage = 9;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }
    public static Card makeSecondWind() {
        Card c = new Card("二段风", Card.TYPE_SKILL, 1);
        c.block = 5;
        c.drawAmount = 1;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
    public static Card makeBattleTrance() {
        Card c = new Card("战斗恍惚", Card.TYPE_SKILL, 0);
        c.drawAmount = 3;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
    public static Card makeArmaments() {
        Card c = new Card("军备", Card.TYPE_SKILL, 1);
        c.block = 5;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    /** Returns one Card from the pool chosen by rarity weighting (no basics). */
    public static Card rollReward() {
        Card[] pool = rewardPool();
        int r = RNG.nextInt(100);
        int target = Card.RARITY_COMMON;
        if (r >= 70 && r < 95) target = Card.RARITY_UNCOMMON;
        else if (r >= 95) target = Card.RARITY_RARE;
        for (int tries = 0; tries < 8; tries++) {
            Card c = pool[RNG.nextInt(pool.length)];
            if (c.rarity == target) return c.copy();
        }
        return pool[RNG.nextInt(pool.length)].copy();
    }

    public static Card[] shopPool() {
        return rewardPool();
    }

    // =====================================================================
    //  SILENT character cards
    // =====================================================================
    public static Card makeQuickSlash() {
        Card c = new Card("迅速", Card.TYPE_ATTACK, 1);
        c.damage = 5;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeDodge() {
        Card c = new Card("闪避", Card.TYPE_SKILL, 1);
        c.block = 5;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeOutmaneuver() {
        Card c = new Card("突袭", Card.TYPE_ATTACK, 1);
        c.damage = 6;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makePoisonedStab() {
        Card c = new Card("毒刺", Card.TYPE_ATTACK, 1);
        c.damage = 4;
        c.poisonAmount = 3;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeNoxiousFumes() {
        Card c = new Card("毒云", Card.TYPE_POWER, 1);
        c.poisonAmount = 2;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeCatalyst() {
        Card c = new Card("催化", Card.TYPE_SKILL, 1);
        c.poisonAmount = 5;
        c.exhaust = true;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeDeadlyPoison() {
        Card c = new Card("致命毒素", Card.TYPE_SKILL, 1);
        c.poisonAmount = 7;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeDaggerSpray() {
        Card c = new Card("匕首飞洒", Card.TYPE_ATTACK, 1);
        c.damage = 4;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeDaggerThrow() {
        Card c = new Card("匕首投掷", Card.TYPE_ATTACK, 1);
        c.damage = 9;
        c.drawAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeSlice() {
        Card c = new Card("凌迟", Card.TYPE_ATTACK, 0);
        c.damage = 6;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeBladeDance() {
        Card c = new Card("刀锋之舞", Card.TYPE_SKILL, 1);
        c.shivCount = 3;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeCloakAndDagger() {
        Card c = new Card("暗斗篷", Card.TYPE_SKILL, 1);
        c.block = 6;
        c.shivCount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeDeflect() {
        Card c = new Card("偏斜", Card.TYPE_SKILL, 0);
        c.block = 4;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeAcrobatics() {
        Card c = new Card("杂技", Card.TYPE_SKILL, 1);
        c.block = 5;
        c.drawAmount = 2;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeBackflip() {
        Card c = new Card("后空翻", Card.TYPE_SKILL, 1);
        c.block = 5;
        c.drawAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeLegSweep() {
        Card c = new Card("扫腿", Card.TYPE_SKILL, 2);
        c.weakAmount = 2;
        c.block = 11;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeFootwork() {
        Card c = new Card("步法", Card.TYPE_POWER, 1);
        c.dexterityAmount = 2;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makePredator() {
        Card c = new Card("掠食者", Card.TYPE_ATTACK, 2);
        c.damage = 15;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeAdrenaline() {
        Card c = new Card("肾上腺素", Card.TYPE_SKILL, 0);
        c.energyAmount = 1;
        c.drawAmount = 1;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeWraithForm() {
        Card c = new Card("怨灵形态", Card.TYPE_POWER, 3);
        c.dexterityAmount = 3;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeBulletTime() {
        Card c = new Card("子弹时间", Card.TYPE_SKILL, 3);
        c.poisonAmount = 15;
        c.exhaust = true;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card[] silentStarter() {
        Card[] d = new Card[10];
        for (int i = 0; i < 5; i++) d[i] = makeQuickSlash();
        for (int i = 5; i < 9; i++) d[i] = makeDodge();
        d[9] = makeOutmaneuver();
        return d;
    }

    public static Card[] silentPool() {
        return new Card[] {
            makePoisonedStab(),
            makeDeadlyPoison(),
            makeNoxiousFumes(),
            makeCatalyst(),
            makeDaggerSpray(),
            makeDaggerThrow(),
            makeSlice(),
            makeBladeDance(),
            makeCloakAndDagger(),
            makeDeflect(),
            makeAcrobatics(),
            makeBackflip(),
            makeLegSweep(),
            makeFootwork(),
            makePredator(),
            makeAdrenaline(),
            makeWraithForm(),
            makeBulletTime(),
            makeBouncingFlask(),
            makeCaltops(),
            makePiercingWail(),
            makeSetup(),
            makeToolsOfTrade()
        };
    }

    public static Card makeBouncingFlask() {
        Card c = new Card("弹跳药瓶", Card.TYPE_SKILL, 1);
        c.poisonAmount = 6;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
    public static Card makeCaltops() {
        Card c = new Card("蒺藜", Card.TYPE_POWER, 1);
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
    public static Card makePiercingWail() {
        Card c = new Card("刺耳哀嚎", Card.TYPE_SKILL, 1);
        c.weakAmount = 3;
        c.exhaust = true;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }
    public static Card makeSetup() {
        Card c = new Card("布置", Card.TYPE_SKILL, 1);
        c.block = 6;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
    public static Card makeToolsOfTrade() {
        Card c = new Card("贸易工具", Card.TYPE_SKILL, 1);
        c.block = 5;
        c.drawAmount = 1;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card rollRewardForChar(int charId) {
        // Prefer the complete scraped catalog. Hand-authored pools remain as
        // a fallback for a jar built without res/data.
        Card[] catalogPool = ContentCatalog.rewardPoolForChar(charId);
        if (catalogPool != null && catalogPool.length > 0) {
            int r0 = RNG.nextInt(100);
            int wanted = Card.RARITY_COMMON;
            if (r0 >= 70 && r0 < 95) wanted = Card.RARITY_UNCOMMON;
            else if (r0 >= 95) wanted = Card.RARITY_RARE;
            for (int tries = 0; tries < 12; tries++) {
                Card candidate = catalogPool[RNG.nextInt(catalogPool.length)];
                if (candidate.rarity == wanted) return candidate.copy();
            }
            return catalogPool[RNG.nextInt(catalogPool.length)].copy();
        }
        Card[] pool;
        if (charId == Player.CHAR_SILENT) pool = silentPool();
        else if (charId == Player.CHAR_DEFECT) pool = defectPool();
        else if (charId == Player.CHAR_REGENT) pool = regentPool();
        else if (charId == Player.CHAR_NECRO) pool = necroPool();
        else pool = rewardPool();
        int r = RNG.nextInt(100);
        int target = Card.RARITY_COMMON;
        if (r >= 70 && r < 95) target = Card.RARITY_UNCOMMON;
        else if (r >= 95) target = Card.RARITY_RARE;
        for (int tries = 0; tries < 8; tries++) {
            Card c = pool[RNG.nextInt(pool.length)];
            if (c.rarity == target) return c.copy();
        }
        return pool[RNG.nextInt(pool.length)].copy();
    }

    /** Roll a reward card of a requested catalog rarity (used by relics that
     * add a guaranteed Rare reward). */
    public static Card rollRewardForChar(int charId, int wantedRarity) {
        Card[] catalogPool = ContentCatalog.rewardPoolForChar(charId);
        if (catalogPool != null && catalogPool.length > 0) {
            for (int tries = 0; tries < 24; tries++) {
                Card candidate = catalogPool[RNG.nextInt(catalogPool.length)];
                if (candidate.rarity == wantedRarity) return candidate.copy();
            }
            for (int i = 0; i < catalogPool.length; i++)
                if (catalogPool[i].rarity == wantedRarity) return catalogPool[i].copy();
        }
        return rollRewardForChar(charId);
    }

    // =====================================================================
    //  DEFECT character cards (orb-based robot)
    // =====================================================================
    public static Card makeZap() {
        Card c = new Card("电击", Card.TYPE_SKILL, 0);
        c.channelOrb = 2; // lightning
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeDualcast() {
        Card c = new Card("双重施法", Card.TYPE_SKILL, 1);
        c.channelOrb = 2;
        c.evokeBonus = 1;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeBallLightning() {
        Card c = new Card("球状闪电", Card.TYPE_ATTACK, 1);
        c.damage = 7;
        c.channelOrb = 2;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeBarrage() {
        Card c = new Card("弹幕", Card.TYPE_ATTACK, 1);
        c.damage = 4;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeCooler() {
        Card c = new Card("冷却剂", Card.TYPE_ATTACK, 1);
        c.damage = 6;
        c.channelOrb = 1; // ice
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeBeam() {
        Card c = new Card("光束", Card.TYPE_ATTACK, 0);
        c.damage = 3;
        c.weakAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeChargeBattery() {
        Card c = new Card("充电", Card.TYPE_SKILL, 1);
        c.block = 6;
        c.energyAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeFusion() {
        Card c = new Card("聚变", Card.TYPE_SKILL, 1);
        c.channelOrb = 4; // plasma
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeDefragment() {
        Card c = new Card("碎裂", Card.TYPE_POWER, 1);
        c.strengthAmount = 1;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeGlacier() {
        Card c = new Card("冰川", Card.TYPE_SKILL, 2);
        c.block = 7;
        c.channelOrb = 1; // ice x2 (use 2 = simulate)
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeChaos() {
        Card c = new Card("混乱", Card.TYPE_SKILL, 1);
        c.channelOrb = 3; // dark
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeCapacitor() {
        Card c = new Card("电容", Card.TYPE_POWER, 1);
        c.drawAmount = 1;
        c.block = 2;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeBiasedCognition() {
        Card c = new Card("偏置认知", Card.TYPE_POWER, 0);
        c.strengthAmount = 4;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeHyperbeam() {
        Card c = new Card("超光束", Card.TYPE_ATTACK, 2);
        c.damage = 14;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeEcho() {
        Card c = new Card("回响", Card.TYPE_SKILL, 3);
        c.energyAmount = 2;
        c.drawAmount = 2;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card[] defectStarter() {
        Card[] d = new Card[10];
        for (int i = 0; i < 4; i++) d[i] = makeStrike();
        for (int i = 4; i < 8; i++) d[i] = makeDefend();
        d[8] = makeZap();
        d[9] = makeDualcast();
        return d;
    }

    public static Card[] defectPool() {
        return new Card[] {
            makeBallLightning(),
            makeBarrage(),
            makeCooler(),
            makeBeam(),
            makeChargeBattery(),
            makeFusion(),
            makeDefragment(),
            makeGlacier(),
            makeChaos(),
            makeCapacitor(),
            makeBiasedCognition(),
            makeHyperbeam(),
            makeEcho(),
            makeCompileDriver(),
            makeDoomGloom(),
            makeFTL(),
            makeGoForEyes(),
            makeStaticDischarge(),
            makeStorm()
        };
    }

    public static Card makeCompileDriver() {
        Card c = new Card("编译驱动", Card.TYPE_ATTACK, 1);
        c.damage = 7;
        c.drawAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }
    public static Card makeDoomGloom() {
        Card c = new Card("末日阴霾", Card.TYPE_ATTACK, 2);
        c.damage = 10;
        c.channelOrb = 3;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
    public static Card makeFTL() {
        Card c = new Card("超光速", Card.TYPE_ATTACK, 0);
        c.damage = 4;
        c.drawAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }
    public static Card makeGoForEyes() {
        Card c = new Card("瞄准眼", Card.TYPE_ATTACK, 1);
        c.damage = 3;
        c.vulnerableAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }
    public static Card makeStaticDischarge() {
        Card c = new Card("静电放电", Card.TYPE_SKILL, 1);
        c.block = 7;
        c.channelOrb = 2;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
    public static Card makeStorm() {
        Card c = new Card("风暴", Card.TYPE_POWER, 1);
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    // =====================================================================
    //  REGENT character cards (stars/forge/doom)
    // =====================================================================
    public static Card makePrayer() {
        Card c = new Card("祈祷", Card.TYPE_POWER, 1);
        c.starGain = 3;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeStarShard() {
        Card c = new Card("星碎", Card.TYPE_ATTACK, 1);
        c.damage = 5;
        c.starGain = 1;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeFall() {
        Card c = new Card("陨落", Card.TYPE_ATTACK, 1);
        c.damage = 7;
        c.starGain = 2;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeMeteor() {
        Card c = new Card("陨石", Card.TYPE_ATTACK, 2);
        c.damage = 12;
        c.starGain = 3;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeConstellation() {
        Card c = new Card("星座", Card.TYPE_POWER, 1);
        c.starGain = 2;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeForge() {
        Card c = new Card("锻造", Card.TYPE_SKILL, 1);
        c.block = 8;
        c.strengthAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeTemper() {
        Card c = new Card("淬火", Card.TYPE_SKILL, 1);
        c.block = 6;
        c.dexterityAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeDoomsday() {
        Card c = new Card("末日", Card.TYPE_ATTACK, 2);
        c.damage = 10;
        c.doomAdd = 5;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeReckoning() {
        Card c = new Card("清算", Card.TYPE_ATTACK, 2);
        c.damage = 14;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeStarburst() {
        Card c = new Card("星爆", Card.TYPE_ATTACK, 0);
        c.damage = 4;
        c.starGain = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeAstral() {
        Card c = new Card("星界", Card.TYPE_POWER, 3);
        c.strengthAmount = 3;
        c.starGain = 2;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeGravity() {
        Card c = new Card("重力", Card.TYPE_SKILL, 1);
        c.weakAmount = 2;
        c.block = 6;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeNova() {
        Card c = new Card("新星", Card.TYPE_ATTACK, 3);
        c.damage = 18;
        c.starGain = 4;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card[] regentStarter() {
        Card[] d = new Card[10];
        for (int i = 0; i < 4; i++) d[i] = makeStrike();
        for (int i = 4; i < 8; i++) d[i] = makeDefend();
        d[8] = makePrayer();
        d[9] = makeStarShard();
        return d;
    }

    public static Card[] regentPool() {
        return new Card[] {
            makeFall(),
            makeMeteor(),
            makeConstellation(),
            makeForge(),
            makeTemper(),
            makeDoomsday(),
            makeReckoning(),
            makeStarburst(),
            makeAstral(),
            makeGravity(),
            makeNova(),
            makeAstrolabe(),
            makeStarfall(),
            makeStellarTide(),
            makeNebula(),
            makeStarNova(),
            makeStarWish(),
            makeMeteorShower(),
            makeStarBurst2()
        };
    }

    // --- star-spending cards (Regent's second energy system) ---

    public static Card makeStarNova() {
        Card c = new Card("星陨", Card.TYPE_ATTACK, 1);
        c.damage = 9;
        c.starCost = 3;   // +9 damage when stars spent
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeStarWish() {
        Card c = new Card("星辰祈愿", Card.TYPE_SKILL, 0);
        c.starCost = 5;
        c.energyAmount = 2;
        c.drawAmount = 2;
        c.exhaust = true;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeMeteorShower() {
        Card c = new Card("陨星雨", Card.TYPE_ATTACK, 2);
        c.damage = 14;
        c.starCost = 4;   // +12 damage
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeStarBurst2() {
        Card c = new Card("星辰爆发", Card.TYPE_ATTACK, 1);
        c.damage = 6;
        c.starCost = 2;   // +6 damage
        c.drawAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeAstrolabe() {
        Card c = new Card("星盘", Card.TYPE_POWER, 1);
        c.starGain = 2;
        c.dexterityAmount = 1;
        c.rarity = Card.RARITY_RARE;
        return c;
    }
    public static Card makeStarfall() {
        Card c = new Card("陨星", Card.TYPE_ATTACK, 1);
        c.damage = 8;
        c.starGain = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }
    public static Card makeStellarTide() {
        Card c = new Card("星潮", Card.TYPE_SKILL, 1);
        c.block = 8;
        c.starGain = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }
    public static Card makeNebula() {
        Card c = new Card("星云", Card.TYPE_POWER, 2);
        c.starGain = 1;
        c.strengthAmount = 1;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    // =====================================================================
    //  NECROBINDER character cards (summons minions, dark magic)
    // =====================================================================
    public static Card makeRaiseDead() {
        Card c = new Card("唤死", Card.TYPE_SKILL, 1);
        c.minionAdd = 1;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeShade() {
        Card c = new Card("幽影", Card.TYPE_ATTACK, 1);
        c.damage = 6;
        c.minionAdd = 1;
        c.rarity = Card.RARITY_BASIC;
        return c;
    }

    public static Card makeBoneSpear() {
        Card c = new Card("骨矛", Card.TYPE_ATTACK, 1);
        c.damage = 9;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeSoulArrow() {
        Card c = new Card("魂箭", Card.TYPE_ATTACK, 1);
        c.damage = 4;
        c.drawAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeGrasp() {
        Card c = new Card("鬼爪", Card.TYPE_ATTACK, 1);
        c.damage = 7;
        c.weakAmount = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeDarkPact() {
        Card c = new Card("暗契", Card.TYPE_SKILL, 0);
        c.drawAmount = 2;
        c.exhaust = true;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeBoneShield() {
        Card c = new Card("骨盾", Card.TYPE_SKILL, 1);
        c.block = 6;
        c.minionAdd = 1;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }

    public static Card makeNecronomicon() {
        Card c = new Card("死书", Card.TYPE_POWER, 1);
        c.strengthAmount = 2;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeBoneStorm() {
        Card c = new Card("骨风暴", Card.TYPE_ATTACK, 2);
        c.damage = 8;
        c.minionAdd = 2;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeUnearth() {
        Card c = new Card("掘墓", Card.TYPE_SKILL, 1);
        c.minionAdd = 2;
        c.block = 4;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }

    public static Card makeSoulHarvest() {
        Card c = new Card("魂收割", Card.TYPE_ATTACK, 2);
        c.damage = 12;
        c.drawAmount = 1;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeArmyOfDead() {
        Card c = new Card("亡者军团", Card.TYPE_POWER, 3);
        c.strengthAmount = 3;
        c.minionAdd = 3;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card makeLich() {
        Card c = new Card("巫妖形态", Card.TYPE_POWER, 3);
        c.dexterityAmount = 3;
        c.strengthAmount = 2;
        c.rarity = Card.RARITY_RARE;
        return c;
    }

    public static Card[] necroStarter() {
        Card[] d = new Card[10];
        for (int i = 0; i < 4; i++) d[i] = makeStrike();
        for (int i = 4; i < 8; i++) d[i] = makeDefend();
        d[8] = makeRaiseDead();
        d[9] = makeShade();
        return d;
    }

    public static Card[] necroPool() {
        return new Card[] {
            makeBoneSpear(),
            makeSoulArrow(),
            makeGrasp(),
            makeDarkPact(),
            makeBoneShield(),
            makeNecronomicon(),
            makeBoneStorm(),
            makeUnearth(),
            makeSoulHarvest(),
            makeArmyOfDead(),
            makeLich(),
            makeGraveyard(),
            makeCorpseExplosion(),
            makeDeathcoil(),
            makeCallGrave()
        };
    }

    public static Card makeGraveyard() {
        Card c = new Card("墓地", Card.TYPE_SKILL, 1);
        c.minionAdd = 1;
        c.block = 4;
        c.rarity = Card.RARITY_COMMON;
        return c;
    }
    public static Card makeCorpseExplosion() {
        Card c = new Card("尸体爆炸", Card.TYPE_SKILL, 2);
        c.poisonAmount = 6;
        c.rarity = Card.RARITY_RARE;
        return c;
    }
    public static Card makeDeathcoil() {
        Card c = new Card("死亡缠绕", Card.TYPE_ATTACK, 1);
        c.damage = 10;
        c.weakAmount = 1;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
    public static Card makeCallGrave() {
        Card c = new Card("召唤坟墓", Card.TYPE_POWER, 1);
        c.minionAdd = 1;
        c.strengthAmount = 1;
        c.rarity = Card.RARITY_UNCOMMON;
        return c;
    }
}
