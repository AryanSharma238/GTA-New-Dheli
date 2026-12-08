public abstract class AnimatedActor extends GameActor {
    private Animation animation;
    private int ticks;

    public AnimatedActor(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    protected void setAnimation(Animation next) {
        if (animation != next) {
            animation = next;
            restartAnimation();
        }
    }

    protected void restartAnimation() {
        animation.reset();
        ticks = 0;
        setImage(animation.getNextFrame());
    }

    public void act() {
        if (animation != null) {
            ticks++;
            if (ticks == animation.getFrameRate()) {
                ticks = 0;
                setImage(animation.getNextFrame());
            }
        }
    }
}
