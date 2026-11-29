package primitive;


import Styles.GridStyle;
import vector.Vector2;

import java.awt.*;

public class Grid implements Drawable {
    private static final GridStyle DEFAULT_STYLE = GridStyle.builder().fill(Color.BLACK).outline(Color.WHITE).build();

    private int rows, cols;
    private int cellsize;
    private Vector2 position;
    private GridStyle gridStyle;

    public Grid(int rows, int collumns, int cellSize, Vector2 position, GridStyle gridStyle) {
        this.gridStyle = gridStyle;

        this.cellsize = cellSize;
        this.rows = rows;
        this.cols = collumns;
        this.position = position;
    }

    public Grid(int rows, int collumns, int cellSize, Vector2 position) {
        this(rows, collumns, cellSize, position, DEFAULT_STYLE);
    }

    public void setStyle(GridStyle gridStyle) {
        this.gridStyle = gridStyle;
    }

    public Vector2 getPosition() {
        return position;
    }
    public void setPosition(Vector2 position) { this.position = position; }

    public Vector2 getSize() {
        int spacing = gridStyle.getCellGap();
        return new Vector2(cols * cellsize + (cols + 1) * spacing,
                rows * cellsize + (rows + 1) * spacing);
    }
    public int getCellSize() { return cellsize; }

    public int getCellSizeWithGap() { return cellsize + gridStyle.getCellGap(); }

    /** Space between the edge of the border and the first cell. Equal to the spacing between cells. */
    public int getCellGap() { return gridStyle.getCellGap(); }

    /** Top-left corner of the cell at the given row/column index. */
    public Vector2 getCellPosition(int r, int c) {
        int gap = getCellSizeWithGap();
        int padding = getCellGap();
        return position.add(new Vector2(padding + r * gap, padding + c * gap));
    }

    @Override
    public void draw(Graphics g) {
        int arc = gridStyle.getCellRoundness();

        gridStyle.outline(g);
        Vector2 size = getSize();
        g.fillRoundRect(getPosition().intX(), getPosition().intY(), size.intX(), size.intY(),
                gridStyle.getBorderRoundness(), gridStyle.getBorderRoundness());

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Vector2 cellPosition = getCellPosition(r, c);
                int x = cellPosition.intX();
                int y = cellPosition.intY();

                g.setColor((r + c) % 2 == 0 ? gridStyle.getFill() : gridStyle.getSecondaryFill());
                g.fillRoundRect(x, y, cellsize, cellsize, arc, arc);

                if (gridStyle.cellsHaveOutlines()) {
                    gridStyle.outline(g);
                    g.drawRoundRect(x, y, cellsize, cellsize, arc, arc);
                }
            }
        }
    }
}
