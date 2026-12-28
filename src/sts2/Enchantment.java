package sts2;

/**
 * Data-driven run modifiers used by the StS2 site events and relics.
 *
 * The public catalog currently exposes 22 enchantments.  Numeric combat
 * modifiers and the three pile/rest-site hooks are materialized here so the
 * localized catalog and the playable model share one source of truth.
 */
public final class Enchantment {
    public static final String SWIFT = "swift";
    public static final String GLAM = "glam";
    public static final String NIMBLE = "nimble";
    public static final String SHARP = "sharp";
    public static final String STEADY = "steady";
    public static final String IMBUED = "imbued";
    public static final String INKY = "inky";
    public static final String ADROIT = "adroit";
    public static final String TEZCATARAS_EMBER = "tezcataras-ember";
    public static final String CLONE = "clone";
    public static final String MOMENTUM = "momentum";
    public static final String ROYALLY_APPROVED = "royally-approved";
    public static final String INSTINCT = "instinct";
    public static final String GOOPY = "goopy";
    public static final String PERFECT_FIT = "perfect-fit";
    public static final String SOULS_POWER = "souls-power";
    public static final String SOWN = "sown";
    public static final String VIGOROUS = "vigorous";
    public static final String SPIRAL = "spiral";
    public static final String CORRUPTED = "corrupted";
    public static final String SLITHER = "slither";
    public static final String SLUMBERING_ESSENCE = "slumbering-essence";

    private static final String[] IDS = {
        SWIFT, GLAM, NIMBLE, SHARP, STEADY, IMBUED, INKY, ADROIT,
        TEZCATARAS_EMBER, CLONE, MOMENTUM, ROYALLY_APPROVED,
        INSTINCT, GOOPY, PERFECT_FIT, SOULS_POWER, SOWN,
        VIGOROUS, SPIRAL, CORRUPTED, SLITHER, SLUMBERING_ESSENCE
    };

    private Enchantment() {}

    public static int knownCount() { return IDS.length; }

    /** Full localized rule text captured from the public Chinese index. */
    public static String catalogDescription(String id) {
        if (id == null) return "";
        for (int i = 1; i < ScrapedCatalogData.ENCHANTMENTS.length; i++) {
            String[] row = split(ScrapedCatalogData.ENCHANTMENTS[i]);
            if (row.length > 3 && id.equals(row[0])) return row[3];
        }
        return "";
    }

    private static String[] split(String row) {
        int count = 1;
        for (int i = 0; i < row.length(); i++) if (row.charAt(i) == '|') count++;
        String[] out = new String[count];
        int at = 0;
        int start = 0;
        for (int i = 0; i <= row.length(); i++) {
            if (i == row.length() || row.charAt(i) == '|') {
                out[at++] = row.substring(start, i);
                start = i + 1;
            }
        }
        return out;
    }

    public static boolean isKnown(String id) {
        if (id == null) return false;
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return true;
        return false;
    }

