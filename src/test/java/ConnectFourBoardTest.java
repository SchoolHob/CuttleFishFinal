
import Styles.GridStyle;
import Styles.Style;
import apps.connectfour.ConnectFourBoard;
import game.Player;
import game.TurnBasedGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vector.Vector2;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.*;


class ConnectFourBoardTest {
    private TurnBasedGame game;
    private ConnectFourBoard board;

    @BeforeEach
    void setUp() {
        Player p1 = new Player("P1", Style.builder().fill(Color.YELLOW).outline(Color.BLACK).build());
        Player p2 = new Player("P2", Style.builder().fill(Color.RED).outline(Color.BLACK).build());
        game = new TurnBasedGame(p1, p2) {};   // "{}" = empty anonymous subclass, since TurnBasedGame is abstract

        board = new ConnectFourBoard(game, Vector2.at(0, 0), 60, GridStyle.builder().build());
    }


    private void drop(int column) {
        board.dropPiece(column);
    }

    // Drops in each column in order. Turns alternate: P1, P2, P1, P2...
    private void dropAll(int... columns) {
        for (int c : columns) {
            drop(c);
        }
    }

    // Dropping tests

    @Test
    void discFallsToBottomRow() {
        drop(3);

        assertNotNull(board.getPiece(3, 5), "disc should land on the bottom row");
        assertNull(board.getPiece(3, 4), "nothing should be above it");
        assertSame(game.getPlayer1(), board.getPiece(3, 5).getOwner());
    }

    @Test
    void discsStackInTheSameColumn() {
        dropAll(3, 3);

        assertSame(game.getPlayer1(), board.getPiece(3, 5).getOwner());
        assertSame(game.getPlayer2(), board.getPiece(3, 4).getOwner());
    }

    @Test
    void turnsAlternate() {
        assertSame(game.getPlayer1(), game.getCurrentPlayer());
        drop(0);
        assertSame(game.getPlayer2(), game.getCurrentPlayer());
        drop(0);
        assertSame(game.getPlayer1(), game.getCurrentPlayer());
    }

    @Test
    void fullColumnIsIgnored() {
        dropAll(0, 0, 0, 0, 0, 0); // column 0 is now full, and it's P1's turn again

        drop(0);

        assertSame(game.getPlayer1(), game.getCurrentPlayer(), "turn should not pass on a full column");
        assertFalse(board.isGameOver());
    }

    // Winning tests

    @Test
    void horizontalWin() {
        // P1: bottom row, columns 0-3. P2 stacks on top of P1's first three.
        dropAll(0, 0, 1, 1, 2, 2, 3);

        assertTrue(board.isGameOver());
        assertSame(game.getPlayer1(), board.getWinner());
    }

    @Test
    void verticalWin() {
        dropAll(0, 1, 0, 1, 0, 1, 0);

        assertSame(game.getPlayer1(), board.getWinner());
    }

    @Test
    void diagonalWinRisingRight() {
        // P1 ends at (0,5), (1,4), (2,3), (3,2)  →  shape: /
        dropAll(0, 1, 1, 2, 2, 3, 2, 3, 3, 6, 3);

        assertSame(game.getPlayer1(), board.getWinner());
    }

    @Test
    void diagonalWinFallingRight() {
        // Mirror image of the test above  →  shape: \
        dropAll(6, 5, 5, 4, 4, 3, 4, 3, 3, 0, 3);

        assertSame(game.getPlayer1(), board.getWinner());
    }

    @Test
    void playerTwoCanWin() {
        // P1 wastes moves in columns 0, 0, 1, while P2 builds a vertical line in column 6
        dropAll(0, 6, 0, 6, 1, 6, 2, 6);

        assertSame(game.getPlayer2(), board.getWinner());
    }

    @Test
    void winWhenLastDiscFillsTheMiddle() {
        // P1: columns 0, 1, 3, then 2 fills the gap
        dropAll(0, 0, 1, 1, 3, 3, 2);

        assertSame(game.getPlayer1(), board.getWinner());
    }

    @Test
    void threeInARowIsNotAWin() {
        dropAll(0, 0, 1, 1, 2);

        assertFalse(board.isGameOver());
        assertNull(board.getWinner());
    }

    @Test
    void lineWithAGapIsNotAWin() {
        // P1 has columns 0, 1 and 3 on the bottom row, with column 2 empty
        dropAll(0, 6, 1, 6, 3);

        assertFalse(board.isGameOver());
    }

    @Test
    void mixedColoursInARowAreNotAWin() {
        // Bottom row ends up P1, P2, P1, P2 - four discs in a row, but not one player's
        dropAll(0, 1, 2, 3);

        assertFalse(board.isGameOver());
    }

    @Test
    void clicksAreIgnoredAfterAWin() {
        dropAll(0, 1, 0, 1, 0, 1, 0); // P1 wins

        drop(5);

        assertNull(board.getPiece(5, 5), "no disc should be placed after the game ends");
    }

    @Test
    void fullBoardWithNoWinnerIsADraw() {
        // Trick: a 2 x 3 board can never hold 4 in a row, so filling it MUST be a draw.
        ConnectFourBoard tiny = new ConnectFourBoard(game, 2, 3, Vector2.at(0, 0), 60, GridStyle.builder().build());

        for (int c : new int[]{0, 0, 1, 1, 2, 2}) {
            tiny.dropPiece(c);
        }

        assertTrue(tiny.isDraw());
        assertTrue(tiny.isGameOver());
        assertNull(tiny.getWinner());
    }
}
