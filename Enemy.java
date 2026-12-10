import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Mr. Bell, the enemy. He walks back and forth around the spot where he
 * spawned. Touching him from the side hurts the player; landing on top of
 * him flattens him.
 */
public class Enemy extends Actor {
    // Walking frames, cut out from the sprite sheet once and shared by all enemies
    private static final BufferedImage[] FRAMES = GameRunner.loadBellFrames();
    // How far (in pixels) he walks left and right of his starting point
    private static final int PATROL_DISTANCE = 40;
    private final int startX;
    // direction is 1 when walking right and -1 when walking left;
    // flattenedTicks counts down how long the squashed body stays visible
    private int direction = 1, flattenedTicks;
    private boolean alive = true;
    // Counts frames, used to pick which walking frame to show
    private int tick;

    /**
     * Creates an enemy standing on the floor at floorY.
     */
    public Enemy(int x, int floorY) {
        super(x, floorY - 150, 62, 150);
        startX = x;
    }

    /**
     * Walks 2 pixels per frame and turns around at the ends of the patrol.
     * After being flattened, only the disappear timer runs.
     */
    public void act() {
        if (alive) {
            x += direction * 2;
            if (x == startX - PATROL_DISTANCE || x == startX + PATROL_DISTANCE) {
                direction = -direction;
            }
            tick++;
        } else if (flattenedTicks > 0) {
            flattenedTicks--;
        }
    }

    /**
     * A flattened enemy has an empty hitbox, so it cannot hurt the player.
     */
    public Rectangle getBounds() {
        return alive ? super.getBounds() : new Rectangle();
    }

    public boolean isAlive() {
        return alive;
    }

    /**
     * Defeats the enemy and starts the short squashed animation.
     */
    public void flatten() {
        alive = false;
        flattenedTicks = 24;
    }

    /**
     * Draws the walking frame for the current direction. A flattened enemy is
     * drawn squashed to 25 pixels tall until its timer runs out.
     */
    public void draw(Graphics2D g) {
        if (!alive && flattenedTicks == 0) {
            return;
        }
        int height = alive ? 150 : 25;
        int frame = direction == 1 ? 3 : 1;
        // Every third step of 12 ticks, show the front-facing frame
        if ((tick / 12) % 3 == 2) {
            frame = 0;
        }
        // Each frame needs a different shift so the body lines up with the hitbox
        int offset = frame == 0 ? 29 : frame == 1 ? 11 : 24;
        g.drawImage(FRAMES[frame], x - offset, y + 150 - height, 92, height, null);
    }
}
