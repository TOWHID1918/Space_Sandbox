package project.aoop.space_sandbox.platformer;

import project.aoop.space_sandbox.config.PhysicsConfig;
import project.aoop.space_sandbox.config.PhysicsConfig.PlatformerPlanetDifficulty;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Places the configured number of enemies on clear, standable level surfaces.
 */
public class PlatformerEnemySpawner {

    private static final System.Logger LOGGER =
            System.getLogger(PlatformerEnemySpawner.class.getName());
    private static final double SEARCH_STEP = 20.0;
    private static final double SPAWN_SCAN_STEP =
            PhysicsConfig.PLATFORMER_ENEMY_MIN_SPAWN_SPACING / 2.0;

    public List<PlatformerEnemy> spawn(
            GeneratedLevel level, double startX,
            PlatformerPlanetDifficulty difficulty) {
        int enemyCount = PhysicsConfig.PLATFORMER_ENEMY_COUNT_PER_LEVEL;
        List<SpawnPosition> validPositions = validateCandidates(
                collectSpacedPositions(level, startX,
                        PhysicsConfig.PLATFORMER_ENEMY_MIN_SPAWN_SPACING),
                level, difficulty);

        if (validPositions.size() < enemyCount) {
            double fallbackSpacing =
                    PhysicsConfig.PLATFORMER_ENEMY_MIN_PLATFORM_WIDTH;
            for (SpawnPosition candidate : collectSpacedPositions(
                    level, startX, fallbackSpacing)) {
                if (validPositions.size() >= enemyCount) break;
                if (validPositions.contains(candidate)
                        || isTooClose(candidate, validPositions, fallbackSpacing)) {
                    continue;
                }
                if (validateCandidate(candidate, level, difficulty)) {
                    validPositions.add(candidate);
                }
            }
        }
        validPositions.sort(Comparator.comparingDouble(
                position -> position.x()
                        + PhysicsConfig.PLATFORMER_ENEMY_WIDTH / 2));

        if (validPositions.size() < enemyCount) {
            throw new IllegalStateException(
                    "Could not place " + enemyCount
                            + " enemies on level; placed "
                            + validPositions.size()
                            + " after movement validation");
        }

        List<SpawnPosition> selectedPositions =
                evenlySelect(validPositions, enemyCount);
        List<SpawnPosition> positionsToTry =
                new ArrayList<>(selectedPositions);
        for (SpawnPosition position : validPositions) {
            if (!selectedPositions.contains(position)) {
                positionsToTry.add(position);
            }
        }

        List<PlatformerEnemy> enemies = new ArrayList<>(enemyCount);
        int personalityOffset = Math.floorMod(
                difficulty.planetName().hashCode(),
                PhysicsConfig.PLATFORMER_ENEMY_PERSONALITY_MIX.size());
        for (SpawnPosition position : positionsToTry) {
            if (enemies.size() >= enemyCount) break;
            int spawnIndex = enemies.size();
            var personality = PhysicsConfig.PLATFORMER_ENEMY_PERSONALITY_MIX
                    .get((spawnIndex + personalityOffset)
                            % PhysicsConfig.PLATFORMER_ENEMY_PERSONALITY_MIX.size());
            var personalityProfile =
                    PhysicsConfig.PLATFORMER_ENEMY_PERSONALITIES.get(personality);
            PlatformerEnemy enemy = new PlatformerEnemy(
                    position.x(),
                    position.y() - PhysicsConfig.PLATFORMER_ENEMY_SPAWN_OFFSET,
                    position.patrolLeft(), position.patrolRight(),
                    difficulty, personalityProfile,
                    31L * difficulty.planetName().hashCode() + spawnIndex);
            if (!enemy.snapToGround(level.tiles())) {
                warnInvalid(difficulty, position,
                        "could not snap to ground");
                continue;
            }
            boolean canMoveLeft =
                    enemy.canMoveSafelyInDirection(-1, level.tiles());
            boolean canMoveRight =
                    enemy.canMoveSafelyInDirection(1, level.tiles());
            if (!canMoveLeft && !canMoveRight) {
                warnInvalid(difficulty, position,
                        "blocked immediately in both directions");
                continue;
            }
            if (!canMoveRight) enemy.faceDirection(-1);
            else if (!canMoveLeft) enemy.faceDirection(1);
            enemies.add(enemy);
        }
        if (enemies.size() != enemyCount) {
            throw new IllegalStateException(
                    "Could not produce " + enemyCount
                            + " validated enemies on " + difficulty.planetName()
                            + "; produced " + enemies.size());
        }
        return List.copyOf(enemies);
    }

