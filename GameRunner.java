import java.awt.AlphaComposite;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Starts the game and holds shared helper methods for loading and drawing
 * images.
 */
public class GameRunner {
    /**
     * Opens a 960 x 640 window and puts the game panel inside it. The window
     * is built on Swing's event thread, as Swing requires.
     */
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

    /**
     * Loads an image file. Stops the game with a clear message if the file is
     * missing, which usually means the game was run from the wrong folder.
     */
    static BufferedImage loadImage(String path) {
        try {
            BufferedImage image = ImageIO.read(new File(path));
            if (image == null) {
                throw new IOException("Unsupported image");
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load " + path + ". Run from the repository folder.", e);
        }
    }

    /**
     * Finds where the character's feet are in a sprite image. Scans rows
     * from the bottom up and returns the first row that has a mostly solid
     * pixel (alpha above 32). This lets every frame be drawn standing on the
     * ground, even though each picture has a different amount of empty space
     * underneath.
     */
    static int findFeet(BufferedImage image) {
        for (int y = image.getHeight() - 1; y >= 0; y--) {
            for (int x = 0; x < image.getWidth(); x++) {
                // The top 8 bits of an ARGB pixel are its alpha (opacity)
                if ((image.getRGB(x, y) >>> 24) > 32) {
                    return y + 1;
                }
            }
        }
        return image.getHeight();
    }

    /**
     * Draws a player sprite scaled down to 175 pixels tall. The image's
     * center column (170) goes at x and its feet row goes at y.
     */
    static void drawSprite(Graphics2D g, BufferedImage image, int imageFeet, int x, int y) {
        double scale = 175.0 / 264;
        // Draw on a copy of g so translate/scale don't affect anything else
        Graphics2D sprite = (Graphics2D) g.create();
        sprite.translate(x - 170 * scale, y - imageFeet * scale);
        sprite.scale(scale, scale);
        sprite.drawImage(image, 0, 0, null);
        sprite.dispose();
    }

    // Outline points (x1, y1, x2, y2, ...) tracing Mr. Bell's body in each of
    // his 4 walking frames. They are used to cut him out of the background
    // of the original images.
    private static final int[][] OUTLINES = {
        {
            53, 9, 61, 6, 70, 6, 76, 9, 79, 15, 79, 25, 75, 33, 84, 37,
            89, 44, 92, 54, 92, 150, 73, 150, 68, 126, 63, 125, 59, 150, 39, 150,
            39, 126, 40, 118, 34, 119, 31, 114, 30, 107, 30, 98, 28, 90, 30, 60,
            35, 46, 45, 39, 54, 35, 55, 31, 51, 25, 51, 20, 53, 16
        },
        {
            41, 7, 50, 5, 57, 7, 63, 11, 67, 18, 66, 23, 62, 29, 60, 36,
            69, 41, 74, 47, 77, 58, 76, 73, 72, 85, 71, 96, 67, 112, 67, 123,
            70, 139, 70, 150, 35, 150, 31, 134, 32, 114, 36, 101, 27, 104, 19, 113,
            15, 121, 9, 122, 6, 118, 6, 113, 14, 103, 21, 93, 29, 83, 34, 76,
            37, 63, 40, 49, 45, 39, 45, 35, 39, 32, 36, 27, 34, 25, 37, 21,
            37, 14
        },
        {
            33, 8, 39, 5, 48, 5, 55, 7, 60, 12, 61, 20, 58, 28, 55, 33,
            65, 36, 75, 41, 80, 47, 82, 59, 83, 75, 85, 89, 83, 100, 80, 111,
            76, 113, 74, 105, 76, 96, 73, 100, 72, 117, 69, 133, 67, 150, 49, 150,
            49, 127, 45, 126, 41, 150, 23, 150, 24, 130, 25, 110, 24, 100, 21, 100,
            22, 108, 18, 110, 13, 106, 11, 97, 8, 88, 7, 74, 9, 62, 12, 51,
            17, 42, 26, 37, 35, 33, 35, 29, 31, 26, 29, 20, 29, 14
        },
        {
            47, 7, 56, 5, 64, 8, 69, 12, 70, 19, 68, 23, 71, 26, 68, 29,
            67, 34, 62, 36, 63, 40, 69, 45, 73, 55, 74, 69, 74, 86, 72, 99,
            74, 109, 78, 115, 78, 119, 73, 122, 67, 120, 67, 131, 65, 144, 61, 150,
            44, 150, 42, 144, 37, 145, 33, 137, 32, 128, 34, 115, 31, 102, 30, 90,
            29, 72, 30, 57, 34, 45, 41, 37, 46, 32, 45, 29, 41, 26, 40, 21,
            41, 14
        }
    };

    /**
     * Loads Mr. Bell's 4 walking frames and removes their backgrounds.
     * For each frame, the outline polygon is filled in first. Then the image
     * is drawn with the SrcIn rule, which keeps only the pixels that land
     * inside that polygon, so everything outside the body becomes transparent.
     */
    static BufferedImage[] loadBellFrames() {
        BufferedImage[] cutouts = new BufferedImage[4];
        for (int frame = 0; frame < cutouts.length; frame++) {
            BufferedImage source =
                    GameRunner.loadImage("images/enemies/mrbell/walk-" + (frame + 1) + ".png");
            BufferedImage cutout = new BufferedImage(92, 150, BufferedImage.TYPE_INT_ARGB);
            Graphics2D mask = cutout.createGraphics();
            mask.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Build the body shape from the outline points
            Polygon outline = new Polygon();
            int[] points = OUTLINES[frame];
            for (int i = 0; i < points.length; i += 2) {
                outline.addPoint(points[i], points[i + 1]);
            }
            mask.fillPolygon(outline);

            // Paint the picture only where the polygon was filled
            mask.setComposite(AlphaComposite.SrcIn);
            mask.drawImage(source, 0, 0, null);
            mask.dispose();
            cutouts[frame] = cutout;
        }
        return cutouts;
    }
}
