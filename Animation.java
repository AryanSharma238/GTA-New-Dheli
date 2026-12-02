import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Animation {
    private BufferedImage[] frames;
    private int tick;
    public Animation(String folder, String name, int count) {
        frames = new BufferedImage[count];
        for (int i = 0; i < count; i++) {
            try { BufferedImage image = ImageIO.read(new File(folder + "/" + name + String.format("%02d.png", i + 1)));
                int left = image.getWidth(), right = -1, top = image.getHeight(), bottom = -1;
                for (int y = 0; y < image.getHeight(); y++) {
                    for (int x = 0; x < image.getWidth(); x++) {
                        if ((image.getRGB(x, y) >>> 24) > 32) {
                            left = Math.min(left, x);
                            right = Math.max(right, x);
                            top = Math.min(top, y);
                            bottom = Math.max(bottom, y);
                        }
                    }
                }
                if (right >= left && bottom >= top)
                    frames[i] = image.getSubimage(left, top, right - left + 1, bottom - top + 1); }
            catch (Exception exception) { }
        }
    }
    public void draw(Graphics2D g, int x, int y, int width, int height) {
        BufferedImage image = frames[(tick / 8) % frames.length];
        tick++;
        if (image != null) g.drawImage(image, x, y, width, height, null);
    }
}