    private List<SpawnPosition> collectSpacedPositions(
            GeneratedLevel level, double startX, double spacing) {
        List<SpawnPosition> candidates = new ArrayList<>();
        double firstX = startX
                + PhysicsConfig.PLATFORMER_ENEMY_START_SAFE_RADIUS
                + PhysicsConfig.PLATFORMER_ENEMY_WIDTH;
        double lastX = level.width() - PhysicsConfig.PLATFORMER_ENEMY_WIDTH;
        for (double scanX = firstX; scanX <= lastX;
             scanX += SPAWN_SCAN_STEP) {
            SpawnPosition candidate = findPosition(level, scanX);
            double center = candidate == null ? 0
                    : candidate.x() + PhysicsConfig.PLATFORMER_ENEMY_WIDTH / 2;
            if (candidate != null
                    && center >= startX
                    + PhysicsConfig.PLATFORMER_ENEMY_START_SAFE_RADIUS) {
                candidates.add(candidate);
            }
        }

        candidates.sort(Comparator.comparingDouble(
                position -> position.x()
                        + PhysicsConfig.PLATFORMER_ENEMY_WIDTH / 2));
        List<SpawnPosition> spaced = new ArrayList<>();
        for (SpawnPosition candidate : candidates) {
            if (!isTooClose(candidate, spaced, spacing)) spaced.add(candidate);
        }
        return spaced;
    }

    private List<SpawnPosition> validateCandidates(
            List<SpawnPosition> candidates, GeneratedLevel level,
            PlatformerPlanetDifficulty difficulty) {
        List<SpawnPosition> valid = new ArrayList<>();
        for (SpawnPosition candidate : candidates) {
            if (validateCandidate(candidate, level, difficulty)) {
                valid.add(candidate);
            }
        }
        return valid;
    }

    private boolean validateCandidate(
            SpawnPosition position, GeneratedLevel level,
            PlatformerPlanetDifficulty difficulty) {
        PlatformerEnemy probe = new PlatformerEnemy(
                position.x(),
                position.y() - PhysicsConfig.PLATFORMER_ENEMY_SPAWN_OFFSET,
                position.patrolLeft(), position.patrolRight(), difficulty);
        if (!probe.snapToGround(level.tiles())) {
            warnInvalid(difficulty, position, "could not snap to ground");
            return false;
        }
        boolean canMoveLeft =
                probe.canMoveSafelyInDirection(-1, level.tiles());
        boolean canMoveRight =
                probe.canMoveSafelyInDirection(1, level.tiles());
        if (!canMoveLeft && !canMoveRight) {
            warnInvalid(difficulty, position,
                    "blocked immediately in both directions");
            return false;
        }
        return true;
    }

    private boolean isTooClose(SpawnPosition candidate,
                               List<SpawnPosition> accepted,
                               double spacing) {
        double center = candidate.x()
                + PhysicsConfig.PLATFORMER_ENEMY_WIDTH / 2;
        for (SpawnPosition position : accepted) {
            double otherCenter = position.x()
                    + PhysicsConfig.PLATFORMER_ENEMY_WIDTH / 2;
            if (Math.abs(center - otherCenter) < spacing) return true;
        }
        return false;
    }

