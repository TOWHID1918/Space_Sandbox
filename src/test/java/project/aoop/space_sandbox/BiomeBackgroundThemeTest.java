package project.aoop.space_sandbox;

import org.junit.jupiter.api.Test;
import project.aoop.space_sandbox.platformer.BiomeBackgroundTheme;
import project.aoop.space_sandbox.platformer.BiomeRegistry;
import project.aoop.space_sandbox.config.PhysicsConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Verifies every planet has named far, mid, and near parallax themes.
 */
class BiomeBackgroundThemeTest {

    @Test
    void everyBiomeHasThreeNamedParallaxThemes() {
        assertEquals(0.10, PhysicsConfig.FAR_PARALLAX);
        assertEquals(0.30, PhysicsConfig.MID_PARALLAX);
        assertEquals(0.55, PhysicsConfig.NEAR_PARALLAX);
        assertEquals(512.0, PhysicsConfig.CACHE_TILE_WIDTH);
        assertEquals(128.0, PhysicsConfig.CULL_MARGIN);

        for (var biome : BiomeRegistry.all()) {
            BiomeBackgroundTheme theme =
                    BiomeBackgroundTheme.forPlanet(biome.name());
            assertNotNull(theme);
            assertFalse(theme.farKind().isBlank());
            assertFalse(theme.midKind().isBlank());
            assertFalse(theme.nearKind().isBlank());
        }
    }
}
