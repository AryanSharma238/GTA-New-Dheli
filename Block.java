import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * A solid rectangle (ground, platform or rooftop) that actors stand on and
 * cannot walk through.
 */
public class Block extends Actor {
    public Block(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    /**
     * Draws the block as a dark filled rectangle.
     */
    public void draw(Graphics2D g) {
        Rectangle bounds = getBounds();
        g.setColor(new Color(32, 35, 37));
        g.fillRect(x, y, bounds.width, bounds.height);
    }
}
