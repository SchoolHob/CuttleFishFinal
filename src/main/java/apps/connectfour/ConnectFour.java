package apps.connectfour;

import Styles.GridStyle;
import Styles.Style;
import apps.IApp;
import apps.checkers.CheckersPiece;
import game.GamePanel;
import game.Player;
import game.TurnBasedGame;
import primitive.Text;
import vector.Vector2;

import javax.swing.*;
import java.awt.*;

public class ConnectFour extends TurnBasedGame implements IApp {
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

    private final GamePanel gamePanel = new GamePanel(600, 600, CONNECT_FOUR_STYLE);

    public ConnectFour(Player player1, Player player2) {
        super(new Player(player1.getName(), YELLOW), new Player(player2.getName(), RED));

        Text title = new Text("Connect 4", new Vector2(345, 100), 25, CONNECT_FOUR_STYLE.getOutline());

        board = new ConnectFourBoard(this,
                new Vector2(250, 150),
                35,
                GridStyle.builder()
                        .fill(new Color(40, 40, 200))
                        .secondaryFill(new Color(40, 40, 200))
                        .outline(new Color(15, 40, 110))    // darker blue edge
                        .build());

        addPlayersToPanel(gamePanel);
        gamePanel.include(board, title);
    }


    //IAapp methods
    @Override
    public void update() {}

    @Override
    public JPanel getJPanel() {
        return gamePanel;
    }
}
