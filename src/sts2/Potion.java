package sts2;

public class Potion {
    public static final int T_HEAL        = 0;
    public static final int T_ENERGY      = 1;
    public static final int T_STRENGTH    = 2;
    public static final int T_DEXTERITY   = 3;
    public static final int T_VULNERABLE  = 4;
    public static final int T_WEAK        = 5;
    public static final int T_BLOCK       = 6;
    public static final int T_DRAW        = 7;
    public static final int T_SWIFT       = 8;
    // Tier-2 potions (added in content audit)
    public static final int T_FIRE        = 9;  // 8 dmg to all + 1 vuln
    public static final int T_FEAR        = 10; // -30% HP to all enemies
    public static final int T_FRUIT       = 11; // +30 HP, +1 maxHp
    public static final int T_STONE       = 12; // +3 strength this combat (rare)
    public static final int T_FRAY        = 13; // +2 vulnerable to all enemies
    public static final int T_GHOST       = 14; // gain 1 turn of intangible (no damage taken)
    public static final int T_SITE_GENERIC = 15; // catalog potion without a hand-authored adapter

    public static final int COUNT = 16;

    public int type;
    public String name;
    public String desc;
    public int potency;
    /** Marks the upgraded variant created by event rewards such as the
     * Future of Potions; the catalog adapter uses the same object values. */
    public boolean upgraded;
    public int shopPrice;
    public String catalogId;
    public String catalogRarity;
    public String catalogUsage;
    public String catalogDescriptionEn;

    public Potion(int type) {
        this.type = type;
        switch (type) {
            case T_HEAL:
                name = "血瓶";
                desc = "回复 20 生命";
                potency = 20;
                shopPrice = 50;
                break;
            case T_ENERGY:
                name = "能量药剂";
                desc = "+2 能量(本回合)";
                potency = 2;
                shopPrice = 60;
                break;
            case T_STRENGTH:
                name = "力量药剂";
                desc = "+2 力量(整场战斗)";
                potency = 2;
                shopPrice = 80;
                break;
            case T_DEXTERITY:
                name = "敏捷药剂";
                desc = "+2 敏捷(整场战斗)";
                potency = 2;
                shopPrice = 80;
                break;
            case T_VULNERABLE:
                name = "易伤药剂";
                desc = "对所有敌人 易伤 3";
                potency = 3;
                shopPrice = 70;
                break;
            case T_WEAK:
                name = "虚弱药剂";
                desc = "对所有敌人 虚弱 3";
                potency = 3;
                shopPrice = 70;
                break;
            case T_BLOCK:
                name = "格挡药剂";
                desc = "+12 格挡";
                potency = 12;
                shopPrice = 50;
                break;
            case T_DRAW:
                name = "抽牌药剂";
                desc = "抽 3 张牌";
                potency = 3;
                shopPrice = 60;
                break;
            case T_SWIFT:
                name = "迅捷药剂";
                desc = "本回合 +1 能量, 抽 1 牌";
                potency = 0;
                shopPrice = 70;
                break;
            case T_FIRE:
                name = "火焰药剂";
                desc = "对所有敌人造成 8 伤害 易伤 1";
                potency = 8;
                shopPrice = 80;
                break;
            case T_FEAR:
                name = "恐惧药剂";
                desc = "对所有敌人扣除 30% 现生命";
                potency = 30;
                shopPrice = 110;
                break;
            case T_FRUIT:
                name = "果汁";
                desc = "回复 30 生命 +1 最大生命";
                potency = 30;
                shopPrice = 90;
                break;
            case T_STONE:
                name = "石化药剂";
                desc = "+3 力量 (整场战斗)";
                potency = 3;
                shopPrice = 120;
                break;
            case T_FRAY:
                name = "破甲药剂";
                desc = "对所有敌人 易伤 2";
                potency = 2;
                shopPrice = 75;
                break;
            case T_GHOST:
                name = "幽魂药剂";
                desc = "下次受到的伤害为 0";
                potency = 1;
                shopPrice = 100;
                break;
        }
        if (type == T_SITE_GENERIC) {
            name = "站点药水";
            desc = "目录药水效果";
            potency = 0;
            shopPrice = 75;
        }
    }

