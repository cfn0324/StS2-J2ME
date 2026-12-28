package sts2;

import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

public class StS2MIDlet extends MIDlet {
    private Game game;
    private Display display;

    public StS2MIDlet() {
        game = new Game();
    }

    public void startApp() {
        if (display == null) display = Display.getDisplay(this);
        display.setCurrent(game);
        game.start();
    }

    public void pauseApp() {
        game.pause();
    }

    public void destroyApp(boolean unconditional) {
        game.stop();
    }
}
