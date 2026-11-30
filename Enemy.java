import java.awt.*;

public class Enemy {
    private int x;
    private int y;
    private String type;
    private Animation bellWalk = new Animation("images/enemies/mrbell", "walk-", 4);

    public Enemy(int x, int y, String type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public void act(int arjunX) {
        if (type.equals("bell") && Math.abs(arjunX - x) > 135) {
            if (arjunX > x) x += 2;
            else x -= 2;
        }
    }

    public Rectangle getBounds() {
        if (type.equals("spike")) return new Rectangle(x, y, 55, 40);
        return new Rectangle(x + 10, y, 82, 145);
    }

    public void draw(Graphics2D g) {
        if (type.equals("spike")) {
            g.setColor(new Color(125, 130, 140));
            int[] xs = {x, x + 27, x + 55};
            int[] ys = {y + 40, y, y + 40};
            g.fillPolygon(xs, ys, 3);
        } else bellWalk.draw(g, x, y, 92, 150);
    }
}
