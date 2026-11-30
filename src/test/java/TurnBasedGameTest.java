
import Styles.Style;
import game.Player;
import game.TurnBasedGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.*;

class TurnBasedGameTest {
    private Player p1, p2;
    private TurnBasedGame game;

    @BeforeEach
    void setUp() {
        p1 = new Player("P1", Style.builder().fill(Color.RED).outline(Color.BLACK).build());
        p2 = new Player("P2", Style.builder().fill(Color.YELLOW).outline(Color.BLACK).build());

        // TurnBasedGame is abstract, so "{}" makes an empty anonymous subclass of it
        game = new TurnBasedGame(p1, p2) {};
    }

    @Test
    void returnsThePlayersItWasGiven() {
        assertSame(p1, game.getPlayer1());
        assertSame(p2, game.getPlayer2());
    }

    @Test
    void playerOneGoesFirst() {
        assertSame(p1, game.getCurrentPlayer());
        assertTrue(p1.isPlayersTurn());
        assertFalse(p2.isPlayersTurn());
    }

    @Test
    void nextTurnSwitchesToPlayerTwo() {
        game.nextTurn();

        assertSame(p2, game.getCurrentPlayer());
        assertFalse(p1.isPlayersTurn());
        assertTrue(p2.isPlayersTurn());
    }

    @Test
    void nextTurnTwiceComesBackToPlayerOne() {
        game.nextTurn();
        game.nextTurn();

        assertSame(p1, game.getCurrentPlayer());
        assertTrue(p1.isPlayersTurn());
        assertFalse(p2.isPlayersTurn());
    }

    @Test
    void turnsKeepAlternating() {
        for (int i = 0; i < 10; i++) {
            Player expected = (i % 2 == 0) ? p1 : p2;
            assertSame(expected, game.getCurrentPlayer(), "wrong player on turn " + i);
            game.nextTurn();
        }
    }
}

