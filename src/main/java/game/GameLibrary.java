package game;

import Styles.Style;
import apps.IApp;
import apps.Menu;
import apps.checkers.Checkers;
import apps.connectfour.ConnectFour;
import apps.mancala.Mancala;
import apps.othello.Othello;
import apps.playerSettings.PlayerSettings;

import java.awt.*;

public class GameLibrary {
    private static GameLibrary instance;
    private final static Player DEFAULT_P1 = new Player("Player1", Style.DEFAULT);
    private final static Player DEFAULT_P2 = new Player("Player2", Style.builder()
            .fill(Style.DEFAULT.getOutline()).outline(Style.DEFAULT.getFill()).build());
    public static GameLibrary getInstance() {
        if (instance == null) {
            instance = new GameLibrary(DEFAULT_P1, DEFAULT_P2);
        }
        return instance;
    }
    private Player playerOne;
    private Player playerTwo;

    private GameLibrary(Player player1, Player player2) {
        setPlayers(player1, player2);
    }

    public void setPlayers(Player player1, Player player2) {
        this.playerOne = player1;
        this.playerTwo = player2;
    }

    public Player getPlayerOne() {
        return playerOne;
    }
    public Player getPlayerTwo() {
        return playerTwo;
    }

    public void setPlayerOne(Player player) {
        this.playerOne = player;
    }
    public void setPlayerTwo(Player player) {
        this.playerTwo = player;
    }


    public Mancala getMancala() {
        return new Mancala(playerOne, playerTwo);
    }
    public Checkers getCheckers() {
        return new Checkers(playerOne, playerTwo);
    }
    public Othello getOthello() {
        return new Othello(playerOne, playerTwo);
    }
    public ConnectFour getConnectFour() {
        return new ConnectFour(playerOne, playerTwo);
    }
    public PlayerSettings getPlayerSettings() {
        return new PlayerSettings();
    }
    public Menu getMenu() {
        return new Menu();
    }

}
