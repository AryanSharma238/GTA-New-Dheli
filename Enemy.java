import java.awt.*;

public class Enemy {
    private int x;
    private int y;
    private String type;
    private boolean alive = true;
    private Animation bellWalk = new Animation("images/enemies/mrbell", "walk-", 4);

    public Enemy(int x, int y, String type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public void act(int arjunX) {
        if (alive && type.equals("bell") && Math.abs(arjunX - x) > 135) {
            if (arjunX > x) x += 2;
            else x -= 2;
        }
    }

    public Rectangle getBounds() {
        if (!alive) return new Rectangle();
        if (type.equals("spike")) return new Rectangle(x + 10, y + 18, 35, 22);
        return new Rectangle(x + 10, y, 82, 145);
    }

    public boolean isBell() { return type.equals("bell"); }
    public int getY() { return y; }
    public boolean isAlive() { return alive; }
    public void flatten() { alive = false; }

    public void draw(Graphics2D g) {
        if (!alive) return;
        if (type.equals("spike")) {
            g.setColor(new Color(125, 130, 140));
            int[] xs = {x, x + 27, x + 55};
            int[] ys = {y + 40, y, y + 40};
            g.fillPolygon(xs, ys, 3);
        } else bellWalk.draw(g, x, y, 92, 150);
    }
}
