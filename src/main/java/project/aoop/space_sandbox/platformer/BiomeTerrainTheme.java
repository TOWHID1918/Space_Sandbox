package project.aoop.space_sandbox.platformer;

import javafx.scene.paint.Color;

/**
 * Theme-specific ground and hanging-detail colors derived from a biome.
 */
public record BiomeTerrainTheme(
        Color surface,
        Color soilLight,
        Color soilDark,
        Color stone,
        Color bedrock,
        Color highlight,
        Color hanging) {

    /**
     * Creates a terrain theme for a biome.
     */
    public static BiomeTerrainTheme from(Biome biome) {
        if ("Venus".equals(biome.name())) {
            return new BiomeTerrainTheme(
                    Color.web("#e1a04d"), Color.web("#ad6638"),
                    Color.web("#7a3e2c"), Color.web("#5f3028"),
                    Color.web("#3b2422"), Color.web("#ffd18a"),
                    Color.web("#c96b39"));
        }
        if ("Mars".equals(biome.name())) {
            return new BiomeTerrainTheme(
                    Color.web("#d87a49"), Color.web("#a84d32"),
                    Color.web("#783524"), Color.web("#5f2d24"),
                    Color.web("#3f2521"), Color.web("#f3b07d"),
                    Color.web("#ca5a35"));
        }
        if ("Mercury".equals(biome.name())) {
            return new BiomeTerrainTheme(
                    Color.web("#aaa493"), Color.web("#858074"),
                    Color.web("#68645c"), Color.web("#504e49"),
                    Color.web("#383a3d"), Color.web("#dad2b8"),
                    Color.web("#77756d"));
        }
        if ("Jupiter".equals(biome.name())) {
            return new BiomeTerrainTheme(
                    Color.web("#d2b47a"), Color.web("#a9875e"),
                    Color.web("#806248"), Color.web("#62513f"),
                    Color.web("#40352f"), Color.web("#f2d89c"),
                    Color.web("#b75e3d"));
        }
        if ("Saturn".equals(biome.name())) {
            return new BiomeTerrainTheme(
                    Color.web("#dccb82"), Color.web("#b0a16a"),
                    Color.web("#897b55"), Color.web("#6f6647"),
                    Color.web("#47483d"), Color.web("#f3dfa7"),
                    Color.web("#b9aa72"));
        }
        if ("Uranus".equals(biome.name())) {
            return new BiomeTerrainTheme(
                    Color.web("#bce9e8"), Color.web("#78b8bd"),
                    Color.web("#4f878f"), Color.web("#416d79"),
                    Color.web("#314c65"), Color.web("#e5ffff"),
                    Color.web("#82d7e1"));
        }
        if ("Neptune".equals(biome.name())) {
            return new BiomeTerrainTheme(
                    Color.web("#6f91d3"), Color.web("#4d6dac"),
                    Color.web("#36528a"), Color.web("#2d416f"),
                    Color.web("#202b55"), Color.web("#a9c4f2"),
                    Color.web("#67b7da"));
        }
        return new BiomeTerrainTheme(
                Color.web("#78a84b"), Color.web("#5f873a"),
                Color.web("#41652f"), Color.web("#526158"),
                Color.web("#343d37"), Color.web("#b4dc78"),
                Color.web("#4f8a46"));
    }
}
