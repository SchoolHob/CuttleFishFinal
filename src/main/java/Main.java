

import apps.IApp;
import apps.Menu;
import apps.checkers.Checkers;
import apps.Launcher;
import apps.connectfour.ConnectFour;
import apps.othello.Othello;
import game.GameLibrary;

import java.util.logging.Logger;

public class Main {
    static Logger logger = Logger.getLogger(Main.class.getName());

    void main() {
        Launcher.launchGame((IApp) GameLibrary.getInstance().getMenu());
    }
}