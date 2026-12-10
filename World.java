import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

/**
 * One playable level: its blocks, enemies, samosas, the player, the camera,
 * health and score. A World is either one of the 3 built-in levels or a
 * custom level made in the Level Creator.
 */
public class World extends mayflower.World {
    // How long (in ticks) a samosa boost lasts, and how long the player is
    // safe after taking damage. The game runs at about 60 ticks per second.
    public static final int BOOST_TICKS = 300, DAMAGE_TICKS = 90;
    private Player player = new Player(120, 345);
    private ArrayList<Block> blocks = new ArrayList<Block>();
    private ArrayList<Enemy> enemies = new ArrayList<Enemy>();
    private ArrayList<Samosa> samosas = new ArrayList<Samosa>();
    private BufferedImage background;
    // cameraX: how far the view has scrolled right
    // finishX: x position of the finish flag
    // maxX: the furthest x the player has reached (used for score and progress)
    private int cameraX, level, finishX, health, boostTicks, damageTicks, maxX;
    // resetCount goes up every time the player is moved back, so other code
    // can tell that a reset happened during a frame
    private int resetCount, stompPoints;
    private boolean finished;
    // Short safe period after bouncing out of lava
    private int rescueTicks;
    // Only used by custom levels made in the Level Creator
    private ArrayList<Block> customBlocks;
    private Point customStart, customFlag;

    /**
     * Creates a custom level from the Level Creator.
     *
     * @param layout  the blocks the user placed
     * @param start   where the player starts (feet position)
     * @param flag    where the finish flag stands
     * @param scenery the background picture
     */
    public World(ArrayList<Block> layout, Point start, Point flag, BufferedImage scenery) {
        customBlocks = new ArrayList<Block>(layout);
        customStart = new Point(start);
        customFlag = new Point(flag);
        background = scenery;
        restart();
    }

    /**
     * Returns true if this level was made in the Level Creator.
     */
    public boolean isCustom() {
        return customBlocks != null;
    }

    /**
     * Creates built-in level 1, 2 or 3 with full health.
     */
    public World(int level) {
        this(level, 5);
    }

    /**
     * Creates built-in level 1, 2 or 3 with the given number of hearts, so
     * health can carry over from the previous level.
     */
    public World(int level, int hearts) {
        this.level = level;
        background = GameRunner.loadImage(level == 1 ? "images/backgrounds/lava-quarry.png"
                                                     : "images/backgrounds/delhi-street.png");
        restart();
        health = hearts;
    }

    /**
     * Rebuilds the level from scratch: puts back every block, enemy and
     * samosa, refills health and clears score and timers.
     */
    public void restart() {
        removeObjects(new ArrayList<mayflower.Actor>(getObjects()));
        blocks.clear();
        enemies.clear();
        samosas.clear();
        if (isCustom()) {
            blocks.addAll(customBlocks);
            finishX = customFlag.x;
        } else if (level == 1) {
            buildLavaLevel();
        } else if (level == 2) {
            buildStreetLevel();
        } else {
            buildRooftopLevel();
        }

        for (Block block : blocks) addObject(block, block.getX(), block.getY());
        for (Enemy enemy : enemies) addObject(enemy, enemy.getX(), enemy.getY());
        for (Samosa samosa : samosas) addObject(samosa, samosa.getX(), samosa.getY());
        addObject(player, player.getX(), player.getY());

        health = 5;
        maxX = isCustom() ? customStart.x : 120;
        cameraX = 0;
        boostTicks = 0;
        damageTicks = 0;
        rescueTicks = 0;
        stompPoints = 0;
        finished = false;
        respawn();
    }

    /**
     * Level 1: platforms over lava. Each row is {x, y, width, height}.
     */
    private void buildLavaLevel() {
        int[][] platforms = {
            {0, 520, 400, 120}, {500, 480, 170, 40}, {780, 410, 180, 40},
            {1050, 490, 200, 40}, {1350, 425, 200, 40}, {1650, 520, 270, 120},
            {2030, 445, 180, 40}, {2320, 380, 180, 40}, {2600, 470, 200, 40},
            {2900, 420, 250, 40}, {3250, 520, 400, 120}
        };
        addBlocks(platforms);
        samosas.add(new Samosa(820, 330));
        samosas.add(new Samosa(1720, 440));
        samosas.add(new Samosa(2940, 340));
        finishX = 3450;
    }

