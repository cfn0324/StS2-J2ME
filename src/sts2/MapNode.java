package sts2;

/**
 * A single node on the spire-run map.
 * Maps are layered: row 0 is the start, row NUM_ROWS-1 is the boss floor.
 * Each node connects to 1-2 nodes in the next row via next[] indices.
 */
public class MapNode {
    public static final int T_START    = 0;
    public static final int T_COMBAT   = 1;
    public static final int T_ELITE    = 2;
    public static final int T_CAMPFIRE = 3;
    public static final int T_SHOP     = 4;
    public static final int T_EVENT    = 5;
    public static final int T_TREASURE = 6;
    public static final int T_BOSS     = 7;

    public int row;
    public int col;
    public int type;

    public int[] next;
    public int nextCount;

    public int[] prev;
    public int prevCount;

    public boolean visited;
    public boolean reachable;

    public MapNode() {
        // Six columns mean a boss/rest row can legitimately have several
        // incoming links. Keep the arrays small but large enough for a
        // complete branch fan-in on CLDC devices.
        next = new int[8];
        prev = new int[8];
        nextCount = 0;
        prevCount = 0;
        for (int i = 0; i < 8; i++) { next[i] = -1; prev[i] = -1; }
    }

    public void addNext(int idx) {
        if (nextCount < next.length) { next[nextCount++] = idx; }
    }

    public void addPrev(int idx) {
        if (prevCount < prev.length) { prev[prevCount++] = idx; }
    }

    public char glyph() {
        switch (type) {
            case T_START:    return 'S';
            case T_COMBAT:   return 'M';
            case T_ELITE:    return 'E';
            case T_CAMPFIRE: return 'C';
            case T_SHOP:     return '$';
            case T_EVENT:    return '?';
            case T_TREASURE: return 'T';
            case T_BOSS:     return 'B';
        }
        return '.';
    }

    public String typeName() {
        switch (type) {
            case T_START:    return "起点";
            case T_COMBAT:   return "普通战";
            case T_ELITE:    return "精英战";
            case T_CAMPFIRE: return "营地";
            case T_SHOP:     return "商店";
            case T_EVENT:    return "事件";
            case T_TREASURE: return "宝箱";
            case T_BOSS:     return "首领";
        }
        return "?";
    }
}
