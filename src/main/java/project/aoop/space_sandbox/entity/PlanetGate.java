package project.aoop.space_sandbox.entity;

import project.aoop.space_sandbox.config.PhysicsConfig;

/**
 * Physical planet landing gate with per-gate distance-based re-arming.
 */
public class PlanetGate {

    private final double collisionRadius;
    private final double offsetX;
    private final double offsetY;
    private double centerX;
    private double centerY;
    private boolean disarmed;
    private boolean movedAway;

    public PlanetGate(double collisionRadius, double offsetX, double offsetY) {
        this.collisionRadius = collisionRadius;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    public void update(double planetX, double planetY,
                       double shipX, double shipY) {
        centerX = planetX + offsetX;
        centerY = planetY + offsetY;
        if (!disarmed) return;

        double distance = distanceTo(shipX, shipY);
        if (distance >= PhysicsConfig.GATE_REARM_DISTANCE) {
            movedAway = true;
        } else if (movedAway && distance <= collisionRadius) {
            disarmed = false;
            movedAway = false;
        }
    }

    public boolean contains(double shipX, double shipY) {
        if (disarmed) return false;
        return distanceTo(shipX, shipY) <= collisionRadius;
    }

    public boolean isWithinInteractionRange(double shipX, double shipY) {
        if (disarmed) return false;
        return distanceTo(shipX, shipY)
                <= PhysicsConfig.PLANET_GATE_INTERACTION_RADIUS;
    }

    public void disarm() {
        disarmed = true;
        movedAway = false;
    }

    private double distanceTo(double shipX, double shipY) {
        double dx = shipX - centerX;
        double dy = shipY - centerY;
        return Math.hypot(dx, dy);
    }

    public double getCollisionRadius() {
        return collisionRadius;
    }

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public boolean isDisarmed() {
        return disarmed;
    }

    public boolean hasMovedAway() {
        return movedAway;
    }

    public double getOffsetX() {
        return offsetX;
    }

    public double getOffsetY() {
        return offsetY;
    }

    public double getRearmDistance() {
        return PhysicsConfig.GATE_REARM_DISTANCE;
    }
}
