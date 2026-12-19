package project.aoop.space_sandbox;

import org.junit.jupiter.api.Test;
import project.aoop.space_sandbox.config.PhysicsConfig;
import project.aoop.space_sandbox.platformer.PlatformerEnemy;
import project.aoop.space_sandbox.platformer.PlatformerPlayer;
import project.aoop.space_sandbox.platformer.PlatformerTile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlatformerEnemyTest {

    private List<PlatformerTile> floor() {
        return List.of(new PlatformerTile(
                0, 584, 3_000, 30, PlatformerTile.Kind.GROUND));
    }

    @Test
    void patrolStaysWithinBoundsAndShootingDefeatsEnemy() {
        PlatformerEnemy enemy = new PlatformerEnemy(620, 538, 620, 820);
        PlatformerPlayer player = new PlatformerPlayer(100, 540);

        for (int i = 0; i < 300; i++) {
            enemy.update(0.01, player, floor(), ignored -> { });
        }

        assertTrue(enemy.getX() >= 620);
        assertTrue(enemy.getX() + enemy.getWidth() <= 820);

        enemy.takeDamage(10);
        assertEquals(20, enemy.getHealth());
        enemy.takeDamage(10);
        enemy.takeDamage(10);
        assertFalse(enemy.isAlive());
    }

    @Test
    void detectsAndFacesPlayerInRange() {
        PlatformerEnemy enemy = new PlatformerEnemy(500, 538, 400, 600);
        PlatformerPlayer player = new PlatformerPlayer(550, 540);

        enemy.update(0.01, player, floor(), ignored -> { });

        assertTrue(enemy.getState() == PlatformerEnemy.State.SHOOT
                || enemy.getState() == PlatformerEnemy.State.DETECT);
        assertEquals(1, enemy.getFacing());
    }

    @Test
    void waitsForReactionDelayAndAddsAimAndCooldownVariation() {
        var difficulty = PhysicsConfig.platformerDifficultyForPlanet("Neptune");
        var profile = new PhysicsConfig.PlatformerEnemyPersonalityProfile(
                PhysicsConfig.PlatformerEnemyPersonality.AGGRESSIVE,
                100, 210, 1, 0.85, 0, 0, 18, 0.2);
        PlatformerEnemy enemy = new PlatformerEnemy(
                500, 538, 400, 900, difficulty, profile, 1234L);
        PlatformerPlayer player = new PlatformerPlayer(650, 540);
        int[] shots = {0};
        enemy.snapToGround(floor());

        enemy.update(0, player, floor(), ignored -> shots[0]++);
        for (int i = 0; i < 29; i++) {
            enemy.update(0.01, player, floor(), ignored -> shots[0]++);
        }
        assertEquals(0, shots[0]);

        for (int i = 0; i < 30; i++) {
            enemy.update(0.01, player, floor(), ignored -> shots[0]++);
        }

        assertEquals(1, shots[0]);
        assertNotEquals(player.getX() + player.getWidth() / 2,
                enemy.getShotTargetX());
        assertTrue(enemy.getShootCooldownRemaining() >= 1.76);
        assertTrue(enemy.getShootCooldownRemaining() <= 2.64);
    }

    @Test
    void keepsPreferredDistanceFromNearbyPlayer() {
        PlatformerEnemy enemy = new PlatformerEnemy(500, 538, 400, 900);
        PlatformerPlayer player = new PlatformerPlayer(550, 540);
        enemy.snapToGround(floor());

        enemy.update(0.1, player, floor(), ignored -> { });

        assertTrue(enemy.getX() < 500);
        assertEquals(1, enemy.getFacing());
    }

    @Test
    void strafesOccasionallyWhileEngaged() {
        var difficulty = PhysicsConfig.platformerDifficultyForPlanet("Neptune");
        var profile = new PhysicsConfig.PlatformerEnemyPersonalityProfile(
                PhysicsConfig.PlatformerEnemyPersonality.CAUTIOUS,
                100, 220, 1, 1, 1, 0, 0, 0);
        PlatformerEnemy enemy = new PlatformerEnemy(
                500, 538, 400, 900, difficulty, profile, 5678L);
        PlatformerPlayer player = new PlatformerPlayer(650, 540);
        double startX = enemy.getX();
        enemy.snapToGround(floor());

        for (int i = 0; i < 250; i++) {
            enemy.update(0.01, player, floor(), ignored -> { });
        }

        assertNotEquals(startX, enemy.getX());
    }

    @Test
    void separatesEnemiesThatWouldOverlap() {
        PlatformerEnemy first = new PlatformerEnemy(500, 538, 500, 530);
        PlatformerEnemy second = new PlatformerEnemy(500, 538, 500, 530);
        PlatformerPlayer player = new PlatformerPlayer(2_000, 540);
        first.snapToGround(floor());
        second.snapToGround(floor());

        first.update(0.1, player, floor(), ignored -> { },
                List.of(first, second));

        assertNotEquals(first.getX(), second.getX());
    }

    @Test
    void inactiveEnemyDoesNotPatrolOrShootUntilReactivated() {
        PlatformerEnemy enemy = new PlatformerEnemy(500, 538, 400, 600);
        PlatformerPlayer player = new PlatformerPlayer(550, 540);
        int[] shots = {0};
        enemy.setActive(false);

        enemy.update(1, player, floor(), ignored -> shots[0]++);

        assertEquals(500, enemy.getX());
        assertEquals(0, shots[0]);

        enemy.setActive(true);
        for (int i = 0; i < 60; i++) {
            enemy.update(0.01, player, floor(), ignored -> shots[0]++);
        }
        assertEquals(1, shots[0]);
    }

    @Test
    void scheduledAiDecisionsAreStaggeredAndPhysicsStillRunsEveryStep() {
        var difficulty = PhysicsConfig.platformerDifficultyForPlanet("Neptune");
        var personality = PhysicsConfig.PLATFORMER_ENEMY_PERSONALITIES.get(
                PhysicsConfig.PlatformerEnemyPersonality.AGGRESSIVE);
        PlatformerEnemy first = new PlatformerEnemy(
                500, 538, 400, 900, difficulty, personality, 1L);
        PlatformerEnemy second = new PlatformerEnemy(
                700, 538, 400, 900, difficulty, personality, 2L);
        PlatformerPlayer player = new PlatformerPlayer(300, 540);
        first.snapToGround(floor());
        second.snapToGround(floor());

        first.updateScheduled(0.01, player, floor(), ignored -> { }, List.of());
        assertEquals(1, first.getFacing());

        int firstDecisionStep = -1;
        int secondDecisionStep = -1;
        for (int step = 1; step <= 120; step++) {
            first.updateScheduled(0.001, player, floor(), ignored -> { }, List.of());
            second.updateScheduled(0.001, player, floor(), ignored -> { }, List.of());
            if (firstDecisionStep < 0 && first.getFacing() < 0) {
                firstDecisionStep = step;
            }
            if (secondDecisionStep < 0 && second.getFacing() < 0) {
                secondDecisionStep = step;
            }
        }

        assertTrue(firstDecisionStep > 0);
        assertTrue(secondDecisionStep > 0);
        assertNotEquals(firstDecisionStep, secondDecisionStep);
        PlatformerEnemy fallingEnemy = new PlatformerEnemy(
                1_100, 500, 1_000, 1_300);
        double startY = fallingEnemy.getY();
        fallingEnemy.updateScheduled(
                0.01, player, floor(), ignored -> { }, List.of());
        assertTrue(fallingEnemy.getY() > startY,
                "Gravity should continue between AI decision ticks");
    }

    @Test
    void inactiveScheduledEnemyDoesNotAdvancePhysics() {
        PlatformerEnemy enemy = new PlatformerEnemy(500, 400, 400, 900);
        enemy.setActive(false);
        double startY = enemy.getY();

        enemy.updateScheduled(0.1, new PlatformerPlayer(2_000, 540),
                floor(), ignored -> { }, List.of());

        assertEquals(startY, enemy.getY());
    }

    @Test
    void horizontalSpeedAcceleratesAndDeceleratesAndCanBeInterpolated() {
        var difficulty = PhysicsConfig.platformerDifficultyForPlanet("Neptune");
        var profile = new PhysicsConfig.PlatformerEnemyPersonalityProfile(
                PhysicsConfig.PlatformerEnemyPersonality.AGGRESSIVE,
                0, 1_000, 1, 1, 0, 0, 0, 0);
        PlatformerEnemy enemy = new PlatformerEnemy(
                500, 538, 400, 900, difficulty, profile, 44L);
        enemy.snapToGround(floor());
        PlatformerPlayer distantPlayer = new PlatformerPlayer(2_000, 540);

        enemy.update(0.02, distantPlayer, floor(), ignored -> { });
        double firstSpeed = enemy.getHorizontalVelocity();
        double previousX = enemy.getX();
        enemy.update(0.02, distantPlayer, floor(), ignored -> { });
        double secondSpeed = enemy.getHorizontalVelocity();

        assertTrue(secondSpeed > firstSpeed);
        assertEquals((previousX + enemy.getX()) / 2,
                enemy.getInterpolatedX(0.5), 0.001);
        assertEquals(enemy.getX(), enemy.getInterpolatedX(1), 0.001);

        double speedBeforeStopping = enemy.getHorizontalVelocity();
        enemy.update(0.02, new PlatformerPlayer(550, 540),
                floor(), ignored -> { });
        assertTrue(enemy.getHorizontalVelocity() < speedBeforeStopping);
        assertTrue(enemy.getHorizontalVelocity() > 0,
                "Stopping should ease out rather than halt instantly");
    }

    @Test
    void reactivatedEnemyRampsIntoMovement() {
        PlatformerEnemy enemy = new PlatformerEnemy(500, 538, 400, 900);
        enemy.snapToGround(floor());
        enemy.setActive(false);
        enemy.setActive(true);

        enemy.update(0.1, new PlatformerPlayer(2_000, 540),
                floor(), ignored -> { });

        double displacement = enemy.getX() - 500;
        assertTrue(displacement > 0);
        assertTrue(displacement < PhysicsConfig.PLATFORMER_ENEMY_PATROL_SPEED
                        * 0.1,
                "Waking should ramp speed instead of starting at full patrol speed");
    }

    @Test
    void narrowPatrolBoundsDoNotFlipDirectionEveryUpdate() {
        PlatformerEnemy enemy = new PlatformerEnemy(500, 538, 500, 530);
        PlatformerPlayer player = new PlatformerPlayer(2_000, 540);

        for (int i = 0; i < 10; i++) {
            enemy.update(PhysicsConfig.PLATFORMER_FIXED_STEP,
                    player, floor(), ignored -> { });
        }

        assertEquals(500, enemy.getX());
        assertEquals(1, enemy.getFacing());
    }

    @Test
    void enemyReturnsToPatrolAfterPlayerLeavesDetection() {
        PlatformerEnemy enemy = new PlatformerEnemy(500, 538, 400, 700);
        PlatformerPlayer player = new PlatformerPlayer(550, 540);
        enemy.update(0.01, player, floor(), ignored -> { });
        assertEquals(PlatformerEnemy.State.DETECT, enemy.getState());

        player.setX(2_000);
        double previousX = enemy.getX();
        enemy.update(0.01, player, floor(), ignored -> { });

        assertTrue(enemy.getState() == PlatformerEnemy.State.DETECT);
        assertTrue(enemy.getX() > previousX);
    }

    @Test
    void chasesAtRunSpeedUntilWithinShootingRange() {
        PlatformerEnemy enemy = new PlatformerEnemy(500, 538, 400, 900);
        PlatformerPlayer player = new PlatformerPlayer(850, 540);
        int[] shots = {0};

        enemy.update(0.1, player, floor(), ignored -> shots[0]++);

        assertEquals(PlatformerEnemy.State.DETECT, enemy.getState());
        assertEquals(6, enemy.getX() - 500, 0.001);
        assertEquals(60, enemy.getHorizontalVelocity(), 0.001);
        assertEquals(0, shots[0]);
    }

    @Test
    void pursuesLastSeenPositionThenReturnsToPatrolAfterMemoryExpires() {
        PlatformerEnemy enemy = new PlatformerEnemy(500, 538, 400, 900);
        PlatformerPlayer player = new PlatformerPlayer(750, 540);
        enemy.update(0.01, player, floor(), ignored -> { });

        player.setX(250);
        List<PlatformerTile> blockedSight = List.of(
                new PlatformerTile(
                        0, 584, 3_000, 30, PlatformerTile.Kind.GROUND),
                new PlatformerTile(
                        400, 538, 20, 46, PlatformerTile.Kind.WALL));
        double previousX = enemy.getX();
        enemy.update(0.1, player, blockedSight, ignored -> { });

        assertEquals(PlatformerEnemy.State.DETECT, enemy.getState());
        assertTrue(enemy.getX() > previousX);

        for (int i = 0; i < 31; i++) {
            enemy.update(0.1, player, blockedSight, ignored -> { });
        }
        assertEquals(PlatformerEnemy.State.PATROL, enemy.getState());
    }

    @Test
    void snapsToNearestGroundBelowAndStaysGrounded() {
        PlatformerEnemy enemy = new PlatformerEnemy(100, 100, 0, 300);
        List<PlatformerTile> tiles = List.of(new PlatformerTile(
                0, 300, 300, 30, PlatformerTile.Kind.PLATFORM));

        assertTrue(enemy.snapToGround(tiles));
        assertEquals(300 - enemy.getHeight(), enemy.getY());
        enemy.update(0.1, new PlatformerPlayer(2_000, 0), tiles,
                ignored -> { });

        assertTrue(enemy.isGrounded());
        assertEquals(300 - enemy.getHeight(), enemy.getY());
        assertEquals(0, enemy.getVy());
    }

    @Test
    void patrolPausesAndTurnsAtLedge() {
        PlatformerEnemy enemy = new PlatformerEnemy(100, 100, 0, 140);
        PlatformerPlayer player = new PlatformerPlayer(2_000, 0);
        List<PlatformerTile> shortFloor = List.of(new PlatformerTile(
                0, 146, 140, 30, PlatformerTile.Kind.GROUND));

        for (int i = 0; i < 100; i++) {
            enemy.update(0.02, player, shortFloor, ignored -> { });
        }

        assertEquals(-1, enemy.getFacing());
        assertTrue(enemy.getX() <= 110);
    }

    @Test
    void patrolPausesAndTurnsAtWall() {
        PlatformerEnemy enemy = new PlatformerEnemy(100, 538, 0, 300);
        PlatformerPlayer player = new PlatformerPlayer(2_000, 540);
        List<PlatformerTile> tiles = List.of(
                new PlatformerTile(
                        0, 584, 300, 30, PlatformerTile.Kind.GROUND),
                new PlatformerTile(
                        135, 538, 20, 46, PlatformerTile.Kind.WALL));

        enemy.update(0.01, player, tiles, ignored -> { });
        assertEquals(1, enemy.getFacing());
        assertEquals(100, enemy.getX());

        for (int i = 0; i < 20; i++) {
            enemy.update(0.02, player, tiles, ignored -> { });
        }

        assertEquals(-1, enemy.getFacing());
        assertTrue(enemy.getX() < 100);
    }

    @Test
    void stopsAtPitEdgeAndShootsWhenPlayerIsInRange() {
        PlatformerEnemy enemy = new PlatformerEnemy(100, 100, 0, 300);
        PlatformerPlayer player = new PlatformerPlayer(405, 100);
        List<PlatformerTile> shortFloor = List.of(new PlatformerTile(
                0, 146, 140, 30, PlatformerTile.Kind.GROUND));
        int[] shots = {0};

        for (int i = 0; i < 80; i++) {
            enemy.update(PhysicsConfig.PLATFORMER_FIXED_STEP,
                    player, shortFloor, ignored -> shots[0]++);
        }

        assertTrue(enemy.getX() <= 107);
        assertEquals(1, shots[0]);
    }

    @Test
    void jumpsOverLowObstacleWhenThereIsAPlaceToLand() {
        PlatformerEnemy enemy = new PlatformerEnemy(100, 100, 0, 500);
        PlatformerPlayer player = new PlatformerPlayer(450, 30);
        List<PlatformerTile> tiles = List.of(
                new PlatformerTile(
                        0, 146, 500, 30, PlatformerTile.Kind.GROUND),
                new PlatformerTile(
                        135, 126, 20, 20, PlatformerTile.Kind.WALL));
        assertTrue(enemy.snapToGround(tiles));

        enemy.update(PhysicsConfig.PLATFORMER_FIXED_STEP,
                player, tiles, ignored -> { });
        assertTrue(enemy.isJumping());
        assertTrue(enemy.getJumpCooldown() > 0);

        for (int i = 0; i < 120; i++) {
            enemy.update(PhysicsConfig.PLATFORMER_FIXED_STEP,
                    player, tiles, ignored -> { });
        }

        assertTrue(enemy.getX() > 155,
                "enemy stopped at x=" + enemy.getX() + ", y=" + enemy.getY());
        assertTrue(enemy.isGrounded());
    }

    @Test
    void jumpsAcrossGapOnlyWhenLandingSurfaceIsWithinRange() {
        PlatformerEnemy enemy = new PlatformerEnemy(100, 100, 0, 400);
        PlatformerPlayer player = new PlatformerPlayer(450, 100);
        List<PlatformerTile> tiles = List.of(
                new PlatformerTile(
                        0, 146, 140, 30, PlatformerTile.Kind.GROUND),
                new PlatformerTile(
                        200, 146, 180, 30, PlatformerTile.Kind.GROUND));
        assertTrue(enemy.snapToGround(tiles));

        for (int i = 0; i < 120; i++) {
            enemy.update(PhysicsConfig.PLATFORMER_FIXED_STEP,
                    player, tiles, ignored -> { });
        }

        assertTrue(enemy.getX() >= 200);
        assertTrue(enemy.isGrounded());
    }

    @Test
    void doesNotJumpIntoGapWithoutLandingSurface() {
        PlatformerEnemy enemy = new PlatformerEnemy(100, 100, 0, 300);
        PlatformerPlayer player = new PlatformerPlayer(450, 100);
        List<PlatformerTile> tiles = List.of(new PlatformerTile(
                0, 146, 140, 30, PlatformerTile.Kind.GROUND));
        assertTrue(enemy.snapToGround(tiles));

        for (int i = 0; i < 120; i++) {
            enemy.update(PhysicsConfig.PLATFORMER_FIXED_STEP,
                    player, tiles, ignored -> { });
        }

        assertFalse(enemy.isJumping());
        assertTrue(enemy.getX() <= 107);
    }

    @Test
    void jumpsUpToReachablePlatformWhenPlayerIsAbove() {
        PlatformerEnemy enemy = new PlatformerEnemy(340, 154, 0, 700);
        PlatformerPlayer player = new PlatformerPlayer(700, 70);
        List<PlatformerTile> tiles = List.of(
                new PlatformerTile(
                        0, 200, 700, 30, PlatformerTile.Kind.GROUND),
                new PlatformerTile(
                        380, 120, 80, 10, PlatformerTile.Kind.PLATFORM));
        assertTrue(enemy.snapToGround(tiles));

        for (int i = 0; i < 100; i++) {
            enemy.update(PhysicsConfig.PLATFORMER_FIXED_STEP,
                    player, tiles, ignored -> { });
        }

        assertTrue(enemy.getY() + enemy.getHeight() <= 121,
                "enemy remained at y=" + enemy.getY() + ", x=" + enemy.getX());
        assertTrue(enemy.isGrounded());
    }

    @Test
    void neptuneEnemyIsBeatableByNewPlayerAndUsesGentleLaserProfile() {
        var neptune = PhysicsConfig.platformerDifficultyForPlanet("Neptune");
        PlatformerEnemy enemy = new PlatformerEnemy(
                500, 538, 400, 600, neptune);
        PlatformerPlayer player = new PlatformerPlayer(550, 540);
        int[] shots = {0};

        enemy.update(0.01, player, floor(), ignored -> shots[0]++);
        for (int i = 0; i < 180; i++) {
            enemy.update(0.02, player, floor(), ignored -> shots[0]++);
        }

        assertEquals(2, shots[0]);
        assertEquals(20, enemy.getMaxHealth());
        assertEquals(5, enemy.getLaserDamage());
        assertEquals(600, enemy.getDetectionRangeWorld());

        enemy.takeDamage(10);
        assertTrue(enemy.isAlive());
        enemy.takeDamage(10);
        assertFalse(enemy.isAlive());
    }
}
