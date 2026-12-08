import java.awt.image.BufferedImage;
import java.io.File;
import mayflower.MayflowerImage;

public class Animation {
    private MayflowerImage[] frames;
    private int frameRate, currentFrame;

    public Animation(int frameRate, String[] files) {
        this.frameRate = frameRate;
        frames = new MayflowerImage[files.length];
        for (int i = 0; i < files.length; i++) {
            frames[i] = new MayflowerImage(files[i]);
        }
    }

    public Animation(int frameRate, MayflowerImage[] frames) {
        this.frameRate = frameRate;
        this.frames = frames;
    }

    public int getFrameRate() {
        return frameRate;
    }

    public MayflowerImage getNextFrame() {
        MayflowerImage frame = frames[currentFrame];
        currentFrame++;
        if (currentFrame == frames.length) {
            currentFrame = 0;
        }
        return frame;
    }

    public void trimBottom() {
        for (MayflowerImage frame : frames) {
            BufferedImage image = frame.getBufferedImage();
            int bottom = image.getHeight() - 1;
            while (bottom > 0 && isEmptyRow(image, bottom)) {
                bottom--;
            }
            if (bottom + 1 < image.getHeight()) {
                frame.crop(0, 0, image.getWidth(), bottom + 1);
            }
        }
    }

    private boolean isEmptyRow(BufferedImage image, int row) {
        for (int x = 0; x < image.getWidth(); x++) {
            if ((image.getRGB(x, row) >>> 24) > 32) {
                return false;
            }
        }
        return true;
    }

    public void reset() {
        currentFrame = 0;
    }

    public static String[] getFrameFiles(String folder, String name, int count) {
        String[] files = new String[count];
        for (int i = 0; i < files.length; i++) {
            String prefix = folder + "/" + name;
            String padded = prefix + String.format("%02d.png", i + 1);
            if (new File(padded).exists()) {
                files[i] = padded;
            } else {
                files[i] = prefix + (i + 1) + ".png";
            }
        }
        return files;
    }

    public static BufferedImage load(String path) {
        return new MayflowerImage(path).getBufferedImage();
    }
}
