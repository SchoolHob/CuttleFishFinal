package apps.othello;

import Styles.GridStyle;
import game.GridBoard;
import game.IGame;
import game.Player;
import vector.IntVector2;
import vector.Vector2;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OthelloBoard extends GridBoard {
    static Logger logger = Logger.getLogger(OthelloBoard.class.getName());

    private final Color borderColor = new Color (25, 26, 28);
    private static final double BORDER_MARGIN = -0.2;
    private static final int PIECE_RESERVE_ROUNDNESS = 28;

    private IGame gameState;
    private Vector2 fullBoardPosition;
    private int borderSize;
    private List<OthelloPiece> p1PieceReserve, p2PieceReserve;

    OthelloBoard(IGame game, Vector2 position, int cellSize, GridStyle gridStyle) {
        this.gameState = game;
        int margin = (int)(cellSize * (1.0 + BORDER_MARGIN));
        super(position.add(Vector2.at(margin, margin + cellSize)), cellSize, gridStyle);

        this.borderSize = margin;
        this.fullBoardPosition = position;

        fillPlayerPieceReserve();

    }

    @Override
    public Vector2 getBoardSize() {
        return super.getBoardSize().add(Vector2.at(borderSize, borderSize).scale(2));
    }

    @Override
    protected void onTileClicked(int x, int y) {

        if (getPieceInHand() == null) {
            addCurrentPlayerPiecetoHand();
            return;
        }

        if (getPiece(x, y) != null) {
            gameState.updateGameMessage("Place a piece on an empty square on the board.");
            return;
        }
        gameState.updateGameMessage("");

        // MAKE MOVE

        // check for valid move then
        // List of pieces to flip: wonMaterial
        // intvec2 on piece local
        // for each of 8 directions:
        //   check if next piece is opposite color, and add it to potentialMaterial
        //   if next piece is empty, clear wonMaterial and break
        //   if next piece is player color, add local potentialMaterial to wonMaterial
        // check if wonMaterial isEmpty,
        // if not, allow piece to be placed
        placePieceWithHand(x, y);
        // flip wonMaterial
        gameState.nextTurn();
    }

    public void fillPlayerPieceReserve() {
        p1PieceReserve = new ArrayList<>();
        p2PieceReserve = new ArrayList<>();
        for (int i = 0; i <= 32; i++) {
            double spacing = OthelloPiece.getThickness() + 2;
            double offset = spacing * 3;
            p1PieceReserve.add((OthelloPiece) new OthelloPiece(gameState.getPlayer1())
                    .setDrawPosition(p1ReservePosition().toDecimal().add(Vector2.at(super.getBoardSize().x - (i * spacing) - offset, 2))));
            p2PieceReserve.add((OthelloPiece) new OthelloPiece(gameState.getPlayer2())
                    .setDrawPosition(p2ReservePosition().toDecimal().add(Vector2.at(i * spacing + offset, 2))));
        }
    }
    
    public void addCurrentPlayerPiecetoHand() {
        if (gameState.getCurrentPlayer() == gameState.getPlayer1()) {
            setPieceInHand(p1PieceReserve.removeLast());
        } else if (gameState.getCurrentPlayer() == gameState.getPlayer2()) {
            setPieceInHand(p2PieceReserve.removeLast());
        } else {
            logger.log(Level.WARNING, "Niether player1 or player2 is currentPlayer");
        }
    }


    @Override
    public void draw(Graphics g) {
        //Board Backgorund
        g.setColor(borderColor);
        g.fillRoundRect(fullBoardPosition.intX(), fullBoardPosition.intY(), getBoardSize().intX(), getBoardSize().intY() + super.getCellSize()* 2, borderSize, borderSize);

        // Piece Reserves
        g.setColor(borderColor.brighter());
        g.fillRoundRect(p1ReservePosition().x,
                p1ReservePosition().y,
                super.getBoardSize().intX(),
                super.getCellSize(),
                PIECE_RESERVE_ROUNDNESS, PIECE_RESERVE_ROUNDNESS);
        g.fillRoundRect(p2ReservePosition().x,
                p2ReservePosition().y,
                super.getBoardSize().intX(),
                super.getCellSize(),
                PIECE_RESERVE_ROUNDNESS, PIECE_RESERVE_ROUNDNESS);
        //Reserved Pieces
        for (OthelloPiece p : p1PieceReserve) {
            p.drawSideways(g);
        }
        for (OthelloPiece p : p2PieceReserve) {
            p.drawSideways(g);
        }
        //Brightness reducer for Piece reserves
        Color color = borderColor.brighter();
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(),
                80));
        g.fillRoundRect(p1ReservePosition().x, p1ReservePosition().y, super.getBoardSize().intX(), super.getCellSize(), PIECE_RESERVE_ROUNDNESS, PIECE_RESERVE_ROUNDNESS);
        g.fillRoundRect(p2ReservePosition().x, p2ReservePosition().y, super.getBoardSize().intX(), super.getCellSize(), PIECE_RESERVE_ROUNDNESS, PIECE_RESERVE_ROUNDNESS);


        super.draw(g);
    }

    private IntVector2 p1ReservePosition() {
        return new IntVector2(super.position.intX(), super.position.intY() + super.getBoardSize().intY() + (borderSize/2));
    }
    private IntVector2 p2ReservePosition() {
        return new IntVector2(super.position.intX(),super.position.intY() - super.getCellSize() -(borderSize/2));
    }

    @Override
    public void onClick(float mouseX, float mouseY) {
        if (getPieceInHand() == null) {
            addCurrentPlayerPiecetoHand();
            return;
        }
        super.onClick(mouseX, mouseY);
    }
}
