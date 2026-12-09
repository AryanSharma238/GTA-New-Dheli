import java.util.ArrayList;

public abstract class MovableAnimatedActor extends AnimatedActor {
    private boolean facingLeft;

    public MovableAnimatedActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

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
