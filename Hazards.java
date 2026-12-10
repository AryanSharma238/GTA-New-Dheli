import mayflower.*;

public class Hazards {
    private static final int BOOST_TICKS = 300;
    private static final int DAMAGE_TICKS = 90;
    private final Level level;
    private final Player player;
    int health;
    int bonus;
    boolean rescued;
    private int boostTicks;
    private int damageTicks;
    private int rescueTicks;

    // Player Health
    public Hazards(Level level, Player player, int hearts) {
        this.level = level;
        this.player = player;
        health = hearts;
        resetPlayer();
    }

    public void resetPlayer() {
        player.place(level.startX, level.startY);
        boostTicks = 0;
        rescued = true;
    }

    // Power and Damage Timers
    public void act() {
        rescued = false;
        if (boostTicks > 0) {
            boostTicks--;
        }
        if (damageTicks > 0) {
            damageTicks--;
        }
        if (rescueTicks > 0) {
            rescueTicks--;
        }
        for (Enemy enemy : level.enemies) {
            enemy.act();
        }
        for (Samosa samosa : level.samosas) {
            samosa.act();
        }
    }

    public boolean isPowered() {
        return boostTicks > 0;
    }

    public boolean isVisible() {
        return damageTicks % 10 < 6 && rescueTicks % 8 < 4;
    }

    // Contact Checks
    public boolean checkContacts(int oldBottom, boolean falling) {
        collectSamosas();
        if (checkFall()) {
            return true;
        }
        return checkEnemies(oldBottom, falling);
    }

    // Samosa Bonus
    private void collectSamosas() {
        for (Samosa samosa : level.samosas) {
            if (!samosa.isCollected() && player.touches(samosa)) {
                samosa.collect();
                bonus += 500;
                boostTicks = BOOST_TICKS;
            }
        }
    }

    // Lava and Falls
    private boolean checkFall() {
        if (level.number == 1 && player.getBottom() > 580) {
            if (!isPowered()) {
                health--;
            }
            if (!isDead()) {
                bounceFromLava();
            }
            return true;
        }
        if (player.getY() > 700) {
            if (!isPowered()) {
                health--;
            }
            if (!isDead()) {
                resetPlayer();
                damageTicks = DAMAGE_TICKS;
            }
            return true;
        }
        return false;
    }

    // Enemy Damage
    private boolean checkEnemies(int oldBottom, boolean falling) {
        for (Enemy enemy : level.enemies) {
            if (!enemy.isAlive() || !player.touches(enemy)) {
                continue;
            }
            if (falling && player.getYSpeed() > 0 && oldBottom <= enemy.getY()) {
                enemy.flatten();
                bonus += 100;
                player.bounce(enemy.getY());
                return true;
            }
            if (!isPowered() && damageTicks == 0 && rescueTicks == 0) {
                health--;
                damageTicks = DAMAGE_TICKS;
                if (isDead()) {
                    return true;
                }
            }
        }
        return false;
    }

    // Lava Rescue
    private void bounceFromLava() {
        int center = player.getX() + Player.WIDTH / 2;
        Block nearest = level.blocks.get(0);
        int best = Integer.MAX_VALUE;
        for (Block block : level.blocks) {

            int landing = Math.max(block.getX() + Player.WIDTH / 2,
                    Math.min(center, block.getX() + block.getWidth() - Player.WIDTH / 2));
            int distance = Math.abs(landing - center);
            if (distance < best) {
                nearest = block;
                best = distance;
            }
        }

        int x = Math.max(nearest.getX(), Math.min(player.getX(), nearest.getX() + nearest.getWidth() - Player.WIDTH));
        player.place(x, nearest.getY() - Player.HEIGHT);
        player.bounce(nearest.getY());
        rescueTicks = 48;
        rescued = true;
    }

    public boolean isDead() {
        return health <= 0;
    }

}
