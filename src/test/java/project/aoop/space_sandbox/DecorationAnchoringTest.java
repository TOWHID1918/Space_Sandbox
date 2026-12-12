package project.aoop.space_sandbox;

import org.junit.jupiter.api.Test;
import project.aoop.space_sandbox.config.PhysicsConfig;
import project.aoop.space_sandbox.platformer.Biome;
import project.aoop.space_sandbox.platformer.BiomeRegistry;
import project.aoop.space_sandbox.platformer.GeneratedLevel;
import project.aoop.space_sandbox.platformer.PlatformerTile;
import project.aoop.space_sandbox.platformer.SeededLevelGenerator;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies generated props are anchored and elevated platforms have visible support.
 */
class DecorationAnchoringTest {

    @Test
    void everyDecorationIsAnchoredAndPlatformsAreSupported() {
        SeededLevelGenerator generator = new SeededLevelGenerator();

        for (Biome biome : BiomeRegistry.all()) {
            GeneratedLevel level = generator.generate(biome);
            assertTrue(PhysicsConfig.LEDGE_MIN_THICKNESS >= 48,
                    "Chunky ledges must have a body");

            for (var decoration : level.decorations()) {
                double surfaceY = standableSurfaceAt(level, decoration.x());
                assertTrue(surfaceY < level.height(),
                        biome.name() + " decoration " + decoration.kind()
                                + " has no standable surface");
                assertTrue(Math.abs(decoration.y() - surfaceY)
                                <= PhysicsConfig.ANCHOR_TOLERANCE,
                        biome.name() + " decoration " + decoration.kind()
                                + " is floating");
            }

            for (var platform : level.tiles()) {
                if (platform.kind() != PlatformerTile.Kind.PLATFORM) continue;
                assertTrue(platform.supported(),
                        biome.name() + " platform at x=" + platform.x()
                                + " lacks support metadata");
                assertTrue(hasVisibleSupport(level, platform),
                        biome.name() + " platform at x=" + platform.x()
                                + " lacks a support or tapered connection");
            }
        }
    }

    private static double standableSurfaceAt(
            GeneratedLevel level, double x) {
        double surface = level.height();
        for (var tile : level.tiles()) {
            if (tile.kind() == PlatformerTile.Kind.GROUND
                    || tile.kind() == PlatformerTile.Kind.PLATFORM) {
                if (x >= tile.x() && x <= tile.x() + tile.width()) {
                    surface = Math.min(surface, tile.y());
                }
            }
        }
        return surface;
    }

    private static boolean hasVisibleSupport(
            GeneratedLevel level, PlatformerTile platform) {
        for (var below : level.tiles()) {
            if (below.y() <= platform.y() + 0.001) continue;
            if (below.kind() == PlatformerTile.Kind.GROUND
                    || below.kind() == PlatformerTile.Kind.PLATFORM) {
                double overlapStart = Math.max(platform.x(), below.x());
                double overlapEnd = Math.min(
                        platform.x() + platform.width(),
                        below.x() + below.width());
                if (overlapEnd > overlapStart) return true;
            }
        }
        return false;
    }
}
