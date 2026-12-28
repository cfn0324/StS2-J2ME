package sts2;

/**
 * Friendly summoned minion (Necrobinder).
 * Each minion deals its attack damage to a random enemy at end of player turn,
 * and has its own HP.
 */
public class Minion {
    public String name;
    public int hp;
    public int maxHp;
    public int attack;
    public int block;

    public Minion(String name, int hp, int attack) {
        this.name = name;
        this.maxHp = hp;
        this.hp = hp;
        this.attack = attack;
    }

    public void takeDamage(int amount) {
        int dmg = amount;
        if (block >= dmg) {
            block -= dmg;
            dmg = 0;
        } else {
            dmg -= block;
            block = 0;
        }
        hp -= dmg;
        if (hp < 0) hp = 0;
    }

    public boolean isDead() {
        return hp <= 0;
    }
}
