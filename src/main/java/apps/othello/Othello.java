package apps.othello;

import Styles.GridStyle;
import Styles.Style;
import game.GamePanel;
import apps.IApp;
import game.IGame;
import game.Player;
import game.TurnBasedGame;
import vector.Vector2;
import vector.Vector3;

import javax.swing.*;
import java.awt.*;

public class Othello extends TurnBasedGame implements IApp {
    private static final Style mancalaStyle = Style.builder()
            .fill(new Color(28, 29, 47))
            .outline(new Color(44, 41, 91)).build();

    private final GamePanel gamePanel = new GamePanel(600, 600, mancalaStyle);
    private OthelloBoard othelloBoard;


    public Othello() {
        super(new Player("John", Style.builder()
                        .fill(new Color(82, 155, 41))
                        .brightOutline().build()),
                new Player("Mike", Style.builder()
                        .fill(new Color(152, 65, 131))
                        .brightOutline()
                        .build()));

        OthelloPiece.setPlayerBlack(getPlayer1());
        OthelloPiece.setPlayerWhite(getPlayer2());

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


        othelloBoard.placePiece(OthelloPiece.getNewBlack(), 3, 3);
        othelloBoard.placePiece(OthelloPiece.getNewBlack(), 4, 4);
        othelloBoard.placePiece(OthelloPiece.getNewWhite(), 3, 4);
        othelloBoard.placePiece(OthelloPiece.getNewWhite(), 4, 3);


        gamePanel.include(othelloBoard);
    }


    @Override
    public void update() {

    }

    @Override
    public JPanel getJPanel() {
        return gamePanel;
    }

}