    public int glyphColor() {
        switch (type) {
            case T_HEAL:       return 0x4CFF4C;
            case T_ENERGY:     return 0xFFD24A;
            case T_STRENGTH:   return 0xFF8C2A;
            case T_DEXTERITY:  return 0x7FB4FF;
            case T_VULNERABLE: return 0xFFC24A;
            case T_WEAK:       return 0x6AAEFF;
            case T_BLOCK:      return 0xAEFFFF;
            case T_DRAW:       return 0xC8A0FF;
            case T_SWIFT:      return 0xAEFFAE;
            case T_FIRE:       return 0xFF6A30;
            case T_FEAR:       return 0x6A2A6A;
            case T_FRUIT:      return 0xFFA8A8;
            case T_STONE:      return 0xA0A0A0;
            case T_FRAY:       return 0xFFA060;
            case T_GHOST:      return 0xE0E0FF;
        }
        return 0xA0A0A0;
    }

    public String shortTag() {
        if (type == T_SITE_GENERIC && name != null && name.length() > 0) return name.substring(0, 1);
        switch (type) {
            case T_HEAL:       return "血";
            case T_ENERGY:     return "能";
            case T_STRENGTH:   return "力";
            case T_DEXTERITY:  return "敏";
            case T_VULNERABLE: return "易";
            case T_WEAK:       return "弱";
            case T_BLOCK:      return "盾";
            case T_DRAW:       return "抽";
            case T_SWIFT:      return "速";
            case T_FIRE:       return "火";
            case T_FEAR:       return "恐";
            case T_FRUIT:      return "果";
            case T_STONE:      return "石";
            case T_FRAY:       return "破";
            case T_GHOST:      return "魂";
        }
        return "?";
    }

    public static Potion roll() {
        if (ContentCatalog.isLoaded() && ContentCatalog.potionCount() > 0) {
            return ContentCatalog.potionAt(RNG.nextInt(ContentCatalog.potionCount()));
        }
        int r = RNG.nextInt(COUNT);
        return new Potion(r);
    }

    /** Maps site ids onto the compact combat effect set. */
    public static int siteType(String id) {
        if (id == null) return T_SITE_GENERIC;
        if (id.indexOf("blood") >= 0 || id.indexOf("regen") >= 0 || id.indexOf("fruit") >= 0 || id.indexOf("fairy") >= 0) return T_HEAL;
        if (id.indexOf("energy") >= 0 || id.indexOf("clarity") >= 0) return T_ENERGY;
        if (id.indexOf("strength") >= 0 || id.indexOf("flex") >= 0 || id.indexOf("forge") >= 0 || id.indexOf("iron") >= 0) return T_STRENGTH;
        if (id.indexOf("dexterity") >= 0 || id.indexOf("speed") >= 0 || id.indexOf("swift") >= 0) return T_DEXTERITY;
        if (id.indexOf("vulnerable") >= 0 || id.indexOf("fray") >= 0 || id.indexOf("shackle") >= 0) return T_VULNERABLE;
        if (id.indexOf("weak") >= 0) return T_WEAK;
        if (id.indexOf("block") >= 0 || id.indexOf("fortifier") >= 0) return T_BLOCK;
        if (id.indexOf("skill") >= 0 || id.indexOf("gambler") >= 0 || id.indexOf("memories") >= 0) return T_DRAW;
        if (id.indexOf("fire") >= 0 || id.indexOf("explosive") >= 0 || id.indexOf("demise") >= 0) return T_FIRE;
        if (id.indexOf("ghost") >= 0) return T_GHOST;
        return T_SITE_GENERIC;
    }
}
