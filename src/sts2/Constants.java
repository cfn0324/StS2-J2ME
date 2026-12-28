package sts2;

public class Constants {
    public static final int START_HP = 75;
    public static final int START_GOLD = 99;
    public static final int HAND_SIZE = 5;
    public static final int START_ENERGY = 3;

    public static final int STATUS_VULNERABLE = 1;
    public static final int STATUS_WEAK = 2;
    public static final int STATUS_FRAIL = 3;
    public static final int STATUS_STRENGTH = 4;
    public static final int STATUS_DEXTERITY = 5;

    public static final int STATE_TITLE     = 0;
    public static final int STATE_COMBAT    = 1;
    public static final int STATE_GAME_OVER = 2;
    public static final int STATE_VICTORY   = 3;
    public static final int STATE_MAP       = 4;
    public static final int STATE_REWARD    = 5;
    public static final int STATE_CAMPFIRE  = 6;
    public static final int STATE_SHOP      = 7;
    public static final int STATE_EVENT     = 8;
    public static final int STATE_TREASURE  = 9;
    public static final int STATE_BOSS_WIN  = 10;
    public static final int STATE_NODE_IN   = 11;
    public static final int STATE_FORGE     = 12;
    public static final int STATE_CARD_PICK = 13;
    public static final int STATE_CHAR_SELECT = 14;
    public static final int STATE_POTION    = 15;
    public static final int STATE_RELIC_PICK = 16;
    public static final int STATE_REMOVE_CARD = 17;
    public static final int STATE_ASCENSION_SELECT = 18;
    public static final int STATE_HELP = 19;
    public static final int STATE_ABOUT = 20;
    public static final int STATE_ENCHANT_PICK = 21;
    public static final int STATE_ANCIENTS = 22;
    public static final int STATE_TIMELINE = 23;

    /** Floors including start and boss rows, matching the public map reference. */
    public static final int ACT1_FLOORS = 17;
    public static final int ACT2_FLOORS = 16;
    public static final int ACT3_FLOORS = 15;
    /** Compatibility alias for old callers; new maps use MapGen.forAct(). */
    public static final int ACT_ROWS = ACT1_FLOORS;
    public static final int ACTS = 3;
    public static final int MAX_FLOOR = ACT1_FLOORS + ACT2_FLOORS + ACT3_FLOORS;

    private Constants() {}
}
