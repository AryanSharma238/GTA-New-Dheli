import mayflower.Color;
import mayflower.MayflowerImage;

public class Block extends GameActor {
    public Block(int x, int y, int width, int height) {
        super(x, y, width, height);
        setImage(new MayflowerImage(width, height, new Color(32, 35, 37)));
    }

    public void act() {
    }
}
