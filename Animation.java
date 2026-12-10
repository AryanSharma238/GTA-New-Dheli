import mayflower.MayflowerImage;

public class Animation {
    private MayflowerImage[] frames;

    private int frameRate;
    private int currentFrame;

    private int ticks;

    // Load Frames
    public Animation(int frameRate, String[] files) {
        this.frameRate = frameRate;
        frames = new MayflowerImage[files.length];

        for (int i = 0; i < files.length; i++) {
            frames[i] = new MayflowerImage(files[i]);
        }
    }

    // Cycle Frames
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

    // Face Left
    public void mirror() {
        for (MayflowerImage frame : frames) {
            frame.mirrorHorizontally();
        }
    }

    public void reset() {
        ticks = 0;
        currentFrame = 0;
    }

    public MayflowerImage getFrame() {
        return frames[currentFrame];
    }

}
