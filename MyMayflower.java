import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MyMayflower extends JPanel implements ActionListener, KeyListener, MouseListener {
    private String screen = "title";
    private World world;
    private boolean left;
    private boolean right;

    public MyMayflower() {
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        new Timer(16, this).start();
    }

    public void actionPerformed(ActionEvent event) {
        if (screen.equals("play")) {
            world.act(left, right);
            if (world.isFinished()) screen = "win";
        }
        repaint();
    }

    public void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        if (screen.equals("title")) new TitleWorld().draw(g);
        else if (screen.equals("select")) new LevelSelectWorld().draw(g);
        else if (screen.equals("win")) new WinWorld().draw(g);
        else {
            world.draw(g);
            if (screen.equals("pause")) new PauseWorld().draw(g);
        }
    }

    private void startLevel(int level) {
        if (level == 1) world = new Level1World();
        if (level == 2) world = new Level2World();
        if (level == 3) world = new Level3World();
        screen = "play";
    }

    public void keyPressed(KeyEvent event) {
        int key = event.getKeyCode();
        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) left = true;
        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) right = true;
        if (screen.equals("title") && key == KeyEvent.VK_SPACE) screen = "select";
        else if (screen.equals("select") && key >= KeyEvent.VK_1 && key <= KeyEvent.VK_3) startLevel(key - KeyEvent.VK_0);
        else if (screen.equals("play") && key == KeyEvent.VK_UP) world.getPlayer().jump();
        else if (screen.equals("play") && key == KeyEvent.VK_P) screen = "pause";
        else if (screen.equals("pause") && key == KeyEvent.VK_P) screen = "play";
        else if (screen.equals("win") && key == KeyEvent.VK_SPACE) screen = "select";
    }

    public void keyReleased(KeyEvent event) {
        int key = event.getKeyCode();
        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) left = false;
        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) right = false;
    }

    public void mousePressed(MouseEvent event) {
        requestFocusInWindow();
        int x = event.getX();
        int y = event.getY();
        if (screen.equals("select") && x >= 315 && x <= 645) {
            if (y >= 145 && y <= 227) startLevel(1);
            else if (y >= 270 && y <= 352) startLevel(2);
            else if (y >= 395 && y <= 477) startLevel(3);
        } else if (screen.equals("play") && x >= 875 && y <= 65) screen = "pause";
        else if (screen.equals("pause") && x >= 355 && x <= 605 && y >= 300 && y <= 370) screen = "title";
    }

    public void keyTyped(KeyEvent event) { }
    public void mouseClicked(MouseEvent event) { }
    public void mouseReleased(MouseEvent event) { }
    public void mouseEntered(MouseEvent event) { }
    public void mouseExited(MouseEvent event) { }
}
