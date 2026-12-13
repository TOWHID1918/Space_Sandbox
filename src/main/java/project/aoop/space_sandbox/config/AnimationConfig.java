package project.aoop.space_sandbox.config;

/**
 * Tunable timing, geometry, and palette values for landing and takeoff animations.
 */
public final class AnimationConfig {

    private AnimationConfig() {}

    public static final double LANDING_DURATION_SECONDS = 3.0;
    public static final double TAKEOFF_DURATION_SECONDS = 3.0;

    public static final double SHIP_WIDTH = 72.0;
    public static final double SHIP_HEIGHT = 58.0;
    public static final double GROUND_LINE_FRACTION = 0.82;
    public static final double LANDING_DUST_START = 0.72;
    public static final double LANDING_DUST_END = 0.92;
    public static final double TAKEOFF_SHAKE_START = 0.12;
    public static final double TAKEOFF_SHAKE_END = 0.55;
    public static final double TAKEOFF_EXIT_START = 0.55;
    public static final double FADE_START = 0.86;
}
