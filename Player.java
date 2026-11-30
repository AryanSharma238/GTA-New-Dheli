import java.awt.*;
import java.util.ArrayList;

public class Player {
    private int x;
    private int y;
    private double ySpeed;
    private boolean onGround;
    private boolean facingLeft;
    private boolean moving;
    private Animation idle = new Animation("images/idle", "idle_", 8);
    private Animation walkRight = new Animation("images/walk_right", "walk_right_", 8);
    private Animation walkLeft = new Animation("images/walk_left", "walk_left_", 8);
    private Animation jumpRight = new Animation("images/jump_right", "jump_right_", 8);
    private Animation jumpLeft = new Animation("images/jump_left", "jump_left_", 8);

    public Player(int x, int y) { this.x = x; this.y = y; }

    public void act(boolean left, boolean right, ArrayList<Block> blocks) {
        moving = left || right;
        if (left) { x -= 6; facingLeft = true; }
        if (right) { x += 6; facingLeft = false; }
        if (x < 0) x = 0;
        ySpeed = Math.min(ySpeed + 1, 18);
        y += ySpeed;
        onGround = false;
        Rectangle feet = new Rectangle(x + 25, y + 138, 60, 12);
        for (Block block : blocks) {
            if (feet.intersects(block.getBounds()) && ySpeed >= 0) {
                y = block.getY() - 150;
                ySpeed = 0;
                onGround = true;
            }
        }
    }

    public void jump() { if (onGround) { ySpeed = -19; onGround = false; } }
    public void reset() { x = 120; y = 350; ySpeed = 0; }
    public int getX() { return x; }
    public int getBottom() { return y + 150; }
    public double getYSpeed() { return ySpeed; }
    public void bounce() { ySpeed = -13; }
    public Rectangle getBounds() { return new Rectangle(x + 22, y + 12, 70, 135); }

    public void draw(Graphics2D g) {
        if (!onGround) { if (facingLeft) jumpLeft.draw(g, x, y, 110, 150); else jumpRight.draw(g, x, y, 110, 150); }
        else if (moving) { if (facingLeft) walkLeft.draw(g, x, y, 110, 150); else walkRight.draw(g, x, y, 110, 150); }
        else idle.draw(g, x, y, 110, 150);
    }
}
