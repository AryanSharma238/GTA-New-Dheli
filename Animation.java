import java.awt.Graphics2D;
import mayflower.MayflowerImage;

/**
 * A looping list of image frames. Each frame is shown for a set number of
 * ticks before moving to the next one.
 */
public class Animation {
    private MayflowerImage[] frames;
    // For each frame, the row where the character's feet are, so every frame
    // can be drawn standing on the same spot
    private int[] feet;
    // How many ticks each frame stays on screen
    private int frameRate;
    private int currentFrame;
    // Ticks counted since the last frame change
    private int ticks;

    /**
     * Loads every image file and finds where the feet are in each one.
     *
     * @param frameRate how many ticks to show each frame
     * @param files     the image file paths, in playing order
     */
    public Animation(int frameRate, String[] files) {
        this.frameRate = frameRate;
        frames = new MayflowerImage[files.length];
        feet = new int[files.length];

        for (int i = 0; i < files.length; i++) {
            frames[i] = new MayflowerImage(files[i]);
            feet[i] = GameRunner.findFeet(frames[i].getBufferedImage());
        }
    }

    /**
     * Counts one tick and moves to the next frame when it is time, looping
     * back to the first frame at the end.
     */
    public void act() {
        ticks++;
        if (ticks == frameRate) {
            ticks = 0;
            currentFrame++;
            if (currentFrame == frames.length) {
                currentFrame = 0;
            }
        }
    }

    /**
     * Goes back to the first frame.
     */
    public void reset() {
        ticks = 0;
        currentFrame = 0;
    }

    /**
     * Draws the current frame so it is centered on centerX with its feet
     * on feetY.
     */
    public MayflowerImage getFrame() {
        return frames[currentFrame];
    }

    public void draw(Graphics2D g, int centerX, int feetY) {
        GameRunner.drawSprite(g, frames[currentFrame].getBufferedImage(), feet[currentFrame], centerX, feetY);
    }
}