    /** Attach the verified run modifier and materialize its combat flags. */
    public static void apply(Card card, String id, int level) {
        if (card == null || id == null || !isKnown(id)) return;
        card.enchantmentId = id;
        card.enchantmentLevel = level < 1 ? 1 : level;
        int n = card.enchantmentLevel;

        // Clear derived flags so re-enchanting a copied card is deterministic.
        card.enchantDamageBonus = 0;
        card.enchantBlockBonus = 0;
        card.enchantWeak = 0;
        card.enchantSelfDamage = 0;
        card.enchantMultiplierPercent = 0;
        card.enchantFirstPlayDraw = 0;
        card.enchantFirstPlayEnergy = 0;
        card.enchantFirstPlayDamage = 0;
        card.enchantMomentumBonus = 0;
        card.enchantMomentumGain = 0;
        card.enchantReplayCount = 0;
        card.enchantCostRandomOnDraw = false;
        card.enchantCostDecayAtEndTurn = false;
        card.enchantImbued = false;
        card.enchantPerfectFit = false;
        card.enchantClone = false;
        card.eternal = false;
        card.innate = false;

        if (SWIFT.equals(id)) {
            card.enchantFirstPlayDraw = n;
        } else if (NIMBLE.equals(id) || ADROIT.equals(id)) {
            card.enchantBlockBonus = n;
        } else if (SHARP.equals(id)) {
            card.enchantDamageBonus = n;
        } else if (STEADY.equals(id) || ROYALLY_APPROVED.equals(id)) {
            card.retain = true;
            if (ROYALLY_APPROVED.equals(id)) card.innate = true;
        } else if (INKY.equals(id)) {
            // The current beta wording keeps the Weak rider; older previews
            // also showed +1 damage, so do not apply that retired bonus.
            card.enchantWeak = n;
        } else if (TEZCATARAS_EMBER.equals(id)) {
            card.costZero = true;
            card.enchantDamageBonus = 3;
            card.eternal = true;
        } else if (MOMENTUM.equals(id)) {
            card.enchantMomentumGain = n;
        } else if (INSTINCT.equals(id)) {
            card.enchantMultiplierPercent = 200;
        } else if (VIGOROUS.equals(id)) {
            card.enchantFirstPlayDamage = n;
        } else if (SOWN.equals(id)) {
            card.enchantFirstPlayEnergy = 1;
        } else if (CORRUPTED.equals(id)) {
            card.enchantMultiplierPercent = 150;
            card.enchantSelfDamage = 2;
        } else if (SLITHER.equals(id)) {
            card.enchantCostRandomOnDraw = true;
        } else if (SLUMBERING_ESSENCE.equals(id)) {
            card.enchantCostDecayAtEndTurn = true;
        } else if (GLAM.equals(id) || SPIRAL.equals(id)) {
            // Both are replay enchantments. The actual replay is resolved by
            // Player after the normal card effect, so status cards never recurse.
            card.enchantReplayCount = 1;
        } else if (GOOPY.equals(id)) {
            card.exhaust = true;
        } else if (SOULS_POWER.equals(id)) {
            card.exhaust = false;
        } else if (IMBUED.equals(id)) {
            card.enchantImbued = true;
        } else if (PERFECT_FIT.equals(id)) {
            card.enchantPerfectFit = true;
        } else if (CLONE.equals(id)) {
            card.enchantClone = true;
        }
    }

    public static String displayName(String id, int level) {
        String name;
        if (SWIFT.equals(id)) name = "迅速";
        else if (GLAM.equals(id)) name = "华彩";
        else if (NIMBLE.equals(id)) name = "灵巧";
        else if (SHARP.equals(id)) name = "锋利";
        else if (STEADY.equals(id)) name = "稳定";
        else if (IMBUED.equals(id)) name = "灌注";
        else if (INKY.equals(id)) name = "墨影";
        else if (ADROIT.equals(id)) name = "干练";
        else if (TEZCATARAS_EMBER.equals(id)) name = "特兹卡塔拉之烬";
        else if (CLONE.equals(id)) name = "复制";
        else if (MOMENTUM.equals(id)) name = "动能";
        else if (ROYALLY_APPROVED.equals(id)) name = "王室认可";
        else if (INSTINCT.equals(id)) name = "本能";
        else if (GOOPY.equals(id)) name = "黏糊";
        else if (PERFECT_FIT.equals(id)) name = "完美契合";
        else if (SOULS_POWER.equals(id)) name = "灵魂之力";
        else if (SOWN.equals(id)) name = "播种";
        else if (VIGOROUS.equals(id)) name = "活力";
        else if (SPIRAL.equals(id)) name = "螺旋";
        else if (CORRUPTED.equals(id)) name = "腐化";
        else if (SLITHER.equals(id)) name = "蛇行";
        else if (SLUMBERING_ESSENCE.equals(id)) name = "沉睡精华";
        else name = id == null ? "" : id;
        return level > 1 ? name + " " + level : name;
    }
}
