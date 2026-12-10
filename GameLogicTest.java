import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import javax.imageio.ImageIO;

/**
 * Automatic checks for the game. Run main() and it plays through physics,
 * health, enemies, score, menus and level routes by calling the game's
 * methods directly. It prints PASS if every check succeeds, or stops at the
 * first failed check with a message saying what went wrong.
 */
public class GameLogicTest {
    // How many checks have run
    private static int checks;

    /**
     * Fails the test run with the message if value is false.
     */
    private static void check(boolean value, String message) {
        checks++;
        if (!value) {
            throw new AssertionError(message);
        }
    }

    /**
     * Runs the world for count frames with no keys pressed.
     */
    private static void tick(World world, int count) {
        for (int i = 0; i < count; i++) {
            world.act(false, false);
        }
    }

    // Helpers that fake keyboard and mouse events

    private static void press(MyMayflower game, int key) {
        game.keyPressed(new KeyEvent(game, KeyEvent.KEY_PRESSED, 0, 0, key, KeyEvent.CHAR_UNDEFINED));
    }

    private static void release(MyMayflower game, int key) {
        game.keyReleased(new KeyEvent(game, KeyEvent.KEY_RELEASED, 0, 0, key, KeyEvent.CHAR_UNDEFINED));
    }

    private static void tap(MyMayflower game, int key) {
        press(game, key);
        release(game, key);
    }

    private static void click(MyMayflower game, int x, int y) {
        game.mousePressed(new MouseEvent(game, MouseEvent.MOUSE_PRESSED, 0, 0, x, y, 1, false));
    }

    private static void drag(MyMayflower game, int fromX, int fromY, int x, int y) {
        click(game, fromX, fromY);
        game.mouseReleased(new MouseEvent(game, MouseEvent.MOUSE_RELEASED, 0, 0, x, y, 1, false));
    }

    /**
     * Standing, jumping, landing, walls, ceilings and walking off platforms.
     */
    private static void physics() {
        ArrayList<Block> blocks = new ArrayList<Block>();
        blocks.add(new Block(0, 520, 2000, 100));
        Player p = new Player(120, 345);
        for (int i = 0; i < 200; i++) {
            p.act(false, false, blocks);
        }
        check(p.getBottom() == 520 && p.isOnGround(), "Stable floor, no floating or spontaneous jump");
        check(p.getBounds().height == 175, "175 pixel character body");

        p.jump();
        int highest = p.getY();
        for (int i = 0; i < 60; i++) {
            p.act(false, false, blocks);
            highest = Math.min(highest, p.getY());
        }
        check(highest < 150 && p.getBottom() == 520, "Jump and land");

        // A one-pixel-wide wall
        blocks.add(new Block(250, 0, 1, 520));
        for (int i = 0; i < 30; i++) {
            p.act(false, true, blocks, Player.BOOST_SPEED, null);
        }
        check(p.getX() + Player.WIDTH == 250, "Boost cannot tunnel through one-pixel wall");
        p.act(true, false, blocks);
        check(p.getX() == 198, "Can move away from wall without sticking");
        p.place(260, 345);
        for (int i = 0; i < 20; i++) {
            p.act(true, false, blocks, Player.BOOST_SPEED, null);
        }
        check(p.getX() == 251, "Left-facing wall collision");

        // Replace the wall with a low ceiling
        blocks.remove(1);
        blocks.add(new Block(100, 270, 200, 20));
        p.place(120, 345);
        p.act(false, false, blocks);
        p.jump();
        int minY = 345;
        for (int i = 0; i < 60; i++) {
            p.act(false, false, blocks);
            minY = Math.min(minY, p.getY());
        }
        check(minY == 290 && p.getBottom() == 520, "Ceiling stops head and returns to floor");

        p.place(120, 20);
        for (int i = 0; i < 60; i++) {
            p.act(false, false, blocks);
        }
        check(p.getBottom() == 270 && p.isOnGround(), "Solid platform top");
        for (int i = 0; i < 70; i++) {
            p.act(false, true, blocks);
        }
        check(p.getBottom() == 520, "Walk off platform and land on floor");
    }

