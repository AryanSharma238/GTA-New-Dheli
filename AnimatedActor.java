import java.awt.Graphics2D;

/**
 * An actor that is affected by gravity and drawn with an Animation instead of
 * a single picture.
 */
public abstract class AnimatedActor extends GravityActor {
    // The animation that is currently playing
    private Animation animation;

    public AnimatedActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    /**
     * Switches to a new animation. The animation only restarts from its first
     * frame when it is actually different from the one already playing, so
     * calling this every frame does not freeze the animation.
     */
    protected void setAnimation(Animation next) {
        if (animation != next) {
            animation = next;
            animation.reset();
            setImage(animation.getFrame());
        }
    }

    /**
     * Restarts the current animation from its first frame.
     */
    protected void resetAnimation() {
        animation.reset();
    }

    /**
     * Advances the current animation by one tick.
     */
    @Override
    public void act() {
        animation.act();
        if (getImage() != animation.getFrame()) setImage(animation.getFrame());
    }

    /**
     * Draws the current frame centered on the actor, with the sprite's feet
     * lined up with the bottom of the hitbox.
     */
    @Override
    public void draw(Graphics2D g) {
        animation.draw(g, x + getBounds().width / 2, getBottom());
    }
}
