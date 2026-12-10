import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Block extends Actor {
    public Block(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public void draw(Graphics2D g) {
        Rectangle bounds = getBounds();
        g.setColor(new Color(32, 35, 37));
        g.fillRect(x, y, bounds.width, bounds.height);
    }
}
