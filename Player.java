import java.util.ArrayList;

/**
 * The character the user controls. Walks, jumps and picks an animation
 * (idle, walk or jump) based on what it is doing.
 */
public class Player extends MovableAnimatedActor {
    // Hitbox size in pixels
    public static final int WIDTH = 46, HEIGHT = 175;
    // Pixels moved per tick normally, and while boosted by a samosa
    public static final int WALK_SPEED = 6, BOOST_SPEED = 22;
    // Where the feet were at the start of this frame (used to detect stomps)
    private int previousBottom;
    private final Animation idle = loadAnimation("idle");
    private final Animation walkRight = loadAnimation("walk_right");
    private final Animation walkLeft = loadAnimation("walk_left");
    private final Animation jumpRight = loadAnimation("jump_right");
    private final Animation jumpLeft = loadAnimation("jump_left");

    /**
     * Loads the 8 frames from images/name/name_01.png to name_08.png.
     */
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

    /**
     * Moves at normal speed with no world (used by the tests).
     */
    public void act(boolean left, boolean right, ArrayList<Block> blocks) {
        act(left, right, blocks, WALK_SPEED, null);
    }

    /**
     * Moves the player for one frame, then picks the matching animation:
     * jump while in the air, walk while moving, idle while standing still.
     */
    public void act(boolean left, boolean right, ArrayList<Block> blocks, int speed, World world) {
        previousBottom = getBottom();
        // Stop here if a hazard already reset the player during the move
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

    /**
     * Jumps, but only when standing on something (no double jumps).
     */
    public void jump() {
        if (onGround) {
            launch(-19);
        }
    }

    /**
     * Puts the player at (x, y), standing still, facing right and idle.
     */
    public void place(int x, int y) {
        setLocation(x, y);
        launch(0);
        faceRight();
        previousBottom = getBottom();
        setAnimation(idle);
        resetAnimation();
    }

    /**
     * Moves the player back to the default start of a level.
     */
    public void reset() {
        place(120, 520 - HEIGHT);
    }

    public int getPreviousBottom() {
        return previousBottom;
    }

    /**
     * Puts the player's feet on top of something (like a stomped enemy)
     * and bounces upward.
     */
    public void bounce(int top) {
        setLocation(x, top - HEIGHT);
        launch(-13);
    }
}