    /**
     * Level 2: a Delhi street with gaps in the road and 3 enemies.
     * Each row is {x, y, width, height}.
     */
    private void buildStreetLevel() {
        int[][] terrain = {
            {0, 550, 1000, 90}, {1120, 550, 900, 90}, {2140, 550, 900, 90},
            {3160, 550, 1240, 90}, {410, 490, 170, 60}, {650, 420, 180, 130},
            {1140, 460, 190, 35}, {1420, 310, 180, 24}, {1750, 450, 170, 100},
            {2260, 480, 180, 70}, {2510, 390, 210, 160}, {2860, 460, 180, 90},
            {3350, 470, 190, 80}, {3660, 400, 180, 150}
        };
        addBlocks(terrain);
        enemies.add(new Enemy(1450, 550));
        enemies.add(new Enemy(2550, 390));
        enemies.add(new Enemy(3980, 550));
        samosas.add(new Samosa(710, 340));
        samosas.add(new Samosa(2310, 400));
        samosas.add(new Samosa(3710, 320));
        finishX = 4260;
    }

    /**
     * Level 3: jumping across rooftops at night with 2 enemies.
     * Each row is {x, y, width, height}.
     */
    private void buildRooftopLevel() {
        int[][] rooftops = {
            {0, 550, 440, 90}, {535, 470, 210, 90}, {850, 395, 200, 75},
            {1155, 320, 205, 75}, {1470, 440, 310, 110}, {1890, 510, 180, 130},
            {2180, 440, 250, 100}, {2540, 355, 210, 110}, {2850, 460, 270, 110},
            {3230, 550, 510, 90}
        };
        addBlocks(rooftops);
        enemies.add(new Enemy(1560, 440));
        enemies.add(new Enemy(2910, 460));
        samosas.add(new Samosa(930, 305));
        samosas.add(new Samosa(2240, 350));
        finishX = 3520;
    }

    /**
     * Turns each {x, y, width, height} row of the 2D array into a Block.
     */
    private void addBlocks(int[][] layout) {
        String[][] tiles = new String[128][900];
        for (int[] block : layout) {
            tiles[block[1] / 5][block[0] / 5] = block[2] + " " + block[3];
        }

        for (int col = 0; col < tiles[0].length; col++) {
            for (int row = 0; row < tiles.length; row++) {
                String tile = tiles[row][col];
                if (tile == null) continue;
                String[] size = tile.split(" ");
                int width = Integer.parseInt(size[0]);
                int height = Integer.parseInt(size[1]);
                blocks.add(new Block(col * 5, row * 5, width, height));
            }
        }
    }

    /**
     * Moves the player back to the start of the level without rebuilding it.
     */
    private void respawn() {
        if (isCustom()) {
            player.place(customStart.x, customStart.y - Player.HEIGHT);
        } else {
            player.place(120, (level == 1 ? 520 : 550) - Player.HEIGHT);
        }
        boostTicks = 0;
        cameraX = 0;
        resetCount++;
    }

    @Override
    public void act() {
        boolean left = mayflower.Mayflower.isKeyDown(java.awt.event.KeyEvent.VK_LEFT);
        boolean right = mayflower.Mayflower.isKeyDown(java.awt.event.KeyEvent.VK_RIGHT);
        act(left, right);
    }

    /**
     * Runs one frame of the game: updates timers and enemies, moves the
     * player, checks what the player is touching and updates progress.
     * Stops early whenever the player is reset or dies, so nothing else
     * happens in the same frame.
     */
    public void act(boolean left, boolean right) {
        if (finished || isDead()) {
            return;
        }
        updateActors();
        int beforeReset = resetCount;
        // Enemies may have walked into the player before the player moved
        if (checkContacts(player.getBottom(), false)) {
            return;
        }
        player.act(left, right, blocks, isPowered() ? Player.BOOST_SPEED : Player.WALK_SPEED, this);
        if (resetCount != beforeReset || isDead()) {
            return;
        }
        checkContacts(player.getBottom(), false);
        if (resetCount != beforeReset || isDead()) {
            return;
        }
        updateProgress();
    }

    /**
     * Counts down every timer and moves samosas and enemies.
     */
    private void updateActors() {
        if (rescueTicks > 0) {
            rescueTicks--;
        }
        if (boostTicks > 0) {
            boostTicks--;
        }
        if (damageTicks > 0) {
            damageTicks--;
        }
        for (Samosa samosa : samosas) {
            samosa.act();
        }
        for (Enemy enemy : enemies) {
            enemy.act();
        }
    }

