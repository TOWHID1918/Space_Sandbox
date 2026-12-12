package project.aoop.space_sandbox.platformer;

/**
 * Platformer projectile that travels until it leaves the visible screen.
 */
public class PlatformerProjectile {

    private double x;
    private double y;
    private final double vx;
    private final double vy;
    private double life = -1;
    private boolean lifetimeEnabled;
    private boolean outsideScreen;
    private final double radius = 5;

    public PlatformerProjectile(double x, double y, double vx, double vy, double life) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.lifetimeEnabled = life >= 0;
    }

    public PlatformerProjectile(double x, double y, double vx, double vy) {
        this(x, y, vx, vy, -1);
    }

    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
        if (lifetimeEnabled) life -= dt;
    }

    /**
     * Updates and marks the projectile expired once it passes the screen edge.
     */
    public void update(double dt, double screenLeft, double screenRight) {
        x += vx * dt;
        y += vy * dt;
        life = -1;
        lifetimeEnabled = false;
        outsideScreen = x + radius < screenLeft || x - radius > screenRight;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadius() { return radius; }
    public boolean isExpired() {
        return outsideScreen || (lifetimeEnabled && life <= 0);
    }
}
