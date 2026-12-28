package sts2;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Image;

public class DebugHarness {
    static Graphics g = new Graphics();
    static Game game;

    static void step(String label, int keyCode) {
        try {
            game.keyPressed(keyCode);
        } catch (Throwable t) {
            System.out.println("EX in keyPressed " + label);
            t.printStackTrace(System.out);
        }
        try {
            game.paint(g);
        } catch (Throwable t) {
            System.out.println("EX in paint after " + label);
            t.printStackTrace(System.out);
        }
        System.out.println("step ok: " + label + "  state=" + stateName());
    }

    static String stateName() {
        try {
            java.lang.reflect.Field f = Game.class.getDeclaredField("state");
            f.setAccessible(true);
            int st = f.getInt(game);
            if (st == 0) return "TITLE";
            if (st == 1) return "COMBAT";
            if (st == 4) return "MAP";
            if (st == 8) return "EVENT";
            if (st == 14) return "CHARSEL";
            if (st == 18) return "ASC";
            return "state" + st;
        } catch (Exception e) { return "?"; }
    }

    public static void main(String[] args) throws Exception {
        game = new Game();
        game.paint(g);
        System.out.println("title painted");
        step("5 title->charselect", '5');
        step("RIGHT", Canvas.RIGHT);
        step("RIGHT", Canvas.RIGHT);
        step("RIGHT", Canvas.RIGHT);
        step("5 charselect->ascension", '5');
        step("5 ascension->map", '5');
        // keep pressing until we land in a combat
        for (int i = 0; i < 14 && !stateName().equals("COMBAT"); i++) {
            step("advance#" + i, '5');
            if (stateName().equals("EVENT")) {
                step("event-opt1", '1');
            }
        }
        step("5 play card", '5');
        step("5 play card2", '5');
        step("0 end turn", '0');
        // simulate the run() thread's enemy-turn logic
        try {
            java.lang.reflect.Field f = Game.class.getDeclaredField("combat");
            f.setAccessible(true);
            Combat c = (Combat) f.get(game);
            if (c != null && c.turn == 1 && !c.isOver) c.playEnemyTurns();
            game.paint(g);
            System.out.println("enemy turns ok, combat=" + c);
        } catch (Throwable t) {
            System.out.println("EX in enemy turns");
            t.printStackTrace(System.out);
        }
        game.paint(g);
        System.out.println("ALL DONE");
    }
}
