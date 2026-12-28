package javax.microedition.lcdui;
public abstract class Canvas {
    // Game actions are MIDP constants, not device key codes. javac inlines these.
    public static final int UP = 1, DOWN = 6, LEFT = 2, RIGHT = 5, FIRE = 8;
    protected void keyPressed(int keyCode) {}
    protected void keyRepeated(int keyCode) {}
    protected void keyReleased(int keyCode) {}
    public void setFullScreenMode(boolean b) {}
    public int getGameAction(int keyCode) {
        switch (keyCode) {
            case -1: case UP: case '2': return UP;
            case -2: case DOWN: case '8': return DOWN;
            case -3: case LEFT: case '4': return LEFT;
            case -4: case RIGHT: case '6': return RIGHT;
            case -5: case FIRE: case '5': return FIRE;
        }
        return 0;
    }
    public String getKeyName(int keyCode) { return String.valueOf(keyCode); }
    public int getWidth() { return 320; }
    public int getHeight() { return 240; }
    public void repaint() {}
    public void repaint(int x,int y,int w,int h) {}
    protected abstract void paint(Graphics g);
    public void serviceRepaints() {}
}
