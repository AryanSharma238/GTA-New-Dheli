import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Animation {
    private BufferedImage[] frames = new BufferedImage[8];
    private int tick;
    public Animation(String folder, String name) {
        for (int i = 0; i < 8; i++) {
            try { frames[i] = ImageIO.read(new File(folder + "/" + name + String.format("%02d.png", i + 1))); }
            catch (Exception exception) { }
        }
    }
    public void draw(Graphics2D g, int x, int y, int width, int height) {
        BufferedImage image = frames[(tick / 8) % 8];
        tick++;
        if (image != null) g.drawImage(image, x, y, width, height, null);
    }
}
