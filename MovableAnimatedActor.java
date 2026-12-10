import java.util.ArrayList;

/**
 * An animated actor that can walk left and right and remembers which way it
 * is facing, so it can pick the left or right version of an animation.
 */
public abstract class MovableAnimatedActor extends AnimatedActor {
    private boolean facingLeft;

    public MovableAnimatedActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    /**
     * Walks in the direction of the pressed key. If both or neither key is
     * pressed, the actor stands still but gravity still applies.
     *
     * @return false if a hazard reset the actor during the move
     */
    protected boolean walk(boolean left, boolean right, int speed,
                           ArrayList<Block> blocks, World world) {
        int dx = 0;
        if (left && !right) {
            dx = -speed;
            facingLeft = true;
        } else if (right && !left) {
            dx = speed;
            facingLeft = false;
        }
        return move(dx, blocks, world);
    }

    /**
     * Plays the left or right animation depending on the facing direction.
     */
    protected void setAnimation(Animation left, Animation right) {
        if (facingLeft) {
            setAnimation(left);
        } else {
            setAnimation(right);
        }
    }

    protected void faceRight() {
        facingLeft = false;
    }
}
