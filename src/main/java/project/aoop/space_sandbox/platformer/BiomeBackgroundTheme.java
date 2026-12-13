package project.aoop.space_sandbox.platformer;

/**
 * Identifies the far, mid, and near visual motif for a planet biome.
 * Motifs are decorative only and never create platform collisions.
 */
public record BiomeBackgroundTheme(
        String farKind,
        String midKind,
        String nearKind) {

    /**
     * Returns the background theme registered for a planet name.
     */
    public static BiomeBackgroundTheme forPlanet(String planetName) {
        return switch (planetName) {
            case "Venus" -> new BiomeBackgroundTheme(
                    "acid-clouds", "volcanoes", "basalt");
            case "Mercury" -> new BiomeBackgroundTheme(
                    "stars", "craters", "rock-formations");
            case "Mars" -> new BiomeBackgroundTheme(
                    "dust-haze", "mesas", "rock-formations");
            case "Jupiter" -> new BiomeBackgroundTheme(
                    "storm-bands", "cloud-banks", "metal-ridges");
            case "Saturn" -> new BiomeBackgroundTheme(
                    "ring-arc", "ice-ridges", "ring-rock");
            case "Uranus" -> new BiomeBackgroundTheme(
                    "ice-stars", "ice-spires", "glaciers");
            case "Neptune" -> new BiomeBackgroundTheme(
                    "storm-stars", "storm-banks", "deep-spires");
            default -> new BiomeBackgroundTheme(
                    "cloud-sun", "distant-hills", "forest");
        };
    }
}
