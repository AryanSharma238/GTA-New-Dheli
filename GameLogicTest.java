public class GameLogicTest {
    public static void main(String[] args) {
        World one = new Level1World();
        World two = new Level2World();
        World three = new Level3World();
        if (one.getPlayer().getX() != 90) throw new AssertionError();
        if (two.isFinished() || three.isFinished()) throw new AssertionError();
        one.getPlayer().onGround = true;
        one.getPlayer().jump();
        if (one.getPlayer().ySpeed >= 0) throw new AssertionError();
        System.out.println("Game logic checks passed.");
    }
}
