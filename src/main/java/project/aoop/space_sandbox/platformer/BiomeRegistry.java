package project.aoop.space_sandbox.platformer;

import javafx.scene.paint.Color;
import java.util.List;
import java.util.Map;

/**
 * Central registry of planet surface biome definitions.
 */
public final class BiomeRegistry {

    private static final List<Biome> BIOME_LIST = List.of(
            new Biome("Earth", Color.web("#79b7df"), Color.web("#d8e9ef"),
                    Color.web("#315a32"), Color.web("#6f963f"), Color.web("#a9d18e"),
                    "clouds", "grass", List.of("tree", "grass", "rock"), 101, 0.42, 0.18),
            new Biome("Venus", Color.web("#a64f34"), Color.web("#edb65f"),
                    Color.web("#6e3328"), Color.web("#a65c3b"), Color.web("#d9a04b"),
                    "acid-clouds", "basalt", List.of("vent", "crystal"), 103, 0.46, 0.20),
            new Biome("Mercury", Color.web("#424854"), Color.web("#a49b84"),
                    Color.web("#68645d"), Color.web("#969084"), Color.web("#c6bdab"),
                    "craters", "stone", List.of("crater", "boulder"), 104, 0.34, 0.10),
            new Biome("Mars", Color.web("#7a2d20"), Color.web("#d2784e"),
                    Color.web("#71301f"), Color.web("#b45a38"), Color.web("#dd8a5d"),
                    "dust", "rust", List.of("mesa", "rock", "dust"), 105, 0.44, 0.16),
            new Biome("Jupiter", Color.web("#744f3c"), Color.web("#dcc08b"),
                    Color.web("#7d563e"), Color.web("#c49a66"), Color.web("#f0cf96"),
                    "bands", "cloud-rock", List.of("storm", "gas-spire"), 106, 0.50, 0.22),
            new Biome("Saturn", Color.web("#82764d"), Color.web("#e9d89a"),
                    Color.web("#756a43"), Color.web("#c0ac73"), Color.web("#eadb9b"),
                    "rings", "sandstone", List.of("ring-rock", "dune"), 107, 0.40, 0.14),
            new Biome("Uranus", Color.web("#3f8d9a"), Color.web("#b9eef0"),
                    Color.web("#4a7479"), Color.web("#80c1c7"), Color.web("#d2f4f0"),
                    "ice-haze", "ice", List.of("ice-spire", "mist"), 108, 0.36, 0.16),
            new Biome("Neptune", Color.web("#18376f"), Color.web("#4c74bd"),
                    Color.web("#243d70"), Color.web("#4969a5"), Color.web("#89a6df"),
                    "storm", "deep-ice", List.of("storm-cloud", "crystal"), 109, 0.48, 0.20));

    private static final Map<String, Biome> BIOMES =
            BIOME_LIST.stream().collect(java.util.stream.Collectors.toUnmodifiableMap(
                    Biome::name, biome -> biome));

    private BiomeRegistry() {
    }

    /**
     * Returns the immutable biome definition for a planet name.
     */
    public static Biome forPlanet(String name) {
        return BIOMES.get(name);
    }

    /**
     * Returns all registered biomes.
     */
    public static List<Biome> all() {
        return BIOME_LIST;
    }
}
