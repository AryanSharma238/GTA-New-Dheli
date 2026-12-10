import mayflower.MayflowerImage;

public class Enemy extends Actor {

    private MayflowerImage left = new MayflowerImage("images/game/bell-1.png");
    private MayflowerImage right = new MayflowerImage("images/game/bell-3.png");
    private MayflowerImage front = new MayflowerImage("images/game/bell-0.png");
    private MayflowerImage flat = new MayflowerImage("images/game/bell-0.png");

    private static final int PATROL_DISTANCE = 40;
    private final int startX;

    private int direction = 1;
    private int flattenedTicks;
    private boolean alive = true;

    private int tick;

    // Enemy Setup
    public Enemy(int x, int floorY) {
        super(x, floorY - 150, 62, 150);
        startX = x;
        setImage(right);
        flat.scale(92, 25);
    }

    // Patrol Movement
    public void act() {
        if (alive) {
            x += direction * 2;
            if (x == startX - PATROL_DISTANCE || x == startX + PATROL_DISTANCE) {
                direction = -direction;
            }
            tick++;
        } else if (flattenedTicks > 0) {
            flattenedTicks--;
        }
    }

    public boolean isAlive() {
        return alive;
    }

    // Stomp
    public void flatten() {
        alive = false;
        flattenedTicks = 24;
    }

    // Enemy Animation
    public void show(int cameraX) {
        if (!alive) {
            if (flattenedTicks == 0) {
                setLocation(-200, -200);
            } else {
                setImage(flat);
                setLocation(x - cameraX - 29, y + 125);
            }
        } else if ((tick / 12) % 3 == 2) {
            setImage(front);
            setLocation(x - cameraX - 29, y);
        } else if (direction < 0) {
            setImage(left);
            setLocation(x - cameraX - 11, y);
        } else {
            setImage(right);
            setLocation(x - cameraX - 24, y);
        }
    }
}
