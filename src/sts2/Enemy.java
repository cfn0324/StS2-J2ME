package sts2;

public class Enemy {
    public static final int INTENT_ATTACK = 0;
    public static final int INTENT_DEFEND = 1;
    public static final int INTENT_BUFF = 2;
    public static final int INTENT_DEBUFF = 3;
    public static final int INTENT_MULTI_ATK = 4;
    public static final int INTENT_STUN = 5;
    public static final int INTENT_HEAL = 6;
    public static final int INTENT_STATUS = 7;
    public static final int INTENT_ESCAPE = 8;

    public static final int KIND_CULTIST = 0;
    public static final int KIND_SLIME = 1;
    public static final int KIND_BOSS = 2;
    public static final int KIND_GENERIC = 3;
    public static final int KIND_ELITE = 4;

    public static final int SUB_NONE = 0;
    public static final int SUB_HEXAGHOST = 1;
    public static final int SUB_SLIME_KING = 2;
    public static final int SUB_QUEEN = 3;
    public static final int SUB_PRIEST = 4;
    public static final int SUB_GRENADIER = 5;
    public static final int SUB_SNAIL = 6;
    public static final int SUB_HEART = 7;
    // normal foes (act 1-3 zone pools)
    public static final int SUB_CHOMPER = 10;
    public static final int SUB_SLUG = 11;
    public static final int SUB_BOWLBUG = 12;
    public static final int SUB_MUSHROOM = 13;
    public static final int SUB_TWIG = 14;
    // the three tower bosses
    public static final int SUB_BEAST = 20;       // 仪式巨兽 (act 1)
    public static final int SUB_FQUEEN = 21;      // 伪女王 (act 2)
    public static final int SUB_INSATIABLE = 22;  // 饕餮 (act 3, final)

    public static final int SUB_SITE = 30;

    public String name;
    public String catalogId;
    public String catalogNameEn;
    public String catalogMoves;
    public String catalogPowers;
    public String catalogNotes;
    public int catalogHpMin;
    public int catalogHpMax;
    public int kind;
    public int subType;
    public int hp;
    public int maxHp;
    public int block;
    public int strength;
    public int vulnerable;
    /** Vulnerable multiplier can be changed by relics such as Paper Phrog. */
    public int vulnerableDamageBonusPercent = 50;
    public int weak;
    public int frail;
    public int poison;
    public int doom;
    /** Used by a small number of catalog cards that lower enemy focus. */
    public int focus;
    /** Short render-only hit reaction, measured in 50 ms ticks. */
    public int hitFlash;
    /** Prevent duplicate enemy-death relic rewards while the corpse is scanned. */
    public boolean deathRewardProcessed;

    public int intent;
    public int intentValue;
    public int intentHits;
    /** A site move may expose more than one intent (for example attack+block). */
    public int secondaryIntent = -1;
    public int secondaryIntentValue;
    public int secondaryIntentHits = 1;
    public int patternIdx;
    private String currentMoveName;
    /** Flat damage bonus from act/depth scaling (applied to attacks). */
    public int powerBonus;

    public Enemy(String name, int hp) {
        this(name, hp, KIND_GENERIC, SUB_NONE);
    }

    public Enemy(String name, int hp, int kind) {
        this(name, hp, kind, SUB_NONE);
    }

    public Enemy(String name, int hp, int kind, int subType) {
        this.name = name;
        this.maxHp = hp;
        this.hp = hp;
        this.kind = kind;
        this.subType = subType;
        this.intentHits = 1;
        this.patternIdx = 0;
    }

   public CombatVfx vfx;
   public int vfxIndex;
   public String visualMoveName(){return currentMoveName;}

   public void takeDamage(int amount) {
       int beforeHp=hp,beforeBlock=block;
       if (amount > 0) hitFlash = 4;
       int dmg = amount;
       if (vulnerable > 0)
           dmg = dmg + dmg * vulnerableDamageBonusPercent / 100;
       if (block >= dmg) {
           block -= dmg;
           dmg = 0;
       } else {
           dmg -= block;
           block = 0;
       }
       hp -= dmg;
       if (hp < 0) hp = 0;
       if(vfx!=null && amount>0 && beforeHp>0)vfx.hit(vfxIndex,beforeHp-hp,beforeBlock-block);
   }

