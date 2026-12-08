import java.awt.Rectangle;
import mayflower.Actor;
import mayflower.MayflowerImage;

public abstract class GameActor extends Actor {
    private int width, height;

    public GameActor(int x, int y, int width, int height) {
        this.width = width;
        this.height = height;
        setImage(new MayflowerImage(1, 1));
        setLocation(x, y);
    }

    public int getBottom() {
        return getY() + height;
    }

    protected void move(int dx, int dy) {
        setLocation(getX() + dx, getY() + dy);
    }

    public Rectangle getBounds() {
        return new Rectangle(getX(), getY(), width, height);
    }

    public boolean isTouching(GameActor other) {
        return getBounds().intersects(other.getBounds());
    }
}
