package project.aoop.space_sandbox.platformer;

import java.util.List;

/**
 * Immutable terrain and decoration data for one platformer course.
 */
public record GeneratedLevel(
        double width,
        double height,
        List<PlatformerTile> tiles,
        List<PlatformerDecoration> decorations,
        ExitPortal exitPortal) {

    /**
     * Defensive copies generated lists.
     */
    public GeneratedLevel {
        tiles = List.copyOf(tiles);
        decorations = List.copyOf(decorations);
    }
}
