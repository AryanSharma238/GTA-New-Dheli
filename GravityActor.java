public class GravityActor extends Actor {
    protected double ySpeed;
    protected boolean onGround;
    public GravityActor(int x, int y) { super(x, y); }
    public void fall() { ySpeed = Math.min(ySpeed + 1, 18); y += ySpeed; }
}
