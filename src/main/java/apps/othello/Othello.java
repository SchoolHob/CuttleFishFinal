package apps.othello;

import Styles.GridStyle;
import Styles.Style;
import game.GamePanel;
import apps.IApp;
import game.IGame;
import game.Player;
import vector.Vector2;

import javax.swing.*;
import java.awt.*;

public class Othello implements IApp, IGame {
    private static final Style mancalaStyle = Style.builder()
            .fill(new Color(28, 29, 47))
            .outline(new Color(44, 41, 91)).build();

    private final GamePanel gamePanel = new GamePanel(600, 600, mancalaStyle);
    private OthelloBoard othelloBoard;

    public Othello() {
        othelloBoard = new OthelloBoard(Vector2.at(230, 80),
                35,
                GridStyle.builder()
                        .fill(new Color(55, 122, 49))
                        .noSecondaryFill()
                        .cellRoundness(5)
                        .gridBorderRoundness(18)
                        .cellGap(2)
                        .outline(new Color(67, 145, 54))
                        .build());

        gamePanel.include(othelloBoard);
    }

    @Override
    public void update() {

    }

    @Override
    public JPanel getJPanel() {
        return gamePanel;
    }

    @Override
    public Player getPlayer1() {
        return null;
    }

    @Override
    public Player getPlayer2() {
        return null;
    }

    @Override
    public Player getCurrentPlayer() {
        return null;
    }

    @Override
    public void nextTurn() {

    }
}
