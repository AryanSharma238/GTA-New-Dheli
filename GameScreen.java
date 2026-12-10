import mayflower.*;

public class GameScreen extends mayflower.World {
    // Game Screens
    public enum Screen {
        TITLE,
        SELECT,
        WIN,
        DEAD
    }

    private Screen screen;
    private World level;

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

    // End Screens
    private void showResult() {
        setBackground(new MayflowerImage(960, 640, new Color(24, 24, 24)));
        String title = "Game Over";
        String next = "Retry";

        if (screen == Screen.WIN) {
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
        button("Home", 355, 350);
    }

    // Menu Controls
    public void act() {
        if (screen == Screen.TITLE) {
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
        for (int i = 0; i < 3; i++) {
            if (Mayflower.isKeyPressed(Keyboard.KEY_1 + i) || clicked(85 + i * 270, 240)) {
                Mayflower.setWorld(new World(i + 1));
                return;
            }
        }
        if (clicked(355, 390)) {
            Mayflower.setWorld(new LevelCreator());
        } else if (Mayflower.isKeyPressed(Keyboard.KEY_ESCAPE)) {
            open(Screen.TITLE);
        }
    }

    private boolean clicked(int x, int y) {
        if (!Mayflower.mousePressed(null)) {
            return false;
        }
        MouseInfo mouse = Mayflower.getMouseInfo();
        return mouse.getX() >= x && mouse.getX() < x + 250
                && mouse.getY() >= y && mouse.getY() < y + 65;
    }

    private void result() {
        if (clicked(355, 270) || Mayflower.isKeyPressed(Keyboard.KEY_SPACE)) {
            next();
        } else if (clicked(355, 350) || Mayflower.isKeyPressed(Keyboard.KEY_ESCAPE)) {
            open(Screen.TITLE);
        }
    }

    private void next() {
        if (screen == Screen.DEAD) {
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

}
