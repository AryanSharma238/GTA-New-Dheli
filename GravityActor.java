import java.awt.Rectangle;
import java.util.ArrayList;

/**
 * An actor that falls with gravity and collides with blocks. Movement is done
 * one pixel at a time, so even at high speed the actor can never skip
 * through a thin wall.
 */
public abstract class GravityActor extends Actor {
    // ySpeed is the vertical speed in pixels per tick (negative means up).
    // remainder keeps the fractional part of the speed between ticks so
    // movement stays smooth even though positions are whole numbers.
    private double ySpeed, remainder;
    protected boolean onGround;

    public GravityActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    /**
     * Moves sideways by dx, then applies gravity.
     *
     * @return false if a hazard reset the player during the move, so the
     *     caller should stop updating this frame
     */
    protected boolean move(int dx, ArrayList<Block> blocks, World world) {
        if (!moveSideways(dx, blocks, world)) {
            return false;
        }
        return fall(blocks, world);
    }

    /**
     * Steps sideways one pixel at a time. If a step goes into a block or off
     * the edge of the level, that step is undone and movement stops.
     */
    private boolean moveSideways(int dx, ArrayList<Block> blocks, World world) {
        int step = Integer.signum(dx);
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

    /**
     * Checks whether the actor has gone past the left edge, or past the
     * right edge of a one-screen custom level.
     */
    private boolean outsideLevel(World world) {
        if (x < 0) {
            return true;
        }
        return world != null && world.isCustom() && x + getBounds().width > 960;
    }

    /**
     * Applies gravity: speeds up by 0.85 each tick (up to 18) and moves
     * down one pixel at a time until hitting a block.
     */
    private boolean fall(ArrayList<Block> blocks, World world) {
        ySpeed = Math.min(ySpeed + 0.85, 18);
        remainder += ySpeed;
        // Move by the whole-number part now and save the rest for next tick
        int dy = (int) remainder;
        remainder -= dy;
        onGround = false;
        int step = Integer.signum(dy);
        for (int i = 0; i < Math.abs(dy); i++) {
            int oldBottom = getBottom();
            y += step;
            if (blocked(blocks)) {
                // Hit something: undo the step. Landing on a block (moving
                // down) means we're on the ground; hitting a ceiling doesn't.
                y -= step;
                onGround = step > 0;
                ySpeed = 0;
                remainder = 0;
                break;
            }
            // Passing oldBottom lets the world tell whether we fell onto an enemy
            if (touchHazard(world, oldBottom, step > 0)) {
                return false;
            }
        }

        // If we didn't move this tick, check whether a block is right under
        // our feet, so standing still still counts as being on the ground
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

    /**
     * Asks the world whether the actor touched an enemy, an item or a hazard.
     */
    private boolean touchHazard(World world, int oldBottom, boolean falling) {
        return world != null && world.checkContacts(oldBottom, falling);
    }

    /**
     * Returns true if the actor overlaps any block.
     */
    private boolean blocked(ArrayList<Block> blocks) {
        Rectangle bounds = getBounds();
        for (Block block : blocks) {
            if (bounds.intersects(block.getBounds())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Sets the vertical speed directly. A negative speed sends the actor up
     * (used for jumping and bouncing).
     */
    protected void launch(double speed) {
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
