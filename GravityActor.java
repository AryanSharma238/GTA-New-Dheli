import java.util.ArrayList;

public abstract class GravityActor extends Actor {

    private double ySpeed;
    private double remainder;
    protected boolean onGround;

    public GravityActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    // Movement and Gravity
    protected boolean move(int dx, ArrayList<Block> blocks, World world) {
        if (!moveSideways(dx, blocks, world)) {
            return false;
        }
        return fall(blocks, world);
    }

    // Side Movement
    private boolean moveSideways(int dx, ArrayList<Block> blocks, World world) {
        int step = 1;
        if (dx < 0) {
            step = -1;
        }
        for (int i = 0; i < Math.abs(dx); i++) {
            x += step;
            if (outsideLevel(world) || blocked(blocks)) {
                x -= step;
                break;
            }
            if (touchHazard(world, getBottom(), false)) {
                return false;
            }
        }
        return true;
    }

    private boolean outsideLevel(World world) {
        if (x < 0) {
            return true;
        }
        return world != null && world.isCustom() && x + getWidth() > 960;
    }

    // Fall and Land
    private boolean fall(ArrayList<Block> blocks, World world) {
        ySpeed = Math.min(ySpeed + 0.85, 18);
        remainder += ySpeed;

        int dy = (int) remainder;
        remainder -= dy;
        onGround = false;
        int step = 1;
        if (dy < 0) {
            step = -1;
        }
        for (int i = 0; i < Math.abs(dy); i++) {
            int oldBottom = getBottom();
            y += step;
            if (blocked(blocks)) {

                y -= step;
                onGround = step > 0;
                ySpeed = 0;
                remainder = 0;
                break;
            }

            if (touchHazard(world, oldBottom, step > 0)) {
                return false;
            }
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

    private boolean touchHazard(World world, int oldBottom, boolean falling) {
        return world != null && world.checkContacts(oldBottom, falling);
    }

    // Solid Blocks
    private boolean blocked(ArrayList<Block> blocks) {
        for (Block block : blocks) {
            if (touches(block)) {
                return true;
            }
        }
        return false;
    }

    protected void setYSpeed(double speed) {
        ySpeed = speed;
        remainder = 0;
        onGround = false;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public double getYSpeed() {
        return ySpeed;
    }
}
