public class GameLogicTest {
    public static void main(String[] args) {
        World world = new World(1);
        World levelTwo = new World(2);
        if (world.getPlayer().getX() != 120) throw new AssertionError();
        if (levelTwo.getLevel() != 2) throw new AssertionError();
        world.getPlayer().reset();
        if (world.isFinished()) throw new AssertionError();
        System.out.println("Game logic checks passed.");
    }
}
