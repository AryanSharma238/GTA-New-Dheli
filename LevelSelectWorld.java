import java.awt.*;
public class LevelSelectWorld { public void draw(Graphics2D g) { Screens.sky(g); Screens.center(g,"CHOOSE A LEVEL",105,42,Color.WHITE); Screens.button(g,315,145,"LEVEL 1"); Screens.button(g,315,270,"LEVEL 2"); Screens.button(g,315,395,"LEVEL 3"); } }