    /**
     * Hearts, damage cooldown, samosa boost, lava rescue and falling in gaps.
     */
    private static void healthAndPower() {
        World w = new World(2);
        Player p = w.getPlayer();
        tick(w, 1);
        check(w.getHealth() == 5, "Five starting hearts");

        Enemy e = w.getEnemies().get(0);
        Rectangle b = e.getBounds();
        p.place(b.x, 550 - Player.HEIGHT);
        w.checkContacts(p.getBottom(), false);
        check(w.getHealth() == 4 && w.getDamageTicks() == 90, "Side damage and cooldown");
        for (int i = 0; i < 50; i++) {
            w.checkContacts(p.getBottom(), false);
        }
        check(w.getHealth() == 4, "Repeated contact respects cooldown");

        p.place(120, 375);
        tick(w, 90);
        for (int hit = 0; hit < 4; hit++) {
            e = w.getEnemies().get(0);
            b = e.getBounds();
            p.place(b.x, 375);
            w.checkContacts(p.getBottom(), false);
            if (hit < 3) {
                p.place(120, 375);
                tick(w, 90);
            }
        }
        check(w.getHealth() == 0 && w.isDead(), "Zero hearts ends the run");
        w.restart();
        check(w.getHealth() == 5 && w.getEnemies().get(0).isAlive(), "Retry restores hearts and enemies");

        Samosa s = w.getSamosas().get(0);
        b = s.getBounds();
        p.place(b.x, b.y);
        w.checkContacts(p.getBottom(), false);
        check(w.isPowered() && w.getBoostTicks() == 300 && s.isCollected(),
                "Samosa pickup starts 4.8-second boost");
        e = w.getEnemies().get(0);
        b = e.getBounds();
        p.place(b.x, 375);
        w.checkContacts(p.getBottom(), false);
        check(w.getHealth() == 5, "Boost grants enemy invincibility");
        p.place(120, 375);
        int x = p.getX();
        w.act(false, true);
        check(p.getX() - x == 22, "Immense speed is 22 pixels per tick");
        tick(w, 298);
        check(w.getBoostTicks() == 1, "Boost lasts exactly 300 active ticks");
        tick(w, 1);
        check(!w.isPowered(), "Boost expires");
        x = p.getX();
        w.act(false, true);
        check(p.getX() - x == 6, "Normal speed restored");
        w.restart();
        check(!w.getSamosas().get(0).isCollected(), "Restart restores collectibles");

        s = new Samosa(100, 200);
        int low = 200, high = 200;
        for (int i = 0; i < 200; i++) {
            s.act();
            low = Math.min(low, s.getY());
            high = Math.max(high, s.getY());
        }
        check(low == 193 && high == 207, "Subtle seven-pixel bobbing");

        World lava = new World(1);
        p = lava.getPlayer();
        p.place(480, 500);
        lava.act(false, false);
        check(lava.getHealth() == 4 && p.getX() == 500 && p.getYSpeed() < 0,
                "Lava costs one heart and bounces to the nearest platform");
        s = lava.getSamosas().get(0);
        b = s.getBounds();
        p.place(b.x, b.y);
        lava.checkContacts(p.getBottom(), false);
        p.place(450, 500);
        lava.act(false, false);
        check(lava.getHealth() == 4 && p.getYSpeed() < 0 && lava.isPowered(),
                "Lava rescue keeps the current boost");
        World lastHeart = new World(1, 1);
        lastHeart.getPlayer().place(480, 500);
        lastHeart.act(false, false);
        check(lastHeart.isDead(), "Lava can take the last heart");

        w = new World(2);
        p = w.getPlayer();
        p.place(1050, 710);
        w.act(false, false);
        check(w.getHealth() == 4 && p.getX() == 120, "Falling into road gap rescues");
    }

    /**
     * Stomping enemies, scoring, progress and enemy patrol routes.
     */
    private static void enemiesAndScore() {
        World w = new World(2);
        Player p = w.getPlayer();
        Enemy e = w.getEnemies().get(2);
        Rectangle b = e.getBounds();
        p.place(b.x, b.y - Player.HEIGHT - 25);
        for (int i = 0; i < 15 && e.isAlive(); i++) {
            w.act(false, false);
        }
        check(!e.isAlive() && p.getYSpeed() < 0 && w.getHealth() == 5,
                "Falling top crossing defeats Bell and bounces harmlessly");
        check(w.getScore() == p.getX() - 120 + 100, "A stomp adds 100 score points");
        w.act(false, false);
        check(w.getScore() == p.getX() - 120 + 100, "A defeated enemy only scores once");

        w = new World(2);
        p = w.getPlayer();
        e = w.getEnemies().get(0);
        b = e.getBounds();
        p.place(b.x, b.y - Player.HEIGHT + 12);
        w.checkContacts(b.y + 11, true);
        check(e.isAlive() && w.getHealth() == 4, "Near-top side overlap is not a stomp");

        w = new World(2);
        p = w.getPlayer();
        tick(w, 1);
        for (int i = 0; i < 30; i++) {
            w.act(false, true);
        }
        int score = w.getScore();
        for (int i = 0; i < 30; i++) {
            w.act(true, false);
        }
        check(w.getScore() == score, "Walking back never decreases score");
        for (int i = 0; i < 30; i++) {
            w.act(false, true);
        }
        check(w.getScore() == score, "Backtracking never farms distance");
        p.place(1050, 710);
        w.act(false, false);
        check(w.getScore() == score, "Hazard rescue preserves run maximum");
        w.restart();
        check(w.getScore() == 0 && w.getProgress() == 0, "Full restart clears distance");
        p.place(w.getFinishX(), 550 - Player.HEIGHT);
        tick(w, 2);
        check(w.isFinished() && w.getProgress() == 1, "Finish requires ground and gives full progress");

        // Every enemy must patrol on solid ground without walking into blocks
        for (int level = 2; level <= 3; level++) {
            World route = new World(level);
            ArrayList<Block> blocks = route.getBlocks();
            for (Enemy bell : route.getEnemies()) {
                int start = bell.getX();
                int left = start;
                int right = start;
                boolean clear = true;
                for (int i = 0; i < 80; i++) {
                    bell.act();
                    Rectangle body = bell.getBounds();
                    boolean supported = false;
                    for (Block block : blocks) {
                        Rectangle ground = block.getBounds();
                        if (body.intersects(ground)) {
                            clear = false;
                        }
                        if (body.y + body.height == ground.y && body.x >= ground.x
                                && body.x + body.width <= ground.x + ground.width) {
                            supported = true;
                        }
                    }
                    if (!supported) {
                        clear = false;
                    }
                    left = Math.min(left, body.x);
                    right = Math.max(right, body.x);
                }
                check(clear, "Whole patrol stays on clear ground");
                check(left == start - 40 && right == start + 40, "Enemy patrols around its spawn");
            }
        }
    }

