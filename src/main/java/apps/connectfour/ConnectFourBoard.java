package apps.connectfour;

import Styles.GridStyle;
import game.GridBoard;
import game.IGame;
import game.OwnedPiece;
import game.Player;
import vector.Vector2;

import java.awt.*;

public class ConnectFourBoard extends GridBoard {


    private static final int DEFAULT_ROWS = 6;
    private static final int DEFAULT_COLS = 7;
    private static final int IN_A_ROW_TO_WIN = 4;

    private static final int[][] DIRECTIONS = {
            {1, 0},   // horizontal  —
            {0, 1},   // vertical    |
            {1, 1},   // diagonal    \
            {1, -1}   // diagonal    /
    };

    private IGame gameState;

    private int movesMade = 0;
    private Player winner = null;
    private boolean isDraw = false;


    public ConnectFourBoard(IGame game, int rows, int cols, Vector2 position, int size, GridStyle gridStyle) {
        super(rows, cols, position, size, gridStyle);
        this.gameState = game;
        pieceInHand = makeDisc(gameState.getCurrentPlayer());
    }

    public ConnectFourBoard(IGame game, Vector2 position, int size, GridStyle gridStyle) {
        this(game, DEFAULT_ROWS, DEFAULT_COLS, position, size, gridStyle);
    }

    @Override
    protected void onTileClicked(int x, int y) {
        dropPiece(x);
    }

    public boolean isGameOver() { return winner != null || isDraw; }
    public Player getWinner() { return winner; }
    public boolean isDraw() { return isDraw; }

    private int getLowestOpenRow(int x){
        for (int y = rows - 1; y >= 0; y--) {
            if (getPiece(x, y) == null) {
                return y;
            }
        }

        return -1;
    }

    public void dropPiece(int column){
        if (isGameOver() || !gameState.getCurrentPlayer().canInteract()) {
            return;
        }

        int row = getLowestOpenRow(column);
        if (row == -1) {
            //logger.log(Level.WARNING, "Column " + x + " is full.");
            return;
        }

        Player mover = gameState.getCurrentPlayer();
        placePiece(pieceInHand, column, row);
        pieceInHand = null;
        movesMade++;

        if (isWinningMove(column, row, mover)) {
            winner = mover;
            //logger.log(Level.INFO, mover.getName() + " wins!");
            return;
        }

        if (movesMade == rows * cols) {
            isDraw = true;
            //logger.log(Level.INFO, "It's a draw!");
            return;
        }

        gameState.nextTurn();
        pieceInHand = makeDisc(gameState.getCurrentPlayer());
    }

    private boolean isWinningMove(int x, int y, Player owner) {
        for (int[] d : DIRECTIONS) {
            int dx = d[0], dy = d[1];

            // the new disc + matching discs one way + matching discs the other way
            int count = 1
                    + countInDirection(x, y, dx, dy, owner)
                    + countInDirection(x, y, -dx, -dy, owner);

            if (count >= IN_A_ROW_TO_WIN) {
                return true;
            }
        }
        return false;
    }

    private int countInDirection(int x, int y, int dx, int dy, Player owner) {
        int count = 0;
        int cx = x + dx;
        int cy = y + dy;

        while (isOnBoard(cx, cy) && getPiece(cx, cy) != null && getPiece(cx, cy).getOwner() == owner) {
            count++;
            cx += dx;
            cy += dy;
        }
        return count;
    }

    private OwnedPiece makeDisc(Player owner) {
        // size - 12 matches the 6 px offset GridBoard uses to draw pieces, so discs sit centred in the holes
        return new OwnedPiece(getCellSize() - 12, owner.getStyle(), owner);
    }

    private boolean isOnBoard(int x, int y) {
        return x >= 0 && x < cols && y >= 0 && y < rows;
    }


    private static final Color HOLE = new Color(100, 170, 230);


    //Put holes on connect 4 board
    @Override
    public void draw(Graphics g) {
        super.draw(g);   // grid + discs + disc in hand

        int holeSize = getCellSize() - 12;   // same size as a disc
        g.setColor(HOLE);
        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                if (getPiece(x, y) == null) {
                    Vector2 cell = grid.getCellPosition(x, y);
                    g.fillOval(cell.intX() + 6, cell.intY() + 6, holeSize, holeSize);
                }
            }
        }

        if (pieceInHand != null) {
            pieceInHand.draw(g);   // last thing drawn = on top
        }
    }
}
