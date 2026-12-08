import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mayflower.Actor;

public class World extends mayflower.World {
    public static final int BOOST_TICKS = 300, DAMAGE_TICKS = 90;
    private Player player = new Player(120, 345);
    private ArrayList<Block> blocks = new ArrayList<Block>();
    private ArrayList<Enemy> enemies = new ArrayList<Enemy>();
    private ArrayList<Samosa> samosas = new ArrayList<Samosa>();
    private BufferedImage background;
    private int cameraX, level, finishX, health, boostTicks, damageTicks, maxX;
    private int resetCount, stompPoints;
    private boolean finished;
    private int rescueTicks;
    private ArrayList<Block> customBlocks;
    private Point customStart, customFlag;
    private GameScreen screen;

    public World(ArrayList<Block> layout, Point start, Point flag, BufferedImage scenery) {
        customBlocks = new ArrayList<Block>(layout);
        customStart = new Point(start);
        customFlag = new Point(flag);
        background = scenery;
        restart();
    }

    public boolean isCustom() {
        return customBlocks != null;
    }


    public World(int level) {
        this(level, 5);
    }


    public World(int level, int hearts) {
        this.level = level;
        background = Animation.load(level == 1 ? "images/backgrounds/lava-quarry.png"
                                                : "images/backgrounds/delhi-street.png");
        restart();
        health = hearts;
    }

    public void restart() {
        removeObjects(getObjects());
        blocks.clear();
        enemies.clear();
        samosas.clear();
        if (isCustom()) {
            blocks.addAll(customBlocks);
            finishX = customFlag.x;
        } else if (level == 1) {
            TileMap.loadLava(blocks);
            samosas.add(new Samosa(820, 330));
            samosas.add(new Samosa(1720, 440));
            samosas.add(new Samosa(2940, 340));
            finishX = 3450;
        } else if (level == 2) {
            TileMap.loadStreets(blocks);
            enemies.add(new Enemy(1450, 550, 1350, 1710));
            enemies.add(new Enemy(2550, 390, 2510, 2720));
            enemies.add(new Enemy(3980, 550, 3860, 4250));
            samosas.add(new Samosa(710, 340));
            samosas.add(new Samosa(2310, 400));
            samosas.add(new Samosa(3710, 320));
            finishX = 4260;
        } else {
            TileMap.loadRooftops(blocks);
            enemies.add(new Enemy(1560,440,1480,1770));
            enemies.add(new Enemy(2910,460,2860,3110));
            samosas.add(new Samosa(930,305));
            samosas.add(new Samosa(2240,350));
            finishX = 3520;
        }
        health = 5;
        maxX = isCustom() ? customStart.x : 120;
        cameraX = 0;
        boostTicks = 0;
        damageTicks = 0;
        rescueTicks = 0;
        stompPoints = 0;
        finished = false;
        respawn();

        for (Block block : blocks) {
            addObject(block, block.getX(), block.getY());
        }
        for (Enemy enemy : enemies) {
            addObject(enemy, enemy.getX(), enemy.getY());
        }
        for (Samosa samosa : samosas) {
            addObject(samosa, samosa.getX(), samosa.getY());
        }
        addObject(player, player.getX(), player.getY());
    }

    public void setScreen(GameScreen screen) {
        this.screen = screen;
    }

    public void act() {
        if (screen != null) {
            screen.tick();
        }
    }

    public void render(Graphics2D g) {
        if (screen == null) {
            draw(g);
        } else {
            screen.draw(g);
        }
    }

    // The world steps its actors in contact-check order and draws them with the camera offset.
    protected List<Class<? extends Actor>> getActOrder() {
        return Collections.emptyList();
    }

    protected List<Class<? extends Actor>> getPaintOrder() {
        return Collections.emptyList();
    }

    private void respawn() {
        if (isCustom()) player.place(customStart.x, customStart.y - Player.HEIGHT);
        else player.place(120, (level == 1 ? 520 : 550) - Player.HEIGHT);
        boostTicks = 0;
        cameraX = 0;
        resetCount++;
    }

    public void act(boolean left, boolean right) {
        if (finished || isDead()) return;
        if (rescueTicks > 0) rescueTicks--;
        if (boostTicks > 0) boostTicks--;
        if (damageTicks > 0) damageTicks--;
        for (Samosa samosa : samosas) samosa.act();
        int beforeReset = resetCount;
        for (Enemy enemy : enemies) enemy.act();
        if (checkContacts(player.getBottom(), false)) return;
        player.act(left, right, blocks, isPowered() ? Player.BOOST_SPEED : Player.WALK_SPEED, this);
        if (resetCount != beforeReset || isDead()) return;
        checkContacts(player.getBottom(), false);
        if (resetCount != beforeReset || isDead()) return;
        maxX = Math.max(maxX, Math.min(player.getX(), finishX));
        if (isCustom()) {
            Rectangle goal = new Rectangle(customFlag.x, customFlag.y - 128, 45, 128);
            if (player.getBounds().intersects(goal)) finished = true;
        } else {
            cameraX = Math.max(0, Math.min(player.getX() - 320, finishX - 760));
            if (player.getX() >= finishX && player.isOnGround()) finished = true;
        }
    }

