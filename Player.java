import java.awt.*;
import java.util.ArrayList;

public class Player extends GravityActor {
    private Animation walkRight = new Animation("images/walk_right", "walk_right_");
    private Animation walkLeft = new Animation("images/walk_left", "walk_left_");
    private boolean facingLeft;
    public Player(int x, int y) { super(x, y); }
    public void act(boolean left, boolean right, ArrayList<Block> blocks) {
        if (left) { x -= 5; facingLeft = true; }
        if (right) { x += 5; facingLeft = false; }
        if (x < 0) x = 0;
        fall();
        onGround = false;
        Rectangle feet = new Rectangle(x + 18, y + 102, 46, 10);
        for (Block block : blocks) {
            if (feet.intersects(block.getBounds()) && ySpeed >= 0) {
                y = block.getY() - 112;
                ySpeed = 0;
                onGround = true;
            }
        }
    }
    public void jump() { if (onGround) { ySpeed = -18; onGround = false; } }
    public void draw(Graphics2D g) {
        if (facingLeft) walkLeft.draw(g, x, y, 82, 112);
        else walkRight.draw(g, x, y, 82, 112);
    }
}
