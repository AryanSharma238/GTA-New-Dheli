import java.awt.*;

public class Block {
    private int x, y, width, height;
    public Block(int x, int y, int width, int height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }
    public Rectangle getBounds() { return new Rectangle(x, y, width, height); }
    public int getY() { return y; }
    public void draw(Graphics2D g, int level) {
        Color stone = level == 1 ? new Color(58, 64, 67) : new Color(109, 101, 85);
        g.setPaint(new GradientPaint(x, y, stone.brighter(), x, y + height, stone.darker()));
        g.fillRect(x, y, width, height);
        g.setColor(new Color(25, 29, 31));
        g.drawRect(x, y, width - 1, height - 1);
        for (int row = y + 20; row < y + height; row += 24) {
            g.drawLine(x, row, x + width - 1, row);
            for (int col = x + 24 + ((row / 24) % 2) * 27; col < x + width; col += 60)
                g.drawLine(col, row - 18, col, row);
        }
        g.setColor(level == 1 ? new Color(213, 201, 171) : new Color(230, 219, 192));
        g.fillRect(x, y, width, 5);
    }
}
