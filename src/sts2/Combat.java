package sts2;

import java.util.Vector;

public class Combat {
    public Player player;
    public Vector enemies;
    public int turn;
    public boolean isOver;
    public boolean playerWon;
    public boolean targeting;
    public int selectedCardIdx;
    public final CombatVfx vfx = new CombatVfx();

    public Combat(Player p, Enemy[] foes) {
        player = p;
        player.vfx = vfx;
        enemies = new Vector();
        for (int i = 0; i < foes.length; i++) {
            foes[i].vfx=vfx;foes[i].vfxIndex=i;
            enemies.addElement(foes[i]);
        }
        player.combatEnemies = foes;
        player.startCombat();
        player.startTurn();
        for (int i = 0; i < enemies.size(); i++) {
            ((Enemy) enemies.elementAt(i)).chooseNextIntent();
        }
        turn = 0;
        selectedCardIdx = -1;
        targeting = false;
        isOver = false;
        playerWon = false;
    }

    public Enemy livingEnemyAt(int idx) {
        if (idx < 0 || idx >= enemies.size()) return null;
        Enemy e = (Enemy) enemies.elementAt(idx);
        return e.isDead() ? null : e;
    }

    public int firstLivingEnemy() {
        for (int i = 0; i < enemies.size(); i++) {
            if (!((Enemy) enemies.elementAt(i)).isDead()) return i;
        }
        return -1;
    }

    public boolean hasLivingEnemies() {
        return firstLivingEnemy() != -1;
    }

    public void endPlayerTurn() {
        player.endTurn();
        // Trigger orb passives (Defect)
        if (player.orbs.size() > 0) {
            Enemy[] arr = new Enemy[enemies.size()];
            for (int i = 0; i < enemies.size(); i++) arr[i] = (Enemy) enemies.elementAt(i);
            for (int i = 0; i < player.orbs.size(); i++) {
                Orb o = (Orb) player.orbs.elementAt(i);
                o.applyPassive(player, arr);
            }
            Orb rightmost = (Orb) player.orbs.elementAt(player.orbs.size() - 1);
            int extraPassives = 0;
            for (int i = 0; i < player.relics.size(); i++) {
                Relic r = (Relic) player.relics.elementAt(i);
                if (r.catalogOnly) extraPassives += r.catalogRightmostOrbPassiveRepeats;
            }
            for (int i = 0; i < extraPassives; i++) rightmost.applyPassive(player, arr);
            if (!hasLivingEnemies()) {
                isOver = true;
                playerWon = true;
                return;
            }
        }
        // Minion attacks (Necrobinder)
        if (player.minions.size() > 0) {
            for (int i = 0; i < player.minions.size(); i++) {
                Minion m = (Minion) player.minions.elementAt(i);
                if (m.isDead()) continue;
                // Pick first living enemy
                int tgt = firstLivingEnemy();
                if (tgt >= 0) {
                    Enemy e = (Enemy) enemies.elementAt(tgt);
                    int context=vfx.push(CombatVfx.GHOST,CombatVfx.MINION);
                    e.takeDamage(m.attack);
                    vfx.pop(context);
                }
            }
            if (!hasLivingEnemies()) {
                isOver = true;
                playerWon = true;
                return;
            }
        }
        // The player's own Doom is checked at the end of their turn, after
        // the end-turn passives have resolved.
        if (player.doom >= player.hp) {
            vfx.emit(CombatVfx.DOOM,CombatVfx.PLAYER,CombatVfx.PLAYER,player.hp,0,CombatVfx.HIT);
            player.hp = 0;
        }
        if (player.isDead()) {
            isOver = true;
            playerWon = false;
            return;
        }
        turn = 1;
    }

    private boolean enemyPhaseStarted;
    private int enemyCursor;

    /** One action at a time, also used by the synchronous regression harness. */
    public int nextEnemyActor() {
        if(turn!=1 || isOver)return -1;
        if(!enemyPhaseStarted) {
            enemyPhaseStarted=true; enemyCursor=0;
            tickEnemyPoison();
        }
        if(isOver)return -1;
        while(enemyCursor<enemies.size() && ((Enemy)enemies.elementAt(enemyCursor)).isDead())enemyCursor++;
        if(enemyCursor>=enemies.size()) {finishEnemyPhase();return -1;}
        return enemyCursor;
    }

    private void tickEnemyPoison() {
        // Poison ticks at the start of each monster's turn (StS rule)
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = (Enemy) enemies.elementAt(i);
            if (!e.isDead()) {
                e.tickPoison();
                if (e.isDead()) continue;
            }
        }
        if (!hasLivingEnemies()) {
            isOver = true;
            playerWon = true;
            return;
        }
    }

    public void playNextEnemyAction() {
        int index=nextEnemyActor();
        if(index<0)return;
        Enemy e=(Enemy)enemies.elementAt(index);
        enemyCursor=index+1;
        e.block=0;
        player.thornSource=e;
        int context=vfx.push(CombatVfx.enemyKind(e),index);
        try {e.takeTurn(player);} finally {vfx.pop(context);player.thornSource=null;}
        if(!e.isDead() && e.doom>=e.hp)e.loseHp(e.hp,CombatVfx.DOOM);
        player.processEnemyDeathRewards();
        if(player.isDead()) {isOver=true;playerWon=false;return;}
        if(!hasLivingEnemies()) {isOver=true;playerWon=true;return;}
    }

    private void finishEnemyPhase() {
        enemyPhaseStarted=false;
        player.processEnemyDeathRewards();
        if (!hasLivingEnemies()) {
            isOver = true;
            playerWon = true;
            return;
        }
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = (Enemy) enemies.elementAt(i);
            if (!e.isDead()) {
                e.tickStatus();
                if (e.isDead()) {
                    // mark dead — hasLivingEnemies will check
                }
            }
        }
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = (Enemy) enemies.elementAt(i);
            if (!e.isDead()) e.chooseNextIntent();
        }
        turn = 0;
        player.startTurn();
        // Draw extra cards from last turn's effects
        if (player.drawNextTurn > 0) {
            player.drawCards(player.drawNextTurn);
            player.drawNextTurn = 0;
        }
        if (!hasLivingEnemies()) {
            isOver = true;
            playerWon = true;
        }
    }

    public void playEnemyTurns() {
        while(nextEnemyActor()>=0)playNextEnemyAction();
    }

    public void tryPlayCard(int handIdx, int enemyIdx) {
        if (turn != 0 || isOver || handIdx < 0 || handIdx >= player.hand.size()) return;
        Card card = (Card) player.hand.elementAt(handIdx);
        Enemy target = card.needsTarget() ? livingEnemyAt(enemyIdx) : null;
        if (card.needsTarget() && target == null) return;
        // Player owns payment, triggers and pile movement for every card, including AoE.
        player.playCard(handIdx, target);
        if (player.isDead() || !hasLivingEnemies()) {
            isOver = true;
            playerWon = !player.isDead();
        }
    }
}
