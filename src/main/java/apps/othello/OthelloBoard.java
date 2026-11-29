package apps.othello;

import Styles.GridStyle;
import apps.mancala.MancalaBoard;
import game.GridBoard;
import vector.Vector2;

import java.awt.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OthelloBoard extends GridBoard {
    static Logger logger = Logger.getLogger(OthelloBoard.class.getName());

    private final Color borderColor = new Color (25, 26, 28);
    private static final double BORDER_MARGIN = -0.2;
    private static final int PIECE_STOCK_ROUNDNESS = 28;

    private Vector2 fullBoardPosition;
    private int borderSize;

    OthelloBoard(Vector2 position, int cellSize, GridStyle gridStyle) {
        int margin = (int)(cellSize * (1.0 + BORDER_MARGIN));
        super(position.add(Vector2.at(margin, margin + cellSize)), cellSize, gridStyle);

        this.borderSize = margin;
        this.fullBoardPosition = position;
    }

    @Override
    public Vector2 getBoardSize() {
        return super.getBoardSize().add(Vector2.at(borderSize, borderSize).scale(2));
    }

    @Override
    protected void onTileClicked(int x, int y) {
        logger.log(Level.INFO, "onTileClicked(" + x + "," + y + ")");
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(borderColor);
        g.fillRoundRect(fullBoardPosition.intX(), fullBoardPosition.intY(), getBoardSize().intX(), getBoardSize().intY() + super.getCellSize()* 2, borderSize, borderSize);

        g.setColor(borderColor.brighter());
        g.fillRoundRect(super.position.intX(),
                super.position.intY() - super.getCellSize() -(borderSize/2),
                super.getBoardSize().intX(),
                super.getCellSize(),
                PIECE_STOCK_ROUNDNESS, PIECE_STOCK_ROUNDNESS);
        g.fillRoundRect(super.position.intX(),
                super.position.intY() + super.getBoardSize().intY() + (borderSize/2),
                super.getBoardSize().intX(),
                super.getCellSize(),
                PIECE_STOCK_ROUNDNESS, PIECE_STOCK_ROUNDNESS);
        super.draw(g);
    }
}
