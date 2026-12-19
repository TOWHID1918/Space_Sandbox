package project.aoop.space_sandbox;

import org.junit.jupiter.api.Test;
import project.aoop.space_sandbox.config.PhysicsConfig;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlatformerPlanetDifficultyTest {

    @Test
    void difficultyProfilesFollowTheConfiguredJourneyOrder() {
        assertEquals(List.of(
                "Neptune", "Uranus", "Saturn", "Jupiter",
                "Mars", "Venus", "Mercury", "Earth"),
                PhysicsConfig.PLATFORMER_PLANET_JOURNEY_ORDER);

        int[][] expected = {
                {20, 5}, {25, 6}, {30, 7}, {35, 8},
                {40, 10}, {45, 11}, {50, 13}, {60, 15}
        };
        double[] cooldowns = {2.2, 2.0, 1.8, 1.6, 1.4, 1.2, 1.0, 0.8};
        double[] ranges = {6, 6.5, 7, 8, 9, 10, 11, 12};

        for (int i = 0; i < PhysicsConfig.PLATFORMER_PLANET_JOURNEY.size(); i++) {
            var profile = PhysicsConfig.PLATFORMER_PLANET_JOURNEY.get(i);
            assertEquals(expected[i][0], profile.enemyHealth());
            assertEquals(expected[i][1], profile.laserDamage());
            assertEquals(cooldowns[i], profile.shootingCooldownSeconds());
            assertEquals(ranges[i], profile.detectionRange());
        }
        assertEquals(100, PhysicsConfig.PLATFORMER_ENEMY_COUNT_PER_LEVEL);
    }
}
