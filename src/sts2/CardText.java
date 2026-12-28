package sts2;

/** Display-only localization templates. Never feeds text back into the rules parser. */
public final class CardText {
    private CardText() {}

    public static String format(Card c,String text) {
        if("mad-science-event".equals(c.catalogId))
            return "实验卡牌。具体效果由事件生成，当前卡牌数据未提供完整说明。";
        String expanded=expand(c,text,0);
        StringBuffer out=new StringBuffer();
        for(int i=0;i<expanded.length();i++) {
            char ch=expanded.charAt(i);
            if(ch=='[') {
                int end=expanded.indexOf(']',i);
                if(end<0)continue;
                String tag=expanded.substring(i+1,end);
                if(tag.startsWith("energy:") || tag.startsWith("star:")) {
                    int colon=tag.indexOf(':');String n=tag.substring(colon+1);
                    boolean hasNumber=out.length()>0 && Character.isDigit(out.charAt(out.length()-1));
                    if(!hasNumber)out.append(n);
                    out.append(tag.startsWith("energy:")?"点能量":"点星辰");
                }
                i=end;
            } else if(ch=='\\' && i+1<expanded.length() && expanded.charAt(i+1)=='n') {
                out.append('\n');i++;
            } else if(ch!='}' && ch!='|')out.append(ch);
        }
        if(out.toString().indexOf('?')>=0)out.append("\n?：数值未收录。");
        return out.toString();
    }

    private static String expand(Card c,String text,int level) {
        if(level>8)return "?";
        StringBuffer out=new StringBuffer();
        for(int i=0;i<text.length();i++) {
            char ch=text.charAt(i);
            if(ch!='{') {out.append(ch);continue;}
            int depth=1,end=i+1;
            while(end<text.length() && depth>0) {
                char next=text.charAt(end);
                if(next=='{')depth++;else if(next=='}')depth--;
                end++;
            }
            if(depth!=0) {out.append('?');break;}
            out.append(token(c,text.substring(i+1,end-1),level+1));i=end-1;
        }
        return out.toString();
    }

    private static String token(Card c,String expression,int level) {
        if(expression.startsWith("InCombat:") || expression.startsWith("IsTargeting:"))return "";
        if(expression.startsWith("IfUpgraded:show:")) {
            String branches=expression.substring(16);
            int depth=0,split=-1;
            for(int i=0;i<branches.length();i++) {
                char ch=branches.charAt(i);
                if(ch=='{')depth++;else if(ch=='}')depth--;
                else if(ch=='|' && depth==0) {split=i;break;}
            }
            String choice=c.upgraded?(split<0?branches:branches.substring(0,split)):(split<0?"":branches.substring(split+1));
            return expand(c,choice,level);
        }
        if(expression.indexOf(":plural:")>=0)return "";
        if(expression.equals("singleStarIcon"))return "星辰";
        if(expression.startsWith("GainsBlock:cond:"))return c.sovereignBladeBlock>0?"获得"+c.sovereignBladeBlock+"点格挡。":"";
        if(expression.startsWith("Repeat:choose"))return c.sovereignBladeReplay>0?"，重复"+(c.sovereignBladeReplay+1)+"次":"";
        int colon=expression.indexOf(':');
        String key=colon<0?expression:expression.substring(0,colon);
        if(expression.indexOf("energyIcons(")>=0 || expression.indexOf("starIcons(")>=0) {
            boolean star=expression.indexOf("starIcons(")>=0;
            int first=expression.indexOf('('),last=expression.indexOf(')',first);
            String amount=last>first+1?expression.substring(first+1,last):number(c,key);
            return amount+(star?"点星辰":"点能量");
        }
        return number(c,key);
    }

    private static String number(Card c,String key) {
        // Values retained in this project's cards.tsv English snapshot where
        // the Chinese localization still has unresolved variable templates.
        String id=c.catalogId;
        if("burst-silent".equals(id) && key.length()==0)return "1";
        if(key.equals("AfterimagePower"))return "1";
        if(key.equals("BlockForStars") && "child-of-the-stars-the-regent".equals(id))return c.upgraded?"3":"2";
        if(key.equals("ExtraDamage") && "crescent-spear-the-regent".equals(id))return c.upgraded?"3":"2";
        if(key.equals("Increase") && "genetic-algorithm-defect".equals(id))return c.upgraded?"4":"3";
        if(key.equals("Replay") && "hidden-gem-colorless".equals(id))return c.upgraded?"3":"2";
        if(key.equals("PanacheDamage") && "panache-colorless".equals(id))return c.upgraded?"14":"10";
        if(key.equals("SpeedsterPower") && "speedster-silent".equals(id))return "2";
        int n=-1;
        if(key.equals("Damage") || key.equals("CalculatedDamage") || key.equals("OstyDamage"))n=c.damage;
        else if(key.equals("Block"))n=c.block;
        else if(key.equals("Cards"))n=c.drawAmount>0?c.drawAmount:c.createCardCount;
        else if(key.equals("Energy"))n=c.energyAmount>0?c.energyAmount:c.nextTurnEnergy;
        else if(key.equals("Stars"))n=c.starGain;
        else if(key.equals("StrengthPower"))n=c.strengthAmount;
        else if(key.equals("VigorPower"))n=c.vigorAmount;
        else if(key.equals("WeakPower"))n=c.weakAmount;
        else if(key.equals("VulnerablePower"))n=c.vulnerableAmount;
        else if(key.equals("PoisonPower"))n=c.poisonAmount;
        else if(key.equals("DoomPower"))n=c.doomAdd;
        else if(key.equals("PlatingPower"))n=c.platingAmount;
        else if(key.equals("FocusPower"))n=c.focusAmount;
        else if(key.equals("CrimsonMantlePower"))n=c.startTurnBlock;
        else if(key.equals("StormPower"))n=c.triggerLightningOnPower;
        else if(key.equals("SpeedsterPower"))n=c.triggerDamageOnDrawAmount;
        else if(key.equals("HpLoss"))n=c.selfDamageAmount;
        else if(key.equals("Repeat"))n=c.channelOrb!=0?c.channelCount:c.hits;
        // Missing historical variables stay explicitly unknown; do not invent rule values.
        return n>0?String.valueOf(n):"?";
    }
}
