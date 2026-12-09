import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class GameRunner {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("GTA New Delhi");
            MyMayflower game = new MyMayflower();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(game);
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            game.requestFocusInWindow();
        });
    }

    static BufferedImage loadImage(String path) {
        try {
            BufferedImage image = ImageIO.read(new File(path));
            if (image == null) throw new IOException("Unsupported image");
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load " + path + ". Run from the repository folder.", e);
        }
    }

    static int findFeet(BufferedImage image) {
        for (int y = image.getHeight() - 1; y >= 0; y--) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) > 32) return y + 1;
            }
        }
        return image.getHeight();
    }

    static void drawSprite(Graphics2D g, BufferedImage image, int imageFeet, int x, int y) {
        double scale = 175.0 / 264;
        Graphics2D sprite = (Graphics2D) g.create();
        sprite.translate(x - 170 * scale, y - imageFeet * scale);
        sprite.scale(scale, scale);
        sprite.drawImage(image, 0, 0, null);
        sprite.dispose();
    }
}
