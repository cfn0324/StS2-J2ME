package sts2;

/** Bounded, cosmetic-only journal of actual combat resolutions. No RNG calls. */
public final class CombatVfx {
    public static final int SLASH=1, BLUNT=2, SHIELD=3, LIGHTNING=4, SPARK=5,
            FIRE=6, FROST=7, DARK=8, POISON=9, STAR=10, BEAM=11,
            DOOM=12, GHOST=13, THORN=14, ENERGY=15, MIGHT=16, AGILITY=17,
            FOCUS=18, DRAW=19, WEAK=20, EXPOSE=21;

    public static String label(Event event) {
        int n=event.damage;
        if(event.marker==HIT)return n>0?"-"+n:event.blocked>0?"格挡 "+event.blocked:"0";
        if(event.marker==CHANNEL)return "充能";
        if(event.marker==CHARGE)return "蓄能 "+n;
        if(n==0)return "";
        switch(event.kind) {
            case SHIELD:case FROST:return "格挡 +"+n;
            case ENERGY:return "能量 +"+n;
            case STAR:return "星辰 +"+n;
            case GHOST:return "召唤 +"+n;
            case MIGHT:return "力量 +"+n;
            case AGILITY:return "敏捷 +"+n;
            case FOCUS:return "集中 +"+n;
            case DRAW:return "抽牌 +"+n;
            case WEAK:return "虚弱 +"+n;
            case EXPOSE:return "易伤 +"+n;
            case DOOM:return "灾厄 +"+n;
            case POISON:return "中毒 +"+n;
            default:return "+"+n;
        }
    }
    public static final int HIT=0, CHANNEL=1, GAIN=2, CHARGE=3, STATUS=4;
    public static final int PLAYER=-1, ORB=-2, MINION=-20;
    private static final int CAPACITY=96;
    public static final class Event {
        public int kind,source,target,damage,blocked,marker,repeats=1;
    }
    private final Event[] events=new Event[CAPACITY];
    private int head,count,age;
    public int kind=SPARK,source=PLAYER;

    public int push(int nextKind,int nextSource) {
        int previous=(kind<<8)+(source+64);
        kind=nextKind;source=nextSource;return previous;
    }
    public void pop(int previous) {kind=previous>>8;source=(previous&255)-64;}
    public void hit(int target,int damage,int blocked) {emit(kind,source,target,damage,blocked,HIT);}
    public void emit(int type,int from,int target,int damage,int blocked,int marker) {
        if(count==CAPACITY) {
            // Huge replay chains cannot allocate indefinitely or affect rules.
            Event last=events[(head+count-1)%CAPACITY];
            if(last.kind==type && last.source==from && last.target==target && last.marker==marker) {
                last.damage+=damage;last.blocked+=blocked;last.repeats++;
            }
            return;
        }
        Event e=new Event();e.kind=type;e.source=from;e.target=target;
        e.damage=Math.max(0,damage);e.blocked=Math.max(0,blocked);e.marker=marker;
        events[(head+count)%CAPACITY]=e;count++;
    }
    public boolean busy(){return count>0;}
    public int size(){return count;}
    public Event current(){return count==0?null:events[head];}
    public int frame(){return age;}
    public void advance() {
        if(count==0)return;
        int duration=count>12?4:8;
        if(++age>=duration){events[head]=null;head=(head+1)%CAPACITY;count--;age=0;}
    }
    public void clear(){while(count>0){events[head]=null;head=(head+1)%CAPACITY;count--;}age=0;kind=SPARK;source=PLAYER;}
    public boolean laterHit(int index) {
        for(int i=1;i<count;i++) {
            Event e=events[(head+i)%CAPACITY];
            if(e.target==index && e.marker==HIT)return true;
        }
        return false;
    }
    public int phase(){return count>12?age*2:age;}
    public boolean targets(int index){Event e=current();return e!=null && e.target==index && e.marker==HIT;}
    public boolean pendingTarget(int index){for(int i=0;i<count;i++)if(events[(head+i)%CAPACITY].target==index)return true;return false;}
    public static int orbKind(int type) {
        return type==Orb.T_LIGHTNING?LIGHTNING:type==Orb.T_ICE?FROST:type==Orb.T_DARK?DARK:ENERGY;
    }
    public static int cardKind(Card c,int character) {
        String id=c.catalogId==null?"":c.catalogId;
        if(has(id,"lightning") || has(id,"zap") || has(id,"thunder") || has(id,"electro") || has(id,"tempest"))return LIGHTNING;
        if(has(id,"beam") || has(id,"laser") || has(id,"sunder") || has(id,"hyper") || has(id,"meteor") || has(id,"nova"))return BEAM;
        if(has(id,"fire") || has(id,"flame") || has(id,"immolate") || has(id,"inferno") || has(id,"burn") || has(id,"pyre"))return FIRE;
        if(has(id,"cold") || has(id,"frost") || has(id,"blizzard") || has(id,"ice"))return FROST;
        if(c.doomAdd>0 || has(id,"doom") || has(id,"end-of-days"))return DOOM;
        if(c.poisonAmount>0 || c.poisonAllAmount>0 || has(id,"poison") || has(id,"venom") || has(id,"toxic"))return POISON;
        if(c.damagePerMinion>0 || c.damageEqualMinionMaxHp || has(id,"osty") || has(id,"soul") || has(id,"rattle"))return GHOST;
        if(c.starCost>0 || c.catalogCostStarX || has(id,"star") || has(id,"solar") || has(id,"lunar") || has(id,"sovereign"))return STAR;
        if(has(id,"dark") || has(id,"void") || has(id,"reap") || has(id,"drain"))return DARK;
        if(c.type==Card.TYPE_ATTACK || c.damage>0 || c.hitAll || c.bodySlam)return c.damage>=10 || c.bodySlam?BLUNT:SLASH;
        if(c.block>0 || c.dexterityAmount>0)return SHIELD;
        if(c.channelOrb>0)return orbKind(c.channelOrb-1);
        if(c.energyAmount>0)return ENERGY;
        return SPARK;
    }
    public static int enemyKind(Enemy e) {
        String id=(e.catalogId==null?"":e.catalogId)+" "+(e.visualMoveName()==null?"":e.visualMoveName().toLowerCase());
        if(has(id,"lightning") || has(id,"shock") || has(id,"electr"))return LIGHTNING;
        if(has(id,"fire") || has(id,"flame") || has(id,"burn") || has(id,"grenad") || has(id,"bomb"))return FIRE;
        if(has(id,"beam") || has(id,"laser"))return BEAM;
        if(has(id,"poison") || has(id,"toxic") || has(id,"spit"))return POISON;
        return e.intent==Enemy.INTENT_MULTI_ATK?SLASH:BLUNT;
    }
    private static boolean has(String s,String part){return s.indexOf(part)>=0;}
}
