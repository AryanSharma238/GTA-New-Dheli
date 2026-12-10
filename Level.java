import java.util.ArrayList;
import mayflower.Color;
import mayflower.MayflowerImage;

public class Level {
    final int number;
    final ArrayList<Block> blocks = new ArrayList<Block>();
    final ArrayList<Enemy> enemies = new ArrayList<Enemy>();
    final ArrayList<Samosa> samosas = new ArrayList<Samosa>();
    private final MayflowerImage background;
    private final ArrayList<Block> customBlocks;
    final int startX;
    final int startY;
    private final int flagY;
    int flagX;
    private Sprite flag;

    // Level Setup
    public Level(int number) {
        this.number = number;
        customBlocks = null;
        startX = 120;
        int floor = 550;
        String file = "delhi-street.png";
        if (number == 1) {
            floor = 520;
            file = "lava-quarry.png";
        }
        startY = floor - Player.HEIGHT;
        flagY = floor - 128;
        background = GameScreen.loadBackground(file);
    }

    public Level(ArrayList<Block> layout, int[] start, int[] finish, MayflowerImage scenery) {
        number = 0;
        customBlocks = layout;
        startX = start[0];
        startY = start[1] - Player.HEIGHT;
        flagX = finish[0];
        flagY = finish[1] - 128;
        background = scenery;
    }

    // Add Level Actors
    public void build(World world, Player player) {
        blocks.clear();
        enemies.clear();
        samosas.clear();
        world.setBackground(background);
        if (number == 0) {
            blocks.addAll(customBlocks);
        } else if (number == 1) {
            buildLavaLevel();
            world.addObject(new Sprite(960, 60, new Color(157, 49, 23)), 0, 580);
        } else if (number == 2) {
            buildStreetLevel();
        } else {
            buildRooftopLevel();
            world.addObject(new Sprite(960, 640, new Color(15, 25, 61, 110)), 0, 0);
        }

        flag = new Sprite("images/game/flag.png");
        world.addObject(flag, flagX, flagY);
        for (Block block : blocks) {
            world.addObject(block, block.getX(), block.getY());
        }
        for (Enemy enemy : enemies) {
            world.addObject(enemy, enemy.getX(), enemy.getY());
        }
        for (Samosa samosa : samosas) {
            world.addObject(samosa, samosa.getX(), samosa.getY());
        }
        world.addObject(player, startX, startY);
    }

    // Scroll the Level
    public void show(int cameraX) {
        for (Block block : blocks) {
            block.show(cameraX);
        }
        for (Enemy enemy : enemies) {
            enemy.show(cameraX);
        }
        for (Samosa samosa : samosas) {
            samosa.show(cameraX);
        }
        int x = flagX;
        if (number != 0) {
            x += Player.WIDTH / 2;
        }
        flag.setLocation(x - cameraX, flagY);
    }

    public boolean reachedFlag(Player player) {
        if (number == 0) {
            return player.touches(flagX, flagY, 45, 128);
        }
        return player.getX() >= flagX && player.isOnGround();
    }

    // Level 1: Lava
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
        flagX = 3450;
    }

    // Level 2: Street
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
        flagX = 4260;
    }

    // Level 3: Rooftops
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
        flagX = 3520;
    }

    // Build the Tile Grid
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

}
