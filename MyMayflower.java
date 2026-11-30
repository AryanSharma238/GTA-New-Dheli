import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

public class MyMayflower extends JPanel implements ActionListener, KeyListener, MouseListener {
    private enum Screen { TITLE, SELECT, PLAY, PAUSE, WIN }
    private Screen screen = Screen.TITLE;
    private World world;
    private boolean left;
    private boolean right;
    private BufferedImage titleImage = loadImage("images/backgrounds/india-title.png");

    public MyMayflower() {
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        new Timer(16, this).start();
    }

    public void actionPerformed(ActionEvent event) {
        if (screen == Screen.PLAY) {
            world.act(left, right);
            if (world.isFinished()) screen = Screen.WIN;
        }
        repaint();
    }

    public void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        if (screen == Screen.TITLE) drawTitle(g);
        else if (screen == Screen.SELECT) drawSelect(g);
        else if (screen == Screen.WIN) drawWin(g);
        else {
            world.draw(g);
            if (screen == Screen.PAUSE) drawPause(g);
        }
    }

    private void drawTitle(Graphics2D g) {
        g.drawImage(titleImage, 0, 0, 960, 640, null);
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRoundRect(240, 155, 480, 245, 25, 25);
        text(g, "GTA NEW DELHI", 260, 48, Color.WHITE);
        text(g, "Press SPACE to Start", 340, 26, new Color(255, 232, 151));
        text(g, "A / D or arrows to move     Up Arrow to jump", 380, 16, Color.WHITE);
    }

    private void drawSelect(Graphics2D g) {
        g.drawImage(titleImage, 0, 0, 960, 640, null);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(290, 115, 380, 405, 20, 20);
        text(g, "LEVELS", 180, 35, Color.WHITE);
        button(g, 355, 210, "LEVEL 1");
        button(g, 355, 310, "LEVEL 2");
        button(g, 355, 430, "LEVEL CREATOR");
        text(g, "Level Creator is coming later", 515, 15, Color.WHITE);
    }

    private void drawPause(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, 960, 640);
        g.setColor(new Color(250, 250, 250));
        g.fillRoundRect(330, 185, 300, 250, 20, 20);
        text(g, "PAUSED", 245, 35, Color.BLACK);
        button(g, 355, 300, "HOME");
        text(g, "Press P to continue", 400, 16, Color.DARK_GRAY);
    }

    private void drawWin(Graphics2D g) {
        g.drawImage(titleImage, 0, 0, 960, 640, null);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(240, 180, 480, 220, 25, 25);
        text(g, "LEVEL " + world.getLevel() + " COMPLETE", 265, 42, Color.WHITE);
        text(g, "Press SPACE for level select", 330, 23, new Color(255, 232, 151));
    }

    private void button(Graphics2D g, int x, int y, String words) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, 250, 70, 12, 12);
        g.setColor(Color.BLACK);
        g.drawRoundRect(x, y, 250, 70, 12, 12);
        g.setFont(new Font("Arial", Font.BOLD, 23));
        g.drawString(words, x + (250 - g.getFontMetrics().stringWidth(words)) / 2, y + 44);
    }

    private void text(Graphics2D g, String words, int y, int size, Color color) {
        g.setFont(new Font("Arial", Font.BOLD, size));
        g.setColor(color);
        g.drawString(words, (960 - g.getFontMetrics().stringWidth(words)) / 2, y);
    }

    public void keyPressed(KeyEvent event) {
        int key = event.getKeyCode();
        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) left = true;
        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) right = true;
        if (screen == Screen.TITLE && key == KeyEvent.VK_SPACE) screen = Screen.SELECT;
        else if (screen == Screen.SELECT && key == KeyEvent.VK_1) startLevel(1);
        else if (screen == Screen.SELECT && key == KeyEvent.VK_2) startLevel(2);
        else if (screen == Screen.PLAY && key == KeyEvent.VK_UP) world.getPlayer().jump();
        else if (screen == Screen.PLAY && key == KeyEvent.VK_P) screen = Screen.PAUSE;
        else if (screen == Screen.PAUSE && key == KeyEvent.VK_P) screen = Screen.PLAY;
        else if (screen == Screen.WIN && key == KeyEvent.VK_SPACE) screen = Screen.SELECT;
    }

    private void startLevel(int level) { world = new World(level); screen = Screen.PLAY; }
    public void keyReleased(KeyEvent event) { if (event.getKeyCode() == KeyEvent.VK_A || event.getKeyCode() == KeyEvent.VK_LEFT) left = false; if (event.getKeyCode() == KeyEvent.VK_D || event.getKeyCode() == KeyEvent.VK_RIGHT) right = false; }
    public void mousePressed(MouseEvent event) {
        requestFocusInWindow();
        int x = event.getX();
        int y = event.getY();

        if (screen == Screen.SELECT && x >= 355 && x <= 605 && y >= 210 && y <= 280) startLevel(1);
        else if (screen == Screen.SELECT && x >= 355 && x <= 605 && y >= 310 && y <= 380) startLevel(2);
        else if (screen == Screen.PLAY && x >= 855 && y <= 70) screen = Screen.PAUSE;
        else if (screen == Screen.PAUSE && x >= 355 && x <= 605 && y >= 300 && y <= 370) screen = Screen.TITLE;
    }
    public void keyTyped(KeyEvent event) { }
    public void mouseClicked(MouseEvent event) { }
    public void mouseReleased(MouseEvent event) { }
    public void mouseEntered(MouseEvent event) { }
    public void mouseExited(MouseEvent event) { }
    private BufferedImage loadImage(String name) { try { return ImageIO.read(new File(name)); } catch (Exception event) { return null; } }
}
