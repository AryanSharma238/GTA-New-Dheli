public class GameLogicTest {
    public static void main(String[] args) {
        ScrollingWorld levelOne = new ScrollingWorld(1);
        ScrollingWorld levelTwo = new ScrollingWorld(2);
        ScrollingWorld levelThree = new ScrollingWorld(3);
        if (levelOne.blocks.size() != 6 || levelTwo.blocks.size() != 6 || levelThree.blocks.size() != 6) throw new AssertionError();
        levelOne.player.onGround = true;
        levelOne.player.jump();
        if (levelOne.player.vy >= 0) throw new AssertionError();
        System.out.println("Game logic checks passed.");
    }
}
