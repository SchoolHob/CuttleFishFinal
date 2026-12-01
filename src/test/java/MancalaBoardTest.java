import Styles.GridStyle;
import Styles.Style;
import apps.mancala.MancalaBoard;
import game.Piece;
import game.Player;
import game.TurnBasedGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vector.Vector2;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.*;

class MancalaBoardTest {
    private static final int P1_STORE = MancalaBoard.P1_STORE_INDEX; // 6
    private static final int P2_STORE = MancalaBoard.P2_STORE_INDEX; // 13
    private static final Style MARBLE_STYLE = Style.builder().fill(Color.GRAY).outline(Color.DARK_GRAY).build();

    private TurnBasedGame game;
    private MancalaBoard board;

    @BeforeEach
    void setUp() {
        // The board reads each player's outline colour for the stores, so give them one
        Player p1 = new Player("P1", Style.builder().fill(Color.GREEN).outline(Color.WHITE).build());
        Player p2 = new Player("P2", Style.builder().fill(Color.MAGENTA).outline(Color.WHITE).build());
        game = new TurnBasedGame(p1, p2) {};   // "{}" = empty anonymous subclass, since TurnBasedGame is abstract

        // Starts EMPTY. Tests either call startStandardGame() or place exactly the marbles they need.
        board = new MancalaBoard(game, Vector2.at(0, 0), 60, GridStyle.builder()
                .fill(Color.BLACK)
                .secondaryFill(Color.BLACK)
                .outline(Color.BLACK)
                .build());
    }

    // ================================================================== helpers

    // Puts n marbles into a pit (or store).
    private void fill(int index, int n) {
        for (int i = 0; i < n; i++) {
            board.placePiece(new Piece(20, MARBLE_STYLE), index);
        }
    }

    // The normal starting position: 4 marbles in every pit, stores empty.
    private void startStandardGame() {
        for (int i = 0; i <= P2_STORE; i++) {
            if (i != P1_STORE && i != P2_STORE) {
                fill(i, 4);
            }
        }
    }

    // plays one full move as a player would
    private void playMove(int pit) {
        int count = board.getMarbleCount(pit);
        boolean isP1 = game.getCurrentPlayer() == game.getPlayer1();
        int opponentsStore = isP1 ? P2_STORE : P1_STORE;

        assertTrue(board.selectPit(pit), "could not pick up pit " + pit);

        int next = pit;
        for (int k = 0; k < count; k++) {
            next = (next + 1) % 14;
            if (next == opponentsStore) {
                next = (next + 1) % 14;
            }
            assertTrue(board.selectPit(next), "dropping marble " + (k + 1) + " into pit " + next + " was refused");
        }
    }

    // game setup tests

    @Test
    void standardStartHasFourInEveryPitAndEmptyStores() {
        startStandardGame();

        for (int i = 0; i <= P2_STORE; i++) {
            int expected = (i == P1_STORE || i == P2_STORE) ? 0 : 4;
            assertEquals(expected, board.getMarbleCount(i), "pit " + i);
        }
        assertEquals(0, board.getP1StoreCount());
        assertEquals(0, board.getP2StoreCount());
    }

    @Test
    void placingIntoAStoreGivesThatPlayerAPoint() {
        fill(P1_STORE, 2);
        fill(P2_STORE, 3);

        assertEquals(2, game.getPlayer1().getPoints());
        assertEquals(3, game.getPlayer2().getPoints());
    }

    // Pickup marble tests

    @Test
    void pickingUpEmptiesThePit() {
        startStandardGame();

        assertTrue(board.selectPit(2));

        assertEquals(0, board.getMarbleCount(2));
    }

    @Test
    void cannotPickUpFromOpponentsSide() {
        startStandardGame();

        assertFalse(board.selectPit(8));
        assertEquals(4, board.getMarbleCount(8));
    }

    @Test
    void cannotPickUpFromAStore() {
        startStandardGame();

        assertFalse(board.selectPit(P1_STORE));
    }

    // tests for playing a turn

