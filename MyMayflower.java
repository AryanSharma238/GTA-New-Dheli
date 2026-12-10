import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import java.util.ArrayList;

public class MyMayflower extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener, FocusListener {
    private enum Screen { TITLE, SELECT, PLAY, PAUSE, WIN, DEAD, EDIT }
    private Screen screen = Screen.TITLE;
    private World world;
    private boolean[] keys = new boolean[600];
    private boolean[] blockedKeys = new boolean[600];
    private Timer timer;
    private enum Piece { PLATFORM, FLOOR, START, FLAG, ERASER }
    private Piece dragging;
    private Point cursor, start, flag;
    private BufferedImage editorBackground;
    private String editorMessage = "";
    private static final int PALETTE_Y = 560;
    private static final int TILE = 40;
    private String[][] tiles = new String[PALETTE_Y / TILE][960 / TILE];
    private BufferedImage titleImage = GameRunner.loadImage("images/backgrounds/delhi-home.png");

    public MyMayflower() {
        this(true);
    }

    public MyMayflower(boolean runTimer) {
        setPreferredSize(new Dimension(960, 640));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        addFocusListener(this);
        timer = new Timer(16, this);
        if (runTimer) timer.start();
    }

    public void actionPerformed(ActionEvent event) {
        if (screen == Screen.PLAY) {
            int resets = world.getResetCount();
            world.act(keys[KeyEvent.VK_A] || keys[KeyEvent.VK_LEFT],
                      keys[KeyEvent.VK_D] || keys[KeyEvent.VK_RIGHT]);
            if (world.getResetCount() != resets) clearInput();
            if (world.isDead()) changeScreen(Screen.DEAD);
            else if (world.isFinished()) changeScreen(Screen.WIN);
        }
        repaint();
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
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
        tiles = new String[PALETTE_Y / TILE][960 / TILE];
        start = null;
        flag = null;
        editorMessage = "";
        String[] backgrounds = {"delhi-home.png", "delhi-street.png", "lava-quarry.png"};
        int choice = new java.util.Random().nextInt(backgrounds.length);
        editorBackground = GameRunner.loadImage("images/backgrounds/" + backgrounds[choice]);
        dragging = null;
        changeScreen(Screen.EDIT);
    }

    private void drawEditor(Graphics2D g) {
        g.drawImage(editorBackground, 0, 0, 960, 640, null);
        g.setColor(new Color(0, 0, 0, 65));
        for (int x = 0; x < 960; x += TILE) g.drawLine(x, TILE, x, PALETTE_Y);
        for (int y = TILE; y < PALETTE_Y; y += TILE) g.drawLine(0, y, 960, y);
        for (Block block : makeBlocks()) block.draw(g);
        if (start != null) {
            g.setColor(new Color(45, 109, 192));
            g.fillRect(start.x, start.y - Player.HEIGHT, Player.WIDTH, Player.HEIGHT);
        }
        if (flag != null) World.drawFlag(g, flag.x, flag.y);
        drawEditorControls(g);
    }

