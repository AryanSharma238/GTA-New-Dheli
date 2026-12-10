import java.util.ArrayList;
import mayflower.Color;
import mayflower.Keyboard;
import mayflower.Mayflower;
import mayflower.MayflowerImage;
import mayflower.MouseInfo;

public class GameScreen extends mayflower.World {
    // Game Screens
    public enum Screen { TITLE, SELECT, EDIT, PAUSE, WIN, DEAD }
    // Level Creator Pieces
    private enum Piece { BLOCK, START, FLAG, ERASER }

    private Screen screen;
    private World level;
    private String[][] tiles;
    private Block[][] blocks;
    private int[] start;
    private int[] flag;
    private Sprite startIcon;
    private Sprite flagIcon;
    private Sprite preview;
    private Piece dragging;

    // Menu Setup
    public GameScreen() {
        this(Screen.TITLE, null);
    }

    public GameScreen(Screen screen, World level) {
        this.screen = screen;
        this.level = level;
        setFont("Monospaced", 20);
        setBackground(loadBackground("delhi-home.png"));

        if (screen == Screen.TITLE) {
            addObject(new Sprite(960, 82, Color.BLACK), 0, 0);
            addObject(new Sprite(960, 63, Color.BLACK), 0, 577);
            centerText("GTA New Delhi", 480, 53, 38, Color.WHITE);
            centerText("Press Space to start", 480, 615, 19, Color.WHITE);
        } else if (screen == Screen.SELECT) {
            setBackground(new MayflowerImage(960, 640, new Color(24, 24, 24)));
            centerText("Select a level", 480, 174, 29, Color.WHITE);
            button("1  Lava Parkour", 85, 240);
            button("2  Delhi Streets", 355, 240);
            button("3  Mystery", 625, 240);
            button("Level Creator", 355, 390);
        } else if (screen == Screen.EDIT) {
            buildEditor();
        } else {
            showResult();
        }
    }

    // Menu Drawing
    static MayflowerImage loadBackground(String file) {
        MayflowerImage image = new MayflowerImage("images/backgrounds/" + file);
        image.scale(960, 640);
        return image;
    }

    private void centerText(String text, int center, int y, int size, Color color) {
        int width = text.length() * size * 3 / 5;
        showText(text, size, center - width / 2, y, color);
    }

    private void button(String name, int x, int y) {
        addObject(new Sprite(250, 65, new Color(42, 42, 42)), x, y);
        centerText(name, x + 125, y + 41, 20, Color.WHITE);
    }

    // End and Pause Screens
    private void showResult() {
        setBackground(new MayflowerImage(960, 640, new Color(24, 24, 24)));
        String title = "Game Over";
        String next = "Retry";
        String back = "Home";

        if (screen == Screen.PAUSE) {
            title = "Paused";
            next = "Continue";
            if (level.isCustom()) {
                back = "Creator";
            }
        } else if (screen == Screen.WIN) {
            title = "Level complete";
            next = "Next Level";
            if (level.isCustom()) {
                next = "Creator";
            } else if (level.getLevel() == 3) {
                title = "You Win";
                next = "Level Select";
            }
        }
        centerText(title, 480, 247, 36, Color.WHITE);
        button(next, 355, 270);
        button(back, 355, 350);
    }

    // Menu Controls
    public void act() {
        if (screen == Screen.EDIT) {
            edit();
        } else if (screen == Screen.TITLE) {
            if (Mayflower.isKeyPressed(Keyboard.KEY_SPACE)) {
                open(Screen.SELECT);
            }
        } else if (screen == Screen.SELECT) {
            select();
        } else {
            result();
        }
    }

    private void open(Screen next) {
        Mayflower.setWorld(new GameScreen(next, null));
    }

    private void select() {
        if (Mayflower.isKeyPressed(Keyboard.KEY_1)) {
            Mayflower.setWorld(new World(1));
        } else if (Mayflower.isKeyPressed(Keyboard.KEY_2)) {
            Mayflower.setWorld(new World(2));
        } else if (Mayflower.isKeyPressed(Keyboard.KEY_3)) {
            Mayflower.setWorld(new World(3));
        } else if (Mayflower.isKeyPressed(Keyboard.KEY_ESCAPE)) {
            open(Screen.TITLE);
        } else if (Mayflower.mousePressed(null)) {
            MouseInfo mouse = Mayflower.getMouseInfo();
            int x = mouse.getX();
            int y = mouse.getY();
            if (y >= 240 && y < 305) {
                if (x >= 85 && x < 335) {
                    Mayflower.setWorld(new World(1));
                } else if (x >= 355 && x < 605) {
                    Mayflower.setWorld(new World(2));
                } else if (x >= 625 && x < 875) {
                    Mayflower.setWorld(new World(3));
                }
            } else if (x >= 355 && x < 605 && y >= 390 && y < 455) {
                open(Screen.EDIT);
            }
        }
    }

    private void result() {
        if (screen == Screen.PAUSE) {
            if (Mayflower.isKeyPressed(Keyboard.KEY_P) || Mayflower.isKeyPressed(Keyboard.KEY_ESCAPE)) {
                Mayflower.setWorld(level);
            }
        } else if (Mayflower.isKeyPressed(Keyboard.KEY_SPACE)) {
            next();
        } else if (Mayflower.isKeyPressed(Keyboard.KEY_ESCAPE)) {
            open(Screen.TITLE);
        }
        if (Mayflower.mousePressed(null)) {
            MouseInfo mouse = Mayflower.getMouseInfo();
            if (mouse.getX() < 355 || mouse.getX() >= 605) {
                return;
            }
            int y = mouse.getY();
            if (y >= 270 && y < 335) {
                next();
            } else if (y >= 350 && y < 415) {
                if (screen == Screen.PAUSE && level.isCustom()) {
                    Mayflower.setWorld(level.getEditor());
                } else {
                    open(Screen.TITLE);
                }
            }
        }
    }

