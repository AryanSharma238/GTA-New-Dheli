import java.awt.*;
import mayflower.MayflowerImage;

public class Enemy extends AnimatedActor {
    private int leftLimit, rightLimit;
    private int direction = 1, flattenedTicks;
    private boolean alive = true;
    private final Animation walk = new Animation(12,
        new MayflowerImage[] {CUTOUTS[3], CUTOUTS[3], CUTOUTS[0]});

    public Enemy(int x, int floorY, int leftLimit, int rightLimit) {
        super(x, floorY - 150, 62, 150);
        setAnimation(walk);
        this.leftLimit = leftLimit;
        this.rightLimit = rightLimit;
    }

    public void act() {
        if (!alive) { if (flattenedTicks > 0) flattenedTicks--; return; }
        move(direction * 2, 0);
        if (getX() <= leftLimit) {
            setLocation(leftLimit, getY());
            direction = 1;
        }
        if (getX() + 62 >= rightLimit) {
            setLocation(rightLimit - 62, getY());
            direction = -1;
        }
        super.act();
    }

    public Rectangle getBounds() {
        return alive ? super.getBounds() : new Rectangle();
    }

    public boolean isAlive() {
        return alive;
    }

    public void flatten() {
        alive = false; flattenedTicks = 24;
    }


    private static final int[][] OUTLINES = {
        {53,9,61,6,70,6,76,9,79,15,79,25,75,33,84,37,89,44,92,54,92,150,73,150,68,126,63,125,59,150,39,150,39,126,40,118,34,119,31,114,30,107,30,98,28,90,30,60,35,46,45,39,54,35,55,31,51,25,51,20,53,16},
        {41,7,50,5,57,7,63,11,67,18,66,23,62,29,60,36,69,41,74,47,77,58,76,73,72,85,71,96,67,112,67,123,70,139,70,150,35,150,31,134,32,114,36,101,27,104,19,113,15,121,9,122,6,118,6,113,14,103,21,93,29,83,34,76,37,63,40,49,45,39,45,35,39,32,36,27,34,25,37,21,37,14},
        {33,8,39,5,48,5,55,7,60,12,61,20,58,28,55,33,65,36,75,41,80,47,82,59,83,75,85,89,83,100,80,111,76,113,74,105,76,96,73,100,72,117,69,133,67,150,49,150,49,127,45,126,41,150,23,150,24,130,25,110,24,100,21,100,22,108,18,110,13,106,11,97,8,88,7,74,9,62,12,51,17,42,26,37,35,33,35,29,31,26,29,20,29,14},
        {47,7,56,5,64,8,69,12,70,19,68,23,71,26,68,29,67,34,62,36,63,40,69,45,73,55,74,69,74,86,72,99,74,109,78,115,78,119,73,122,67,120,67,131,65,144,61,150,44,150,42,144,37,145,33,137,32,128,34,115,31,102,30,90,29,72,30,57,34,45,41,37,46,32,45,29,41,26,40,21,41,14}
    };
    private static final MayflowerImage[] CUTOUTS = loadCutouts();

    private static MayflowerImage[] loadCutouts() {
        MayflowerImage[] cutouts = new MayflowerImage[4];
        for (int frame = 0; frame < cutouts.length; frame++) {
            MayflowerImage source = new MayflowerImage("images/enemies/mrbell/walk-" + (frame + 1) + ".png");
            MayflowerImage cutout = new MayflowerImage(92, 150);
            Graphics2D mask = cutout.getBufferedImage().createGraphics();
            mask.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Polygon outline = new Polygon();
            int[] points = OUTLINES[frame];
            for (int i = 0; i < points.length; i += 2) outline.addPoint(points[i], points[i + 1]);
            mask.fillPolygon(outline);
            mask.setComposite(AlphaComposite.SrcIn);
            mask.drawImage(source.getBufferedImage(), 0, 0, null);
            mask.dispose();
            cutouts[frame] = cutout;
        }
        return cutouts;
    }

    public void draw(Graphics2D g) {
        if (!alive && flattenedTicks == 0) return;
        int height = alive ? 150 : 25;
        MayflowerImage image = getImage();
        // Use the left-facing version of the same pose without restarting the walk.
        if (direction == -1 && image == CUTOUTS[3]) {
            image = CUTOUTS[1];
        }
        int offset = 24;
        if (image == CUTOUTS[0]) offset = 29;
        else if (image == CUTOUTS[1]) offset = 11;
        g.drawImage(image.getBufferedImage(), getX() - offset, getBottom() - height, 92, height, null);
    }
}
