import mayflower.Mayflower;

public class MyMayflower extends Mayflower {
    public MyMayflower() {
        super("GTA New Delhi", 960, 640);
    }

    public void init() {
        setFullScreen(false);
        setWorld(new GameScreen());
        stop();
    }
}
