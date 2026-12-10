import java.util.ArrayList;

public class Player extends MovableAnimatedActor {

    public static final int WIDTH = 46;
    public static final int HEIGHT = 175;

    public static final int WALK_SPEED = 6;
    public static final int BOOST_SPEED = 22;

    private final Animation idleRight = loadAnimation("idle");
    private final Animation idleLeft = loadAnimation("idle");
    private final Animation walkRight = loadAnimation("walk_right");
    private final Animation walkLeft = loadAnimation("walk_left");
    private final Animation jumpRight = loadAnimation("jump_right");
    private final Animation jumpLeft = loadAnimation("jump_left");

    // Player Animations
    private Animation loadAnimation(String name) {
        String[] files = new String[8];
        for (int i = 0; i < files.length; i++) {
            files[i] = "images/game/" + name + "_0" + (i + 1) + ".png";
        }
        return new Animation(7, files);
    }

    public Player(int x, int y) {
        super(x, y, WIDTH, HEIGHT);
        idleLeft.mirror();
        place(x, y);
    }

    public void act(boolean left, boolean right, ArrayList<Block> blocks) {
        act(left, right, blocks, WALK_SPEED, null);
    }

    // Player Movement
    public void act(boolean left, boolean right, ArrayList<Block> blocks, int speed, World world) {

        if (!walk(left, right, speed, blocks, world)) {
            return;
        }

        if (!isOnGround()) {
            setAnimation(jumpLeft, jumpRight);
        } else if (left != right) {
            setAnimation(walkLeft, walkRight);
        } else {
            setAnimation(idleLeft, idleRight);
        }

        super.act();
    }

    // Jump and Bounce
    public void jump() {
        if (onGround) {
            setYSpeed(-19);
        }
    }

    public void place(int x, int y) {
        placeAt(x, y);
        setYSpeed(0);
        faceRight();
        setAnimation(idleRight);
        resetAnimation();
    }

    public void bounce(int top) {
        placeAt(x, top - HEIGHT);
        setYSpeed(-13);
    }
}
