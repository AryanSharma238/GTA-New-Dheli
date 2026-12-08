import java.awt.*;
import java.util.ArrayList;

public class Player {
    public static final int WIDTH = 46, HEIGHT = 175;
    public static final int WALK_SPEED = 6, BOOST_SPEED = 22;
    private int x, y, previousBottom;
    private double ySpeed, remainder;
    private boolean onGround, facingLeft, moving;
    private final Animation idle = new Animation("images/idle", "idle_", 8);
    private final Animation walkRight = new Animation("images/walk_right", "walk_right_", 8);
    private final Animation walkLeft = new Animation("images/walk_left", "walk_left_", 8);
    private final Animation jumpRight = new Animation("images/jump_right", "jump_right_", 8);
    private final Animation jumpLeft = new Animation("images/jump_left", "jump_left_", 8);
    private Animation current = idle;

    public Player(int x, int y) {
        place(x, y);
    }


    public void act(boolean left, boolean right, ArrayList<Block> blocks) {
        act(left, right, blocks, WALK_SPEED, null);
    }

    public void act(boolean left, boolean right, ArrayList<Block> blocks, int speed, World world) {
        previousBottom = getBottom();
        moving = left != right;
        if (moving) facingLeft = left;
        int dx = moving ? (left ? -speed : speed) : 0;
        for (int i = 0; i < Math.abs(dx); i++) {
            int step = dx > 0 ? 1 : -1;
            x += step;
            if (x < 0 || (world != null && world.isCustom() && x + WIDTH > 960) || blocked(blocks)) {
                x -= step;
                break;
            }
            if (world != null && world.checkContacts(getBottom(), false)) return;
        }
        ySpeed = Math.min(ySpeed + 0.85, 18);
        remainder += ySpeed;
        int dy = (int) remainder;
        remainder -= dy;
        onGround = false;
        for (int i = 0; i < Math.abs(dy); i++) {
            int oldBottom = getBottom();
            int step = dy > 0 ? 1 : -1;
            y += step;
            if (blocked(blocks)) {
                y -= step;
                onGround = step > 0;
                ySpeed = 0;
                remainder = 0;
                break;
            }
            if (world != null && world.checkContacts(oldBottom, step > 0)) return;
        }
        if (!onGround && ySpeed >= 0) {
            y++;
            onGround = blocked(blocks);
            y--;
            if (onGround) { ySpeed = 0; remainder = 0; }
        }
        Animation next = !onGround ? (facingLeft ? jumpLeft : jumpRight)
            : moving ? (facingLeft ? walkLeft : walkRight) : idle;
        if (next != current) { current = next; current.reset(); }
        current.act();
    }

    private boolean blocked(ArrayList<Block> blocks) {
        for (Block block : blocks) if (getBounds().intersects(block.getBounds())) return true;
        return false;
    }

    public void jump() {
        if (onGround) { ySpeed = -19; remainder = 0; onGround = false; }
    }
    public void place(int x, int y) {
        this.x = x;
        this.y = y;
        ySpeed = 0;
        remainder = 0;
        onGround = false;
        moving = false;
        facingLeft = false;
        previousBottom = getBottom();
        current = idle;
        current.reset();
    }
    public void reset() {
        place(120, 520 - HEIGHT);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getBottom() {
        return y + HEIGHT;
    }

    public int getPreviousBottom() {
        return previousBottom;
    }

    public double getYSpeed() {
        return ySpeed;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void bounce(int top) {
        y = top - HEIGHT;
        ySpeed = -13;
        remainder = 0;
        onGround = false;
    }
    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public void draw(Graphics2D g) {
        current.drawArjun(g, x + WIDTH / 2, getBottom());
    }

}
