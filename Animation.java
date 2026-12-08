import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Animation {
    private BufferedImage[] frames;
    private Rectangle[] visible;
    private int tick;
    public static final double ARJUN_SCALE = 175.0 / 264;

    public Animation(String folder, String name, int count) {
        frames = new BufferedImage[count];
        visible = new Rectangle[count];
        for (int i = 0; i < count; i++) {
            File file = new File(folder + "/" + name + String.format("%02d.png", i + 1));
            if (!file.exists()) file = new File(folder + "/" + name + (i + 1) + ".png");
            frames[i] = load(file.toString());
            visible[i] = visibleBounds(frames[i]);
        }
    }

    public static BufferedImage load(String path) {
        try {
            BufferedImage image = ImageIO.read(new File(path));
            if (image == null) throw new Exception("Unsupported image");
            return image;
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load " + path + ". Run from the repository folder.", e);
        }
    }

    public static Rectangle visibleBounds(BufferedImage image) {
        int left = image.getWidth(), top = image.getHeight(), right = -1, bottom = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) > 32) {
                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        return new Rectangle(left, top, right - left + 1, bottom - top + 1);
    }

    public void act() {
        tick++;
    }

    public void reset() {
        tick = 0;
    }

    public int getFrame() {
        return (tick / 7) % frames.length;
    }

    public BufferedImage getImage() {
        return frames[getFrame()];
    }

    public Rectangle getVisibleBounds() {
        return new Rectangle(visible[getFrame()]);
    }


    public void drawArjun(Graphics2D g, int centerX, int feetY) {
        BufferedImage image = getImage();
        Rectangle bounds = getVisibleBounds();
        Graphics2D sprite = (Graphics2D) g.create();
        sprite.translate(centerX - 170 * ARJUN_SCALE,
                         feetY - (bounds.y + bounds.height) * ARJUN_SCALE);
        sprite.scale(ARJUN_SCALE, ARJUN_SCALE);
        sprite.drawImage(image, 0, 0, null);
        sprite.dispose();
    }
}
