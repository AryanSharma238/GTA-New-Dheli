import java.awt.*;
import java.awt.image.BufferedImage;

public class Samosa {
    private static final BufferedImage IMAGE = Animation.load("images/items/samosa.png");
    private int x, baseY, tick;
    private boolean collected;
    public Samosa(int x, int y) { this.x = x; baseY = y; }
    public void act() { tick++; }
    public int getY() { return baseY + (int) Math.round(Math.sin(tick * 0.055) * 7); }
    public boolean isCollected() { return collected; }
    public void collect() { collected = true; }
    public Rectangle getBounds() { return new Rectangle(x, getY(), 44, 40); }
    public void draw(Graphics2D g) {
        if (collected) return;
        g.setColor(new Color(255, 211, 73, 60));
        g.fillOval(x - 8, getY() - 8, 60, 56);
        g.drawImage(IMAGE, x, getY(), 44, 40, null);
    }
}
