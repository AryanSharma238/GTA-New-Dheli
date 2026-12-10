import java.awt.*;
import java.awt.image.BufferedImage;

public class Enemy extends Actor {

    private static final BufferedImage[] FRAMES = GameRunner.loadBellFrames();

    private static final int PATROL_DISTANCE = 40;
    private final int startX;

    private int direction = 1, flattenedTicks;
    private boolean alive = true;

    private int tick;

    public Enemy(int x, int floorY) {
        super(x, floorY - 150, 62, 150);
        startX = x;
    }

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

    public Rectangle getBounds() {
        return alive ? super.getBounds() : new Rectangle();
    }

    public boolean isAlive() {
        return alive;
    }

    public void flatten() {
        alive = false;
        flattenedTicks = 24;
    }

    public void draw(Graphics2D g) {
        if (!alive && flattenedTicks == 0) {
            return;
        }
        int height = alive ? 150 : 25;
        int frame = direction == 1 ? 3 : 1;

        if ((tick / 12) % 3 == 2) {
            frame = 0;
        }

        int offset = frame == 0 ? 29 : frame == 1 ? 11 : 24;
        g.drawImage(FRAMES[frame], x - offset, y + 150 - height, 92, height, null);
    }
}