    /**
     * Records how far the player has gone, scrolls the camera and checks
     * whether the player reached the finish.
     */
    private void updateProgress() {
        maxX = Math.max(maxX, Math.min(player.getX(), finishX));
        if (isCustom()) {
            // Custom levels fit on one screen, so they only need to touch the flag
            Rectangle goal = new Rectangle(customFlag.x, customFlag.y - 128, 45, 128);
            if (player.getBounds().intersects(goal)) {
                finished = true;
            }
        } else {
            // Keep the player about 320 pixels from the left edge of the
            // screen, without scrolling past the start or the end of the level
            cameraX = Math.max(0, Math.min(player.getX() - 320, finishX - 760));
            if (player.getX() >= finishX && player.isOnGround()) {
                finished = true;
            }
        }
    }

    /**
     * Checks everything the player is touching: samosas, falling off the
     * level and enemies.
     *
     * @param oldBottom where the player's feet were before this step
     * @param falling   true if the player is moving down this step
     * @return true if the player was reset or bounced, so the caller should stop
     */
    public boolean checkContacts(int oldBottom, boolean falling) {
        Rectangle body = player.getBounds();
        collectSamosas(body);
        if (checkFall()) {
            return true;
        }
        return checkEnemies(body, oldBottom, falling);
    }

    /**
     * Collects any samosa the player touches and starts the speed boost.
     */
    private void collectSamosas(Rectangle body) {
        for (Samosa samosa : samosas) {
            if (!samosa.isCollected() && body.intersects(samosa.getBounds())) {
                samosa.collect();
                boostTicks = BOOST_TICKS;
            }
        }
    }

    /**
     * Handles falling. In the lava level, touching the lava bounces the
     * player back out without damage. In other levels, falling off the
     * bottom costs a heart (unless boosted) and sends the player back to
     * the start.
     *
     * @return true if the player was moved
     */
    private boolean checkFall() {
        if (level == 1 && player.getBottom() > 580) {
            if (!isPowered()) health--;
            if (!isDead()) bounceFromLava();
            return true;
        }
        if (player.getY() > 700) {
            if (!isPowered()) {
                health--;
            }
            if (!isDead()) {
                respawn();
                damageTicks = DAMAGE_TICKS;
            }
            return true;
        }
        return false;
    }

