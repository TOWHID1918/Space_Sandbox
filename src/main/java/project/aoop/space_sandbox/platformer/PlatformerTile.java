package project.aoop.space_sandbox.platformer;

/**
 * Immutable axis-aligned platform or ground tile.
 */
public record PlatformerTile(
        double x, double y, double width, double height, Kind kind,
        boolean supported) {
    /**
     * Tile collision category.
     */
    public enum Kind { GROUND, PLATFORM, WALL }

    /**
     * Backward-compatible platform-tile constructor.
     */
    public PlatformerTile(double x, double y, double width, double height) {
        this(x, y, width, height, Kind.PLATFORM, true);
    }

    /**
     * Creates a typed platform tile with support metadata.
     */
    public PlatformerTile(double x, double y, double width, double height,
                          Kind kind) {
        this(x, y, width, height, kind, true);
    }

}
