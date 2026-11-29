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
    protected Piece[][] pieces;
    protected Piece pieceInHand;
    protected IntVector2 pieceInHandPos;


    public GridBoard(int rows, int cols, Vector2 position, int cellSize, GridStyle gridStyle) {
        this.position = position;
        this.rows = rows;
        this.cols = cols;

        grid = new Grid(rows, cols, cellSize, position, gridStyle);
        reset();

        MouseHandler.getInstance().addClickable(this);
    }

    public GridBoard(Vector2 position, int cellSize, GridStyle gridStyle) {
        this(DEFAULT_ROWS_COLS.x, DEFAULT_ROWS_COLS.y, position, cellSize, gridStyle);
    }

    public GridBoard(Vector2 position, int cellSize) {
        this(position,cellSize, GridStyle.builder().build());
    }

    public void reset() {
        pieces = new Piece[rows][cols];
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
        for(int i = 0; i < rows; i++){
            for(int j = 0; j < cols; j++){
                if (pieces[i][j] != null){
                    Vector2 offset = new Vector2(6, 6); // MAGIC NUMBER this needs to be replaced with a piece size calculation
                    pieces[i][j].setDrawPosition(grid.getCellPosition(i, j).add(offset)).draw(g);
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

    public Piece placePiece(Piece newPiece, int x, int y) {
        Piece potentialReplacedPiece = getPiece(x, y);
        pieces[x][y] = newPiece; // overwrite piece
        return potentialReplacedPiece;
    }

    public Piece getPiece(int x, int y) {
        return pieces[x][y];
    }
    public Piece removePiece(int x, int y) {
        Piece piece = getPiece(x, y);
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

    public Piece setPieceInHand(Piece piece) {
        Piece oldPiece = pieceInHand;
        pieceInHand = piece;
        return oldPiece;
    }
//
//    public void onClick(float mouseX, float mouseY) {
//        int x = (int) ((mouseX - position.x) / size);
//        int y = (int) ((mouseY - position.y) / size);
//
//        if (x < 0 || x >= cols || y < 0 || y >= rows) {
//            return;
//        }
//
//        if (pieceInHand != null) { // Piece IS in hand
//            if (pieceInHand.canMove(pieceInHandPos.x - x, pieceInHandPos.y - y)
//                    && pieces[x][y] == null) { // This means pieces can not move onto other pieces (only onto empty squares), this will need to be changed for capturing
//                placePieceWithHand(x, y);
//            } else {
//                placePiece(pieceInHand, pieceInHandPos.x, pieceInHandPos.y);
//                pieceInHand = null;
//            }
//        } else if (pieces[x][y] != null) {
//            pickUpPiece(x, y);
//
//        }

//    }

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