    public boolean checkContacts(int oldBottom, boolean falling) {
        for (Samosa samosa : samosas) {
            if (!samosa.isCollected() && player.isTouching(samosa)) {
                samosa.collect();
                boostTicks = BOOST_TICKS;
            }
        }
        if (level == 1 && player.getBottom() > 580) {
            bounceFromLava();
            return true;
        }
        if (player.getY() > 700) {
            if (!isPowered()) health--;
            if (!isDead()) { respawn(); damageTicks = DAMAGE_TICKS; }
            return true;
        }
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive() || !player.isTouching(enemy)) continue;
            if (falling && player.getYSpeed() > 0 && oldBottom <= enemy.getY()) {
                enemy.flatten();
                stompPoints += 100;
                player.bounce(enemy.getY());
                return true;
            }
            if (!isPowered() && damageTicks == 0 && rescueTicks == 0) {
                health--;
                damageTicks = DAMAGE_TICKS;
                if (isDead()) return true;
            }
        }
        return false;
    }

    private void bounceFromLava() {
        int center = player.getX() + Player.WIDTH / 2;
        Rectangle nearest = null;
        int best = Integer.MAX_VALUE;
        for (Block block : blocks) {
            Rectangle surface = block.getBounds();
            int landing = Math.max(surface.x + Player.WIDTH / 2,
                Math.min(center, surface.x + surface.width - Player.WIDTH / 2));
            int distance = Math.abs(landing - center);
            if (distance < best) { nearest = surface; best = distance; }
        }
        int x = Math.max(nearest.x, Math.min(player.getX(), nearest.x + nearest.width - Player.WIDTH));
        player.place(x, nearest.y - Player.HEIGHT);
        player.bounce(nearest.y);
        rescueTicks = 48;
        resetCount++;
        cameraX = Math.max(0, Math.min(x - 320, finishX - 760));
    }

    public boolean isDead() {
        return health <= 0;
    }


    public void draw(Graphics2D g) {
        g.drawImage(background, 0, 0, 960, 640, null);
        if (level == 3) {
            g.setColor(new Color(15, 25, 61, 110));
            g.fillRect(0, 0, 960, 640);
        }
        Graphics2D scene = (Graphics2D) g.create();
        scene.translate(-cameraX, 0);
        if (level == 1) {
            scene.setColor(new Color(157, 49, 23));
            scene.fillRect(cameraX, 580, 960, 60);
        } else if (!isCustom()) {
            scene.setColor(new Color(25, 29, 32));
            scene.fillRect(cameraX, 610, 960, 30);
        }
        for (Block block : blocks) block.draw(scene);
        for (Samosa samosa : samosas) samosa.draw(scene);
        for (Enemy enemy : enemies) enemy.draw(scene);
        if (isPowered()) {
            scene.setColor(new Color(255, 207, 65, 90));
            scene.fillRoundRect(player.getX() - 10, player.getY() - 8, 66, 191, 30, 30);
        }
        if ((damageTicks == 0 || damageTicks % 10 < 6) && (rescueTicks == 0 || rescueTicks % 8 < 4)) player.draw(scene);
        if (isCustom()) drawFlag(scene, customFlag.x, customFlag.y);
        else drawFlag(scene, finishX + Player.WIDTH / 2, level == 1 ? 520 : 550);
        scene.dispose();
        drawHud(g);
    }

    static void drawFlag(Graphics2D g, int x, int floor) {
        g.setColor(new Color(35, 35, 35));
        g.fillRect(x, floor - 128, 5, 128);
        g.setColor(new Color(40, 135, 83));
        g.fillPolygon(new int[]{x + 5, x + 53, x + 5},
                      new int[]{floor - 128, floor - 111, floor - 94}, 3);
    }

    private void drawHud(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 960, 36);
        for (int i = 0; i < 5; i++) {
            int x = 14 + i * 24, y = 10;
            g.setColor(i < health ? new Color(232, 66, 76) : new Color(65, 65, 65));
            g.fillOval(x, y, 10, 10);
            g.fillOval(x + 8, y, 10, 10);
            g.fillPolygon(new int[]{x, x + 18, x + 9}, new int[]{y + 6, y + 6, y + 19}, 3);
        }
        g.setColor(new Color(65, 65, 65));
        g.fillRect(395, 15, 170, 6);
        g.setColor(Color.WHITE);
        g.fillRect(395, 15, (int)(170 * getProgress()), 6);
        g.setFont(new Font("Dialog", Font.PLAIN, 14));
        g.drawString((int)(100 * getProgress()) + "%", 575, 23);
        g.drawString("Score " + getScore(), 760, 23);
        g.fillPolygon(new int[]{923, 935, 923}, new int[]{10, 18, 26}, 3);
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isFinished() {
        return finished;
    }

    public int getLevel() {
        return level;
    }

    public int getHealth() {
        return health;
    }

    public int getScore() {
        return maxX - (isCustom() ? customStart.x : 120) + stompPoints;
    }

    public double getProgress() { if (finished) return 1;
        int start = isCustom() ? customStart.x : 120;
        return (maxX - start) / (double)Math.max(1, finishX - start);
        }
    public boolean isPowered() {
        return boostTicks > 0;
    }

    public int getBoostTicks() {
        return boostTicks;
    }

    public int getDamageTicks() {
        return damageTicks;
    }

    public int getResetCount() {
        return resetCount;
    }

    public int getFinishX() {
        return finishX;
    }

    public ArrayList<Block> getBlocks() {
        return new ArrayList<Block>(blocks);
    }

    public ArrayList<Enemy> getEnemies() {
        return new ArrayList<Enemy>(enemies);
    }

    public ArrayList<Samosa> getSamosas() {
        return new ArrayList<Samosa>(samosas);
    }

}
