import java.awt.EventQueue;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import mayflower.Mayflower;

public class MyMayflower extends Mayflower {
    private GameScreen screen;
    private volatile boolean tickWaiting;

    public MyMayflower() {
        super("GTA New Delhi", 960, 640);
    }

    public void init() {
        screen = new GameScreen();
        screen.setSize(960, 640);
        setWorld(new mayflower.World() {
            public void act() {
                Window window = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
                if (window == null) screen.pauseForFocusLoss();
                screen.act();
            }

            public void render(Graphics2D g) {
                screen.paint(g);
            }
        });
    }

    public void tick() {
        if (tickWaiting) return;
        tickWaiting = true;
        EventQueue.invokeLater(this::updateScreen);
    }

    private void updateScreen() {
        super.tick();
        tickWaiting = false;
    }

    public void keyPressed(int key, char letter) {
        screen.keyPressed(key);
    }

    public void keyReleased(int key, char letter) {
        screen.keyReleased(key);
    }

    public void mousePressed(int button, int x, int y) {
        screen.mousePressed(x, y);
    }

    public void mouseReleased(int button, int x, int y) {
        screen.mouseReleased(x, y);
    }

    public void mouseDragged(int oldX, int oldY, int x, int y) {
        screen.mouseDragged(x, y);
    }
}
