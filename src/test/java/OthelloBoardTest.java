import Styles.GridStyle;
import apps.othello.OthelloBoard;
import apps.othello.OthelloPiece;
import game.Player;
import game.TurnBasedGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vector.Vector2;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.*;


class OthelloBoardTest {
    private Player black, white;
    private TurnBasedGame game;
    private OthelloBoard board;
    private String lastMessage;   // the most recent updateGameMessage(...) text

    @BeforeEach
    void setUp() {
        black = new Player("Black", OthelloPiece.BLACK_PIECE_STYLE);
        white = new Player("White", OthelloPiece.WHITE_PIECE_STYLE);

        // An empty anonymous subclass, except we record messages so tests can check them
        game = new TurnBasedGame(black, white) {
            @Override
            public void updateGameMessage(String message) {
                lastMessage = message;
            }
        };

        // OthelloPiece remembers the players in STATIC fields, so every test must reset them,
        // otherwise new pieces would belong to the previous test's players.
        OthelloPiece.setPlayerBlack(black);
        OthelloPiece.setPlayerWhite(white);

        // Starts EMPTY. Tests call startStandardGame() or place exactly the pieces they need.
        board = new OthelloBoard(game, 30, Vector2.at(0, 0), 35, GridStyle.builder()
                .fill(Color.GREEN)
                .outline(Color.BLACK)
                .build());
    }

    // ================================================================== helpers

    private void b(int x, int y) { board.placePiece(OthelloPiece.getNewBlack(), x, y); }
    private void w(int x, int y) { board.placePiece(OthelloPiece.getNewWhite(), x, y); }

    // The normal opening: white on (3,3) and (4,4), black on (3,4) and (4,3).
    private void startStandardGame() {
        w(3, 3); w(4, 4);
        b(3, 4); b(4, 3);
    }

    private void assertBlack(int x, int y) {
        OthelloPiece p = (OthelloPiece) board.getPiece(x, y);
        assertNotNull(p, "expected a black piece at " + x + "," + y);
        assertFalse(p.isWhite(), "piece at " + x + "," + y + " should be black");
        assertSame(black, p.getOwner(), "piece at " + x + "," + y + " should be owned by Black");
    }

    private void assertWhite(int x, int y) {
        OthelloPiece p = (OthelloPiece) board.getPiece(x, y);
        assertNotNull(p, "expected a white piece at " + x + "," + y);
        assertTrue(p.isWhite(), "piece at " + x + "," + y + " should be white");
        assertSame(white, p.getOwner(), "piece at " + x + "," + y + " should be owned by White");
    }

    //  Allow for valid move tests

    @Test
    void validMovePlacesThePieceAndFlips() {
        startStandardGame();

        assertTrue(board.selectSquare(2, 3));   // sandwiches (3,3) between (2,3) and (4,3)

        assertBlack(2, 3);
        assertBlack(3, 3);
        assertSame(white, game.getCurrentPlayer(), "turn should pass");
    }

    @Test
    void whiteCanMoveAfterBlack() {
        startStandardGame();
        board.selectSquare(2, 3);               // Black: flips (3,3)

        assertTrue(board.selectSquare(2, 2));   // White: sandwiches (3,3) with (4,4)

        assertWhite(2, 2);
        assertWhite(3, 3);
        assertSame(black, game.getCurrentPlayer());
    }

    @Test
    void flipsAWholeLine() {
        b(1, 3);
        w(2, 3); w(3, 3); w(4, 3);

        assertTrue(board.selectSquare(5, 3));

        assertBlack(2, 3);
        assertBlack(3, 3);
        assertBlack(4, 3);
    }

    @Test
    void flipsInMoreThanOneDirection() {
        b(2, 4); w(3, 4);   // closed to the left of (4,4)
        b(4, 2); w(4, 3);   // closed above (4,4)

        assertTrue(board.selectSquare(4, 4));

        assertBlack(3, 4);
        assertBlack(4, 3);
    }

    @Test
    void flipsDiagonally() {
        b(2, 2); w(3, 3);

        assertTrue(board.selectSquare(4, 4));

        assertBlack(3, 3);
    }

    @Test
    void onlyFlipsDirectionsThatAreClosedOff() {
        b(2, 4); w(3, 4);   // closed: should flip
        w(4, 3);            // nothing above it to close the line: should NOT flip

        assertTrue(board.selectSquare(4, 4));

        assertBlack(3, 4);
        assertWhite(4, 3);
    }

    //  No invalid moves allowed tests

    @Test
    void moveThatFlipsNothingIsRejected() {
        startStandardGame();

        assertFalse(board.selectSquare(2, 2));

        assertNull(board.getPiece(2, 2), "no piece should be placed");
        assertSame(black, game.getCurrentPlayer(), "an invalid move should not end the turn");
        assertNotNull(lastMessage);
        assertTrue(lastMessage.contains("invalid"), "player should be told why");
    }

    @Test
    void cannotPlaceOnAnOccupiedSquare() {
        startStandardGame();

        assertFalse(board.selectSquare(3, 3));

        assertWhite(3, 3);
    }

    @Test
    void lineWithAGapDoesNotFlip() {
        b(1, 3); w(3, 3);   // (2,3) is empty, so (3,3) is not sandwiched

        assertFalse(board.selectSquare(4, 3));

        assertWhite(3, 3);
    }

    @Test
    void lineWithNoClosingPieceDoesNotFlip() {
        w(3, 3); w(4, 3);

        assertFalse(board.selectSquare(5, 3));

        assertWhite(3, 3);
        assertWhite(4, 3);
    }

    // ================================================================== edges

    @Test
    void moveOnTheEdgeDoesNotCrash() {
        startStandardGame();

        assertDoesNotThrow(() -> board.selectSquare(0, 0));
        assertNull(board.getPiece(0, 0));
    }

    @Test
    void validMoveOnTheEdge() {
        b(0, 2); w(0, 3);

        assertTrue(board.selectSquare(0, 4));   // straight down the left edge

        assertBlack(0, 3);
    }

    // Passing player's turn due to lack of moves tests

    @Test
    void cannotPassWhenAMoveIsAvailable() {
        startStandardGame();

        board.passTurn();

        assertSame(black, game.getCurrentPlayer(), "Black has moves, so passing should be refused");
    }

    @Test
    void canPassWhenNoMoveIsAvailable() {
        w(3, 3);   // only White on the board: Black can't sandwich anything

        board.passTurn();

        assertSame(white, game.getCurrentPlayer());
    }
}
