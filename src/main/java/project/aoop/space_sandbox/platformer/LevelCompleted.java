package project.aoop.space_sandbox.platformer;

/**
 * Immutable notification emitted when a player touches an exit portal.
 */
public record LevelCompleted(String planetName, long levelSeed) {
}
