import java.util.ArrayList;
import mayflower.*;

public class LevelCreator extends mayflower.World {
    private enum Piece {
        BLOCK,
        START,
        FLAG,
        ERASER
    }

    private Block[][] blocks = new Block[14][24];
    private int[] start;
    private int[] flag;
    private Sprite startIcon;
    private Sprite flagIcon;
    private Piece dragging;

    // Manual Level Creation
    public LevelCreator() {
        String[] files = {
            "delhi-home.png",
            "delhi-street.png",
            "lava-quarry.png"
        };
        setFont("Monospaced", 20);
        setBackground(GameScreen.loadBackground(files[Mayflower.getRandomNumber(files.length)]));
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
            showText(names[i], 16, x - names[i].length() * 5, 623, Color.WHITE);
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
    public void act() {
        if (Mayflower.isKeyPressed(Keyboard.KEY_ESCAPE)) {
            Mayflower.setWorld(new GameScreen(GameScreen.Screen.SELECT, null));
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
        }
        if (dragging != null && !Mayflower.mouseDown(null)) {
            placePiece(x, y);
            dragging = null;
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
        if (dragging == Piece.BLOCK && blocks[row][col] == null) {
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
        for (int row = 0; row < blocks.length; row++) {
            for (int col = 0; col < blocks[row].length; col++) {
                if (blocks[row][col] != null) {
                    layout.add(new Block(col * 40, row * 40, 40, 40));
                }
            }
        }
        Mayflower.setWorld(new World(layout, start, flag, getBackground(), this));
    }
}
