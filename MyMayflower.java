import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import mayflower.Mayflower;

public class MyMayflower extends Mayflower {
    private GameScreen screen;
    private mayflower.World activeWorld;
    private String activeScreen;

    public MyMayflower() {
        super("GTA New Delhi", 960, 640);
        for (Frame frame : Frame.getFrames()) {
            if (frame.getTitle().equals("GTA New Delhi")) {
                Insets insets = frame.getInsets();
                setMouseOffset(insets.left, insets.top);
                frame.addWindowFocusListener(new WindowAdapter() {
                    public void windowLostFocus(WindowEvent event) {
                        pauseOnFocusLoss();
                    }
                });
            }
        }
    }

    public void init() {
        screen = new GameScreen();
        updateWorld();
    }

    private void updateWorld() {
        String next = screen.getScreenName();
        if (next.equals("PLAY")) {
            World level = screen.getWorld();
            if (activeWorld != level) {
                level.setScreen(screen);
                activeWorld = level;
                setWorld(activeWorld);
            }
        } else if (!next.equals(activeScreen)) {
            activeWorld = new MenuWorld(screen);
            setWorld(activeWorld);
        }
        activeScreen = next;
    }

    public synchronized void tick() {
        super.tick();
    }

    public void update() {
        super.update();
        updateWorld();
    }

    public synchronized void keyPressed(int key, char character) {
        super.keyPressed(key, character);
        screen.keyPressed(key);
        updateWorld();
    }

    public synchronized void keyReleased(int key, char character) {
        super.keyReleased(key, character);
        screen.keyReleased(key);
    }

    public synchronized void mousePressed(int button, int x, int y) {
        super.mousePressed(button, x, y);
        screen.mousePressed(x, y);
        updateWorld();
    }

    public synchronized void mouseReleased(int button, int x, int y) {
        super.mouseReleased(button, x, y);
        screen.mouseReleased(x, y);
    }

    public synchronized void mouseDragged(int oldX, int oldY, int x, int y) {
        super.mouseDragged(oldX, oldY, x, y);
        screen.mouseDragged(x, y);
    }

    public synchronized void mouseClicked(int button, int x, int y, int count) {
        super.mouseClicked(button, x, y, count);
    }

    public synchronized void mouseMoved(int oldX, int oldY, int x, int y) {
        super.mouseMoved(oldX, oldY, x, y);
    }

    private synchronized void pauseOnFocusLoss() {
        screen.focusLost();
        updateWorld();
    }

    private static class MenuWorld extends mayflower.World {
        private GameScreen screen;

        public MenuWorld(GameScreen screen) {
            this.screen = screen;
        }

        public void act() {
        }

        public void render(Graphics2D g) {
            screen.draw(g);
        }
    }
}