    private void drawEditorControls(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 960, TILE);
        g.fillRect(0, PALETTE_Y, 960, 80);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Dialog", Font.PLAIN, 16));
        g.drawString("Play", 874, 25);
        g.drawString(editorMessage, 18, 25);
        drawPalette(g);
        if (dragging != null && cursor != null) {
            drawPiece(g, dragging, cursor.x, cursor.y);
        }
    }

    private void drawPalette(Graphics2D g) {
        String[] labels = {"Platform", "Floor", "Start", "Flag", "Eraser"};
        Piece[] pieces = Piece.values();
        for (int i = 0; i < pieces.length; i++) {
            int x = i * 192 + 96;
            drawPiece(g, pieces[i], x, 582);
            g.setColor(Color.WHITE);
            int width = g.getFontMetrics().stringWidth(labels[i]);
            g.drawString(labels[i], x - width / 2, 622);
        }
    }

    private void drawPiece(Graphics2D g, Piece piece, int x, int y) {
        if (piece == Piece.PLATFORM || piece == Piece.FLOOR) {
            int width = 30;
            if (piece == Piece.FLOOR) width = 60;
            g.setColor(new Color(120, 126, 130));
            g.fillRect(x - width / 2, y - 5, width, 10);
        } else if (piece == Piece.START) {
            g.setColor(new Color(45, 109, 192));
            g.fillRect(x - 6, y - 13, 12, 26);
        } else if (piece == Piece.FLAG) {
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(x - 9, y - 13, 3, 26);
            g.setColor(new Color(40, 165, 100));
            g.fillPolygon(new int[]{x - 6, x + 12, x - 6},
                          new int[]{y - 13, y - 6, y + 1}, 3);
        } else {
            g.setColor(new Color(230, 106, 126));
            g.fillRect(x - 12, y - 7, 24, 14);
            g.setColor(Color.WHITE);
            g.fillRect(x + 4, y - 7, 8, 14);
        }
    }

    private void dropPiece(int x, int y) {
        if (x < 0 || x >= 960 || y < TILE || y >= PALETTE_Y) return;
        int column = x / TILE;
        int row = y / TILE;
        int tileX = column * TILE;
        int tileY = row * TILE;
        if (dragging == Piece.START) start = new Point(Math.min(tileX, 960 - Player.WIDTH), tileY + TILE);
        else if (dragging == Piece.FLAG) flag = new Point(tileX + 10, tileY + TILE);
        else if (dragging == Piece.ERASER) {
            erasePiece(x, y, row, column);
        } else {
            if (dragging == Piece.FLOOR) {
                tiles[row][column] = "floor";
            } else {
                tiles[row][column] = "platform";
            }
        }
        editorMessage = "";
    }

    private void erasePiece(int x, int y, int row, int column) {
        if (start != null) {
            Rectangle box = new Rectangle(start.x, start.y - Player.HEIGHT, Player.WIDTH, Player.HEIGHT);
            if (box.contains(x, y)) start = null;
        }
        if (flag != null) {
            Rectangle box = new Rectangle(flag.x, flag.y - 128, 53, 128);
            if (box.contains(x, y)) flag = null;
        }
        for (int c = 0; c <= column; c++) {
            if (c + tileWidth(row, c) > column) tiles[row][c] = null;
        }
    }

    private int tileWidth(int row, int column) {
        String tile = tiles[row][column];
        int columnsLeft = tiles[row].length - column;
        if ("floor".equals(tile)) return Math.min(4, columnsLeft);
        if ("platform".equals(tile)) return Math.min(2, columnsLeft);
        return 0;
    }

    private ArrayList<Block> makeBlocks() {
        ArrayList<Block> blocks = new ArrayList<Block>();
        for (int row = 0; row < tiles.length; row++) {
            for (int column = 0; column < tiles[row].length; column++) {
                int width = tileWidth(row, column);
                if (width > 0) {
                    blocks.add(new Block(column * TILE, row * TILE, width * TILE, TILE));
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
        world = new World(makeBlocks(), start, flag, editorBackground);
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
        if (world.isCustom()) drawResult(g, "Level complete", "Creator");
        else if (world.getLevel() == 3) drawResult(g, "You Win", "Level Select");
        else drawResult(g, "Level complete", "Next Level");
    }

    private void drawDeath(Graphics2D g) {
        drawResult(g, "Game Over", "Retry");
    }

    private void drawResult(Graphics2D g, String title, String next) {
        world.draw(g);
        g.setColor(new Color(0, 0, 0, 225));
        g.fillRect(280, 185, 400, 255);
        text(g, title, 247, 36, Color.WHITE);
        button(g, 355, 270, next);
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
        g.setFont(new Font("SansSerif", Font.BOLD, size));
        g.setColor(color);
        g.drawString(words, (960 - g.getFontMetrics().stringWidth(words)) / 2, y);
    }

    private void clearInput() {
        for (int i = 0; i < keys.length; i++) {
            blockedKeys[i] = blockedKeys[i] || keys[i];
            keys[i] = false;
        }
    }
    private void changeScreen(Screen next) {
        clearInput();
        screen = next;
    }

    private void startLevel(int level) {
        startLevel(level, 5);
    }

    private void startLevel(int level, int hearts) {
        world = new World(level, hearts);
        world.act(false, false);
        changeScreen(Screen.PLAY);
    }
    public void keyPressed(KeyEvent event) {
        int key = event.getKeyCode();
        if (key < 0 || key >= keys.length || blockedKeys[key] || keys[key]) return;
        keys[key] = true;
        switch (screen) {
            case TITLE:
                if (key == KeyEvent.VK_SPACE) changeScreen(Screen.SELECT);
                break;
            case SELECT:
                if (key >= KeyEvent.VK_1 && key <= KeyEvent.VK_3) {
                    startLevel(key - KeyEvent.VK_1 + 1);
                } else if (key == KeyEvent.VK_ESCAPE) {
                    changeScreen(Screen.TITLE);
                }
                break;
            case EDIT:
                if (key == KeyEvent.VK_ENTER) playCustom();
                else if (key == KeyEvent.VK_ESCAPE) changeScreen(Screen.SELECT);
                break;
            case PLAY:
                if (key == KeyEvent.VK_UP) world.getPlayer().jump();
                else if (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE) changeScreen(Screen.PAUSE);
                else if (key == KeyEvent.VK_R) {
                    world.restart();
                    clearInput();
                }
                break;
            case PAUSE:
                if (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE) changeScreen(Screen.PLAY);
                break;
            case WIN:
                if (key == KeyEvent.VK_SPACE) advance();
                else if (key == KeyEvent.VK_ESCAPE) changeScreen(Screen.TITLE);
                break;
            case DEAD:
                if (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_R) retry();
                else if (key == KeyEvent.VK_ESCAPE) changeScreen(Screen.TITLE);
                break;
        }
    }

    public void keyReleased(KeyEvent event) {
        int key = event.getKeyCode();
        if (key >= 0 && key < keys.length) { keys[key] = false; blockedKeys[key] = false; }
    }
    public void mousePressed(MouseEvent event) {
        requestFocusInWindow();
        int x = event.getX(), y = event.getY();
        if (screen == Screen.SELECT) clickSelect(x, y);
        else if (screen == Screen.EDIT) clickEditor(event);
        else if (screen == Screen.PLAY) clickPlay(x, y);
        else if (screen == Screen.PAUSE) clickPause(x, y);
        else if (screen == Screen.WIN || screen == Screen.DEAD) clickResult(x, y);
    }

    private void clickSelect(int x, int y) {
        if (y >= 240 && y < 305) {
            if (x >= 85 && x < 335) startLevel(1);
            else if (x >= 355 && x < 605) startLevel(2);
            else if (x >= 625 && x < 875) startLevel(3);
        } else if (x >= 355 && x < 605 && y >= 390 && y < 455) {
            openCreator();
        }
    }

    private void clickEditor(MouseEvent event) {
        int x = event.getX(), y = event.getY();
        if (y < TILE && x >= 840) {
            playCustom();
        } else if (y >= PALETTE_Y && x >= 0 && x < 960) {
            dragging = Piece.values()[x / 192];
            cursor = event.getPoint();
        }
    }

    private void clickPlay(int x, int y) {
        if (y < 0 || y >= 36) return;
        if (x >= 904) changeScreen(Screen.PAUSE);
        else if (world.isCustom() && x >= 828) changeScreen(Screen.EDIT);
    }

    private void clickPause(int x, int y) {
        if (x < 355 || x > 605) return;
        if (y >= 260 && y <= 325) changeScreen(Screen.PLAY);
        else if (y >= 350 && y <= 415) {
            if (world.isCustom()) changeScreen(Screen.EDIT);
            else changeScreen(Screen.TITLE);
        }
    }

    private void clickResult(int x, int y) {
        if (x < 355 || x >= 605) return;
        if (y >= 270 && y < 335) {
            if (screen == Screen.WIN) advance();
            else retry();
        } else if (y >= 350 && y < 415) {
            changeScreen(Screen.TITLE);
        }
    }

    public void focusLost(FocusEvent event) {
        clearInput();
        if (screen == Screen.PLAY) changeScreen(Screen.PAUSE);
    }
    public void focusGained(FocusEvent event) { }
    public String getScreenName() {
        return screen.name();
    }

    public World getWorld() {
        return world;
    }

    public void keyTyped(KeyEvent event) { }
    public void mouseClicked(MouseEvent event) { }
    public void mouseReleased(MouseEvent event) {
        if (screen == Screen.EDIT && dragging != null) dropPiece(event.getX(), event.getY());
        dragging = null;
        cursor = null;
    }
    public void mouseDragged(MouseEvent event) {
        if (dragging != null) cursor = event.getPoint();
    }

    public void mouseMoved(MouseEvent event) { }
    public void mouseEntered(MouseEvent event) { }
    public void mouseExited(MouseEvent event) { }
}
