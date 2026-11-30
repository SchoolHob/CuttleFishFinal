package game;

import Styles.GridStyle;
import input.Clickable;
import input.MouseHandler;
import primitive.Drawable;
import primitive.Grid;
import vector.IntVector2;
import vector.Vector2;

import java.awt.*;

public abstract class GridBoard implements Drawable, Clickable {
    protected static final IntVector2 DEFAULT_ROWS_COLS = new IntVector2(8, 8);
    protected Vector2 position;
    protected int rows, cols;
    protected Grid grid;
    protected OwnedPiece[][] pieces;
    protected OwnedPiece pieceInHand;
    protected IntVector2 pieceInHandPos;


    public GridBoard(int rows, int cols, Vector2 position, int cellSize, GridStyle gridStyle) {
        this.position = position;
        this.rows = rows;
        this.cols = cols;

        grid = new Grid(rows, cols, cellSize, position, gridStyle);
        reset();

    }

    public GridBoard(Vector2 position, int cellSize, GridStyle gridStyle) {
        this(DEFAULT_ROWS_COLS.x, DEFAULT_ROWS_COLS.y, position, cellSize, gridStyle);
    }

    public GridBoard(Vector2 position, int cellSize) {
        this(position,cellSize, GridStyle.builder().build());
    }

    public void reset() {
        pieces = new OwnedPiece[cols][rows];
        pieceInHand = null;
    }

    public void setGridStyle(GridStyle gridStyle) {
        grid.setStyle(gridStyle);
    }


    public Vector2 getBoardSize() {
        return grid.getSize();
    }
    public int getCellSize() {
        return grid.getCellSize();
    }

    public void setPosition(Vector2 position) {
        this.position = position;
        grid.setPosition(position);
    }

    public void draw(Graphics g){
        grid.draw(g);
        for(int i = 0; i < cols; i++){
            for(int j = 0; j < rows; j++){
                if (pieces[i][j] != null){
                    Vector2 cellCenter = grid.getCellPosition(i, j).add(new Vector2(getCellSize() / 2.0, getCellSize() / 2.0));
                    pieces[i][j].setDrawPosition(cellCenter.add(pieces[i][j].getCenterOffest())).draw(g);
                }

            }
        }

        if (pieceInHand != null){
            pieceInHand.setDrawPosition(MouseHandler.getInstance().getMousePosition().add(pieceInHand.getCenterOffest()));
            pieceInHand.draw(g);
        }

        //g.drawRect(position.intx(), position.inty(), size*rows, size*cols);
        // ^^^ Grid already draws this ^^^
    }

    public OwnedPiece placePiece(OwnedPiece newPiece, int x, int y) {
        OwnedPiece potentialReplacedPiece = getPiece(x, y);
        pieces[x][y] = newPiece; // overwrite piece
        return potentialReplacedPiece;
    }

    public OwnedPiece getPiece(int x, int y) {
        if (x < 0 || y < 0 || x >= cols || y >= rows) { return null; }
        return pieces[x][y];
    }
    public OwnedPiece removePiece(int x, int y) {
        OwnedPiece piece = getPiece(x, y);
        pieces[x][y] = null;
        return piece;
    }

    public void pickUpPiece(int x, int y) {
        pieceInHand = removePiece(x, y);
        pieceInHandPos = new IntVector2(x, y);
    }

    public void placePieceWithHand(int x, int y) {
        //placePiece returns null if there is no piece on the square OR returns the piece on that square
        pieceInHand = placePiece(pieceInHand, x, y);
        pieceInHandPos = new IntVector2(x, y);
    }

    public void setPieceInHand(OwnedPiece pieceInHand) {
        this.pieceInHand = pieceInHand;
    }
    public OwnedPiece getPieceInHand() {
        return pieceInHand;
    }

    public void onClick(float mouseX, float mouseY){
        int gap = grid.getCellSizeWithGap();
        // mouse offset from the first cell (skips the padding inside the border)
        float localX = mouseX - (float) position.x - grid.getCellGap();
        float localY = mouseY - (float) position.y - grid.getCellGap();

        int x = (int) Math.floor(localX / gap);
        int y = (int) Math.floor(localY / gap);

        if (x < 0 || x >= cols || y < 0 || y >= rows) {
            return;
        }

        // ignore clicks that land in the gap between cells
        if (localX - x * gap >= getCellSize() || localY - y * gap >= getCellSize()) {
            return;
        }

        onTileClicked(x, y);
    }

    protected abstract void onTileClicked(int x, int y);


}
