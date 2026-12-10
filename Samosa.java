import mayflower.MayflowerImage;

public class Samosa extends Actor {



    private int tick;
    private boolean collected;

    // Samosa Image
    public Samosa(int x, int y) {
        super(x, y, 44, 40);
        MayflowerImage image = new MayflowerImage("images/items/samosa.png");
        image.scale(44, 40);
        setImage(image);
    }

    // Float and Collect
    public void act() {
        tick++;
    }

    public int getY() {
        return y + (int) Math.round(Math.sin(tick * 0.055) * 7);
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        collected = true;
    }

    public void show(int cameraX) {
        if (collected) {
            setLocation(-200, -200);
        } else {
            super.show(cameraX);
        }
    }
}