    private void next() {
        if (screen == Screen.PAUSE) {
            Mayflower.setWorld(level);
        } else if (screen == Screen.DEAD) {
            level.restart();
            Mayflower.setWorld(level);
        } else if (level.isCustom()) {
            Mayflower.setWorld(level.getEditor());
        } else if (level.getLevel() == 3) {
            open(Screen.SELECT);
        } else {
            Mayflower.setWorld(new World(level.getLevel() + 1, level.getHealth()));
        }
    }

    // Manual Level Creation
    private void buildEditor() {
        String[] files = {
            "delhi-home.png",
            "delhi-street.png",
            "lava-quarry.png"
        };
        setBackground(loadBackground(files[Mayflower.getRandomNumber(files.length)]));
        tiles = new String[14][24];
        blocks = new Block[14][24];
        Color line = new Color(0, 0, 0, 90);
        for (int x = 0; x < 960; x += 40) {
            addObject(new Sprite(1, 520, line), x, 40);
        }
        for (int y = 40; y < 560; y += 40) {
            addObject(new Sprite(960, 1, line), 0, y);
        }
        addObject(new Sprite(960, 40, Color.BLACK), 0, 0);
        addObject(new Sprite(960, 80, Color.BLACK), 0, 560);
        showText("Play", 16, 890, 25, Color.WHITE);
        String[] names = {"Block", "Start", "Flag", "Eraser"};
        for (int i = 0; i < names.length; i++) {
            int x = 120 + i * 240;
            addObject(icon(Piece.values()[i]), x - 12, 570);
            centerText(names[i], x, 623, 16, Color.WHITE);
        }
    }

    private Sprite icon(Piece piece) {
        if (piece == Piece.FLAG) {
            Sprite icon = new Sprite("images/game/flag.png");
            icon.getImage().scale(23, 28);
            return icon;
        }
        if (piece == Piece.START) {
            return new Sprite(12, 26, Color.BLUE);
        }
        if (piece == Piece.ERASER) {
            return new Sprite(24, 14, Color.RED);
        }
        return new Sprite(24, 24, Color.GRAY);
    }

    // Drag Editor Pieces
    private void edit() {
        if (Mayflower.isKeyPressed(Keyboard.KEY_ESCAPE)) {
            open(Screen.SELECT);
            return;
        }
        MouseInfo mouse = Mayflower.getMouseInfo();
        int x = mouse.getX();
        int y = mouse.getY();
        if (Mayflower.isKeyPressed(Keyboard.KEY_ENTER)
                || (Mayflower.mousePressed(null) && x >= 840 && y < 40)) {
            play();
            return;
        }
        if (Mayflower.mousePressed(null) && y >= 560 && x >= 0 && x < 960) {
            dragging = Piece.values()[x / 240];
            if (preview != null) {
                removeObject(preview);
            }
            preview = icon(dragging);
            addObject(preview, x, y);
        }
        if (preview != null) {
            if (Mayflower.mouseDown(null)) {
                preview.setLocation(x, y);
            } else {
                removeObject(preview);
                preview = null;
                placePiece(x, y);
            }
        }
    }

    // Place and Erase Pieces
    private void placePiece(int x, int y) {
        if (x < 0 || x >= 960 || y < 40 || y >= 560) {
            return;
        }
        int row = y / 40;
        int col = x / 40;
        int left = col * 40;
        int top = row * 40;
        if (dragging == Piece.BLOCK && tiles[row][col] == null) {
            tiles[row][col] = "block";
            Block block = new Block(left, top, 40, 40);
            blocks[row][col] = block;
            addObject(block, left, top);
        } else if (dragging == Piece.START) {
            if (startIcon != null) {
                removeObject(startIcon);
            }
            start = new int[]{Math.min(left, 960 - Player.WIDTH), top + 40};
            startIcon = new Sprite(Player.WIDTH, Player.HEIGHT, new Color(45, 109, 192, 160));
            addObject(startIcon, start[0], start[1] - Player.HEIGHT);
        } else if (dragging == Piece.FLAG) {
            if (flagIcon != null) {
                removeObject(flagIcon);
            }
            flag = new int[]{left + 10, top + 40};
            flagIcon = new Sprite("images/game/flag.png");
            addObject(flagIcon, flag[0], flag[1] - 128);
        } else if (dragging == Piece.ERASER) {
            erase(x, y, row, col);
        }
        removeText(190, 25);
    }

    private void erase(int x, int y, int row, int col) {
        if (blocks[row][col] != null) {
            removeObject(blocks[row][col]);
            blocks[row][col] = null;
            tiles[row][col] = null;
        }
        if (startIcon != null && startIcon.contains(x, y)) {
            removeObject(startIcon);
            startIcon = null;
            start = null;
        }
        if (flagIcon != null && flagIcon.contains(x, y)) {
            removeObject(flagIcon);
            flagIcon = null;
            flag = null;
        }
    }

    // Play Custom Level
    private void play() {
        if (start == null || flag == null) {
            showText("Place a start and a flag.", 16, 190, 25, Color.WHITE);
            return;
        }
        ArrayList<Block> layout = new ArrayList<Block>();
        for (int row = 0; row < tiles.length; row++) {
            for (int col = 0; col < tiles[row].length; col++) {
                if ("block".equals(tiles[row][col])) {
                    layout.add(new Block(col * 40, row * 40, 40, 40));
                }
            }
        }
        Mayflower.setWorld(new World(layout, start, flag, getBackground(), this));
    }
}
