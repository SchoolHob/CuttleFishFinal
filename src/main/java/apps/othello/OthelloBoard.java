package apps.othello;

import Styles.GridStyle;
import Styles.Style;
import game.GridBoard;
import game.IGame;
import game.OwnedPiece;
import game.Player;
import primitive.StyledRectangle;
import primitive.Text;
import vector.IntVector2;
import vector.Vector2;
import primitive.Rectangle;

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

    private static final int PASS_BUTTON_WIDTH = 60;
    private static final int PASS_BUTTON_HEIGHT = 30;
    private static final Style BUTTON_STYLE = Style.builder()
            .fill(new Color(51, 51, 79))
            .outline(new Color(139, 144, 203))
            .build();

    private IGame gameState;
    private Vector2 fullBoardPosition;
    private int borderSize;
    private List<OthelloPiece> p1PieceReserve, p2PieceReserve;
    private Rectangle passButton;
    private Text passButtonText;
    private Vector2 passButtonPosition;

    int[][] directions = {
            { 1,  0},
            { 0,  1},
            {-1,  0},
            { 0, -1},
            { 1,  1},
            {-1,  1},
            { 1, -1},
            {-1, -1}
    };

    public OthelloBoard(IGame game, int peiceCount, Vector2 position, int cellSize, GridStyle gridStyle) {
        this.gameState = game;
        int margin = (int)(cellSize * (1.0 + BORDER_MARGIN));
        super(position.add(Vector2.at(margin, margin + cellSize)), cellSize, gridStyle);

        this.borderSize = margin;
        this.fullBoardPosition = position;

        fillPlayerPieceReserve(peiceCount);

        passButtonPosition = position.add(Vector2.at(getBoardSize().x + 20, getBoardSize().y / 2 + PASS_BUTTON_HEIGHT/2));
        passButton = new Rectangle(passButtonPosition.toVector3(), PASS_BUTTON_WIDTH, PASS_BUTTON_HEIGHT).getStyledRectangle(BUTTON_STYLE);
        ((StyledRectangle)passButton).setRoundness(PIECE_RESERVE_ROUNDNESS);
        passButtonText = new Text("Pass", passButtonPosition.add(Vector2.at(PASS_BUTTON_WIDTH/2 - 13 , PASS_BUTTON_HEIGHT/2 + 5)), 16, BUTTON_STYLE.getOutline());
    }

    @Override
    public Vector2 getBoardSize() {
        return super.getBoardSize().add(Vector2.at(borderSize, borderSize).scale(2));
    }

    @Override
    protected void onTileClicked(int x, int y) {
        selectSquare(x, y);
    }

    public boolean selectSquare(int x, int y){
        logger.log(Level.INFO, "onTileClicked(" + x + "," + y + ")");

        if (getPieceInHand() == null) {
            addCurrentPlayerPiecetoHand();
        }

        if (getPiece(x, y) != null) {
            gameState.updateGameMessage("place a piece on an empty square on the board");
            return false;
        }
        gameState.updateGameMessage("");

        // MAKE MOVE

        // check for valid move then
        // List of pieces to flip: wonMaterial

        ArrayList<OthelloPiece> wonMaterial = checkMove(x, y);

        if (wonMaterial.isEmpty()) {
            gameState.updateGameMessage("invalid placement, you must sandwich at least one piece of the opposite color");
            return false;
        }
        for (OthelloPiece wonPiece : wonMaterial) {
            wonPiece.flip();
        }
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
        return true;
    }

    // Assumes current player is placing the piece
    private ArrayList<OthelloPiece> checkMove(int x, int y) {
        ArrayList<OthelloPiece> wonMaterial = new ArrayList<>();
        List<OthelloPiece> potentialMaterial = new ArrayList<>();
        int mX;
        int mY;
        for (int d = 0; d < 8; d++) {
            mX = directions[d][0];
            mY = directions[d][1];
            potentialMaterial.clear();

            int cx = x + mX;
            int cy = y + mY;
            while (isOnBoard(cx, cy)) {
                OthelloPiece nextPiece = (OthelloPiece) getPiece(cx, cy);
                if (nextPiece == null) {
                    break;                                   // gap: nothing sandwiched this way
                }
                if (nextPiece.getOwner() != gameState.getCurrentPlayer()) {
                    potentialMaterial.add(nextPiece);         // opponent piece: might be sandwiched
                } else {
                    wonMaterial.addAll(potentialMaterial);    // own piece closes the line: keep them
                    break;
                }

                cx += mX;
                cy += mY;
            }
        }

        // If wonMaterial is empty, the move is invalid and we the empty list
        return wonMaterial;
    }

    public void fillPlayerPieceReserve(int count) {
        p1PieceReserve = new ArrayList<>();
        p2PieceReserve = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            addPieceToReserve(OthelloPiece.getNewBlack());
            addPieceToReserve(OthelloPiece.getNewWhite());
        }
    }

    private void addPieceToReserve(OwnedPiece piece) {
        double spacing = OthelloPiece.getThickness() + 2;
        double offset = spacing * 3;

        if (piece.getOwner() == gameState.getPlayer1()) {
            p1PieceReserve.add((OthelloPiece) piece
                    .setDrawPosition(p1ReservePosition().toDecimal().add(
                            Vector2.at(super.getBoardSize().x - p1PieceReserve.size() * spacing - offset, 2))));
        } else if (piece.getOwner() == gameState.getPlayer2()) {
            p2PieceReserve.add((OthelloPiece) piece
                    .setDrawPosition(p2ReservePosition().toDecimal().add(
                            Vector2.at(p2PieceReserve.size() * spacing + offset, 2))));
        }
    }
    
    public void addCurrentPlayerPiecetoHand() {
        if (gameState.getCurrentPlayer() == gameState.getPlayer1()) {
            setPieceInHand(p1PieceReserve.removeLast());
        } else if (gameState.getCurrentPlayer() == gameState.getPlayer2()) {
            setPieceInHand(p2PieceReserve.removeLast());
        } else {
            logger.log(Level.WARNING, "Neither player1 or player2 is currentPlayer");
        }
    }


    public void passTurn() {
        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                if (getPiece(x, y) == null) {
                    if (!checkMove(x, y).isEmpty()) { // IF there IS a valid move
                        gameState.updateGameMessage("cannot pass turn while there is a valid move available");
                        return;
                    }
                }
            }
        }
        if (getPieceInHand() != null) {
            addPieceToReserve(getPieceInHand());
            setPieceInHand(null);
        }
        gameState.updateGameMessage(gameState.getCurrentPlayer().getName() + " turn passed");
        gameState.nextTurn();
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

        passButton.draw(g);
        passButtonText.draw(g);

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
        if (passButton.contains(mouseX, mouseY)) {
            passTurn();
            return;
        }
        if (getPieceInHand() == null) {
            addCurrentPlayerPiecetoHand();
            return;
        }
        super.onClick(mouseX, mouseY);
    }

    private boolean isOnBoard(int x, int y) {
        return x >= 0 && x < cols && y >= 0 && y < rows;
    }
}