    private List<SpawnPosition> evenlySelect(
            List<SpawnPosition> candidates, int count) {
        List<SpawnPosition> selected = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int index = count == 1 ? 0
                    : (int) Math.round((double) i
                    * (candidates.size() - 1) / (count - 1));
            selected.add(candidates.get(index));
        }
        return selected;
    }

    private void warnInvalid(PlatformerPlanetDifficulty difficulty,
                             SpawnPosition position, String reason) {
        LOGGER.log(System.Logger.Level.WARNING,
                "Discarding enemy spawn on {0} at x={1}: {2}",
                difficulty.planetName(), position.x(), reason);
    }

    private SpawnPosition findPosition(GeneratedLevel level, double targetX) {
        int searchSteps = (int) Math.ceil(
                SPAWN_SCAN_STEP / SEARCH_STEP);
        List<SpawnPosition> candidates = new ArrayList<>();
        for (int step = 0; step <= searchSteps; step++) {
            double offset = step == 0 ? 0
                    : ((step + 1) / 2) * SEARCH_STEP
                    * (step % 2 == 1 ? 1 : -1);
            double centerX = targetX + offset;
            if (centerX < 0 || centerX > level.width()) continue;
            SpawnPosition position = positionOnSurface(level, centerX);
            if (position != null) candidates.add(position);
        }
        return candidates.stream()
                .min(Comparator.comparingDouble(
                        candidate -> Math.abs(candidate.x() - targetX)))
                .orElse(null);
    }

    private SpawnPosition positionOnSurface(GeneratedLevel level,
                                            double targetCenterX) {
        double width = PhysicsConfig.PLATFORMER_ENEMY_WIDTH;
        double height = PhysicsConfig.PLATFORMER_ENEMY_HEIGHT;
        List<SpawnPosition> candidates = new ArrayList<>();

        for (PlatformerTile support : level.tiles()) {
            if (!isStandable(support)) continue;
            double left = support.x();
            double right = support.x() + support.width();
            if (right - left
                    < PhysicsConfig.PLATFORMER_ENEMY_MIN_PLATFORM_WIDTH) {
                continue;
            }

            double x = Math.max(left, Math.min(
                    targetCenterX - width / 2, right - width));
            double centerX = x + width / 2;
            double patrolLeft = Math.max(left,
                    centerX - PhysicsConfig.PLATFORMER_ENEMY_PATROL_HALF_RANGE);
            double patrolRight = Math.min(right,
                    centerX + PhysicsConfig.PLATFORMER_ENEMY_PATROL_HALF_RANGE);
            if (patrolRight - patrolLeft
                    < PhysicsConfig.PLATFORMER_ENEMY_MIN_PLATFORM_WIDTH) {
                continue;
            }
            x = Math.max(patrolLeft, Math.min(x, patrolRight - width));

            double y = support.y() - height;
            if (overlapsOtherTile(
                    level.tiles(), support,
                    patrolLeft, y, patrolRight - patrolLeft, height)) {
                continue;
            }
            candidates.add(new SpawnPosition(
                    x, y, patrolLeft, patrolRight));
        }
        return candidates.stream()
                .min(Comparator.comparingDouble(candidate ->
                        Math.abs(candidate.x() + width / 2 - targetCenterX)))
                .orElse(null);
    }

    private boolean overlapsOtherTile(List<PlatformerTile> tiles,
                                      PlatformerTile support,
                                      double x, double y,
                                      double width, double height) {
        for (PlatformerTile tile : tiles) {
            if (tile == support || !isStandable(tile)) continue;
            boolean overlaps = x < tile.x() + tile.width()
                    && x + width > tile.x()
                    && y < tile.y() + tile.height()
                    && y + height > tile.y();
            if (overlaps) return true;
        }
        return false;
    }

    private boolean isStandable(PlatformerTile tile) {
        return tile.kind() == PlatformerTile.Kind.GROUND
                || tile.kind() == PlatformerTile.Kind.PLATFORM;
    }

    private record SpawnPosition(
            double x, double y, double patrolLeft, double patrolRight) {
    }
}
