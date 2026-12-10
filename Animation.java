import mayflower.MayflowerImage;

public class Animation {
    private MayflowerImage[] frames;

    private int frameRate;
    private int currentFrame;

    private int ticks;

    public Animation(int frameRate, String[] files) {
        this.frameRate = frameRate;
        frames = new MayflowerImage[files.length];

        for (int i = 0; i < files.length; i++) {
            frames[i] = new MayflowerImage(files[i]);
        }
    }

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

    public void reset() {
        ticks = 0;
        currentFrame = 0;
    }

    public MayflowerImage getFrame() {
        return frames[currentFrame];
    }

}
