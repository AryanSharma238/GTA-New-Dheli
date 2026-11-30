import java.awt.*;
public class TitleWorld {
    public void draw(Graphics2D g) { Screens.sky(g); g.setColor(new Color(10,16,39,180)); g.fillRoundRect(175,115,610,330,34,34); Screens.center(g,"GTA",235,72,Color.WHITE); Screens.center(g,"NEW DELHI",310,66,new Color(255,205,64)); Screens.center(g,"Press SPACE to Start",515,30,new Color(255,240,155)); Screens.center(g,"Move: A / D or arrows    Jump: UP ARROW",555,17,Color.WHITE); }
}
