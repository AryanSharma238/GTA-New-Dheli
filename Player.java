import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class Player extends GravityActor {
    public static final int WIDTH = 46, HEIGHT = 175;
    public static final int WALK_SPEED = 6, BOOST_SPEED = 22;
    private int previousBottom;
    private boolean facingLeft;
    private World world;
    private final Animation idle = makeAnimation("images/idle", "idle_");
    private final Animation walkRight = makeAnimation("images/walk_right", "walk_right_");
    private final Animation walkLeft = makeAnimation("images/walk_left", "walk_left_");
    private final Animation jumpRight = makeAnimation("images/jump_right", "jump_right_");
    private final Animation jumpLeft = makeAnimation("images/jump_left", "jump_left_");

    public Player(int x, int y) {
        super(x, y, WIDTH, HEIGHT);
        place(x, y);
    }


    public void act(boolean left, boolean right, ArrayList<Block> blocks) {
        act(left, right, blocks, WALK_SPEED, null);
    }

    public void act(boolean left, boolean right, ArrayList<Block> blocks, int speed, World world) {
        previousBottom = getBottom();
        this.world = world;
        boolean moving = left != right;
        if (moving) {
            facingLeft = left;
        }
        int distance = moving ? (left ? -speed : speed) : 0;
        int rightEdge = Integer.MAX_VALUE;
        if (world != null && world.isCustom()) {
            rightEdge = 960 - WIDTH;
        }
        if (moveSideways(distance, rightEdge, blocks) || fall(blocks)) {
            return;
        }

        if (!isOnGround()) {
            setAnimation(facingLeft ? jumpLeft : jumpRight);
        } else if (moving) {
            setAnimation(facingLeft ? walkLeft : walkRight);
        } else {
            setAnimation(idle);
        }
        super.act();
    }

    protected boolean touchedSomething(int oldBottom, boolean falling) {
        return world != null && world.checkContacts(oldBottom, falling);
    }

    public void jump() {
        if (isOnGround()) {
            setVerticalSpeed(-19);
        }
    }

    public void place(int x, int y) {
        setLocation(x, y);
        setVerticalSpeed(0);
        facingLeft = false;
        previousBottom = getBottom();
        setAnimation(idle);
        restartAnimation();
    }
    public void reset() {
        place(120, 520 - HEIGHT);
    }

    public int getPreviousBottom() {
        return previousBottom;
    }

    public void bounce(int top) {
        setLocation(getX(), top - HEIGHT);
        setVerticalSpeed(-13);
    }

    private Animation makeAnimation(String folder, String prefix) {
        Animation animation = new Animation(7, Animation.getFrameFiles(folder, prefix, 8));
        animation.trimBottom();
        return animation;
    }

    public void draw(Graphics2D g) {
        BufferedImage image = getImage().getBufferedImage();
        double scale = HEIGHT / 264.0;
        Graphics2D sprite = (Graphics2D) g.create();
        sprite.translate(getX() + WIDTH / 2 - 170 * scale,
                         getBottom() - getImage().getHeight() * scale);
        sprite.scale(scale, scale);
        sprite.drawImage(image, 0, 0, null);
        sprite.dispose();
    }
}
