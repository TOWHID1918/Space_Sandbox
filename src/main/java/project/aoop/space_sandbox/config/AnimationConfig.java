package project.aoop.space_sandbox.config;

import javafx.scene.paint.Color;

/**
 * Tunable timing, geometry, and palette values for landing and takeoff animations.
 */
public final class AnimationConfig {

    private AnimationConfig() {}

    public static final double LANDING_DURATION_SECONDS = 3.0;
    public static final double TAKEOFF_DURATION_SECONDS = 3.0;

    public static final double SHIP_WIDTH = 72.0;
    public static final double SHIP_HEIGHT = 58.0;
    public static final double ENGINE_FLAME_LENGTH = 34.0;
    public static final double LANDING_LEG_LENGTH = 18.0;
    public static final double GROUND_LINE_FRACTION = 0.82;
    public static final double LANDING_DUST_START = 0.72;
    public static final double LANDING_DUST_END = 0.92;
    public static final double TAKEOFF_SHAKE_START = 0.12;
    public static final double TAKEOFF_SHAKE_END = 0.55;
    public static final double TAKEOFF_EXIT_START = 0.55;
    public static final double FADE_START = 0.86;

    public static final Color SHIP_OUTLINE = Color.web("#101728");
    public static final Color SHIP_BODY = Color.web("#9ed8e8");
    public static final Color SHIP_LIGHT = Color.web("#d9fbff");
    public static final Color SHIP_ACCENT = Color.web("#ff9a3c");
    public static final Color FLAME_INNER = Color.web("#fff6b0");
    public static final Color FLAME_OUTER = Color.web("#ff6a22");
    public static final Color DUST = Color.web("#e3d2b3");
}
