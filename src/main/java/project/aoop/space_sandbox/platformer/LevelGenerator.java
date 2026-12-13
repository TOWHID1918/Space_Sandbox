package project.aoop.space_sandbox.platformer;

/**
 * Generates a deterministic planet surface course.
 */
public interface LevelGenerator {
    /**
     * Creates or retrieves a generated level for a biome.
     */
    GeneratedLevel generate(Biome biome);
}
