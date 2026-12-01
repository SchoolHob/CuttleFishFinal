package apps.othello;

import Styles.GridStyle;
import Styles.Style;
import game.GamePanel;
import apps.IApp;
import game.IGame;
import game.Player;
import game.TurnBasedGame;
import primitive.Text;
import vector.Vector2;
import vector.Vector3;

import javax.swing.*;
import java.awt.*;

public class Othello extends TurnBasedGame implements IApp {
    private static final Style OTHELLO_STYLE = Style.builder()
            .fill(new Color(28, 29, 47))
            .outline(new Color(42, 40, 91)).build();
    private static final Style TEXT_STYLE = Style.builder()
            .fill(new Color(63, 60, 138))
            .outline(new Color(138, 137, 215)).build();

    private final GamePanel gamePanel = new GamePanel(600, 600, OTHELLO_STYLE);
    private OthelloBoard othelloBoard;
    private Text gameMessage;


    // public Othello(Player player1, Player player2) {
    public Othello(Player player1, Player player2) {
        super(new Player(player1.getName(), OthelloPiece.BLACK_PIECE_STYLE), new Player(player2.getName(), OthelloPiece.WHITE_PIECE_STYLE));

        OthelloPiece.setPlayerBlack(getPlayer1());
        OthelloPiece.setPlayerWhite(getPlayer2());

        othelloBoard = new OthelloBoard(this, 30, Vector2.at(230, 80),
                35,
                GridStyle.builder()
                        .fill(new Color(55, 122, 49))
                        .noSecondaryFill()
                        .cellRoundness(5)
                        .gridBorderRoundness(18)
                        .cellGap(2)
                        .outline(new Color(67, 145, 54))
                        .build());


        othelloBoard.placePiece(OthelloPiece.getNewBlack(), 3, 4);
        othelloBoard.placePiece(OthelloPiece.getNewBlack(), 4, 3);
        othelloBoard.placePiece(OthelloPiece.getNewWhite(), 3, 3);
        othelloBoard.placePiece(OthelloPiece.getNewWhite(), 4, 4);


        Text title = new Text("Othello", new Vector2(375, 50), 25, TEXT_STYLE.getFill());
        gameMessage = new Text("", new Vector2(230, 550), 15, TEXT_STYLE.getOutline());

        addPlayersToPanel(gamePanel);
        gamePanel.include(othelloBoard, title, gameMessage);
    }


    @Override
    public void update() {

    }

    @Override
    public JPanel getJPanel() {
        return gamePanel;
    }

    @Override
    public void updateGameMessage(String message) {
        gameMessage.setText(message);
    }

}
