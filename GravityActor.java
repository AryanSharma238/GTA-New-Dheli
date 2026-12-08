import java.util.ArrayList;

public abstract class GravityActor extends AnimatedActor {
    private double ySpeed, remainder;
    private boolean onGround;

    public GravityActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    protected boolean moveSideways(int distance, int rightEdge, ArrayList<Block> blocks) {
        int step = distance > 0 ? 1 : -1;
        for (int i = 0; i < Math.abs(distance); i++) {
            move(step, 0);
            if (getX() < 0 || getX() > rightEdge || isBlocked(blocks)) {
                move(-step, 0);
                break;
            }
            if (touchedSomething(getBottom(), false)) {
                return true;
            }
        }
        return false;
    }

    protected boolean fall(ArrayList<Block> blocks) {
        ySpeed = Math.min(ySpeed + 0.85, 18);
        remainder += ySpeed;
        int distance = (int) remainder;
        remainder -= distance;
        int step = distance > 0 ? 1 : -1;
        onGround = false;
        for (int i = 0; i < Math.abs(distance); i++) {
            int oldBottom = getBottom();
            move(0, step);
            if (isBlocked(blocks)) {
                move(0, -step);
                setVerticalSpeed(0);
                onGround = step > 0;
                break;
            }
            if (touchedSomething(oldBottom, step > 0)) {
                return true;
            }
        }
        if (!onGround && ySpeed >= 0) {
            move(0, 1);
            boolean groundBelow = isBlocked(blocks);
            move(0, -1);
            if (groundBelow) {
                setVerticalSpeed(0);
                onGround = true;
            }
        }
        return false;
    }

    private boolean isBlocked(ArrayList<Block> blocks) {
        for (Block block : blocks) {
            if (isTouching(block)) {
                return true;
            }
        }
        return false;
    }

    protected boolean touchedSomething(int oldBottom, boolean falling) {
        return false;
    }

    protected void setVerticalSpeed(double speed) {
        ySpeed = speed;
        remainder = 0;
        onGround = false;
    }

    public double getYSpeed() {
        return ySpeed;
    }

    public boolean isOnGround() {
        return onGround;
    }
}