    /** HP loss that bypasses block (poison, Doom, fear and choke). */
    public void loseHp(int amount,int kind) {
        int before=hp;hp=Math.max(0,hp-amount);
        if(vfx!=null && before>hp)vfx.emit(kind,CombatVfx.PLAYER,vfxIndex,before-hp,0,CombatVfx.HIT);
    }

    /** Poison damage at the START of monster turn (StS rule). */
    public void tickPoison() {
        if (poison > 0) {
            loseHp(poison,CombatVfx.POISON);
            poison--;
        }
    }

    /** Decrement statuses at the END of monster turn. */
    public void tickStatus() {
        if (vulnerable > 0) vulnerable--;
        if (weak > 0) weak--;
        if (frail > 0) frail--;
    }
    public void takeTurn(Player p) {
        executeIntent(p, intent, intentValue, intentHits, currentMoveName);
        if (!p.isDead() && secondaryIntent >= 0)
            executeIntent(p, secondaryIntent, secondaryIntentValue, secondaryIntentHits, currentMoveName);
    }

    public void chooseNextIntent() {
        switch (subType) {
            case SUB_SITE:       chooseSiteIntent(); break;
            case SUB_HEXAGHOST:   chooseHexaghost(); break;
            case SUB_SLIME_KING:  chooseSlimeKing(); break;
            case SUB_QUEEN:       chooseQueen(); break;
            case SUB_PRIEST:      choosePriest(); break;
            case SUB_GRENADIER:   chooseGrenadier(); break;
            case SUB_SNAIL:       chooseSnail(); break;
            case SUB_HEART:       chooseHeart(); break;
            case SUB_CHOMPER:     chooseChomper(); break;
            case SUB_SLUG:        chooseSlug(); break;
            case SUB_BOWLBUG:     chooseBowlbug(); break;
            case SUB_MUSHROOM:    chooseMushroom(); break;
            case SUB_TWIG:        chooseTwig(); break;
            case SUB_BEAST:       chooseBeast(); break;
            case SUB_FQUEEN:      chooseFalseQueen(); break;
            case SUB_INSATIABLE:  chooseInsatiable(); break;
            default:              chooseDefault();
        }
        patternIdx++;
    }

    /** Interprets the move keys embedded in the scraped enemy record. */
    private void chooseSiteIntent() {
        if (catalogMoves == null || catalogMoves.length() == 0) { chooseDefault(); return; }
        String[] keys = new String[] { "ATTACK", "MULTI_ATTACK", "DEFEND", "BLOCK", "BUFF", "DEBUFF", "DEBILITATE", "SUMMON",
                "STUN", "SLEEP", "HEAL", "STATUS", "DEBUFF_STRONG", "CARD_DEBUFF", "ESCAPE" };
        secondaryIntent = -1;
        int moveCount = jsonArrayObjectCount(catalogMoves);
        if (moveCount == 0) { chooseDefault(); return; }
        String move = jsonArrayObjectAt(catalogMoves, patternIdx % moveCount);
        if (move == null) { chooseDefault(); return; }
        currentMoveName = stringField(move, "nameEn");
        int count = 0;
        for (int i = 0; i < keys.length; i++) count += occurrences(move, "\"key\":\"" + keys[i] + "\"");
        if (count == 0) { chooseDefault(); return; }
        int base = Math.max(4, maxHp / 8);
        int damageBase = numberField(move, "damageBase");
        int moveHits = numberField(move, "hits");
        int exactBase = damageBase > 0 ? damageBase : base;
        setSiteIntent(keyAt(move, keys, 0), exactBase, moveHits, damageBase > 0, false);
        if (count > 1) setSiteIntent(keyAt(move, keys, 1), exactBase, moveHits, damageBase > 0, true);
    }

