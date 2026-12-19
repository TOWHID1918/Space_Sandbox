package project.aoop.space_sandbox;

import org.junit.jupiter.api.Test;
import project.aoop.space_sandbox.config.PhysicsConfig;
import project.aoop.space_sandbox.platformer.BiomeRegistry;
import project.aoop.space_sandbox.platformer.PlatformerEnemy;
import project.aoop.space_sandbox.platformer.PlatformerEnemySpawner;
import project.aoop.space_sandbox.platformer.PlatformerTile;
import project.aoop.space_sandbox.platformer.SeededLevelGenerator;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlatformerEnemySpawnerTest {

    @Test
    void mercuryReceivesConfiguredEnemiesOnClearSurfacesWithSpacing() {
        var mercury = new SeededLevelGenerator().generate(
                BiomeRegistry.forPlanet("Mercury"));
        List<PlatformerEnemy> enemies =
                new PlatformerEnemySpawner().spawn(
                        mercury,
                        PhysicsConfig.PLATFORMER_START_X,
                        PhysicsConfig.platformerDifficultyForPlanet("Mercury"));

        assertEquals(PhysicsConfig.PLATFORMER_ENEMY_COUNT_PER_LEVEL,
                enemies.size());

        for (PlatformerEnemy enemy : enemies) {
            double feetY = enemy.getY() + enemy.getHeight();
            assertTrue(mercury.tiles().stream().anyMatch(tile ->
                    (tile.kind() == PlatformerTile.Kind.GROUND
                            || tile.kind() == PlatformerTile.Kind.PLATFORM)
                            && tile.width()
                                    >= PhysicsConfig.PLATFORMER_ENEMY_MIN_PLATFORM_WIDTH
                            && enemy.getX() >= tile.x()
                            && enemy.getX() + enemy.getWidth()
                                    <= tile.x() + tile.width()
                            && Math.abs(tile.y() - feetY) < 0.001));
            assertTrue(enemy.getX() + enemy.getWidth() / 2
                    >= PhysicsConfig.PLATFORMER_START_X
                    + PhysicsConfig.PLATFORMER_ENEMY_START_SAFE_RADIUS);
            assertTrue(enemy.canMoveSafelyInDirection(-1, mercury.tiles())
                    || enemy.canMoveSafelyInDirection(1, mercury.tiles()));
        }

        for (int i = 0; i < enemies.size(); i++) {
            for (int j = i + 1; j < enemies.size(); j++) {
                double firstCenter = enemies.get(i).getX()
                        + enemies.get(i).getWidth() / 2;
                double secondCenter = enemies.get(j).getX()
                        + enemies.get(j).getWidth() / 2;
                assertTrue(Math.abs(firstCenter - secondCenter)
                        >= PhysicsConfig.PLATFORMER_ENEMY_MIN_SPAWN_SPACING);
            }
        }
        assertTrue(enemies.get(enemies.size() - 1).getX()
                > mercury.width() * 0.75,
                "Enemies should be distributed across the level");
    }

    @Test
    void everyBiomeLevelCanReceiveConfiguredEnemyCount() {
        SeededLevelGenerator generator = new SeededLevelGenerator();
        PlatformerEnemySpawner spawner = new PlatformerEnemySpawner();

        for (var biome : BiomeRegistry.all()) {
            var level = generator.generate(biome);
            List<PlatformerEnemy> enemies = spawner.spawn(
                    level,
                    PhysicsConfig.PLATFORMER_START_X,
                    PhysicsConfig.platformerDifficultyForPlanet(biome.name()));
            assertEquals(PhysicsConfig.PLATFORMER_ENEMY_COUNT_PER_LEVEL,
                    enemies.size(), biome.name());
            assertEquals(3, enemies.stream()
                    .map(PlatformerEnemy::getPersonality)
                    .distinct()
                    .count(), biome.name());
            assertTrue(enemies.stream().allMatch(enemy ->
                            enemy.canMoveSafelyInDirection(-1, level.tiles())
                                    || enemy.canMoveSafelyInDirection(
                                            1, level.tiles())),
                    biome.name() + " has an immobile spawn");
        }
    }
}
