import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class Actor extends mayflower.Actor {

    protected int x, y;

    private final int width, height;

    public Actor(int x, int y, int width, int height) {
        setLocation(x, y);
        this.width = width;
        this.height = height;
    }

    public void setLocation(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void setLocation(double x, double y) {
        setLocation((int) x, (int) y);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getBottom() {
        return getY() + height;
    }

    public Rectangle getBounds() {
        return new Rectangle(getX(), getY(), width, height);
    }

    public void act() {
    }

    public abstract void draw(Graphics2D g);
}
