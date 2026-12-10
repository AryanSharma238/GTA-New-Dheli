import mayflower.*;

public abstract class Actor extends mayflower.Actor {
    protected int x;
    protected int y;
    private int width;
    private int height;

    // Actor Setup
    public Actor(int x, int y, int width, int height) {
        placeAt(x, y);
        this.width = width;
        this.height = height;
    }

    public void placeAt(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getBottom() {
        return getY() + height;
    }

    // Collision Check
    public boolean touches(Actor other) {
        return touches(other.getX(), other.getY(), other.getWidth(), other.getHeight());
    }

    public boolean touches(int left, int top, int width, int height) {
        return x < left + width && x + this.width > left
                && getY() < top + height && getBottom() > top;
    }

    // Camera Position
    public void show(int cameraX) {
        setLocation(x - cameraX, getY());
    }

    public void act() {
    }
}
