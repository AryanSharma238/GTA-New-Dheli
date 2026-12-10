import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import mayflower.Mayflower;

public class MyMayflower extends Mayflower {
    private GameScreen screen;

    public MyMayflower() {
        super("GTA New Delhi", 960, 640);
    }

    @Override
    public void initGUI(String title) {
        super.initGUI(title);
        for (Frame frame : Frame.getFrames()) {
            if (!title.equals(frame.getTitle()) || !frame.isShowing()) continue;

            Insets border = frame.getInsets();
            _setMouseOffset(border.left, border.top);
            frame.addWindowFocusListener(new WindowAdapter() {
                public void windowLostFocus(WindowEvent event) {
                    synchronized (screen) {
                        screen.pauseForFocusLoss();
                    }
                }
            });
            break;
        }
    }

    public void init() {
        screen = new GameScreen();
        screen.setSize(960, 640);
        setWorld(new mayflower.World() {
            public void act() {
                synchronized (screen) {
                    screen.actionPerformed(null);
                }
            }

            public void render(Graphics2D g) {
                synchronized (screen) {
                    screen.paint(g);
                }
            }
        });
    }

    public void keyPressed(int key, char letter) {
        sendKey(KeyEvent.KEY_PRESSED, key, letter);
    }

    public void keyReleased(int key, char letter) {
        sendKey(KeyEvent.KEY_RELEASED, key, letter);
    }

    private void sendKey(int type, int key, char letter) {
        if (screen == null) return;
        KeyEvent event = new KeyEvent(screen, type, 0, 0, key, letter);
        synchronized (screen) {
            if (type == KeyEvent.KEY_PRESSED) screen.keyPressed(event);
            else screen.keyReleased(event);
        }
    }

    public void mousePressed(int button, int x, int y) {
        sendMouse(MouseEvent.MOUSE_PRESSED, x, y);
    }

    public void mouseReleased(int button, int x, int y) {
        sendMouse(MouseEvent.MOUSE_RELEASED, x, y);
    }

    public void mouseDragged(int oldX, int oldY, int x, int y) {
        sendMouse(MouseEvent.MOUSE_DRAGGED, x, y);
    }

    private void sendMouse(int type, int x, int y) {
        if (screen == null) return;
        MouseEvent event = new MouseEvent(screen, type, 0, 0, x, y, 1, false);
        synchronized (screen) {
            if (type == MouseEvent.MOUSE_PRESSED) screen.mousePressed(event);
            else if (type == MouseEvent.MOUSE_RELEASED) screen.mouseReleased(event);
            else screen.mouseDragged(event);
        }
    }
}
