package sts2;

/**
 * Defect's orb system. Most passives trigger at turn end; Plasma triggers at
 * turn start. Evoke effects trigger when an orb is consumed.
 *
 * Passives: ice=block, lightning=damage, dark=charge, plasma=energy.
 */
public class Orb {
    public static final int T_ICE = 0;
    public static final int T_LIGHTNING = 1;
    public static final int T_DARK = 2;
    public static final int T_PLASMA = 3;

    public int type;
    public int charge; // for dark orb escalating damage
    public int visualSlot;

    private int source(Player p) {
        int index=p.orbs.indexOf(this);
        if(index>=0)visualSlot=index;
        return CombatVfx.ORB-visualSlot;
    }

    public Orb(int type) {
        this.type = type;
        this.charge = 0;
    }

    public String name() {
        switch (type) {
            case T_ICE: return "冰";
            case T_LIGHTNING: return "雷";
            case T_DARK: return "暗";
            case T_PLASMA: return "等";
            default: return "?";
        }
    }

    public int passiveColor() {
        switch (type) {
            case T_ICE: return 0x80C0F0;
            case T_LIGHTNING: return 0xFFE040;
            case T_DARK: return 0x8030C0;
            case T_PLASMA: return 0xFF60C0;
            default: return 0xFFFFFF;
        }
    }

    /** Apply passive effect for one turn-end tick. */
    public void applyPassive(Player p, Enemy[] foes) {
        int context=p.vfx==null?0:p.vfx.push(CombatVfx.orbKind(type),source(p));
        try {applyPassiveImpl(p,foes);} finally {if(p.vfx!=null)p.vfx.pop(context);}
    }

    private void applyPassiveImpl(Player p, Enemy[] foes) {
        switch (type) {
            case T_ICE:
                gainBlock(p, 2 + Math.max(0, p.focus));
                break;
            case T_LIGHTNING: {
                Enemy tgt = pickRandomLiving(foes);
                if (tgt != null) tgt.takeDamage(3 + Math.max(0, p.focus));
                break;
            }
            case T_DARK:
                charge += 6 + Math.max(0, p.focus);
                if(p.vfx!=null)p.vfx.emit(CombatVfx.DARK,p.vfx.source,p.vfx.source,charge,0,CombatVfx.CHARGE);
                break;
        }
    }

    /** Apply evoke (consumption) effect. */
    public void applyEvoke(Player p, Enemy[] foes) {
        int context=p.vfx==null?0:p.vfx.push(CombatVfx.orbKind(type),source(p));
        try {applyEvokeImpl(p,foes);} finally {if(p.vfx!=null)p.vfx.pop(context);}
    }

    private void applyEvokeImpl(Player p, Enemy[] foes) {
        switch (type) {
            case T_ICE: {
                gainBlock(p, 5 + Math.max(0, p.focus));
                break;
            }
            case T_LIGHTNING: {
                Enemy tgt = pickRandomLiving(foes);
                if (tgt != null) tgt.takeDamage(8 + Math.max(0, p.focus));
                break;
            }
            case T_DARK: {
                Enemy tgt = pickLowestHpLiving(foes);
                if (tgt != null) tgt.takeDamage(6 + charge);
                break;
            }
            case T_PLASMA:
                p.energy += 2;
                if(p.vfx!=null)p.vfx.emit(CombatVfx.ENERGY,p.vfx.source,CombatVfx.PLAYER,2,0,CombatVfx.GAIN);
                break;
        }
    }

    private static void gainBlock(Player p, int amount) {
        p.block += amount;
        if(p.vfx!=null)p.vfx.emit(CombatVfx.FROST,p.vfx.source,CombatVfx.PLAYER,amount,0,CombatVfx.GAIN);
        p.onBlockGained(amount);
    }

    private static Enemy pickRandomLiving(Enemy[] foes) {
        int count = 0;
        for (int i = 0; i < foes.length; i++)
            if (foes[i] != null && !foes[i].isDead()) count++;
        if (count == 0) return null;
        int wanted = RNG.nextInt(count);
        for (int i = 0; i < foes.length; i++) {
            if (foes[i] != null && !foes[i].isDead() && wanted-- == 0) return foes[i];
        }
        return null;
    }

    private static Enemy pickLowestHpLiving(Enemy[] foes) {
        Enemy lowest = null;
        for (int i = 0; i < foes.length; i++) {
            Enemy foe = foes[i];
            if (foe != null && !foe.isDead()
                    && (lowest == null || foe.hp < lowest.hp)) lowest = foe;
        }
        return lowest;
    }
}
