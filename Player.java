import java.util.ArrayList;

public class Player extends GravityActor {
    public static final int WIDTH = 46, HEIGHT = 175;
    public static final int WALK_SPEED = 6, BOOST_SPEED = 22;
    private int previousBottom;
    private boolean facingLeft;
    private final Animation idle = new Animation("images/idle", "idle_", 8);
    private final Animation walkRight = new Animation("images/walk_right", "walk_right_", 8);
    private final Animation walkLeft = new Animation("images/walk_left", "walk_left_", 8);
    private final Animation jumpRight = new Animation("images/jump_right", "jump_right_", 8);
    private final Animation jumpLeft = new Animation("images/jump_left", "jump_left_", 8);

    public Player(int x, int y) {
        super(x, y, WIDTH, HEIGHT);
        place(x, y);
    }


    public void act(boolean left, boolean right, ArrayList<Block> blocks) {
        act(left, right, blocks, WALK_SPEED, null);
    }

    public void act(boolean left, boolean right, ArrayList<Block> blocks, int speed, World world) {
        previousBottom = getBottom();
        boolean moving = left != right;
        if (moving) facingLeft = left;
        int dx = moving ? (left ? -speed : speed) : 0;
        if (!move(dx, blocks, world)) return;
        if (!onGround) setAnimation(facingLeft ? jumpLeft : jumpRight);
        else if (moving) setAnimation(facingLeft ? walkLeft : walkRight);
        else setAnimation(idle);
        super.act();
    }

    public void jump() {
        if (onGround) launch(-19);
    }

    public void place(int x, int y) {
        setLocation(x, y);
        launch(0);
        facingLeft = false;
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
