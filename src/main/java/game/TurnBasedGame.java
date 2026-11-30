package game;

import Styles.Style;
import vector.Vector3;

import java.awt.*;

public abstract class TurnBasedGame implements IGame {
    private Player player1, player2;
    private boolean isPlayerOneTurn;
    public TurnBasedGame(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;

        player1.setIconPosition(Vector3.at(15, 15));
        player2.setIconPosition(Vector3.at(15, 45));
        player1.setIconSize(20);
        player2.setIconSize(20);

        isPlayerOneTurn = true;
        player1.startTurn();
        player1.setFocus(isPlayerOneTurn);
        player2.setFocus(!isPlayerOneTurn);
    }

    protected void addPlayersToPanel(GamePanel gamePanel) {
        gamePanel.include(player1, player2);
    }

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
    @Override
    public void updateGameMessage(String message) {
        System.out.println("In-Game Message: " + message);
    }
}
