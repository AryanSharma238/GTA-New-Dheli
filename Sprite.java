import mayflower.Color;
import mayflower.MayflowerImage;

public class Sprite extends mayflower.Actor {
    public Sprite(String file) {
        setImage(file);
    }

    public Sprite(int width, int height, Color color) {
        setImage(new MayflowerImage(width, height, color));
    }

    public void act() {
    }
}
