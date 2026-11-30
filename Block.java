import java.awt.*;

public class Block {
    private int x;
    private int y;
    private int width;
    private int height;
    public Block(int x, int y, int width, int height) { this.x = x; this.y = y; this.width = width; this.height = height; }
    public Rectangle getBounds() { return new Rectangle(x, y, width, height); }
    public int getY() { return y; }
    public void draw(Graphics2D g) {
        g.setColor(new Color(106, 81, 58));
        g.fillRoundRect(x, y, width, height, 8, 8);
        g.setColor(new Color(154, 115, 76));
        g.fillRect(x, y, width, 4);
    }
}
