import java.util.ArrayList;
import mayflower.Color;
import mayflower.Keyboard;
import mayflower.Mayflower;
import mayflower.MayflowerImage;
import mayflower.MouseInfo;

public class World extends mayflower.World {

    public static final int BOOST_TICKS = 300;
    public static final int DAMAGE_TICKS = 90;
    private Player player = new Player(120, 345);
    private ArrayList<Block> blocks = new ArrayList<Block>();
    private ArrayList<Enemy> enemies = new ArrayList<Enemy>();
    private ArrayList<Samosa> samosas = new ArrayList<Samosa>();
    private int cameraX;
    private int level;
    private int finishX;
    private int health;
    private int boostTicks;
    private int damageTicks;
    private int maxX;
    private int bonus;
    private int rescueTicks;
    private boolean finished;
    private boolean rescued;

    private ArrayList<Block> customBlocks;
    private int[] customStart;
    private int[] customFlag;
    private GameScreen editor;
    private Sprite flag;
    private Sprite progressBar;
    private int barWidth;

    public World(ArrayList<Block> layout, int[] start, int[] flag,
                 MayflowerImage scenery, GameScreen editor) {
        customBlocks = layout;
        customStart = start;
        customFlag = flag;
        this.editor = editor;
        setBackground(scenery);
        restart();
    }

    public boolean isCustom() {
        return customBlocks != null;
    }

    public World(int level) {
        this(level, 5);
    }

    public World(int level, int hearts) {
        this.level = level;
        String file = "delhi-street.png";
        if (level == 1) {
            file = "lava-quarry.png";
        }
        setBackground(GameScreen.loadBackground(file));
        restart();
        health = hearts;
    }

    public void restart() {
        removeObjects(new ArrayList<mayflower.Actor>(getObjects()));
        blocks.clear();
        enemies.clear();
        samosas.clear();
        if (isCustom()) {
            blocks.addAll(customBlocks);
            finishX = customFlag[0];
        } else if (level == 1) {
            buildLavaLevel();
        } else if (level == 2) {
            buildStreetLevel();
        } else {
            buildRooftopLevel();
        }

        if (level == 1) {
            addObject(new Sprite(960, 60, new Color(157, 49, 23)), 0, 580);
        }
        if (level == 3) {
            addObject(new Sprite(960, 640, new Color(15, 25, 61, 110)), 0, 0);
        }
        flag = new Sprite("images/game/flag.png");
        addObject(flag, 0, 0);
        for (Block block : blocks) {
            addObject(block, block.getX(), block.getY());
        }
        for (Enemy enemy : enemies) {
            addObject(enemy, enemy.getX(), enemy.getY());
        }
        for (Samosa samosa : samosas) {
            addObject(samosa, samosa.getX(), samosa.getY());
        }
        addObject(player, player.getX(), player.getY());

        health = 5;
        maxX = startX();
        cameraX = 0;
        boostTicks = 0;
        damageTicks = 0;
        rescueTicks = 0;
        bonus = 0;
        finished = false;
        respawn();
        makeHud();
        showLevel();
    }

    private void buildLavaLevel() {
        int[][] platforms = {
            {0, 520, 400, 120},
            {500, 480, 170, 40},
            {780, 410, 180, 40},
            {1050, 490, 200, 40},
            {1350, 425, 200, 40},
            {1650, 520, 270, 120},
            {2030, 445, 180, 40},
            {2320, 380, 180, 40},
            {2600, 470, 200, 40},
            {2900, 420, 250, 40},
            {3250, 520, 400, 120}
        };
        addBlocks(platforms);
        samosas.add(new Samosa(820, 330));
        samosas.add(new Samosa(1720, 440));
        samosas.add(new Samosa(2940, 340));
        finishX = 3450;
    }

