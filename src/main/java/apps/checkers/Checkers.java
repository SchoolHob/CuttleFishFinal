package apps.checkers;

import Styles.GridStyle;
import Styles.Style;
import game.GamePanel;
import apps.IApp;
import game.Piece;
import game.Player;
import game.TurnBasedGame;
import primitive.Text;
import vector.Vector2;

import javax.swing.*;
import java.awt.*;

public class Checkers extends TurnBasedGame implements IApp {
    private static final Style CHECKERS_STYLE = Style.builder()
            .fill(new Color(44, 30, 35)) // Game Backgorund
            .outline(new Color(157, 95, 57)) // Game Outline
            .build();

    private final GamePanel gamePanel = new GamePanel(600, 600, CHECKERS_STYLE);

    private CheckersBoard board;

    //Game Setup
    public Checkers(Player playerOne, Player playerTwo) {
        super(new Player(playerOne.getName(), Style.builder()
                        .fill(CheckersPiece.BLACK.getFill())
                        .brightOutline()
                        .build()),
              new Player(playerTwo.getName(), Style.builder()
                        .fill(CheckersPiece.RED.getFill())
                        .brightOutline()
                        .build()));

        Text title = new Text("Checkers", new Vector2(345, 100), 25, CHECKERS_STYLE.getOutline());

        board = new CheckersBoard( this,
                new Vector2(250, 150),
                35,
                GridStyle.builder()
                        .fill(new Color(225, 50, 50))
                        .secondaryFill(new Color(63, 39, 23))
                        .outline(Color.BLACK)
                        .build());

        // Place pieces on board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if ((r + c) % 2 != 0) {
                    if (r < 3) { //Creates player 2 as the top 3 rows
                        board.placePiece(new CheckersPiece(getPlayer2(), true), c, r);
                    } else if (r >= 5) {
                        board.placePiece(new CheckersPiece(getPlayer1(), false), c, r);
                    }
                }
            }
        }

        addPlayersToPanel(gamePanel);
        gamePanel.include(board, title);
    }


    //IApp methods
    @Override
    public JPanel getJPanel() {
        return gamePanel;
    }

    @Override
    public void update() {}
}
