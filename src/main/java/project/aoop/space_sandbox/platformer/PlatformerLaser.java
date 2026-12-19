package project.aoop.space_sandbox.platformer;

import project.aoop.space_sandbox.config.PhysicsConfig;

/**
 * A pooled, straight-line platformer laser projectile.
 */
public class PlatformerLaser {

    private double x;
    private double y;
    private double vx;
    private double vy;
    private boolean active;
    private int damage = PhysicsConfig.PLATFORMER_LASER_DAMAGE;

    public void reset(double originX, double originY,
                      double targetX, double targetY) {
        reset(originX, originY, targetX, targetY,
                PhysicsConfig.PLATFORMER_LASER_DAMAGE);
    }

    public void reset(double originX, double originY,
                      double targetX, double targetY, int damage) {
        x = originX;
        y = originY;
        this.damage = damage;
        double dx = targetX - originX;
        double dy = targetY - originY;
        double length = Math.hypot(dx, dy);
        if (length < 1e-6) {
            vx = PhysicsConfig.PLATFORMER_LASER_SPEED;
            vy = 0;
        } else {
            vx = dx / length * PhysicsConfig.PLATFORMER_LASER_SPEED;
            vy = dy / length * PhysicsConfig.PLATFORMER_LASER_SPEED;
        }
        active = true;
    }

    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
    }

    public void deactivate() {
        active = false;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getVx() { return vx; }
    public double getVy() { return vy; }
    public int getDamage() { return damage; }
    public double getRadius() {
        return PhysicsConfig.PLATFORMER_LASER_RADIUS;
    }
    public boolean isActive() { return active; }
}
