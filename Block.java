import java.awt.*;

public class Block {
    private int x, y, width, height;
    public Block(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public int getY() {
        return y;
    }

    public void draw(Graphics2D g, int level) {
        g.setColor(new Color(32, 35, 37));
        g.fillRect(x, y, width, height);
    }
}
