package project.aoop.space_sandbox.platformer;

/**
 * Immutable visual decoration placed in a generated level.
 */
public record PlatformerDecoration(
        String kind,
        double x,
        double y,
        double scale,
        double parallax) {

    /**
     * Y coordinate is always the top surface at X.
     */
    public PlatformerDecoration {
        if (scale <= 0) {
            throw new IllegalArgumentException("Decoration scale must be positive");
        }
    }
}
