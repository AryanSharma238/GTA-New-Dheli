import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class MyMayflower extends JPanel implements ActionListener, KeyListener, MouseListener, FocusListener {
    private enum Screen { TITLE, SELECT, PLAY, PAUSE, WIN, DEAD }
    private Screen screen = Screen.TITLE;
    private World world;
    private boolean[] keys = new boolean[600];
    private boolean[] blockedKeys = new boolean[600];
    private Timer timer;
    private String notice = "";
    private BufferedImage titleImage = Animation.load("images/backgrounds/delhi-home.png");

    public MyMayflower() { this(true); }
    public MyMayflower(boolean runTimer) {
        setPreferredSize(new Dimension(960, 640));
        setFocusable(true); addKeyListener(this); addMouseListener(this); addFocusListener(this);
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
        else if (screen == Screen.WIN) drawWin(g);
        else if (screen == Screen.DEAD) drawDeath(g);
        else { world.draw(g); if (screen == Screen.PAUSE) drawPause(g); }
        g.dispose();
    }

    private void drawTitle(Graphics2D g) {
        g.drawImage(titleImage, 0, 0, 960, 640, null);
        g.setPaint(new GradientPaint(0, 0, new Color(0,0,0,180), 0, 290, new Color(0,0,0,0)));
        g.fillRect(0, 0, 960, 290);
        text(g, "GTA NEW DELHI", 112, 58, Color.WHITE);
        g.setColor(new Color(0, 0, 0, 205)); g.fillRect(280, 550, 400, 54);
        text(g, "Press SPACE to Start", 585, 24, Color.WHITE);
    }

    private void drawSelect(Graphics2D g) {
        g.drawImage(titleImage, 0, 0, 960, 640, null);
        g.setColor(new Color(0, 0, 0, 175)); g.fillRect(0, 0, 960, 640);
        text(g, "Levels", 126, 38, Color.WHITE);
        button(g, 85, 240, "1  Lava Parkour");
        button(g, 355, 240, "2  Delhi Streets");
        button(g, 625, 240, "3  Mystery");
        button(g, 355, 390, "Level Creator");
        if (!notice.isEmpty()) text(g, notice, 489, 16, Color.WHITE);
    }

    private void drawPause(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 170)); g.fillRect(0, 0, 960, 640);
        g.setColor(new Color(12, 24, 32)); g.fillRect(280, 155, 400, 310);
        text(g, "PAUSED", 224, 36, Color.WHITE);
        button(g, 355, 260, "CONTINUE");
        button(g, 355, 350, "HOME");
    }

    private void drawWin(Graphics2D g) {
        world.draw(g);
        g.setColor(new Color(0, 0, 0, 225)); g.fillRect(280, 185, 400, 255);
        text(g, "Level complete", 247, 36, Color.WHITE);
        button(g, 355, 270, world.getLevel() < 3 ? "Next Level" : "Level Select");
        button(g, 355, 350, "Home");
    }

    private void drawDeath(Graphics2D g) {
        world.draw(g);
        g.setColor(new Color(0, 0, 0, 225)); g.fillRect(280, 185, 400, 255);
        text(g, "Game Over", 247, 36, Color.WHITE);
        button(g, 355, 270, "Retry");
        button(g, 355, 350, "Home");
    }

    private void advance() {
        if (world.getLevel() == 3) changeScreen(Screen.SELECT);
        else startLevel(world.getLevel() + 1, world.getHealth());
    }

    private void button(Graphics2D g, int x, int y, String words) {
        g.setColor(new Color(245, 232, 202)); g.fillRect(x, y, 250, 65);
        g.setColor(new Color(18, 29, 35)); g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.drawString(words, x + (250 - g.getFontMetrics().stringWidth(words)) / 2, y + 41);
    }

    private void text(Graphics2D g, String words, int y, int size, Color color) {
        g.setFont(new Font("SansSerif", Font.BOLD, size)); g.setColor(color);
        g.drawString(words, (960 - g.getFontMetrics().stringWidth(words)) / 2, y);
    }

    private void clearInput() {
        for (int i = 0; i < keys.length; i++) {
            blockedKeys[i] = blockedKeys[i] || keys[i]; keys[i] = false;
        }
    }
    private void changeScreen(Screen next) { clearInput(); screen = next; }
    private void startLevel(int level) { startLevel(level, 5); }
    private void startLevel(int level, int hearts) {
        world = new World(level, hearts); world.act(false, false); changeScreen(Screen.PLAY);
    }
    public void keyPressed(KeyEvent event) {
        int key = event.getKeyCode();
        if (key < 0 || key >= keys.length || blockedKeys[key] || keys[key]) return;
        keys[key] = true;
        if (screen == Screen.TITLE && key == KeyEvent.VK_SPACE) changeScreen(Screen.SELECT);
        else if (screen == Screen.SELECT && key == KeyEvent.VK_1) startLevel(1);
        else if (screen == Screen.SELECT && key == KeyEvent.VK_2) startLevel(2);
        else if (screen == Screen.SELECT && key == KeyEvent.VK_3) startLevel(3);
        else if (screen == Screen.SELECT && key == KeyEvent.VK_ESCAPE) changeScreen(Screen.TITLE);
        else if (screen == Screen.PLAY && key == KeyEvent.VK_UP) world.getPlayer().jump();
        else if (screen == Screen.PLAY && (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE)) changeScreen(Screen.PAUSE);
        else if (screen == Screen.PLAY && key == KeyEvent.VK_R) { world.restart(); clearInput(); }
        else if (screen == Screen.PAUSE && (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE)) changeScreen(Screen.PLAY);
        else if (screen == Screen.WIN && key == KeyEvent.VK_SPACE) advance();
        else if (screen == Screen.DEAD && (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_R)) startLevel(world.getLevel());
        else if ((screen == Screen.WIN || screen == Screen.DEAD) && key == KeyEvent.VK_ESCAPE) changeScreen(Screen.TITLE);
    }
    public void keyReleased(KeyEvent event) {
        int key = event.getKeyCode();
        if (key >= 0 && key < keys.length) { keys[key] = false; blockedKeys[key] = false; }
    }
    public void mousePressed(MouseEvent event) {
        requestFocusInWindow(); int x = event.getX(), y = event.getY();
        if (screen == Screen.SELECT) {
            if (y >= 240 && y < 305) {
                if (x >= 85 && x < 335) startLevel(1);
                else if (x >= 355 && x < 605) startLevel(2);
                else if (x >= 625 && x < 875) startLevel(3);
            } else if (x >= 355 && x < 605 && y >= 390 && y < 455)
                notice = "Coming later";
        } else if (screen == Screen.PLAY && x >= 904 && y >= 0 && y < 36)
            changeScreen(Screen.PAUSE);
        else if ((screen == Screen.WIN || screen == Screen.DEAD) && x >= 355 && x < 605) {
            if (y >= 270 && y < 335) {
                if (screen == Screen.WIN) advance();
                else startLevel(world.getLevel());
            } else if (y >= 350 && y < 415) changeScreen(Screen.TITLE);
        }
        else if (screen == Screen.PAUSE && x >= 355 && x <= 605) {
            if (y >= 260 && y <= 325) changeScreen(Screen.PLAY);
            else if (y >= 350 && y <= 415) changeScreen(Screen.TITLE);
        }
    }
    public void focusLost(FocusEvent event) {
        clearInput(); if (screen == Screen.PLAY) changeScreen(Screen.PAUSE);
    }
    public void focusGained(FocusEvent event) { }
    public String getScreenName() { return screen.name(); }
    public World getWorld() { return world; }
    public void keyTyped(KeyEvent event) { }
    public void mouseClicked(MouseEvent event) { }
    public void mouseReleased(MouseEvent event) { }
    public void mouseEntered(MouseEvent event) { }
    public void mouseExited(MouseEvent event) { }
}
