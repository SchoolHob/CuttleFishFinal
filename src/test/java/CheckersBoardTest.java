
import Styles.GridStyle;
import Styles.Style;
import apps.checkers.CheckersBoard;
import apps.checkers.CheckersPiece;
import game.Player;
import game.TurnBasedGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vector.Vector2;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.*;

class CheckersBoardTest {
    private TurnBasedGame game;
    private CheckersBoard board;

    @BeforeEach
    void setUp() {
        Player p1 = new Player("P1", Style.builder().fill(Color.RED).outline(Color.BLACK).build());
        Player p2 = new Player("P2", Style.builder().fill(Color.BLACK).outline(Color.WHITE).build());
        game = new TurnBasedGame(p1, p2) {};   // "{}" = empty anonymous subclass, since TurnBasedGame is abstract

        board = new CheckersBoard(game, Vector2.at(0, 0), 35, GridStyle.builder().build());
    }

    // helpers

    private CheckersPiece p1(int x, int y) {
        CheckersPiece piece = new CheckersPiece(game.getPlayer1(), true);
        board.placePiece(piece, x, y);
        return piece;
    }

    private CheckersPiece p2(int x, int y) {
        CheckersPiece piece = new CheckersPiece(game.getPlayer2(), false);
        board.placePiece(piece, x, y);
        return piece;
    }

    // Two clicks: pick up from one square, drop on another.
    private void move(int fromX, int fromY, int toX, int toY) {
        board.selectSquare(fromX, fromY);
        board.selectSquare(toX, toY);
    }

    // step tests

    @Test
    void canStepDiagonallyForward() {
        CheckersPiece piece = p1(2, 5);
        p2(7, 0); // so player 2 still has a move and the game doesn't end

        move(2, 5, 3, 4);

        assertSame(piece, board.getPiece(3, 4), "piece should have moved");
        assertNull(board.getPiece(2, 5), "old square should be empty");
        assertSame(game.getPlayer2(), game.getCurrentPlayer(), "turn should pass");
    }

    @Test
    void playerTwoStepsDownward() {
        p1(0, 7);
        CheckersPiece piece = p2(4, 2);
        board.selectSquare(0, 7);  // P1 makes any legal move first...
        board.selectSquare(1, 6);

        move(4, 2, 5, 3);           // ...then P2 steps DOWN

        assertSame(piece, board.getPiece(5, 3));
    }

    @Test
    void cannotStepBackward() {
        p1(2, 5);
        p2(7, 0);

        move(2, 5, 3, 6);

        assertNull(board.getPiece(3, 6));
        assertSame(game.getPlayer1(), game.getCurrentPlayer(), "illegal move should not end the turn");
    }

    @Test
    void cannotStepStraightUp() {
        p1(2, 5);
        p2(7, 0);

        move(2, 5, 2, 4);

        assertNull(board.getPiece(2, 4));
    }

    @Test
    void cannotStepOntoAnotherPiece() {
        p1(2, 5);
        CheckersPiece blocker = p1(3, 4);
        p2(7, 0);

        move(2, 5, 3, 4);

        assertSame(blocker, board.getPiece(3, 4), "the blocker should still be there");
    }

    @Test
    void cannotPickUpOpponentsPiece() {
        p1(2, 5);
        CheckersPiece enemy = p2(5, 2);

        move(5, 2, 4, 3); // player 1 tries to move player 2's piece

        assertSame(enemy, board.getPiece(5, 2), "enemy piece should not have moved");
        assertNull(board.getPiece(4, 3));
    }

    @Test
    void clickingTheSameSquareTwicePutsThePieceBack() {
        CheckersPiece piece = p1(2, 5);
        p2(7, 0);

        move(2, 5, 2, 5);

        assertSame(piece, board.getPiece(2, 5));
        assertSame(game.getPlayer1(), game.getCurrentPlayer(), "cancelling should not use up the turn");
    }

    //  jump tests

    @Test
    void jumpRemovesTheJumpedPiece() {
        CheckersPiece jumper = p1(2, 5);
        p2(3, 4);   // the victim
        p2(7, 0);   // keeps player 2 alive

        move(2, 5, 4, 3);

        assertSame(jumper, board.getPiece(4, 3));
        assertNull(board.getPiece(3, 4), "jumped piece should be captured");
        assertEquals(1, game.getPlayer1().getPoints(), "capture should give a point");
    }

    @Test
    void cannotJumpYourOwnPiece() {
        p1(2, 5);
        p1(3, 4);
        p2(7, 0);

        move(2, 5, 4, 3);

        assertNull(board.getPiece(4, 3));
        assertNotNull(board.getPiece(3, 4));
    }

    @Test
    void cannotJumpOverAnEmptySquare() {
        p1(2, 5);
        p2(7, 0);

        move(2, 5, 4, 3);

        assertNull(board.getPiece(4, 3));
    }

    @Test
    void cannotJumpOffTheBoard() {
        // P1 on the left edge with an enemy diagonally up-left would need to land at x = -1
        p1(1, 5);
        p2(0, 4);
        p2(7, 0);

        // The only "jump" is off the board, so a normal step must still be allowed
        move(1, 5, 2, 4);

        assertNotNull(board.getPiece(2, 4), "a jump off the board must not count as an available capture");
    }

    @Test
    void forcedCaptureStopsOtherPiecesFromMoving() {
        p1(2, 5);           // this piece CAN jump...
        p2(3, 4);           // ...over this one
        p1(6, 5);           // this piece can only step
        p2(7, 0);

        move(6, 5, 7, 4);   // try to step with the other piece

        assertNull(board.getPiece(7, 4), "a capture is available, so a plain step is not allowed");
        assertNotNull(board.getPiece(6, 5));
    }

    @Test
    void forcedCaptureStopsTheJumperFromStepping() {
        p1(2, 5);
        p2(3, 4);
        p2(7, 0);

        move(2, 5, 1, 4);   // step instead of jumping

        assertNull(board.getPiece(1, 4));
    }

    // ================================================================== kings

    @Test
    void reachingTheFarRowCrownsThePiece() {
        CheckersPiece piece = p1(1, 1);
        p2(7, 2);

        move(1, 1, 2, 0);   // row 0 is player 1's far row

        assertTrue(piece.isKing());
    }

    @Test
    void piecesStartAsNormalPieces() {
        assertFalse(p1(2, 5).isKing());
    }

    @Test
    void kingCanMoveBackward() {
        CheckersPiece king = p1(3, 3);
        king.crownPiece();
        p2(7, 0);

        move(3, 3, 4, 4);   // backwards for player 1

        assertSame(king, board.getPiece(4, 4));
    }

    // ================================================================== winning

    @Test
    void capturingTheLastPieceWinsTheGame() {
        p1(2, 5);
        p2(3, 4);           // player 2's ONLY piece

        move(2, 5, 4, 3);

        assertTrue(board.isGameOver());
        assertSame(game.getPlayer1(), board.getWinner());
    }

    @Test
    void blockedOpponentLosesEvenWithPiecesLeft() {
        // Player 2's piece is in the bottom-left corner and can only move down: off the board.
        p2(0, 7);
        p1(5, 5);

        move(5, 5, 4, 4);   // any legal move, then it's player 2's turn with no moves

        assertSame(game.getPlayer1(), board.getWinner());
    }

    @Test
    void gameIsNotOverWhileBothPlayersCanMove() {
        p1(2, 5);
        p2(7, 0);

        move(2, 5, 3, 4);

        assertFalse(board.isGameOver());
        assertNull(board.getWinner());
    }
}
