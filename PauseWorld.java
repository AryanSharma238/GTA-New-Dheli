import java.awt.*;
public class PauseWorld { public void draw(Graphics2D g) { g.setColor(new Color(0,0,0,155));g.fillRect(0,0,960,640);g.setColor(new Color(22,30,59));g.fillRoundRect(285,160,390,300,28,28);Screens.center(g,"PAUSED",240,45,Color.WHITE);Screens.button(g,355,300,"HOME");Screens.center(g,"Press P to keep playing",420,17,Color.WHITE); } }
