package project.aoop.space_sandbox.entity;

/**
 * Snapshot of the player's position and motion when they leave space for a surface.
 */
public record SpaceReturnPoint(
        String planetId,
        double x,
        double y,
        double vx,
        double vy,
        double angle) {

    public static SpaceReturnPoint from(Planet planet, Ship ship) {
        return new SpaceReturnPoint(
                planet.getName(),
                ship.getX(),
                ship.getY(),
                ship.getVx(),
                ship.getVy(),
                ship.getAngle());
    }

    public void restore(Ship ship) {
        ship.setX(x);
        ship.setY(y);
        ship.setVx(vx);
        ship.setVy(vy);
        ship.setAngle(angle);
        ship.setHealth(100);
    }
}
