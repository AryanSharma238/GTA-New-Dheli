import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class World {
    private Player player = new Player(120, 350);
    private ArrayList<Block> blocks = new ArrayList<Block>();
    private ArrayList<Enemy> enemies = new ArrayList<Enemy>();
    private BufferedImage background = loadImage("images/backgrounds/india-level.png");
    private int cameraX;
    private boolean finished;
    private int level;

    public World(int level) {
        this.level = level;
        blocks.add(new Block(0, 520, 3600, 80));
        blocks.add(new Block(480, 420, 150, 25));
        blocks.add(new Block(920, 360, 150, 25));
        blocks.add(new Block(1450, 430, 180, 25));
        blocks.add(new Block(2050, 370, 160, 25));
        enemies.add(new Enemy(650, 480, "spike"));
        enemies.add(new Enemy(1150, 370, "bell"));
        if (level == 2) {
            enemies.add(new Enemy(1720, 480, "spike"));
            enemies.add(new Enemy(2440, 370, "bell"));
            enemies.add(new Enemy(2750, 480, "spike"));
        }
    }

    public void act(boolean left, boolean right) {
        player.act(left, right, blocks);
        for (Enemy enemy : enemies) {
            enemy.act(player.getX());
            if (player.getBounds().intersects(enemy.getBounds())) {
                if (enemy.isBell() && player.getYSpeed() > 0 && player.getBottom() <= enemy.getY() + 35) {
                    enemy.flatten();
                    player.bounce();
                } else {
                    player.reset();
                }
            }
        }
        cameraX = Math.max(0, player.getX() - 360);
        if (player.getX() > 3100) finished = true;
    }

    public void draw(Graphics2D g) {
        int backgroundX = -(cameraX / 6);
        g.drawImage(background, backgroundX, 0, 960, 540, null);
        g.drawImage(background, backgroundX + 960, 0, 960, 540, null);
        g.translate(-cameraX, 0);
        for (Block block : blocks) block.draw(g);
        for (Enemy enemy : enemies) enemy.draw(g);
        player.draw(g);
        g.setColor(new Color(55, 146, 77));
        g.fillRect(3150, 360, 8, 160);
        g.setColor(Color.WHITE);
        g.fillRoundRect(3158, 360, 80, 38, 8, 8);
        g.setColor(Color.BLACK);
        g.drawString("FINISH", 3172, 385);
        g.translate(cameraX, 0);
        g.setColor(new Color(20, 20, 20, 180));
        g.fillRoundRect(18, 16, 210, 50, 10, 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("LEVEL " + level, 35, 48);
        g.setColor(Color.WHITE);
        g.fillRoundRect(855, 16, 85, 50, 10, 10);
        g.setColor(Color.BLACK);
        g.drawString("PAUSE", 865, 48);
    }

    public Player getPlayer() { return player; }
    public boolean isFinished() { return finished; }
    public int getLevel() { return level; }
    private BufferedImage loadImage(String name) { try { return ImageIO.read(new File(name)); } catch (Exception event) { return null; } }
}
