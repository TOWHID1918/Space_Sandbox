package project.aoop.space_sandbox.platformer;

import javafx.scene.paint.Color;
import java.util.List;

/**
 * Immutable visual definition for one planet surface.
 */
public record Biome(
        String name,
        Color skyTop,
        Color skyBottom,
        Color ground,
        Color platform,
        Color accent,
        String backgroundStyle,
        String groundStyle,
        List<String> decorations,
        long levelSeed,
        double parallaxNear,
        double parallaxFar) {

    /**
     * Creates a biome with a defensive copy of its decoration list.
     */
    public Biome {
        decorations = List.copyOf(decorations);
    }
}
