package sts2;
/** Stable catalog-to-original-rig mapping. */
public final class ActorCatalog {
    public static String rig(String id) {
        String key=id.toLowerCase().replace('-','_');
        if("tracker_ruby_raider".equals(key))return "ruby_raider_tracker";
        if("devoted_sculptor".equals(key))return "devoted_scultpor";
        if("decimillipede_segment".equals(key))return "decimillipede1";
        if("calcified_cultist".equals(key))return "cultists";
        if("damp_cultist".equals(key))return "cultists";
        if("flyconid".equals(key))return "flying_mushrooms";
        if("living_fog".equals(key))return "living_smog";
        if("flail_knight".equals(key))return "flailknight";
        if("axebot".equals(key))return "axe_bot";
        if("hunter_killer".equals(key))return "hunterkiller";
        if("soul_nexus".equals(key))return "soulnexus";
        if("spiny_toad".equals(key))return "spinytoad";
        if("thieving_hopper".equals(key))return "thievinghopper";
        if("slumbering_beetle".equals(key))return "slumberingbeetle";
        if("bowlbug_silk".equals(key))return "bowlbug";
        if("bowlbug_rock".equals(key))return "bowlbug";
        if("bowlbug_nectar".equals(key))return "bowlbug";
        if("bowlbug_egg".equals(key))return "bowlbug";
        if("big_dummy".equals(key))return "battleworn_dummy";
        return key;
    }
}
