package project.aoop.space_sandbox.platformer;

import javafx.scene.paint.Color;
import java.util.List;
import java.util.Map;

/**
 * Shared visual data for one planet biome.
 */
public record BiomeTheme(
        String name,
        Color skyTop,
        Color skyBottom,
        Color surface,
        Color soilLight,
        Color soilDark,
        Color stone,
        Color bedrock,
        Color highlight,
        Color hanging,
        Color farAccent,
        Color midAccent,
        Color nearAccent,
        double topStripHeight,
        double ledgeThickness,
        double farParallax,
        double midParallax,
        double nearParallax,
        String farMotif,
        String midMotif,
        String nearMotif,
        List<String> propTypes,
        long seed) {

    /**
     * Creates an immutable biome theme.
     */
    public BiomeTheme {
        propTypes = List.copyOf(propTypes);
    }

    /**
     * Registry for the eight platformer planets.
     */
    public static final class Registry {
        private static final Map<String, BiomeTheme> THEMES = Map.ofEntries(
                Map.entry("Earth", earth()),
                Map.entry("Venus", venus()),
                Map.entry("Mercury", mercury()),
                Map.entry("Mars", mars()),
                Map.entry("Jupiter", jupiter()),
                Map.entry("Saturn", saturn()),
                Map.entry("Uranus", uranus()),
                Map.entry("Neptune", neptune()));

        private Registry() {}

        /**
         * Returns the theme for a planet.
         */
        public static BiomeTheme forPlanet(String name) {
            return THEMES.get(name);
        }

        /**
         * Returns all registered themes.
         */
        public static List<BiomeTheme> all() {
            return List.copyOf(THEMES.values());
        }
    }

    private static BiomeTheme earth() {
        return new BiomeTheme(
                "Earth", Color.web("#79b7df"), Color.web("#d8e9ef"),
                Color.web("#78a84b"), Color.web("#5f873a"),
                Color.web("#41652f"), Color.web("#526158"),
                Color.web("#343d37"), Color.web("#b4dc78"),
                Color.web("#4f8a46"), Color.web("#79b7df"),
                Color.web("#d8e9ef"), Color.web("#315c3f"),
                12, 48, 0.10, 0.30, 0.55,
                "cloud-sun", "distant-hills", "forest",
                List.of("tree", "rock", "bush", "flower"), 101);
    }

    private static BiomeTheme venus() {
        return new BiomeTheme(
                "Venus", Color.web("#a64f34"), Color.web("#edb65f"),
                Color.web("#e1a04d"), Color.web("#ad6638"),
                Color.web("#7a3e2c"), Color.web("#5f3028"),
                Color.web("#3b2422"), Color.web("#ffd18a"),
                Color.web("#c96b39"), Color.web("#edb65f"),
                Color.web("#c67c50"), Color.web("#70412f"),
                12, 48, 0.10, 0.30, 0.55,
                "acid-clouds", "volcanoes", "basalt",
                List.of("crystal", "rock", "bush"), 103);
    }

    private static BiomeTheme mercury() {
        return new BiomeTheme(
                "Mercury", Color.web("#424854"), Color.web("#a49b84"),
                Color.web("#aaa493"), Color.web("#858074"),
                Color.web("#68645c"), Color.web("#504e49"),
                Color.web("#383a3d"), Color.web("#dad2b8"),
                Color.web("#77756d"), Color.web("#a49b84"),
                Color.web("#77736b"), Color.web("#59564f"),
                12, 48, 0.10, 0.30, 0.55,
                "stars", "craters", "rock-formations",
                List.of("rock", "crystal"), 104);
    }

    private static BiomeTheme mars() {
        return new BiomeTheme(
                "Mars", Color.web("#7a2d20"), Color.web("#d2784e"),
                Color.web("#d87a49"), Color.web("#a84d32"),
                Color.web("#783524"), Color.web("#5f2d24"),
                Color.web("#3f2521"), Color.web("#f3b07d"),
                Color.web("#ca5a35"), Color.web("#d2784e"),
                Color.web("#9e5038"), Color.web("#683628"),
                12, 48, 0.10, 0.30, 0.55,
                "dust-haze", "mesas", "rock-formations",
                List.of("rock", "bush", "sign"), 105);
    }

    private static BiomeTheme jupiter() {
        return new BiomeTheme(
                "Jupiter", Color.web("#744f3c"), Color.web("#dcc08b"),
                Color.web("#d2b47a"), Color.web("#a9875e"),
                Color.web("#806248"), Color.web("#62513f"),
                Color.web("#40352f"), Color.web("#f2d89c"),
                Color.web("#b75e3d"), Color.web("#dcc08b"),
                Color.web("#9a7a5c"), Color.web("#66503d"),
                12, 48, 0.10, 0.30, 0.55,
                "storm-bands", "cloud-banks", "metal-ridges",
                List.of("crate", "rock", "sign"), 106);
    }

    private static BiomeTheme saturn() {
        return new BiomeTheme(
                "Saturn", Color.web("#82764d"), Color.web("#e9d89a"),
                Color.web("#dccb82"), Color.web("#b0a16a"),
                Color.web("#897b55"), Color.web("#6f6647"),
                Color.web("#47483d"), Color.web("#f3dfa7"),
                Color.web("#b9aa72"), Color.web("#e9d89a"),
                Color.web("#a99a65"), Color.web("#71694e"),
                12, 48, 0.10, 0.30, 0.55,
                "ring-arc", "ice-ridges", "ring-rock",
                List.of("rock", "crystal", "bush"), 107);
    }

    private static BiomeTheme uranus() {
        return new BiomeTheme(
                "Uranus", Color.web("#3f8d9a"), Color.web("#b9eef0"),
                Color.web("#bce9e8"), Color.web("#78b8bd"),
                Color.web("#4f878f"), Color.web("#416d79"),
                Color.web("#314c65"), Color.web("#e5ffff"),
                Color.web("#82d7e1"), Color.web("#b9eef0"),
                Color.web("#75adb5"), Color.web("#4d7e8a"),
                12, 48, 0.10, 0.30, 0.55,
                "ice-stars", "ice-spires", "glaciers",
                List.of("crystal", "rock", "bush"), 108);
    }

    private static BiomeTheme neptune() {
        return new BiomeTheme(
                "Neptune", Color.web("#18376f"), Color.web("#4c74bd"),
                Color.web("#6f91d3"), Color.web("#4d6dac"),
                Color.web("#36528a"), Color.web("#2d416f"),
                Color.web("#202b55"), Color.web("#a9c4f2"),
                Color.web("#67b7da"), Color.web("#4c74bd"),
                Color.web("#3f6098"), Color.web("#304a78"),
                12, 48, 0.10, 0.30, 0.55,
                "storm-stars", "storm-banks", "deep-spires",
                List.of("crystal", "rock", "bush"), 109);
    }
}
