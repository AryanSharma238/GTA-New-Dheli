import java.awt.Rectangle;
import java.util.ArrayList;

public abstract class GravityActor extends AnimatedActor {
    private double ySpeed, remainder;
    protected boolean onGround;

    public GravityActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    protected boolean move(int dx, ArrayList<Block> blocks, World world) {
        for (int i = 0; i < Math.abs(dx); i++) {
            int step = dx > 0 ? 1 : -1;
            x += step;
            if (x < 0 || (world != null && world.isCustom() && x + getBounds().width > 960) || blocked(blocks)) {
                x -= step;
                break;
            }
            if (world != null && world.checkContacts(getBottom(), false)) return false;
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
            if (world != null && world.checkContacts(oldBottom, step > 0)) return false;
        }
        if (!onGround && ySpeed >= 0) {
            y++;
            onGround = blocked(blocks);
            y--;
            if (onGround) {
                ySpeed = 0;
                remainder = 0;
            }
        }
        return true;
    }

    private boolean blocked(ArrayList<Block> blocks) {
        Rectangle bounds = getBounds();
        for (Block block : blocks) {
            if (bounds.intersects(block.getBounds())) return true;
        }
        return false;
    }

    protected void launch(double speed) {
        ySpeed = speed;
        remainder = 0;
        onGround = false;
    }

    public boolean isOnGround() { return onGround; }
    public double getYSpeed() { return ySpeed; }
}