    private void buildStreetLevel() {
        int[][] terrain = {
            {0, 550, 1000, 90},
            {1120, 550, 900, 90},
            {2140, 550, 900, 90},
            {3160, 550, 1240, 90},
            {410, 490, 170, 60},
            {650, 420, 180, 130},
            {1140, 460, 190, 35},
            {1420, 310, 180, 24},
            {1750, 450, 170, 100},
            {2260, 480, 180, 70},
            {2510, 390, 210, 160},
            {2860, 460, 180, 90},
            {3350, 470, 190, 80},
            {3660, 400, 180, 150}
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

    private void buildRooftopLevel() {
        int[][] rooftops = {
            {0, 550, 440, 90},
            {535, 470, 210, 90},
            {850, 395, 200, 75},
            {1155, 320, 205, 75},
            {1470, 440, 310, 110},
            {1890, 510, 180, 130},
            {2180, 440, 250, 100},
            {2540, 355, 210, 110},
            {2850, 460, 270, 110},
            {3230, 550, 510, 90}
        };
        addBlocks(rooftops);
        enemies.add(new Enemy(1560, 440));
        enemies.add(new Enemy(2910, 460));
        samosas.add(new Samosa(930, 305));
        samosas.add(new Samosa(2240, 350));
        finishX = 3520;
    }

    private void addBlocks(int[][] layout) {
        int[][] tiles = new int[128][900];
        for (int i = 0; i < layout.length; i++) {
            int col = layout[i][0] / 5;
            int row = layout[i][1] / 5;
            tiles[row][col] = i + 1;
        }

        for (int col = 0; col < tiles[0].length; col++) {
            for (int row = 0; row < tiles.length; row++) {
                int tile = tiles[row][col];
                if (tile > 0) {
                    int width = layout[tile - 1][2];
                    int height = layout[tile - 1][3];
                    blocks.add(new Block(col * 5, row * 5, width, height));
                }
            }
        }
    }

    private void respawn() {
        if (isCustom()) {
            player.place(customStart[0], customStart[1] - Player.HEIGHT);
        } else {
            player.place(120, groundY() - Player.HEIGHT);
        }
        boostTicks = 0;
        cameraX = 0;
        rescued = true;
    }

    public void act() {
        if (openMenu()) {
            return;
        }
        if (Mayflower.isKeyPressed(Keyboard.KEY_R)) {
            restart();
        }
        if (Mayflower.isKeyPressed(Keyboard.KEY_UP)) {
            player.jump();
        }

        boolean left = Mayflower.isKeyDown(Keyboard.KEY_LEFT) || Mayflower.isKeyDown(Keyboard.KEY_A);
        boolean right = Mayflower.isKeyDown(Keyboard.KEY_RIGHT) || Mayflower.isKeyDown(Keyboard.KEY_D);
        act(left, right);
        showLevel();
        if (isDead()) {
            Mayflower.setWorld(new GameScreen(GameScreen.Screen.DEAD, this));
        } else if (finished) {
            Mayflower.setWorld(new GameScreen(GameScreen.Screen.WIN, this));
        }
    }

    private boolean openMenu() {
        if (Mayflower.isKeyPressed(Keyboard.KEY_P) || Mayflower.isKeyPressed(Keyboard.KEY_ESCAPE)) {
            Mayflower.setWorld(new GameScreen(GameScreen.Screen.PAUSE, this));
            return true;
        }
        if (Mayflower.mousePressed(null)) {
            MouseInfo mouse = Mayflower.getMouseInfo();
            if (mouse.getY() < 36) {
                if (mouse.getX() >= 904) {
                    Mayflower.setWorld(new GameScreen(GameScreen.Screen.PAUSE, this));
                    return true;
                }
                if (isCustom() && mouse.getX() >= 828) {
                    Mayflower.setWorld(editor);
                    return true;
                }
            }
        }
        return false;
    }

    public void act(boolean left, boolean right) {
        if (finished || isDead()) {
            return;
        }
        updateActors();
        rescued = false;

        if (checkContacts(player.getBottom(), false)) {
            return;
        }
        int speed = Player.WALK_SPEED;
        if (isPowered()) {
            speed = Player.BOOST_SPEED;
        }
        player.act(left, right, blocks, speed, this);
        if (rescued || isDead()) {
            return;
        }
        checkContacts(player.getBottom(), false);
        if (rescued || isDead()) {
            return;
        }
        updateProgress();
    }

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

    private void updateProgress() {
        maxX = Math.max(maxX, Math.min(player.getX(), finishX));
        if (isCustom()) {

            if (player.touches(customFlag[0], customFlag[1] - 128, 45, 128)) {
                finished = true;
            }
        } else {

            cameraX = Math.max(0, Math.min(player.getX() - 320, finishX - 760));
            if (player.getX() >= finishX && player.isOnGround()) {
                finished = true;
            }
        }
    }

    public boolean checkContacts(int oldBottom, boolean falling) {
        collectSamosas();
        if (checkFall()) {
            return true;
        }
        return checkEnemies(oldBottom, falling);
    }

    private void collectSamosas() {
        for (Samosa samosa : samosas) {
            if (!samosa.isCollected() && player.touches(samosa)) {
                samosa.collect();
                boostTicks = BOOST_TICKS;
            }
        }
    }

    private boolean checkFall() {
        if (level == 1 && player.getBottom() > 580) {
            if (!isPowered()) {
                health--;
            }
            if (!isDead()) {
                bounceFromLava();
            }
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

    private boolean checkEnemies(int oldBottom, boolean falling) {
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive() || !player.touches(enemy)) {
                continue;
            }
            if (falling && player.getYSpeed() > 0 && oldBottom <= enemy.getY()) {
                enemy.flatten();
                bonus += 100;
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

    private void bounceFromLava() {
        int center = player.getX() + Player.WIDTH / 2;
        Block nearest = blocks.get(0);
        int best = Integer.MAX_VALUE;
        for (Block block : blocks) {

            int landing = Math.max(block.getX() + Player.WIDTH / 2,
                    Math.min(center, block.getX() + block.getWidth() - Player.WIDTH / 2));
            int distance = Math.abs(landing - center);
            if (distance < best) {
                nearest = block;
                best = distance;
            }
        }

        int x = Math.max(nearest.getX(), Math.min(player.getX(), nearest.getX() + nearest.getWidth() - Player.WIDTH));
        player.place(x, nearest.getY() - Player.HEIGHT);
        player.bounce(nearest.getY());
        rescueTicks = 48;
        rescued = true;
        cameraX = Math.max(0, Math.min(x - 320, finishX - 760));
    }

    public boolean isDead() {
        return health <= 0;
    }

    private int startX() {
        if (isCustom()) {
            return customStart[0];
        }
        return 120;
    }

    private int groundY() {
        if (level == 1) {
            return 520;
        }
        return 550;
    }

    private void makeHud() {
        addObject(new Sprite(960, 36, Color.BLACK), 0, 0);
        addObject(new Sprite(170, 6, Color.DARK_GRAY), 395, 15);
        progressBar = new Sprite(1, 6, Color.WHITE);
        addObject(progressBar, -20, 15);
        barWidth = 0;
        showText("▶", 19, 928, 24, Color.WHITE);
        if (isCustom()) {
            showText("Creator", 14, 855, 23, Color.WHITE);
        }
    }

    private void showLevel() {
        for (Block block : blocks) {
            block.show(cameraX);
        }
        for (Enemy enemy : enemies) {
            enemy.show(cameraX);
        }
        for (Samosa samosa : samosas) {
            samosa.show(cameraX);
        }
        if (isCustom()) {
            flag.setLocation(customFlag[0], customFlag[1] - 128);
        } else {
            flag.setLocation(finishX + Player.WIDTH / 2 - cameraX, groundY() - 128);
        }

        player.show(cameraX);
        if (damageTicks % 10 >= 6 || rescueTicks % 8 >= 4) {
            player.setLocation(-300, 0);
        }
        showHud();
    }

    private void showHud() {
        for (int i = 0; i < 5; i++) {
            Color color = Color.DARK_GRAY;
            if (i < health) {
                color = Color.RED;
            }
            showText("♥", 24, 20 + i * 25, 25, color);
        }
        int width = (int) (getProgress() * 170);
        if (width != barWidth) {
            barWidth = width;
            if (width > 0) {
                progressBar.setImage(new MayflowerImage(width, 6, Color.WHITE));
                progressBar.setLocation(395, 15);
            }
        }
        showText((int) (getProgress() * 100) + "%", 14, 596, 23, Color.WHITE);
        showText("Score " + getScore(), 14, 780, 23, Color.WHITE);
        if (isPowered()) {
            showText("Samosa", 14, 260, 23, Color.YELLOW);
        } else {
            removeText(260, 23);
        }
    }

    public GameScreen getEditor() {
        return editor;
    }

    public int getLevel() {
        return level;
    }

    public int getHealth() {
        return health;
    }

    public int getScore() {
        return maxX - startX() + bonus;
    }

    public double getProgress() {
        if (finished) {
            return 1;
        }
        return (maxX - startX()) / (double) Math.max(1, finishX - startX());
    }

    public boolean isPowered() {
        return boostTicks > 0;
    }
}
