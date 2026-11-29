package apps.connectfour;

import Styles.GridStyle;
import game.GridBoard;
import game.IGame;
import vector.Vector3;

import java.awt.*;

public class ConnectFourBoard extends GridBoard {

    private IGame gameState;

    private static final int DEFAULT_ROWS = 6;
    private static final int DEFAULT_COLS = 7;


    public ConnectFourBoard(IGame game, int rows, int cols, Vector3 position, int size, GridStyle gridStyle) {
        super(rows, cols, position, size, gridStyle);
        this.gameState = game;
    }

    public ConnectFourBoard(IGame game, Vector3 position, int size, GridStyle gridStyle) {
        this(game, DEFAULT_ROWS, DEFAULT_COLS, position, size, gridStyle);
    }

    @Override
    protected void onTileClicked(int x, int y) {

    }

    private static final Color HOLE = new Color(100, 170, 230);

    @Override
    public void draw(Graphics g) {
        super.draw(g);   // grid + discs + disc in hand

        int holeSize = size - 12;   // same size as a disc
        g.setColor(HOLE);
        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                if (getPiece(x, y) == null) {
                    g.fillOval(position.intx() + x * size + 6,
                            position.inty() + y * size + 6,
                            holeSize, holeSize);
                }
            }
        }
    }
}
