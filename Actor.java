import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * The base class for everything that appears in a level: the player, enemies,
 * blocks and items. Every Actor has a position (its top-left corner) and a
 * fixed size that is used for collision checks.
 */
public abstract class Actor extends mayflower.Actor {
    // Top-left corner of the actor, in world pixels
    protected int x, y;
    // Size of the actor's hitbox, which never changes after it is created
    private final int width, height;

    /**
     * Creates an actor at (x, y) with the given hitbox size.
     */
    public Actor(int x, int y, int width, int height) {
        setLocation(x, y);
        this.width = width;
        this.height = height;
    }

    /**
     * Moves the actor so its top-left corner is at (x, y).
     */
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

    /**
     * Returns the y value of the actor's feet (the bottom of its hitbox).
     */
    public int getBottom() {
        return getY() + height;
    }

    /**
     * Returns the actor's hitbox, used to check whether two actors touch.
     */
    public Rectangle getBounds() {
        return new Rectangle(getX(), getY(), width, height);
    }

    /**
     * Updates the actor once per frame. Does nothing by default; subclasses
     * override it to add behavior.
     */
    public void act() {
    }

    /**
     * Draws the actor. Every subclass must decide how it looks.
     */
    public abstract void draw(Graphics2D g);
}
