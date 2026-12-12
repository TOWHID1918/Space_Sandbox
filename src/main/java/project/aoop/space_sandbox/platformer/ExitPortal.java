package project.aoop.space_sandbox.platformer;

/**
 * Portal at the end of a planet level.
 */
public record ExitPortal(double x, double y, double width, double height) {

    /**
     * Tests whether a player rectangle touches the portal.
     */
    public boolean contains(double playerX, double playerY,
                            double playerWidth, double playerHeight) {
        return playerX + playerWidth > x
                && playerX < x + width
                && playerY + playerHeight > y
                && playerY < y + height;
    }
}
