package apps.othello;

import Styles.Style;
import game.OwnedPiece;
import game.Player;

import java.awt.*;

public class OthelloPiece extends OwnedPiece {
    private static Player PLAYER_BLACK;
    private static Player PLAYER_WHITE;
    public static void setPlayerBlack(Player player) { PLAYER_BLACK = player;}
    public static void setPlayerWhite(Player player) { PLAYER_WHITE = player;}
    public static OthelloPiece getNewBlack() { return new OthelloPiece(PLAYER_BLACK); }
    public static OthelloPiece getNewWhite() { return new OthelloPiece(PLAYER_WHITE); }

    public final static Style BLACK_PIECE_STYLE = Style.builder()
            .fill(new Color(11, 10, 11))
            .outline(new Color(15, 15, 15)).build();
    public final static Style WHITE_PIECE_STYLE = Style.builder()
            .fill(new Color(220, 220, 211))
            .outline(new Color(215, 215, 215)).build();
    private static final int SIZE = 32;
    private static final int THICKNESS = 3;
    public static int getThickness() { return THICKNESS * 2; }


    private boolean isWhite;

    public OthelloPiece(Player owner) {
        boolean isWhite = owner == PLAYER_WHITE;
        super(SIZE, isWhite ? WHITE_PIECE_STYLE : BLACK_PIECE_STYLE, owner);
        this.isWhite = isWhite;
    }

    public void flip() {
        isWhite = !isWhite;

        super.owner = isWhite ? PLAYER_WHITE : PLAYER_BLACK;
        setStyle(currentStyle());
    }

    public boolean isWhite() { return isWhite; }

    private Style currentStyle() {
        return isWhite ? WHITE_PIECE_STYLE : BLACK_PIECE_STYLE;
    }
    private Style oppositeStyle() {
        return isWhite ? BLACK_PIECE_STYLE : WHITE_PIECE_STYLE;
    }

    public void drawSideways(Graphics g) {
        currentStyle().fill(g);
        g.fillRect(getDrawPosition().intX(), getDrawPosition().intY(), THICKNESS, SIZE);
        oppositeStyle().fill(g);
        g.fillRect(getDrawPosition().intX()+THICKNESS, getDrawPosition().intY(), THICKNESS, SIZE);
    }



}