    /**
     * Menus, the Level Creator, pausing, focus loss and moving between levels.
     */
    private static void inputAndMenus() throws Exception {
        MyMayflower g = new MyMayflower(false);
        g.setSize(960, 640);
        check(g.getScreenName().equals("TITLE"), "Home screen");
        tap(g, KeyEvent.VK_SPACE);
        check(g.getScreenName().equals("SELECT"), "Space opens level selection");

        // Level Creator
        click(g, 400, 410);
        check(g.getScreenName().equals("EDIT"), "Level creator opens");
        click(g, 900, 20);
        check(g.getScreenName().equals("EDIT"), "Play requires placed start and flag");
        drag(g, 120, 600, 80, 530);
        drag(g, 450, 600, 80, 490);
        drag(g, 600, 600, 200, 490);
        click(g, 900, 20);
        check(g.getScreenName().equals("PLAY") && g.getWorld().isCustom(), "Play the custom layout");
        check(g.getWorld().getBlocks().size() == 1
                && g.getWorld().getBlocks().get(0).getBounds().x == 80,
                "Only user-placed floor exists");
        g.getWorld().getPlayer().place(200, 520 - Player.HEIGHT);
        g.actionPerformed(null);
        check(g.getScreenName().equals("WIN"), "Placed flag completes custom level");
        tap(g, KeyEvent.VK_SPACE);
        check(g.getScreenName().equals("EDIT"), "Finish returns to editor");
        drag(g, 850, 600, 100, 530);
        tap(g, KeyEvent.VK_ENTER);
        check(g.getWorld().getBlocks().isEmpty(), "Eraser removes the floor");
        click(g, 865, 18);
        check(g.getScreenName().equals("EDIT"), "Creator returns directly to editing");
        tap(g, KeyEvent.VK_ESCAPE);

        // Jumping and pausing
        tap(g, KeyEvent.VK_1);
        check(g.getWorld().getLevel() == 1, "Keyboard level one");
        press(g, KeyEvent.VK_UP);
        for (int i = 0; i < 100; i++) {
            press(g, KeyEvent.VK_UP);
            g.actionPerformed(null);
        }
        check(g.getWorld().getPlayer().isOnGround(), "Held/repeated UP cannot cause automatic jumps");
        release(g, KeyEvent.VK_UP);
        tap(g, KeyEvent.VK_UP);
        g.actionPerformed(null);
        check(!g.getWorld().getPlayer().isOnGround(), "New UP press jumps");
        tap(g, KeyEvent.VK_P);
        check(g.getScreenName().equals("PAUSE"), "P pauses");
        int y = g.getWorld().getPlayer().getY();
        for (int i = 0; i < 20; i++) {
            g.actionPerformed(null);
        }
        check(g.getWorld().getPlayer().getY() == y, "Pause freezes simulation");
        click(g, 400, 375);
        check(g.getScreenName().equals("TITLE"), "Pause Home button");

        // Mouse menus and focus loss
        tap(g, KeyEvent.VK_SPACE);
        click(g, 500, 265);
        check(g.getWorld().getLevel() == 2 && g.getScreenName().equals("PLAY"), "Mouse level two");
        press(g, KeyEvent.VK_D);
        g.actionPerformed(null);
        g.focusLost(new FocusEvent(g, FocusEvent.FOCUS_LOST));
        check(g.getScreenName().equals("PAUSE"), "Focus loss automatically pauses");
        tap(g, KeyEvent.VK_P);
        int x = g.getWorld().getPlayer().getX();
        g.actionPerformed(null);
        check(g.getWorld().getPlayer().getX() == x, "Focus loss clears movement");
        release(g, KeyEvent.VK_D);
        press(g, KeyEvent.VK_D);
        g.actionPerformed(null);
        check(g.getWorld().getPlayer().getX() > x, "Movement resumes after fresh press");
        tap(g, KeyEvent.VK_R);
        g.actionPerformed(null);
        check(g.getWorld().getPlayer().getX() == 120, "Reset clears held movement");
        release(g, KeyEvent.VK_D);
        click(g, 929, 18);
        check(g.getScreenName().equals("PAUSE"), "Top pause arrow");
        click(g, 400, 290);
        check(g.getScreenName().equals("PLAY"), "Continue button");

        // Winning and moving on
        Rectangle bell = g.getWorld().getEnemies().get(0).getBounds();
        g.getWorld().getPlayer().place(bell.x, 375);
        g.actionPerformed(null);
        check(g.getWorld().getHealth() == 4, "Side contact before level advance");
        g.getWorld().getPlayer().place(g.getWorld().getFinishX(), 375);
        g.actionPerformed(null);
        check(g.getScreenName().equals("WIN"), "Play to win transition");
        tap(g, KeyEvent.VK_SPACE);
        check(g.getWorld().getLevel() == 3, "Win opens mystery level");
        check(g.getWorld().getHealth() == 4, "Remaining hearts carry forward");
        g.getWorld().getPlayer().place(g.getWorld().getFinishX(), 375);
        g.actionPerformed(null);
        tap(g, KeyEvent.VK_SPACE);
        check(g.getScreenName().equals("SELECT"), "Final win returns to selector");
        tap(g, KeyEvent.VK_1);
        check(g.getWorld().getHealth() == 5 && g.getWorld().getScore() == 0,
                "New level clears old run state");
    }

