import java.awt.Graphics2D;

public abstract class World {
    public abstract void act(boolean left, boolean right);
    public abstract void draw(Graphics2D g);
    public abstract Player getPlayer();
    public abstract boolean isFinished();
}
