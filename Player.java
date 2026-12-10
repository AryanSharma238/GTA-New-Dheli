import java.util.ArrayList;

public class Player extends MovableAnimatedActor {

    public static final int WIDTH = 46, HEIGHT = 175;

    public static final int WALK_SPEED = 6, BOOST_SPEED = 22;

    private int previousBottom;
    private final Animation idle = loadAnimation("idle");
    private final Animation walkRight = loadAnimation("walk_right");
    private final Animation walkLeft = loadAnimation("walk_left");
    private final Animation jumpRight = loadAnimation("jump_right");
    private final Animation jumpLeft = loadAnimation("jump_left");

    private Animation loadAnimation(String name) {
        String[] files = new String[8];
        for (int i = 0; i < files.length; i++) {
            files[i] = "images/" + name + "/" + name + "_0" + (i + 1) + ".png";
        }
        return new Animation(7, files);
    }

    public Player(int x, int y) {
        super(x, y, WIDTH, HEIGHT);
        place(x, y);
    }

    public void act(boolean left, boolean right, ArrayList<Block> blocks) {
        act(left, right, blocks, WALK_SPEED, null);
    }

    public void act(boolean left, boolean right, ArrayList<Block> blocks, int speed, World world) {
        previousBottom = getBottom();

        if (!walk(left, right, speed, blocks, world)) {
            return;
        }

        if (!isOnGround()) {
            setAnimation(jumpLeft, jumpRight);
        } else if (left != right) {
            setAnimation(walkLeft, walkRight);
        } else {
            setAnimation(idle);
        }

        super.act();
    }

    public void jump() {
        if (onGround) {
            launch(-19);
        }
    }

    public void place(int x, int y) {
        setLocation(x, y);
        launch(0);
        faceRight();
        previousBottom = getBottom();
        setAnimation(idle);
        resetAnimation();
    }

    public void reset() {
        place(120, 520 - HEIGHT);
    }

    public int getPreviousBottom() {
        return previousBottom;
    }

    public void bounce(int top) {
        setLocation(x, top - HEIGHT);
        launch(-13);
    }
}