    /**
     * Checks that every platform in the level can be reached from the one
     * before it with a normal jump. For each pair of platforms, it tries
     * jumping from several spots near the edge and steers right toward the
     * next platform.
     */
    private static void parkourReachability(int level) {
        World w = new World(level);
        ArrayList<Block> platforms = w.getBlocks();
        for (int n = 0; n < platforms.size() - 1; n++) {
            Rectangle from = platforms.get(n).getBounds();
            Rectangle to = platforms.get(n + 1).getBounds();
            boolean reachable = false;
            for (int start = from.x + from.width - 100; start <= from.x + from.width - Player.WIDTH; start += 6) {
                Player p = new Player(start, from.y - Player.HEIGHT);
                p.act(false, false, platforms);
                p.jump();
                for (int t = 0; t < 70; t++) {
                    boolean right = p.getX() < to.x + to.width - Player.WIDTH - 12;
                    p.act(false, right, platforms);
                    if (p.isOnGround() && p.getBottom() == to.y
                            && p.getX() + Player.WIDTH > to.x && p.getX() < to.x + to.width) {
                        reachable = true;
                        break;
                    }
                    if (p.getY() > 640) {
                        break;
                    }
                }
                if (reachable) {
                    break;
                }
            }
            check(reachable, "Level " + level + " jump " + n + " reachable without boost");
        }
    }

    /**
     * Saves screenshots of several screens into the given folder.
     */
    private static void render(String folder) throws Exception {
        new File(folder).mkdirs();
        MyMayflower game = new MyMayflower(false);
        game.setSize(960, 640);
        save(game, folder + "/title.png");
        tap(game, KeyEvent.VK_SPACE);
        save(game, folder + "/selector.png");
        tap(game, KeyEvent.VK_1);
        save(game, folder + "/level1.png");
        tap(game, KeyEvent.VK_P);
        save(game, folder + "/pause.png");
        click(game, 400, 375);
        tap(game, KeyEvent.VK_SPACE);
        tap(game, KeyEvent.VK_2);
        game.getWorld().getPlayer().place(1350, 375);
        game.actionPerformed(null);
        save(game, folder + "/level2.png");
    }

    /**
     * Draws the game into an image and writes it to a PNG file.
     */
    private static void save(MyMayflower game, String path) throws Exception {
        BufferedImage image = new BufferedImage(960, 640, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        game.paint(g);
        g.dispose();
        ImageIO.write(image, "png", new File(path));
    }

    /**
     * Runs every test. Pass a folder name as an argument to also save
     * screenshots there.
     */
    public static void main(String[] args) throws Exception {
        physics();
        healthAndPower();
        enemiesAndScore();
        inputAndMenus();
        parkourReachability(1);
        parkourReachability(3);
        if (args.length > 0) {
            render(args[0]);
        }
        System.out.println("PASS: " + checks + " gameplay, collision, input, menu and route checks.");
    }
}
