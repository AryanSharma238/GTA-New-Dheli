import java.awt.*;
import java.util.ArrayList;

public class Player {
    private final int width = 70;
    private final int height = 210;
    private int x, y, previousBottom;
    private double ySpeed;
    private boolean onGround, facingLeft, moving;
    private Animation idle = new Animation("images/idle", "idle_", 8);
    private Animation walkRight = new Animation("images/walk_right", "walk_right_", 8);
    private Animation walkLeft = new Animation("images/walk_left", "walk_left_", 8);
    private Animation jumpRight = new Animation("images/jump_right", "jump_right_", 8);
    private Animation jumpLeft = new Animation("images/jump_left", "jump_left_", 8);

    public Player(int x, int y) { this.x = x; this.y = Math.min(y, 520 - height); }

    public void act(boolean left, boolean right, ArrayList<Block> blocks) {
        previousBottom = getBottom();
        moving = left != right;
        int dx = 0;
        if (left) { dx -= 7; facingLeft = true; }
        if (right) { dx += 7; facingLeft = false; }
        for (int i = 0; i < Math.abs(dx); i++) {
            int step = dx > 0 ? 1 : -1;
            x += step;
            if (x < 0 || blocked(blocks)) { x -= step; break; }
        }
        ySpeed = Math.min(ySpeed + 1, 20);
        int dy = (int)ySpeed;
        onGround = false;
        for (int i = 0; i < Math.abs(dy); i++) {
            int step = dy > 0 ? 1 : -1;
            y += step;
            if (blocked(blocks)) {
                y -= step;
                onGround = step > 0;
                ySpeed = 0;
                break;
            }
        }
    }

    private boolean blocked(ArrayList<Block> blocks) {
        for (Block block : blocks)
            if (getBounds().intersects(block.getBounds())) return true;
        return false;
    }

    public void jump() { if (onGround) { ySpeed = -24; onGround = false; } }
    public void reset() { x = 120; y = 520 - height; ySpeed = 0; onGround = false; previousBottom = 520; }
    public int getX() { return x; }
    public int getBottom() { return y + height; }
    public int getPreviousBottom() { return previousBottom; }
    public double getYSpeed() { return ySpeed; }
    public void bounce() { ySpeed = -17; onGround = false; }
    public void bounce(int top) { y = top - height; bounce(); }
    public Rectangle getBounds() { return new Rectangle(x, y, width, height); }

    public void draw(Graphics2D g) {
        if (!onGround) { if (facingLeft) jumpLeft.draw(g, x, y, width, height); else jumpRight.draw(g, x, y, width, height); }
        else if (moving) { if (facingLeft) walkLeft.draw(g, x, y, width, height); else walkRight.draw(g, x, y, width, height); }
        else idle.draw(g, x, y, width, height);
    }
}
