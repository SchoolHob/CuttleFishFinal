package Styles;

import java.awt.*;

public class GridStyle extends Style {
    protected Color secondaryFill;
    protected boolean cellsHaveOutlines;
    protected int cellGap;
    protected int borderRoundness;
    protected int cellRoundness;

    protected GridStyle(Color fill, Color secondaryFill, Color outline, boolean cellsHaveOutlines,
                        int cellGap, int borderRoundness, int cellRoundness) {
        super(fill, outline);
        this.secondaryFill = secondaryFill;
        this.cellsHaveOutlines = cellsHaveOutlines;

        this.cellGap = cellGap;
        this.borderRoundness = borderRoundness;
        this.cellRoundness = cellRoundness;
    }


    public boolean cellsHaveOutlines() {
        return cellsHaveOutlines;
    }

    public void secondaryFill(Graphics g) {
        g.setColor(secondaryFill);
    }
    public Color getSecondaryFill() { return secondaryFill; }
    public int getCellGap() { return cellGap; }
    public int getCellRoundness() { return cellRoundness; }
    public int getBorderRoundness() { return borderRoundness; }

    public static GridStyleBuilder builder() {
        return new GridStyleBuilder();
    }

    public static class GridStyleBuilder extends StyleBuilder {

        private Color secondaryFill;
        private boolean cellsHaveOutlines;
        private int cellGap;
        private int borderRoundness;
        private int cellRoundness;

        protected GridStyleBuilder() {
            super();
            secondaryFill = this.fill;
            cellsHaveOutlines = true;
            cellGap = 0;
            borderRoundness = 0;
            cellRoundness = 0;
        }

        public GridStyleBuilder secondaryFill(Color fill) {
            this.secondaryFill = fill;
            cellsHaveOutlines = false;
            return this;
        }

        public GridStyleBuilder noSecondaryFill() {
            this.secondaryFill = this.fill;
            cellsHaveOutlines = true;
            return this;
        }

        public GridStyleBuilder cellsHaveOutlines(boolean cellsHaveOutlines) {
            this.cellsHaveOutlines = cellsHaveOutlines;
            return this;
        }

        public GridStyleBuilder cellGap(int margin) {
            this.cellGap = margin;
            return this;
        }
        public GridStyleBuilder gridBorderRoundness(int roundness) {
            this.borderRoundness = roundness;
            return this;
        }
        public GridStyleBuilder cellRoundness(int roundness) {
            cellRoundness = roundness;
            return this;
        }

        @Override
        public GridStyleBuilder fill(Color fill) {
            super.fill(fill);
            return this;
        }

        @Override
        public GridStyleBuilder outline(Color outline) {
            super.outline(outline);
            return this;
        }

        @Override
        public GridStyle build() {
            return new GridStyle(fill, secondaryFill, outline, cellsHaveOutlines,
                    cellGap, borderRoundness, cellRoundness);
        }


    }

}
