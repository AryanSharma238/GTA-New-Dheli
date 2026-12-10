import java.awt.*;
import java.awt.image.BufferedImage;

public class Samosa extends Actor {

    private static final BufferedImage IMAGE = GameRunner.loadImage("images/items/samosa.png");

    private int tick;
    private boolean collected;

    public Samosa(int x, int y) {
        super(x, y, 44, 40);
    }

    public void act() {
        tick++;
    }

    public int getY() {
        return y + (int) Math.round(Math.sin(tick * 0.055) * 7);
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        collected = true;
    }

    public void draw(Graphics2D g) {
        if (collected) {
            return;
        }
        g.drawImage(IMAGE, x, getY(), 44, 40, null);
    }
}
