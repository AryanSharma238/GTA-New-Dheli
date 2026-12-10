import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * A samosa the player can collect. It bobs gently up and down and gives the
 * player a speed boost when picked up.
 */
public class Samosa extends Actor {
    // The picture is loaded once and shared by every samosa
    private static final BufferedImage IMAGE = GameRunner.loadImage("images/items/samosa.png");
    // Counts frames, used for the bobbing motion
    private int tick;
    private boolean collected;

    public Samosa(int x, int y) {
        super(x, y, 44, 40);
    }

    public void act() {
        tick++;
    }

    /**
     * Returns the y position including the bob. A sine wave moves the
     * samosa up to 7 pixels above and below its resting spot.
     */
    public int getY() {
        return y + (int) Math.round(Math.sin(tick * 0.055) * 7);
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        collected = true;
    }

    /**
     * Draws the samosa unless it has already been collected.
     */
    public void draw(Graphics2D g) {
        if (collected) {
            return;
        }
        g.drawImage(IMAGE, x, getY(), 44, 40, null);
    }
}
