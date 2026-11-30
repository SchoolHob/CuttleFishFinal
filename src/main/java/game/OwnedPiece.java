package game;

import Styles.Style;

public class OwnedPiece extends Piece{

    protected Player owner;

    public OwnedPiece(int size, Style style, Player owner) {
        super(size, style);
        this.owner = owner;
    }

    public OwnedPiece(int size, Player owner){
        super(size);
        this.owner = owner;
    }

    public Player getOwner() {
        return owner;
    }
}
