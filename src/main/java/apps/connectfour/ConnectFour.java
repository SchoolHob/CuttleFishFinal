package apps.connectfour;

import Styles.GridStyle;
import Styles.Style;
import apps.IApp;
import apps.checkers.CheckersPiece;
import game.GamePanel;
import game.IGame;
import game.Player;
import primitive.Text;
import vector.Vector2;
import vector.Vector3;

import javax.swing.*;
import java.awt.*;

public class ConnectFour implements IApp, IGame {
    private static final Style RED = Style.builder()
            .fill(new Color(190, 32, 32))
            .outline(new Color(70, 9, 9))
            .build();
    private static final Style YELLOW = Style.builder()
            .fill(new Color(255, 255, 0))
            .outline(new Color(253, 208, 30))
            .build();

    private static final Style CONNECT_FOUR_STYLE = Style.builder()
            .fill(new Color(100, 170, 230))
            .outline(new Color(255, 255, 0))
            .build();

    private ConnectFourBoard board;
    private Player player1, player2;
    private boolean isPlayerOneTurn;

    private final GamePanel gamePanel = new GamePanel(600, 600, CONNECT_FOUR_STYLE);

    public ConnectFour(){
        initializePlayers();

        Text title = new Text("Connect 4", new Vector2(345, 100), 25, CONNECT_FOUR_STYLE.getOutline());

        board = new ConnectFourBoard(this,
                new Vector2(250, 150),
                35,
                GridStyle.builder()
                        .fill(new Color(40, 40, 200))
                        .secondaryFill(new Color(40, 40, 200))
                        .outline(new Color(15, 40, 110))    // darker blue edge
                        .build());

        gamePanel.include(board, title, player1, player2);
    }

    private void initializePlayers(Style player1Style, Style player2Style){
        player1 = new Player("Player1", player1Style );
        player2 = new Player("Player2", player2Style );

        player1.setIconPosition(Vector3.at(15, 15));
        player2.setIconPosition(Vector3.at(15, 45));
        player1.setIconSize(20);
        player2.setIconSize(20);

        isPlayerOneTurn = true; // Black moves first
        player1.startTurn();
        player1.setFocus(true);
        player2.setFocus(false);
    }

    private void initializePlayers(){
        initializePlayers(YELLOW, RED);
    }


    //IAapp methods
    @Override
    public void update() {}

    @Override
    public JPanel getJPanel() {
        return gamePanel;
    }


    //IGame methods
    @Override
    public Player getPlayer1() {
        return player1;
    }

    @Override
    public Player getPlayer2() {
        return player2;
    }

    @Override
    public Player getCurrentPlayer() {
        return isPlayerOneTurn ? player1 : player2;
    }

    @Override
    public void nextTurn() {
        isPlayerOneTurn = !isPlayerOneTurn;

        if(isPlayerOneTurn){
            player2.endTurn();
            player1.startTurn();
        }
        else{
            player1.endTurn();
            player2.startTurn();
        }

        player1.setFocus(isPlayerOneTurn);
        player2.setFocus(!isPlayerOneTurn);
    }
}
