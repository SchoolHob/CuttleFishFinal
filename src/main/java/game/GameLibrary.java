package game;

import apps.checkers.Checkers;
import apps.connectfour.ConnectFour;
import apps.mancala.Mancala;
import apps.othello.Othello;

public class GameLibrary {
    private static GameLibrary instance;
    public static GameLibrary getInstance() {
        if (instance == null) {
            instance = new GameLibrary();
        }
        return instance;
    }

    public Mancala getMancala() {
        return new Mancala();
    }
    public Checkers getCheckers() {
        return new Checkers();
    }
    public Othello getOthello() {
        return new Othello();
    }
    public ConnectFour connectFour() {
        return new ConnectFour();
    }
}
