public class GameLogicTest {
    public static void main(String[] args) {
        World world = new World();
        if (world.getPlayer().getX() != 120) throw new AssertionError();
        world.getPlayer().reset();
        if (world.isFinished()) throw new AssertionError();
        System.out.println("Game logic checks passed.");
    }
}