    private void setSiteIntent(String key, int base, int moveHits, boolean exactDamage, boolean secondary) {
        int code;
        int value;
        int hits = 1;
        if ("MULTI_ATTACK".equals(key)) {
            code = INTENT_MULTI_ATK; value = exactDamage ? base : Math.max(2, base / 2); hits = moveHits > 0 ? moveHits : 2;
        } else if ("ATTACK".equals(key)) {
            if (moveHits > 1) {
                code = INTENT_MULTI_ATK; value = base; hits = moveHits;
            } else {
                code = INTENT_ATTACK; value = exactDamage ? base : base + 2;
            }
        } else if ("DEFEND".equals(key) || "BLOCK".equals(key)) {
            code = INTENT_DEFEND; value = Math.max(5, base);
        } else if ("BUFF".equals(key) || "SUMMON".equals(key)) {
            code = INTENT_BUFF; value = 1 + (patternIdx % 3);
        } else if ("STUN".equals(key) || "SLEEP".equals(key)) {
            code = INTENT_STUN; value = 0;
        } else if ("HEAL".equals(key)) {
            code = INTENT_HEAL; value = Math.max(5, maxHp / 8);
        } else if ("STATUS".equals(key) || "CARD_DEBUFF".equals(key)) {
            code = INTENT_STATUS; value = 0;
        } else if ("ESCAPE".equals(key)) {
            code = INTENT_ESCAPE; value = 0;
        } else if ("DEBUFF_STRONG".equals(key)) {
            code = INTENT_DEBUFF; value = 3;
        } else {
            code = INTENT_DEBUFF; value = 1 + (patternIdx % 3);
        }
        if (secondary) {
            secondaryIntent = code; secondaryIntentValue = value; secondaryIntentHits = hits;
        } else {
            intent = code; intentValue = value; intentHits = hits;
        }
    }

    private static int numberField(String text, String field) {
        String needle = "\"" + field + "\":";
        int at = text.indexOf(needle);
        if (at < 0) return 0;
        at += needle.length();
        while (at < text.length() && (text.charAt(at) == ' ' || text.charAt(at) == '\t')) at++;
        int end = at;
        while (end < text.length() && text.charAt(end) >= '0' && text.charAt(end) <= '9') end++;
        if (end == at) return 0;
        try { return Integer.parseInt(text.substring(at, end)); } catch (Exception ignored) { return 0; }
    }

    private static String stringField(String text, String field) {
        String needle = "\"" + field + "\":\"";
        int at = text.indexOf(needle);
        if (at < 0) return "";
        at += needle.length();
        int end = text.indexOf('"', at);
        return end > at ? text.substring(at, end) : "";
    }

    /** Applies all documented player debuffs attached to this move. */
    private boolean applyCatalogMoveDebuffs(Player p, String moveName) {
        if (p == null || moveName == null || moveName.length() == 0
                || catalogPowers == null || catalogPowers.length() == 0) return false;
        String moveNeedle = "\"moveNameEn\":\"" + moveName + "\"";
        String[] powerKeys = new String[] {"VULNERABLE_POWER", "WEAK_POWER", "FRAIL_POWER", "POISON_POWER", "DOOM_POWER"};
        boolean applied = false;
        for (int i = 0; i < powerKeys.length; i++) {
            String marker = "\"key\":\"" + powerKeys[i] + "\"";
            int powerAt = catalogPowers.indexOf(marker);
            if (powerAt < 0) continue;
            int nextPower = catalogPowers.indexOf("\"key\":\"", powerAt + marker.length());
            int limit = nextPower < 0 ? catalogPowers.length() : nextPower;
            String power = catalogPowers.substring(powerAt, limit);
            int moveAt = power.indexOf(moveNeedle);
            if (moveAt < 0) continue;
            int amount = numberField(power.substring(moveAt), "amountBase");
            if (amount <= 0) amount = 1;
            if ("VULNERABLE_POWER".equals(powerKeys[i])) p.vulnerable += amount;
            else if ("WEAK_POWER".equals(powerKeys[i])) p.weak += amount;
            else if ("FRAIL_POWER".equals(powerKeys[i])) p.frail += amount;
            else if ("POISON_POWER".equals(powerKeys[i])) p.poison += amount;
            else if ("DOOM_POWER".equals(powerKeys[i])) p.doom += amount;
            applied = true;
        }
        return applied;
    }

