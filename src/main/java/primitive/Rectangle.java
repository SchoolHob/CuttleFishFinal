package primitive;

import java.awt.*;

import Styles.Style;
import vector.*;

public class Rectangle implements Drawable { // extends MovingObject {  private Vector2 drawPosition{get set}; public MovingObject move(vector 3) {return piece}}
    protected Vector3 position;
    protected Vector2 size;

    public Rectangle(Vector3 xyz, Vector2 wh) {
        position = xyz;
        size = wh;
    }


    public Rectangle(Vector3 xyz, double w, double h) {
        this(xyz, new Vector2(w, h));
    }

    public Rectangle(double w, double h) {
        this(Vector3.ZERO, new Vector2(w, h));
    }

    public Rectangle(Vector2 wh) {
        this(Vector3.ZERO, wh);
    }


    public Rectangle setPosition(Vector3 xyz) {
        position = xyz;
        return this;
    }

    public Rectangle setSize(Vector2 wh) {
        size = wh;
        return this;
    }

    public StyledRectangle getStyledRectangle() {
        return new StyledRectangle(this);
    }

    public StyledRectangle getStyledRectangle(Style style) {
        return new StyledRectangle(this, style);
    }

    public Vector2 getSize() { return size; }

    public Vector3 getPosition() {
        return position;
    }

    public void move(Vector3 v) {
        position = position.add(v);
    }

    public boolean contains(double x, double y) {
        return x >= position.x && x < position.x + size.x
                && y >= position.y && y < position.y + size.y;
    }

    @Override
    public void draw(Graphics g) {

        g.drawRect(position.intX(), position.intY(), size.intX(), size.intY());
    }

    public static void draw(Graphics g, Vector3 position, Vector2 size) {
        double width = size.x;
        double height = size.y;

        g.drawLine((int) position.x, (int) position.y,(int) (position.x + width), (int) position.y);
        g.drawLine((int) (position.x + width), (int) position.y, (int) (position.x + width), (int) (position.y + height));
        g.drawLine((int) (position.x + width), (int) (position.y + height), (int) position.x, (int) (position.y + height));
        g.drawLine((int) position.x, (int) (position.y + height), (int) position.x, (int) position.y);

        //g.fillRect((int) position.x, (int) position.y, (int) size.x, (int) size.y);
    }
}