    /**
     * Checks every enemy the player overlaps. If the player was falling and
     * their feet were above the enemy's head before this step, it counts as
     * a stomp: the enemy is flattened and the player bounces. Any other touch
     * costs a heart, unless the player is boosted or still safe from a
     * recent hit.
     *
     * @return true if the player bounced or died
     */
    private boolean checkEnemies(Rectangle body, int oldBottom, boolean falling) {
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive() || !body.intersects(enemy.getBounds())) {
                continue;
            }
            if (falling && player.getYSpeed() > 0 && oldBottom <= enemy.getY()) {
                enemy.flatten();
                stompPoints += 100;
                player.bounce(enemy.getY());
                return true;
            }
            if (!isPowered() && damageTicks == 0 && rescueTicks == 0) {
                health--;
                damageTicks = DAMAGE_TICKS;
                if (isDead()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Rescues the player from the lava by finding the platform closest to
     * where they fell and bouncing them up onto it.
     */
    private void bounceFromLava() {
        int center = player.getX() + Player.WIDTH / 2;
        Rectangle nearest = null;
        int best = Integer.MAX_VALUE;
        for (Block block : blocks) {
            Rectangle surface = block.getBounds();
            // The closest spot on this platform where the player could stand
            // (clamp the player's center to the platform's usable width)
            int landing = Math.max(surface.x + Player.WIDTH / 2,
                    Math.min(center, surface.x + surface.width - Player.WIDTH / 2));
            int distance = Math.abs(landing - center);
            if (distance < best) {
                nearest = surface;
                best = distance;
            }
        }
        // Keep the player's x inside the chosen platform
        int x = Math.max(nearest.x, Math.min(player.getX(), nearest.x + nearest.width - Player.WIDTH));
        player.place(x, nearest.y - Player.HEIGHT);
        player.bounce(nearest.y);
        rescueTicks = 48;
        resetCount++;
        cameraX = Math.max(0, Math.min(x - 320, finishX - 760));
    }

    public boolean isDead() {
        return health <= 0;
    }

    /**
     * Draws the background, then everything in the level shifted by the
     * camera, then the HUD on top (which does not scroll).
     */
    public void draw(Graphics2D g) {
        g.drawImage(background, 0, 0, 960, 640, null);
        if (level == 3) {
            // Dark blue tint to make the rooftop level look like night
            g.setColor(new Color(15, 25, 61, 110));
            g.fillRect(0, 0, 960, 640);
        }
        Graphics2D scene = (Graphics2D) g.create();
        scene.translate(-cameraX, 0);
        drawGround(scene);
        drawActors(scene);
        if (isCustom()) {
            drawFlag(scene, customFlag.x, customFlag.y);
        } else {
            drawFlag(scene, finishX + Player.WIDTH / 2, level == 1 ? 520 : 550);
        }
        scene.dispose();
        drawHud(g);
    }

    /**
     * Draws the lava (level 1) or the road strip (levels 2 and 3) along the
     * bottom of the screen.
     */
    private void drawGround(Graphics2D scene) {
        if (level == 1) {
            scene.setColor(new Color(157, 49, 23));
            scene.fillRect(cameraX, 580, 960, 60);
        } else if (!isCustom()) {
            scene.setColor(new Color(25, 29, 32));
            scene.fillRect(cameraX, 610, 960, 30);
        }
    }

    /**
     * Draws blocks, samosas, enemies and the player. A yellow glow shows the
     * boost, and the player blinks after taking damage or a lava rescue.
     */
    private void drawActors(Graphics2D scene) {
        for (Block block : blocks) {
            block.draw(scene);
        }
        for (Samosa samosa : samosas) {
            samosa.draw(scene);
        }
        for (Enemy enemy : enemies) {
            enemy.draw(scene);
        }
        if (isPowered()) {
            scene.setColor(new Color(255, 207, 65, 90));
            scene.fillRoundRect(player.getX() - 10, player.getY() - 8, 66, 191, 30, 30);
        }
        // Skip drawing on some frames to make the player blink
        boolean damageVisible = damageTicks == 0 || damageTicks % 10 < 6;
        boolean rescueVisible = rescueTicks == 0 || rescueTicks % 8 < 4;
        if (damageVisible && rescueVisible) {
            player.draw(scene);
        }
    }

    /**
     * Draws the finish flag with its pole bottom at (x, floor).
     */
    static void drawFlag(Graphics2D g, int x, int floor) {
        g.setColor(new Color(35, 35, 35));
        g.fillRect(x, floor - 128, 5, 128);
        g.setColor(new Color(40, 135, 83));
        g.fillPolygon(new int[] {x + 5, x + 53, x + 5},
                      new int[] {floor - 128, floor - 111, floor - 94}, 3);
    }

    /**
     * Draws the top bar: hearts, progress bar, score and pause button.
     */
    private void drawHud(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 960, 36);
        drawHearts(g);
        g.setColor(new Color(65, 65, 65));
        g.fillRect(395, 15, 170, 6);
        g.setColor(Color.WHITE);
        g.fillRect(395, 15, (int) (170 * getProgress()), 6);
        g.setFont(new Font("Dialog", Font.PLAIN, 14));
        g.drawString((int) (100 * getProgress()) + "%", 575, 23);
        g.drawString("Score " + getScore(), 760, 23);
        // Small triangle used as the pause button
        g.fillPolygon(new int[] {923, 935, 923}, new int[] {10, 18, 26}, 3);
    }

    /**
     * Draws 5 hearts: red for health left, gray for health lost. Each heart
     * is two circles on top of a triangle.
     */
    private void drawHearts(Graphics2D g) {
        for (int i = 0; i < 5; i++) {
            int x = 14 + i * 24, y = 10;
            g.setColor(i < health ? new Color(232, 66, 76) : new Color(65, 65, 65));
            g.fillOval(x, y, 10, 10);
            g.fillOval(x + 8, y, 10, 10);
            g.fillPolygon(new int[] {x, x + 18, x + 9}, new int[] {y + 6, y + 6, y + 19}, 3);
        }
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isFinished() {
        return finished;
    }

    public int getLevel() {
        return level;
    }

    public int getHealth() {
        return health;
    }

    /**
     * Score is the furthest distance travelled plus points for stomped enemies.
     */
    public int getScore() {
        return maxX - (isCustom() ? customStart.x : 120) + stompPoints;
    }

    /**
     * Returns how far through the level the player is, from 0.0 to 1.0.
     */
    public double getProgress() {
        if (finished) {
            return 1;
        }
        int start = isCustom() ? customStart.x : 120;
        return (maxX - start) / (double) Math.max(1, finishX - start);
    }

    public boolean isPowered() {
        return boostTicks > 0;
    }

    public int getBoostTicks() {
        return boostTicks;
    }

    public int getDamageTicks() {
        return damageTicks;
    }

    public int getResetCount() {
        return resetCount;
    }

    public int getFinishX() {
        return finishX;
    }

    /**
     * The getters below return copies, so outside code can't change the
     * level's own lists.
     */
    public ArrayList<Block> getBlocks() {
        return new ArrayList<Block>(blocks);
    }

    public ArrayList<Enemy> getEnemies() {
        return new ArrayList<Enemy>(enemies);
    }

    public ArrayList<Samosa> getSamosas() {
        return new ArrayList<Samosa>(samosas);
    }
}
