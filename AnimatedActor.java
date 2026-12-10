import mayflower.*;

public abstract class AnimatedActor extends GravityActor {

    private Animation animation;

    public AnimatedActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    // Choose Animation
    protected void setAnimation(Animation next) {
        if (animation != next) {
            animation = next;
            animation.reset();
            setImage(animation.getFrame());
        }
    }

    protected void resetAnimation() {
        animation.reset();
    }

    // Update the Frame
    public void act() {
        animation.act();
        if (getImage() != animation.getFrame()) {
            setImage(animation.getFrame());
        }
    }

    public void show(int cameraX) {
        setLocation(getX() - cameraX - 90, getY());
    }
}
