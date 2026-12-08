import java.awt.Graphics2D;
import mayflower.MayflowerImage;

public class Samosa extends GameActor {
    private static final MayflowerImage IMAGE = loadImage();
    private int baseY, tick;
    private boolean collected;

    public Samosa(int x, int y) {
        super(x, y, 44, 40);
        baseY = y;
        setImage(IMAGE);
    }

    private static MayflowerImage loadImage() {
        MayflowerImage image = new MayflowerImage("images/items/samosa.png");
        image.scale(44, 40);
        return image;
    }

    public void act() {
        tick++;
        int offset = (int) Math.round(Math.sin(tick * 0.055) * 7);
        setLocation(getX(), baseY + offset);
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        collected = true;
    }

    public void draw(Graphics2D g) {
        if (!collected) {
            super.draw(g);
        }
    }
}
