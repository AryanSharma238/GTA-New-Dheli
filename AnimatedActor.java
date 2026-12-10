import java.awt.Graphics2D;

public abstract class AnimatedActor extends GravityActor {

    private Animation animation;

    public AnimatedActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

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

    @Override
    public void act() {
        animation.act();
        if (getImage() != animation.getFrame()) setImage(animation.getFrame());
    }

    @Override
    public void draw(Graphics2D g) {
        animation.draw(g, x + getBounds().width / 2, getBottom());
    }
}
