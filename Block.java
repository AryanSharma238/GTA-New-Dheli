import java.awt.*;

public class Block extends Actor {
    private int width;
    private int height;
    public Block(int x, int y, int width, int height) { super(x, y); this.width = width; this.height = height; }
    public Rectangle getBounds() { return new Rectangle(x, y, width, height); }
    public void draw(Graphics2D g) {
        g.setColor(new Color(106, 81, 58));
        g.fillRoundRect(x, y, width, height, 8, 8);
        g.setColor(new Color(154, 115, 76));
        g.fillRect(x, y, width, 4);
    }
}
