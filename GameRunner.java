import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;

public class GameRunner {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("GTA New Delhi");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new MyMayflower()); frame.setSize(960, 640);
            frame.setResizable(false); frame.setLocationRelativeTo(null); frame.setVisible(true);
        });
    }
}

class MyMayflower extends JPanel implements ActionListener, KeyListener, MouseListener {
    enum Screen { TITLE, SELECT, PLAY, PAUSE, WIN }
    private Screen screen = Screen.TITLE;
    private ScrollingWorld world; private boolean left, right;
    MyMayflower() { setFocusable(true); addKeyListener(this); addMouseListener(this); new javax.swing.Timer(16, this).start(); }
    public void actionPerformed(ActionEvent e) { if (screen == Screen.PLAY) { world.act(left, right); if (world.finished) screen=Screen.WIN; } repaint(); }
    private void start(int level) { world = new ScrollingWorld(level); screen=Screen.PLAY; requestFocusInWindow(); }
    protected void paintComponent(Graphics gg) {
        super.paintComponent(gg); Graphics2D g=(Graphics2D)gg; g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        if(screen==Screen.TITLE) title(g); else if(screen==Screen.SELECT) select(g); else if(screen==Screen.WIN) win(g); else { world.draw(g); if(screen==Screen.PAUSE) pause(g); }
    }
    private void sky(Graphics2D g) { g.setPaint(new GradientPaint(0,0,new Color(27,35,80),0,640,new Color(255,157,91))); g.fillRect(0,0,960,640); }
    private void title(Graphics2D g) { sky(g); g.setColor(new Color(10,16,39,180)); g.fillRoundRect(175,115,610,330,34,34); center(g,"GTA",235,72,Color.WHITE); center(g,"NEW DELHI",310,66,new Color(255,205,64)); center(g,"A three-level Java platform game",365,22,Color.WHITE); center(g,"Press SPACE to Start",515,30,new Color(255,240,155)); center(g,"Move: A / D or arrow keys    Jump: SPACE",555,17,Color.WHITE); }
    private void select(Graphics2D g) { sky(g); center(g,"CHOOSE A LEVEL",105,42,Color.WHITE); for(int i=1;i<=3;i++) button(g,315,145+(i-1)*125,330,82,"LEVEL "+i); center(g,"Each level shares the same practice course for now.",550,17,Color.WHITE); }
    private void pause(Graphics2D g) { g.setColor(new Color(0,0,0,155));g.fillRect(0,0,960,640);g.setColor(new Color(22,30,59));g.fillRoundRect(285,160,390,300,28,28);center(g,"PAUSED",240,45,Color.WHITE);button(g,355,300,250,70,"HOME");center(g,"Press P to keep playing",420,17,Color.WHITE); }
    private void win(Graphics2D g) { sky(g); center(g,"LEVEL COMPLETE!",230,54,Color.WHITE);center(g,"Great job reaching the finish.",300,25,new Color(255,239,155));center(g,"Press SPACE for level selection",510,24,Color.WHITE); }
    private void button(Graphics2D g,int x,int y,int w,int h,String text){g.setColor(new Color(246,181,54));g.fillRoundRect(x,y,w,h,18,18);g.setColor(new Color(46,36,31));g.setFont(new Font("SansSerif",Font.BOLD,25));g.drawString(text,x+(w-g.getFontMetrics().stringWidth(text))/2,y+h/2+9);}
    private void center(Graphics2D g,String t,int y,int s,Color c){g.setFont(new Font("SansSerif",Font.BOLD,s));g.setColor(c);g.drawString(t,(960-g.getFontMetrics().stringWidth(t))/2,y);}
    public void keyPressed(KeyEvent e){int k=e.getKeyCode();if(k==KeyEvent.VK_A||k==KeyEvent.VK_LEFT)left=true;if(k==KeyEvent.VK_D||k==KeyEvent.VK_RIGHT)right=true;if(screen==Screen.TITLE&&k==KeyEvent.VK_SPACE)screen=Screen.SELECT;else if(screen==Screen.SELECT&&k>=KeyEvent.VK_1&&k<=KeyEvent.VK_3)start(k-KeyEvent.VK_0);else if(screen==Screen.PLAY&&k==KeyEvent.VK_SPACE)world.player.jump();else if(screen==Screen.PLAY&&k==KeyEvent.VK_P)screen=Screen.PAUSE;else if(screen==Screen.PAUSE&&k==KeyEvent.VK_P)screen=Screen.PLAY;else if(screen==Screen.WIN&&k==KeyEvent.VK_SPACE)screen=Screen.SELECT;}
    public void keyReleased(KeyEvent e){int k=e.getKeyCode();if(k==KeyEvent.VK_A||k==KeyEvent.VK_LEFT)left=false;if(k==KeyEvent.VK_D||k==KeyEvent.VK_RIGHT)right=false;} public void keyTyped(KeyEvent e){}
    public void mousePressed(MouseEvent e){requestFocusInWindow();int x=e.getX(),y=e.getY();if(screen==Screen.SELECT&&x>=315&&x<=645){if(y>=145&&y<=227)start(1);else if(y>=270&&y<=352)start(2);else if(y>=395&&y<=477)start(3);}else if(screen==Screen.PLAY&&x>=875&&y<=65)screen=Screen.PAUSE;else if(screen==Screen.PAUSE&&x>=355&&x<=605&&y>=300&&y<=370)screen=Screen.TITLE;}
    public void mouseClicked(MouseEvent e){} public void mouseReleased(MouseEvent e){} public void mouseEntered(MouseEvent e){} public void mouseExited(MouseEvent e){}
}

