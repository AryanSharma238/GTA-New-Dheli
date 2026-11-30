import java.awt.*;
public class Screens {
    public static void sky(Graphics2D g) { g.setPaint(new GradientPaint(0,0,new Color(27,35,80),0,640,new Color(255,157,91))); g.fillRect(0,0,960,640); }
    public static void center(Graphics2D g,String text,int y,int size,Color color) { g.setFont(new Font("SansSerif",Font.BOLD,size)); g.setColor(color); g.drawString(text,(960-g.getFontMetrics().stringWidth(text))/2,y); }
    public static void button(Graphics2D g,int x,int y,String text) { g.setColor(new Color(246,181,54)); g.fillRoundRect(x,y,330,82,18,18); g.setColor(new Color(46,36,31)); g.setFont(new Font("SansSerif",Font.BOLD,25)); g.drawString(text,x+(330-g.getFontMetrics().stringWidth(text))/2,y+50); }
}
