import java.awt.*;
import java.util.ArrayList;

public class ScrollingWorld extends World {
    protected Player player = new Player(90, 390);
    protected ArrayList<Block> blocks = new ArrayList<Block>();
    protected int level;
    protected boolean finished;

    public ScrollingWorld(int level) {
        this.level = level;
        blocks.add(new Block(0, 520, 960, 70));
        blocks.add(new Block(260, 430, 140, 24));
        blocks.add(new Block(500, 360, 140, 24));
        blocks.add(new Block(730, 425, 130, 24));
    }

    public void act(boolean left, boolean right) {
        player.act(left, right, blocks);
        if (player.getX() > 880) finished = true;
    }

    public Player getPlayer() { return player; }
    public boolean isFinished() { return finished; }

    public void draw(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(77, 126, 191), 0, 640, new Color(255, 211, 127)));
        g.fillRect(0, 0, 960, 640);
        for (int i = 0; i < 8; i++) {
            int x = i * 130;
            int h = 120 + (i % 3) * 45;
            g.setColor(i % 2 == 0 ? new Color(103, 86, 130) : new Color(83, 75, 116));
            g.fillRect(x, 520 - h, 105, h);
        }
        for (Block block : blocks) block.draw(g);
        g.setColor(new Color(66, 154, 77));
        g.fillRect(905, 390, 8, 130);
        g.setColor(Color.WHITE);
        g.fillRoundRect(913, 390, 42, 35, 8, 8);
        g.setColor(new Color(30, 36, 56));
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString("END", 920, 412);
        player.draw(g);
        g.setColor(new Color(22, 30, 59, 190));
        g.fillRoundRect(18, 16, 150, 50, 12, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString("LEVEL " + level, 34, 48);
        g.setColor(new Color(246, 181, 54));
        g.fillRoundRect(875, 16, 65, 50, 12, 12);
        g.setColor(new Color(38, 33, 36));
        g.setFont(new Font("SansSerif", Font.BOLD, 17));
        g.drawString("PAUSE", 881, 47);
    }
}
