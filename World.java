import java.util.ArrayList;
import mayflower.Color;
import mayflower.Keyboard;
import mayflower.Mayflower;
import mayflower.MayflowerImage;
import mayflower.MouseInfo;

public class World extends mayflower.World {
    private final Player player = new Player(120, 345);
    private final Level level;
    private final GameScreen editor;
    private Hazards hazards;
    private int farthestX;

    public World(int number) {
        this(number, 5);
    }

    public World(int number, int hearts) {
        this(new Level(number), null, hearts);
    }

    public World(ArrayList<Block> blocks, int[] start, int[] flag,
                 MayflowerImage background, GameScreen editor) {
        this(new Level(blocks, start, flag, background), editor, 5);
    }

    private World(Level level, GameScreen editor, int hearts) {
        this.level = level;
        this.editor = editor;
        build(hearts);
    }

    public void restart() {
        build(5);
    }

    private void build(int hearts) {
        removeObjects(new ArrayList<mayflower.Actor>(getObjects()));
        level.build(this, player);
        hazards = new Hazards(level, player, hearts);
        farthestX = level.startX;
        addObject(new Sprite(960, 36, Color.BLACK), 0, 0);
        showText("▶", 19, 928, 24, Color.WHITE);
        if (isCustom()) {
            showText("Creator", 14, 855, 23, Color.WHITE);
        }
        showLevel();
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
        if (hazards.isDead()) {
            Mayflower.setWorld(new GameScreen(GameScreen.Screen.DEAD, this));
        } else if (level.reachedFlag(player)) {
            Mayflower.setWorld(new GameScreen(GameScreen.Screen.WIN, this));
        }
    }

    private boolean openMenu() {
        boolean pause = Mayflower.isKeyPressed(Keyboard.KEY_P)
                || Mayflower.isKeyPressed(Keyboard.KEY_ESCAPE);
        if (Mayflower.mousePressed(null)) {
            MouseInfo mouse = Mayflower.getMouseInfo();
            if (mouse.getY() < 36 && mouse.getX() >= 904) {
                pause = true;
            } else if (isCustom() && mouse.getY() < 36 && mouse.getX() >= 828) {
                Mayflower.setWorld(editor);
                return true;
            }
        }
        if (pause) {
            Mayflower.setWorld(new GameScreen(GameScreen.Screen.PAUSE, this));
        }
        return pause;
    }

    public void act(boolean left, boolean right) {
        if (hazards.isDead() || level.reachedFlag(player)) {
            return;
        }
        hazards.act();
        if (checkContacts(player.getBottom(), false)) {
            return;
        }
        int speed = Player.WALK_SPEED;
        if (hazards.isPowered()) {
            speed = Player.BOOST_SPEED;
        }
        player.act(left, right, level.blocks, speed, this);
        if (!hazards.rescued && !hazards.isDead()) {
            checkContacts(player.getBottom(), false);
        }
        if (!hazards.rescued && !hazards.isDead()) {
            farthestX = Math.max(farthestX, Math.min(player.getX(), level.flagX));
        }
    }

    private void showLevel() {
        int cameraX = 0;
        if (!isCustom()) {
            cameraX = Math.max(0, Math.min(player.getX() - 320, level.flagX - 760));
        }
        level.show(cameraX);
        player.show(cameraX);
        if (!hazards.isVisible()) {
            player.setLocation(-300, 0);
        }
        for (int i = 0; i < 5; i++) {
            Color color = Color.DARK_GRAY;
            if (i < getHealth()) {
                color = Color.RED;
            }
            showText("♥", 24, 20 + i * 25, 25, color);
        }
        showText("Score " + (farthestX - level.startX + hazards.bonus), 14, 780, 23, Color.WHITE);
    }

    public boolean checkContacts(int oldBottom, boolean falling) {
        return hazards.checkContacts(oldBottom, falling);
    }

    public boolean isCustom() {
        return editor != null;
    }

    public GameScreen getEditor() {
        return editor;
    }
    public int getLevel() {
        return level.number;
    }

    public int getHealth() {
        return hazards.health;
    }
}