    private void executeIntent(Player p, int code, int value, int hits, String moveName) {
        if (code == INTENT_ATTACK) {
            p.takeDamage(p.enemyAttackDamage(this, value + strength + powerBonus));
        } else if (code == INTENT_MULTI_ATK) {
            int per = p.enemyAttackDamage(this, value + strength + powerBonus);
            for (int i = 0; i < hits; i++) {
                p.takeDamage(per);
                if (p.isDead()) break;
            }
        } else if (code == INTENT_DEFEND) {
            block += value;
        } else if (code == INTENT_BUFF) {
            strength += value;
        } else if (code == INTENT_DEBUFF) {
            if (applyCatalogMoveDebuffs(p, moveName)) return;
            if (value == 1) p.vulnerable += 2;
            else if (value == 2) p.weak += 2;
            else if (value == 3) p.frail += 2;
        } else if (code == INTENT_HEAL) {
            hp += value;
            if (hp > maxHp) hp = maxHp;
        } else if (code == INTENT_STUN || code == INTENT_STATUS
                || code == INTENT_ESCAPE) {
            // STUN/SLEEP skip the turn. STATUS/ESCAPE remain visible and
            // ordered until their source-specific payload is available.
        }
    }

    /** Counts top-level objects in the site's JSON move array. */
    private static int jsonArrayObjectCount(String text) {
        int count = 0;
        int depth = 0;
        boolean quoted = false, escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (quoted) {
                if (escaped) escaped = false;
                else if (ch == '\\') escaped = true;
                else if (ch == '"') quoted = false;
            } else if (ch == '"') quoted = true;
            else if (ch == '{') { if (depth == 0) count++; depth++; }
            else if (ch == '}') depth--;
        }
        return count;
    }

    /** Returns one top-level move object without depending on a JSON library. */
    private static String jsonArrayObjectAt(String text, int wanted) {
        int found = 0, depth = 0, start = -1;
        boolean quoted = false, escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (quoted) {
                if (escaped) escaped = false;
                else if (ch == '\\') escaped = true;
                else if (ch == '"') quoted = false;
                continue;
            }
            if (ch == '"') { quoted = true; continue; }
            if (ch == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (ch == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    if (found == wanted) return text.substring(start, i + 1);
                    found++; start = -1;
                }
            }
        }
        return null;
    }

    private static int occurrences(String text, String needle) {
        int count = 0, at = 0;
        while ((at = text.indexOf(needle, at)) >= 0) { count++; at += needle.length(); }
        return count;
    }

    private static String keyAt(String text, String[] keys, int wanted) {
        // Preserve the move/intent order emitted by the site JSON.  Grouping
        // by intent category (the former implementation) made an enemy with
        // DEFEND -> BUFF -> ATTACK appear as ATTACK -> DEFEND -> BUFF.
        int at = 0;
        while (at < text.length()) {
            int bestAt = -1;
            String bestKey = null;
            for (int i = 0; i < keys.length; i++) {
                String needle = "\"key\":\"" + keys[i] + "\"";
                int found = text.indexOf(needle, at);
                if (found >= 0 && (bestAt < 0 || found < bestAt)) {
                    bestAt = found;
                    bestKey = keys[i];
                }
            }
            if (bestAt < 0) break;
            if (wanted-- == 0) return bestKey;
            at = bestAt + 7;
        }
        return "ATTACK";
    }

    private void chooseDefault() {
        int r = RNG.nextInt(100);
        if (r < 65) {
            intent = INTENT_ATTACK;
            intentValue = RNG.range(6, 11);
            intentHits = 1;
        } else if (r < 85) {
            intent = INTENT_DEFEND;
            intentValue = RNG.range(5, 9);
        } else {
            intent = INTENT_BUFF;
            intentValue = RNG.range(1, 3);
        }
    }

    private void chooseHexaghost() {
        // Cycle: 6 escalating flames, then big inferno
        int step = patternIdx % 6;
        if (step < 5) {
            intent = INTENT_MULTI_ATK;
            intentValue = 4 + step;
            intentHits = 2;
        } else {
            intent = INTENT_ATTACK;
            intentValue = 18;
            intentHits = 1;
        }
    }

    private void chooseSlimeKing() {
        int step = patternIdx % 4;
        if (step == 0) {
            intent = INTENT_DEFEND;
            intentValue = 12;
        } else if (step == 1) {
            intent = INTENT_ATTACK;
            intentValue = 14;
            intentHits = 1;
        } else if (step == 2) {
            intent = INTENT_DEBUFF;
            intentValue = 1; // vulnerable
        } else {
            intent = INTENT_MULTI_ATK;
            intentValue = 6;
            intentHits = 2;
        }
    }

    private void chooseQueen() {
        int step = patternIdx % 4;
        if (step == 0) {
            intent = INTENT_BUFF;
            intentValue = 3;
        } else if (step == 1) {
            intent = INTENT_ATTACK;
            intentValue = 11;
        } else if (step == 2) {
            intent = INTENT_DEBUFF;
            intentValue = 2; // weak
        } else {
            intent = INTENT_MULTI_ATK;
            intentValue = 5;
            intentHits = 3;
        }
    }

    private void choosePriest() {
        int step = patternIdx % 3;
        if (step == 0) {
            intent = INTENT_BUFF;
            intentValue = 2;
        } else if (step == 1) {
            intent = INTENT_DEFEND;
            intentValue = 8;
        } else {
            intent = INTENT_ATTACK;
            intentValue = 9;
        }
    }

    private void chooseGrenadier() {
        int step = patternIdx % 3;
        if (step == 0) {
            intent = INTENT_DEBUFF;
            intentValue = 1; // vulnerable
        } else if (step == 1) {
            intent = INTENT_ATTACK;
            intentValue = 16;
        } else {
            intent = INTENT_MULTI_ATK;
            intentValue = 5;
            intentHits = 2;
        }
    }

    private void chooseSnail() {
        int step = patternIdx % 4;
        if (step == 0) {
            intent = INTENT_DEBUFF;
            intentValue = 3; // frail
        } else if (step == 1) {
            intent = INTENT_DEBUFF;
            intentValue = 2; // weak
        } else if (step == 2) {
            intent = INTENT_DEFEND;
            intentValue = 10;
        } else {
            intent = INTENT_ATTACK;
            intentValue = 8;
        }
    }

    /** Corrupt Heart: escalating multi-hit + debuff pattern. */
    private void chooseHeart() {
        int step = patternIdx % 5;
        if (step == 0) {
            intent = INTENT_DEBUFF;
            intentValue = 1; // vulnerable
        } else if (step == 1) {
            intent = INTENT_MULTI_ATK;
            intentValue = 3;
            intentHits = 4;
        } else if (step == 2) {
            intent = INTENT_DEBUFF;
            intentValue = 2; // weak
        } else if (step == 3) {
            intent = INTENT_MULTI_ATK;
            intentValue = 5;
            intentHits = 3;
        } else {
            intent = INTENT_ATTACK;
            intentValue = 22;
            intentHits = 1;
        }
    }

    // --- normal foe patterns ---

    private void chooseChomper() {
        int step = patternIdx % 3;
        if (step == 0) {
            intent = INTENT_MULTI_ATK;
            intentValue = 4;
            intentHits = 2;
        } else if (step == 1) {
            intent = INTENT_ATTACK;
            intentValue = 9;
            intentHits = 1;
        } else {
            intent = INTENT_DEFEND;
            intentValue = 5;
        }
    }

    private void chooseSlug() {
        int step = patternIdx % 3;
        if (step == 0) {
            intent = INTENT_DEFEND;
            intentValue = 8;
        } else if (step == 1) {
            intent = INTENT_DEBUFF;
            intentValue = 3; // frail
        } else {
            intent = INTENT_ATTACK;
            intentValue = 8;
            intentHits = 1;
        }
    }

    private void chooseBowlbug() {
        int step = patternIdx % 3;
        if (step == 0) {
            intent = INTENT_ATTACK;
            intentValue = 7;
            intentHits = 1;
        } else if (step == 1) {
            intent = INTENT_BUFF;
            intentValue = 2;
        } else {
            intent = INTENT_DEFEND;
            intentValue = 6;
        }
    }

    private void chooseMushroom() {
        int step = patternIdx % 3;
        if (step == 0) {
            intent = INTENT_DEBUFF;
            intentValue = 2; // weak
        } else if (step == 1) {
            intent = INTENT_ATTACK;
            intentValue = 6;
            intentHits = 1;
        } else {
            intent = INTENT_MULTI_ATK;
            intentValue = 3;
            intentHits = 2;
        }
    }

    private void chooseTwig() {
        int step = patternIdx % 3;
        if (step == 0) {
            intent = INTENT_ATTACK;
            intentValue = 7;
            intentHits = 1;
        } else if (step == 1) {
            intent = INTENT_DEFEND;
            intentValue = 6;
        } else {
            intent = INTENT_MULTI_ATK;
            intentValue = 3;
            intentHits = 2;
        }
    }

    // --- tower boss patterns ---

    /** 仪式巨兽 (act 1 boss): charge, heavy claw, double swipe, roar, bite. */
    private void chooseBeast() {
        int step = patternIdx % 5;
        if (step == 0) {
            intent = INTENT_BUFF;
            intentValue = 3;
        } else if (step == 1) {
            intent = INTENT_ATTACK;
            intentValue = 16;
            intentHits = 1;
        } else if (step == 2) {
            intent = INTENT_MULTI_ATK;
            intentValue = 8;
            intentHits = 2;
        } else if (step == 3) {
            intent = INTENT_DEBUFF;
            intentValue = 2; // weak roar
        } else {
            intent = INTENT_ATTACK;
            intentValue = 12;
            intentHits = 1;
        }
    }

    /** 伪女王 (act 2 boss): guard, scepter, decree, execution, coronation. */
    private void chooseFalseQueen() {
        int step = patternIdx % 5;
        if (step == 0) {
            intent = INTENT_DEFEND;
            intentValue = 16;
        } else if (step == 1) {
            intent = INTENT_ATTACK;
            intentValue = 14;
            intentHits = 1;
        } else if (step == 2) {
            intent = INTENT_DEBUFF;
            intentValue = 1; // vulnerable decree
        } else if (step == 3) {
            intent = INTENT_MULTI_ATK;
            intentValue = 6;
            intentHits = 3;
        } else {
            intent = INTENT_BUFF;
            intentValue = 3;
        }
    }

    /** 饕餮 (act 3 final boss): endless hunger, escalating. */
    private void chooseInsatiable() {
        int step = patternIdx % 6;
        if (step == 0) {
            intent = INTENT_ATTACK;
            intentValue = 12;
            intentHits = 1;
        } else if (step == 1) {
            intent = INTENT_MULTI_ATK;
            intentValue = 6;
            intentHits = 3;
        } else if (step == 2) {
            intent = INTENT_DEBUFF;
            intentValue = 2; // famine: weak
        } else if (step == 3) {
            intent = INTENT_BUFF;
            intentValue = 4; // feast
        } else if (step == 4) {
            intent = INTENT_MULTI_ATK;
            intentValue = 9;
            intentHits = 2;
        } else {
            intent = INTENT_ATTACK;
            intentValue = 24;
            intentHits = 1;
        }
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public String intentText() {
        int actualDmg = intentValue + strength + powerBonus;
        if (weak > 0 && (intent == INTENT_ATTACK || intent == INTENT_MULTI_ATK)) {
            actualDmg = actualDmg * 3 / 4;
        }
        if (intent == INTENT_ATTACK) return "攻 " + actualDmg;
        if (intent == INTENT_MULTI_ATK) return intentHits + "x" + actualDmg;
        if (intent == INTENT_DEFEND) return "防 " + intentValue;
        if (intent == INTENT_BUFF) return "+" + intentValue + "力";
        if (intent == INTENT_DEBUFF) {
            if (intentValue == 1) return "易伤";
            if (intentValue == 2) return "虚弱";
            if (intentValue == 3) return "脆弱";
            return "减益";
        }
        if (intent == INTENT_STUN) return "\u7729\u6655";
        if (intent == INTENT_HEAL) return "\u6cbb\u7597 " + intentValue;
        if (intent == INTENT_STATUS) return "\u72b6\u6001";
        if (intent == INTENT_ESCAPE) return "\u9003\u8dd1";
        return "?";
    }
}