class ScrollingWorld {
    static final int GROUND=520; final Player player=new Player(90,420); final ArrayList<Block> blocks=new ArrayList<>(); int camera; boolean finished; final int level;
    ScrollingWorld(int level){this.level=level;blocks.add(new Block(0,GROUND,3000,70,new Color(62,66,78)));int[][] data={{380,430},{650,360},{940,420},{1270,335},{1600,405}};for(int[] p:data)blocks.add(new Block(p[0],p[1],140,24,new Color(106,81,58)));}
    void act(boolean left,boolean right){player.act(left,right,blocks);camera=Math.max(0,player.x-250);if(player.x>2050)finished=true;}
    void draw(Graphics2D g){g.setPaint(new GradientPaint(0,0,new Color(77,126,191),0,640,new Color(255,211,127)));g.fillRect(0,0,960,640);city(g);g.translate(-camera,0);for(Block b:blocks)b.draw(g);g.setColor(new Color(66,154,77));g.fillRect(2075,385,8,135);g.setColor(Color.WHITE);g.fillRoundRect(2083,385,112,54,8,8);g.setColor(new Color(30,36,56));g.setFont(new Font("SansSerif",Font.BOLD,16));g.drawString("FINISH",2100,417);player.draw(g);g.translate(camera,0);g.setColor(new Color(22,30,59,190));g.fillRoundRect(18,16,280,50,12,12);g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,20));g.drawString("LEVEL "+level+" - PRACTICE COURSE",34,48);g.setColor(new Color(246,181,54));g.fillRoundRect(875,16,65,50,12,12);g.setColor(new Color(38,33,36));g.setFont(new Font("SansSerif",Font.BOLD,18));g.drawString("PAUSE",882,47);}
    void city(Graphics2D g){for(int i=-1;i<12;i++){int x=i*145-(camera/5%145),h=120+(i*37&90);g.setColor(i%2==0?new Color(103,86,130):new Color(83,75,116));g.fillRect(x,GROUND-h,118,h);g.setColor(new Color(255,209,113));for(int wx=x+14;wx<x+105;wx+=27)for(int wy=GROUND-h+18;wy<GROUND-12;wy+=32)g.fillRect(wx,wy,10,15);}}
}

abstract class Actor { int x,y; Actor(int x,int y){this.x=x;this.y=y;} }
class Block extends Actor { final int w,h;final Color c; Block(int x,int y,int w,int h,Color c){super(x,y);this.w=w;this.h=h;this.c=c;} Rectangle bounds(){return new Rectangle(x,y,w,h);}void draw(Graphics2D g){g.setColor(c);g.fillRoundRect(x,y,w,h,8,8);g.setColor(c.brighter());g.fillRect(x,y,w,4);} }
abstract class GravityActor extends Actor { double vy;boolean onGround;GravityActor(int x,int y){super(x,y);}void applyGravity(){vy=Math.min(vy+.85,18);y+=vy;} }
class Player extends GravityActor { final Animation walkRight=new Animation("images/walk_right","walk_right_");final Animation walkLeft=new Animation("images/walk_left","walk_left_");boolean facingLeft;Player(int x,int y){super(x,y);}void act(boolean left,boolean right,ArrayList<Block> blocks){if(left||right){facingLeft=left;x=Math.max(0,x+(left?-5:5));}applyGravity();onGround=false;Rectangle feet=new Rectangle(x+9,y+58,34,8);for(Block b:blocks)if(feet.intersects(b.bounds())&&vy>=0){y=b.y-66;vy=0;onGround=true;}}void jump(){if(onGround){vy=-16;onGround=false;}}void draw(Graphics2D g){(facingLeft?walkLeft:walkRight).draw(g,x,y,52,66);}}
class Animation { final BufferedImage[] frames=new BufferedImage[8];int tick;Animation(String folder,String prefix){for(int i=0;i<8;i++)try{frames[i]=ImageIO.read(new File(folder+"/"+prefix+String.format("%02d.png",i+1)));}catch(Exception ignored){}}void draw(Graphics2D g,int x,int y,int w,int h){BufferedImage f=frames[(tick++/7)%8];if(f!=null)g.drawImage(f,x,y,w,h,null);else{g.setColor(new Color(240,177,101));g.fillOval(x,y,w,h);}}}
