import java.awt.*;
public class LevelSelectWorld {
    public void draw(Graphics2D g) {
        g.setColor(new Color(210, 223, 235));
        g.fillRect(0, 0, 960, 640);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 32));
        g.drawString("Select a Level", 370, 100);
        simpleButton(g, 330, 170, "1. Level 1");
        simpleButton(g, 330, 290, "3. Level 3");
        g.setFont(new Font("Arial", Font.PLAIN, 17));
        g.drawString("Click a button or press 1 or 3", 365, 440);
    }

    private void simpleButton(Graphics2D g, int x, int y, String text) {
        g.setColor(Color.WHITE);
        g.fillRect(x, y, 300, 70);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, 300, 70);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString(text, x + 78, y + 44);
    }
}
