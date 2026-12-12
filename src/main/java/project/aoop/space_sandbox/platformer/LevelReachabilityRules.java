package project.aoop.space_sandbox.platformer;

import project.aoop.space_sandbox.config.PhysicsConfig;
import java.util.ArrayList;
import java.util.List;

/**
 * Validates that a generated course is continuous and physically reachable.
 */
public final class LevelReachabilityRules {

    public static final double JUMP_SAFETY_FACTOR = 0.75;

    private LevelReachabilityRules() {}

    /**
     * Checks ground continuity, platform reachability, ceilings, and the exit.
     */
    public static List<String> validate(GeneratedLevel level) {
        List<String> failures = new ArrayList<>();

        double safeHeight = PhysicsConfig.PLATFORMER_MAX_JUMP_HEIGHT
                * JUMP_SAFETY_FACTOR;
        double safeDistance = PhysicsConfig.PLATFORMER_MAX_JUMP_DISTANCE
                * JUMP_SAFETY_FACTOR;

        List<PlatformerTile> ground = level.tiles().stream()
                .filter(tile -> tile.kind() == PlatformerTile.Kind.GROUND)
                .toList();

        if (ground.isEmpty()) {
            failures.add("No solid main ground.");
        } else {
            double cursor = 0;
            for (PlatformerTile tile : ground) {
                if (tile.x() > cursor + 0.001) {
                    failures.add("Void found in main ground before x=" + cursor);
                }
                cursor = Math.max(cursor, tile.x() + tile.width());
                if (tile.y() + tile.height() < level.height()) {
                    failures.add("Main ground does not fill to the level bottom.");
                }
            }
            if (cursor + 0.001 < level.width()) {
                failures.add("Main ground does not cover the end of the level.");
            }

            for (int i = 1; i < ground.size(); i++) {
                PlatformerTile previous = ground.get(i - 1);
                PlatformerTile current = ground.get(i);
                if (Math.abs(previous.y() - current.y())
                        > PhysicsConfig.PLATFORMER_MAX_STEP_UP + 0.001) {
                    failures.add("Ground step exceeds maxStepUp at x="
                            + current.x());
                }
            }
        }

        List<PlatformerTile> platforms = level.tiles().stream()
                .filter(tile -> tile.kind() == PlatformerTile.Kind.PLATFORM)
                .toList();

        for (PlatformerTile platform : platforms) {
            boolean reachable = hasReachableSource(
                    platform, ground, platforms,
                    safeHeight, safeDistance);
            if (!reachable) {
                failures.add("Platform at x=" + platform.x()
                        + " has no reachable lower source.");
                continue;
            }
        }

        double exitGroundY = groundSurfaceAt(level.exitPortal().x(), ground);
        if (exitGroundY >= level.height()) {
            failures.add("Exit portal has no ground beneath it.");
        }
        if (level.exitPortal().y() + level.exitPortal().height() > exitGroundY + 0.001) {
            failures.add("Exit portal is not seated on ground.");
        }
        if (level.exitPortal().x() + level.exitPortal().width()
                > level.width() + 0.001) {
            failures.add("Exit portal is outside the level.");
        }

        return List.copyOf(failures);
    }

    private static boolean hasReachableSource(
            PlatformerTile platform,
            List<PlatformerTile> ground,
            List<PlatformerTile> platforms,
            double safeHeight,
            double safeDistance) {
        for (PlatformerTile source : ground) {
            double rise = source.y() - platform.y();
            double gap = horizontalGap(source, platform);
            if (rise >= 0 && rise <= safeHeight + 0.001
                    && gap <= safeDistance + 0.001) {
                return true;
            }
        }
        for (PlatformerTile source : platforms) {
            if (source == platform) continue;
            double rise = source.y() - platform.y();
            double gap = horizontalGap(source, platform);
            if (rise >= 0 && rise <= safeHeight + 0.001
                    && gap <= safeDistance + 0.001) {
                return true;
            }
        }
        return false;
    }

    private static double horizontalGap(
            PlatformerTile source, PlatformerTile target) {
        double sourceRight = source.x() + source.width();
        double targetRight = target.x() + target.width();
        if (target.x() >= sourceRight) return target.x() - sourceRight;
        if (source.x() >= targetRight) return source.x() - targetRight;
        return 0;
    }

    private static double groundSurfaceAt(
            double x, List<PlatformerTile> ground) {
        for (PlatformerTile tile : ground) {
            if (x >= tile.x() && x <= tile.x() + tile.width()) {
                return tile.y();
            }
        }
        return Double.MAX_VALUE;
    }
}