    @Test
    void mustAddOneMarbleToEachFollowingPit() {
        startStandardGame();

        playMove(0);   // 4 marbles -> pits 1, 2, 3, 4

        assertEquals(0, board.getMarbleCount(0));
        for (int i = 1; i <= 4; i++) {
            assertEquals(5, board.getMarbleCount(i), "pit " + i);
        }
        assertEquals(4, board.getMarbleCount(5), "pit 5 should be untouched");
    }

    @Test
    void mustDropInOrder() {
        startStandardGame();
        board.selectPit(0);

        assertFalse(board.selectPit(3), "skipping ahead should be refused");
        assertEquals(4, board.getMarbleCount(3));
    }

    @Test
    void turnPassesAfterANormalMove() {
        startStandardGame();

        playMove(0);

        assertSame(game.getPlayer2(), game.getCurrentPlayer());
    }

    @Test
    void playerTwoPlaysAlongTheirSide() {
        startStandardGame();

        playMove(0);

        playMove(7);

        assertEquals(0, board.getMarbleCount(7));
        for (int i = 8; i <= 11; i++) {
            assertEquals(5, board.getMarbleCount(i), "pit " + i);
        }
    }

    @Test
    void placingSkipsTheOpponentsStore() {
        fill(5, 9);   // 9 marbles from pit 5: 6(store), 7, 8, 9, 10, 11, 12, [skip 13], 0, 1
        fill(1, 1);   // so the last marble doesn't land in an empty pit (that would be a capture)

        playMove(5);

        assertEquals(0, board.getMarbleCount(P2_STORE), "P1 must never drop into P2's store");
        assertEquals(1, board.getMarbleCount(P1_STORE));
        assertEquals(1, board.getMarbleCount(0));
        assertEquals(2, board.getMarbleCount(1));
    }

    // Cancelling move

    @Test
    void clickingTheSamePitAgainCancelsThePickup() {
        startStandardGame();
        board.selectPit(2);

        assertTrue(board.selectPit(2));

        assertEquals(4, board.getMarbleCount(2), "marbles should go back");
        assertSame(game.getPlayer1(), game.getCurrentPlayer(), "cancelling should not use up the turn");
        assertTrue(board.selectPit(0), "should be able to pick a different pit afterwards");
    }

    //  Landing in mancala test

    @Test
    void lastMarbleInOwnStoreGivesAnExtraTurn() {
        startStandardGame();

        playMove(2);   // 4 marbles -> pits 3, 4, 5, then the store

        assertEquals(1, board.getP1StoreCount());
        assertEquals(1, game.getPlayer1().getPoints());
        assertSame(game.getPlayer1(), game.getCurrentPlayer(), "P1 should go again");
    }

    @Test
    void playerTwoGetsAnExtraTurnToo() {
        startStandardGame();
        playMove(0);

        playMove(9);

        assertEquals(1, board.getP2StoreCount());
        assertSame(game.getPlayer2(), game.getCurrentPlayer());
    }

    // Landing in empty pit captures

    @Test
    void landingInOwnEmptyPitCapturesTheOppositePit() {
        fill(0, 1);
        fill(11, 3);

        playMove(0);

        assertEquals(0, board.getMarbleCount(11), "opposite pit should be emptied");
        assertEquals(0, board.getMarbleCount(1), "the capturing marble goes to the store too");
        assertEquals(4, board.getP1StoreCount(), "3 captured + 1 capturing marble");
        assertSame(game.getPlayer2(), game.getCurrentPlayer(), "turn should pass after a capture");
    }

    @Test
    void noCaptureWhenTheOppositePitIsEmpty() {
        fill(0, 1);    // lands in empty pit 1, but pit 11 is empty too

        playMove(0);

        assertEquals(1, board.getMarbleCount(1), "marble should just stay in pit 1");
        assertEquals(0, board.getP1StoreCount());
    }

    @Test
    void noCaptureWhenLandingOnTheOpponentsSide() {
        fill(4, 3);    // 3 marbles -> pit 5, the store, then pit 7 (empty, but it's P2's side)

        playMove(4);

        assertEquals(1, board.getMarbleCount(7), "no capture on the opponent's side");
        assertEquals(1, board.getP1StoreCount(), "only the one marble sown into the store");
    }
}
