import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class GameScreen {
    private enum Screen { TITLE, SELECT, PLAY, PAUSE, WIN, DEAD, EDIT }
    private Screen screen = Screen.TITLE;
    private World world;
    private boolean[] keys = new boolean[600];
    private boolean[] blockedKeys = new boolean[600];
    private enum Piece { PLATFORM, FLOOR, START, FLAG, ERASER }
    private Piece dragging;
    private Point cursor, start, flag;
    private BufferedImage editorBackground;
    private String editorMessage = "";
    private static final int PALETTE_Y = 560;
    private static final int TILE = 40;
    // A tile marks the left end of each piece. Pieces can overlap in the editor.
    private boolean[][] platforms = new boolean[PALETTE_Y / TILE][960 / TILE];
    private boolean[][] floors = new boolean[PALETTE_Y / TILE][960 / TILE];
    private ArrayList<Block> editorBlocks = new ArrayList<Block>();
    private BufferedImage titleImage = Animation.load("images/backgrounds/delhi-home.png");

    public void tick() {
        if (screen == Screen.PLAY) {
            int resets = world.getResetCount();
            world.act(keys[KeyEvent.VK_A] || keys[KeyEvent.VK_LEFT],
                      keys[KeyEvent.VK_D] || keys[KeyEvent.VK_RIGHT]);
            if (world.getResetCount() != resets) clearInput();
            if (world.isDead()) changeScreen(Screen.DEAD);
            else if (world.isFinished()) changeScreen(Screen.WIN);
        }
    }

    public void draw(Graphics2D graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (screen == Screen.TITLE) drawTitle(g);
        else if (screen == Screen.SELECT) drawSelect(g);
        else if (screen == Screen.EDIT) drawEditor(g);
        else if (screen == Screen.WIN) drawWin(g);
        else if (screen == Screen.DEAD) drawDeath(g);
        else {
            world.draw(g);
            if (screen == Screen.PAUSE) drawPause(g);
            else if (world.isCustom()) {
                g.setColor(Color.WHITE);
                g.setFont(new Font("Dialog", Font.PLAIN, 14));
                g.drawString("Creator", 840, 23);
            }
        }
        g.dispose();
    }

    private void drawTitle(Graphics2D g) {
        g.drawImage(titleImage, 0, 0, 960, 640, null);
        g.setColor(new Color(0, 0, 0, 195));
        g.fillRect(0, 0, 960, 82);
        g.fillRect(0, 577, 960, 63);
        text(g, "GTA New Delhi", 53, 38, Color.WHITE);
        text(g, "Press Space to start", 615, 19, Color.WHITE);
    }

    private void drawSelect(Graphics2D g) {
        g.setColor(new Color(24, 24, 24));
        g.fillRect(0, 0, 960, 640);
        text(g, "Select a level", 174, 29, Color.WHITE);
        button(g, 85, 240, "1  Lava Parkour");
        button(g, 355, 240, "2  Delhi Streets");
        button(g, 625, 240, "3  Mystery");
        button(g, 355, 390, "Level Creator");

    }

    private void openCreator() {
        platforms = new boolean[PALETTE_Y / TILE][960 / TILE];
        floors = new boolean[PALETTE_Y / TILE][960 / TILE];
        editorBlocks.clear();
        start = null;
        flag = null;
        editorMessage = "";
        String[] backgrounds = {"delhi-home.png", "delhi-street.png", "lava-quarry.png"};
        int choice = new java.util.Random().nextInt(backgrounds.length);
        editorBackground = Animation.load("images/backgrounds/" + backgrounds[choice]);
        dragging = null;
        changeScreen(Screen.EDIT);
    }

    private void drawEditor(Graphics2D g) {
        g.drawImage(editorBackground, 0, 0, 960, 640, null);
        g.setColor(new Color(0, 0, 0, 65));
        for (int x = 0; x < 960; x += TILE) g.drawLine(x, TILE, x, PALETTE_Y);
        for (int y = TILE; y < PALETTE_Y; y += TILE) g.drawLine(0, y, 960, y);
        for (Block block : editorBlocks) block.draw(g);
        if (start != null) {
            g.setColor(new Color(45, 109, 192));
            g.fillRect(start.x, start.y - Player.HEIGHT, Player.WIDTH, Player.HEIGHT);
        }
        if (flag != null) World.drawFlag(g, flag.x, flag.y);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 960, TILE);
        g.fillRect(0, PALETTE_Y, 960, 80);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Dialog", Font.PLAIN, 16));
        g.drawString("Play", 874, 25);
        g.drawString(editorMessage, 18, 25);
        String[] labels = {"Platform", "Floor", "Start", "Flag", "Eraser"};
        for (int i = 0; i < labels.length; i++) g.drawString(labels[i], i * 192 + 55, 605);
        if (dragging != null && cursor != null) g.drawString(labels[dragging.ordinal()], cursor.x + 8, cursor.y);
    }

    private void dropPiece(int x, int y) {
        if (x < 0 || x >= 960 || y < TILE || y >= PALETTE_Y) return;
        int tileX = x / TILE * TILE;
        int tileY = y / TILE * TILE;
        if (dragging == Piece.START) start = new Point(Math.min(tileX, 960 - Player.WIDTH), tileY + TILE);
        else if (dragging == Piece.FLAG) flag = new Point(tileX + 10, tileY + TILE);
        else if (dragging == Piece.ERASER) {
            if (start != null && new Rectangle(start.x, start.y - Player.HEIGHT, Player.WIDTH, Player.HEIGHT).contains(x, y)) start = null;
            if (flag != null && new Rectangle(flag.x, flag.y - 128, 53, 128).contains(x, y)) flag = null;
            eraseTile(x, y);
        } else {
            int row = tileY / TILE;
            int col = tileX / TILE;
            // At the right edge both pieces can end up the same width.
            if (col >= platforms[row].length - 2 && (platforms[row][col] || floors[row][col])) {
                return;
            }
            if (dragging == Piece.FLOOR) {
                floors[row][col] = true;
            } else {
                platforms[row][col] = true;
            }
        }
        editorBlocks = getEditorBlocks();
        editorMessage = "";
    }

    private int pieceWidth(int col, boolean floor) {
        int width = floor ? 4 * TILE : 2 * TILE;
        return Math.min(width, 960 - col * TILE);
    }

    private void eraseTile(int x, int y) {
        int row = y / TILE;
        for (int col = 0; col < platforms[row].length; col++) {
            int left = col * TILE;
            if (x >= left && x < left + pieceWidth(col, false)) {
                platforms[row][col] = false;
            }
            if (x >= left && x < left + pieceWidth(col, true)) {
                floors[row][col] = false;
            }
        }
    }

    private ArrayList<Block> getEditorBlocks() {
        ArrayList<Block> blocks = new ArrayList<Block>();
        for (int row = 0; row < platforms.length; row++) {
            for (int col = 0; col < platforms[row].length; col++) {
                if (platforms[row][col]) {
                    blocks.add(new Block(col * TILE, row * TILE, pieceWidth(col, false), TILE));
                }
                if (floors[row][col]) {
                    blocks.add(new Block(col * TILE, row * TILE, pieceWidth(col, true), TILE));
                }
            }
        }
        return blocks;
    }

    private void playCustom() {
        if (start == null || flag == null) {
            editorMessage = "Place a start and a flag.";
            return;
        }
        world = new World(editorBlocks, start, flag, editorBackground);
        world.act(false, false);
        changeScreen(Screen.PLAY);
    }

    private void retry() {
        if (world.isCustom()) playCustom();
        else startLevel(world.getLevel());
    }

    private void drawPause(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, 960, 640);
        g.setColor(new Color(24, 24, 24));
        g.fillRect(280, 155, 400, 310);
        text(g, "Paused", 224, 36, Color.WHITE);
        button(g, 355, 260, "Continue");
        button(g, 355, 350, world.isCustom() ? "Creator" : "Home");
    }

    private void drawWin(Graphics2D g) {
        world.draw(g);
        g.setColor(new Color(0, 0, 0, 225));
        g.fillRect(280, 185, 400, 255);
        text(g, "Level complete", 247, 36, Color.WHITE);
        button(g, 355, 270, world.isCustom() ? "Creator" : world.getLevel() < 3 ? "Next Level" : "Level Select");
        button(g, 355, 350, "Home");
    }

    private void drawDeath(Graphics2D g) {
        world.draw(g);
        g.setColor(new Color(0, 0, 0, 225));
        g.fillRect(280, 185, 400, 255);
        text(g, "Game Over", 247, 36, Color.WHITE);
        button(g, 355, 270, "Retry");
        button(g, 355, 350, "Home");
    }

    private void advance() {
        if (world.isCustom()) changeScreen(Screen.EDIT);
        else if (world.getLevel() == 3) changeScreen(Screen.SELECT);
        else startLevel(world.getLevel() + 1, world.getHealth());
    }

    private void button(Graphics2D g, int x, int y, String words) {
        g.setColor(new Color(42, 42, 42));
        g.fillRect(x, y, 250, 65);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Dialog", Font.PLAIN, 20));
        g.drawString(words, x + (250 - g.getFontMetrics().stringWidth(words)) / 2, y + 41);
    }

    private void text(Graphics2D g, String words, int y, int size, Color color) {
        g.setFont(new Font("SansSerif", Font.BOLD, size)); g.setColor(color);
        g.drawString(words, (960 - g.getFontMetrics().stringWidth(words)) / 2, y);
    }

    private void clearInput() {
        for (int i = 0; i < keys.length; i++) {
            blockedKeys[i] = blockedKeys[i] || keys[i];
            keys[i] = false;
        }
    }
    private void changeScreen(Screen next) {
        clearInput(); screen = next;
    }

    private void startLevel(int level) {
        startLevel(level, 5);
    }

    private void startLevel(int level, int hearts) {
        world = new World(level, hearts);
        world.act(false, false);
        changeScreen(Screen.PLAY);
    }
    public void keyPressed(int key) {
        if (key < 0 || key >= keys.length || blockedKeys[key] || keys[key]) return;
        keys[key] = true;
        if (screen == Screen.TITLE && key == KeyEvent.VK_SPACE) changeScreen(Screen.SELECT);
        else if (screen == Screen.SELECT && key == KeyEvent.VK_1) startLevel(1);
        else if (screen == Screen.SELECT && key == KeyEvent.VK_2) startLevel(2);
        else if (screen == Screen.SELECT && key == KeyEvent.VK_3) startLevel(3);
        else if (screen == Screen.EDIT && key == KeyEvent.VK_ENTER) playCustom();
        else if (screen == Screen.EDIT && key == KeyEvent.VK_ESCAPE) changeScreen(Screen.SELECT);
        else if (screen == Screen.SELECT && key == KeyEvent.VK_ESCAPE) changeScreen(Screen.TITLE);
        else if (screen == Screen.PLAY && key == KeyEvent.VK_UP) world.getPlayer().jump();
        else if (screen == Screen.PLAY && (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE)) changeScreen(Screen.PAUSE);
        else if (screen == Screen.PLAY && key == KeyEvent.VK_R) { world.restart(); clearInput(); }
        else if (screen == Screen.PAUSE && (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE)) changeScreen(Screen.PLAY);
        else if (screen == Screen.WIN && key == KeyEvent.VK_SPACE) advance();
        else if (screen == Screen.DEAD && (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_R)) retry();
        else if ((screen == Screen.WIN || screen == Screen.DEAD) && key == KeyEvent.VK_ESCAPE) changeScreen(Screen.TITLE);
    }
    public void keyReleased(int key) {
        if (key >= 0 && key < keys.length) { keys[key] = false; blockedKeys[key] = false; }
    }
    public void mousePressed(int x, int y) {
        if (screen == Screen.SELECT) {
            if (y >= 240 && y < 305) {
                if (x >= 85 && x < 335) startLevel(1);
                else if (x >= 355 && x < 605) startLevel(2);
                else if (x >= 625 && x < 875) startLevel(3);
            } else if (x >= 355 && x < 605 && y >= 390 && y < 455)
                openCreator();
        } else if (screen == Screen.EDIT) {
            if (y < TILE && x >= 840) playCustom();
            else if (y >= PALETTE_Y && x >= 0 && x < 960) {
                dragging = Piece.values()[x / 192];
                cursor = new Point(x, y);
            }
        }
        else if (screen == Screen.PLAY && world.isCustom() && x >= 828 && x < 904 && y < 36)
            changeScreen(Screen.EDIT);
        else if (screen == Screen.PLAY && x >= 904 && y >= 0 && y < 36)
            changeScreen(Screen.PAUSE);
        else if ((screen == Screen.WIN || screen == Screen.DEAD) && x >= 355 && x < 605) {
            if (y >= 270 && y < 335) {
                if (screen == Screen.WIN) advance();
                else retry();
            } else if (y >= 350 && y < 415) changeScreen(Screen.TITLE);
        }
        else if (screen == Screen.PAUSE && x >= 355 && x <= 605) {
            if (y >= 260 && y <= 325) changeScreen(Screen.PLAY);
            else if (y >= 350 && y <= 415) changeScreen(world.isCustom() ? Screen.EDIT : Screen.TITLE);
        }
    }
    public void focusLost() {
        clearInput();
        if (screen == Screen.PLAY) changeScreen(Screen.PAUSE);
    }
    public String getScreenName() {
        return screen.name();
    }

    public World getWorld() {
        return world;
    }

    public void mouseReleased(int x, int y) {
        if (screen == Screen.EDIT && dragging != null) {
            dropPiece(x, y);
        }
        dragging = null;
        cursor = null;
    }

    public void mouseDragged(int x, int y) {
        if (dragging != null) {
            cursor = new Point(x, y);
        }
    }
}
