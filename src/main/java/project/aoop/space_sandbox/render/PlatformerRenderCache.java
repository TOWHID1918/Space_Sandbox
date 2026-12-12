package project.aoop.space_sandbox.render;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.image.Image;
import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.config.PhysicsConfig;
import project.aoop.space_sandbox.engine.PlatformerState;
import project.aoop.space_sandbox.platformer.Biome;
import project.aoop.space_sandbox.platformer.BiomeTheme;
import project.aoop.space_sandbox.platformer.PlatformerDecoration;
import project.aoop.space_sandbox.platformer.PlatformerTile;
import project.aoop.space_sandbox.render.props.PropPainter;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Keeps nearby platform terrain chunks and viewport-sized background images.
 */
@Component
public class PlatformerRenderCache {

    private record BackgroundImages(
            WritableImage sky,
            WritableImage far,
            WritableImage mid,
            WritableImage near) {}

    private final TerrainPainter terrainPainter;
    private final BackgroundPainter backgroundPainter;
    private final PropPainter propPainter;
    private final Map<Integer, WritableImage> terrainChunks = new HashMap<>();
    private final Map<String, BackgroundImages> backgrounds = new HashMap<>();
    private String currentBiome;
    private double cachedViewportWidth;
    private double cachedViewportHeight;

    public PlatformerRenderCache(TerrainPainter terrainPainter,
                                BackgroundPainter backgroundPainter,
                                PropPainter propPainter) {
        this.terrainPainter = terrainPainter;
        this.backgroundPainter = backgroundPainter;
        this.propPainter = propPainter;
    }

    public void prepare(PlatformerState state,
                        double viewportWidth, double viewportHeight) {
        Biome biome = state.getBiome();
        BiomeTheme theme = BiomeTheme.Registry.forPlanet(biome.name());
        if (theme == null) theme = BiomeTheme.Registry.forPlanet("Earth");

        if (!biome.name().equals(currentBiome)
                || viewportWidth != cachedViewportWidth
                || viewportHeight != cachedViewportHeight) {
            buildBackgrounds(biome.name(), theme,
                    viewportWidth, viewportHeight);
            currentBiome = biome.name();
            cachedViewportWidth = viewportWidth;
            cachedViewportHeight = viewportHeight;
        }

        int first = chunkIndex(
                state.getCamera().getX()
                        - PhysicsConfig.CULL_MARGIN);
        int last = chunkIndex(
                state.getCamera().getX() + viewportWidth
                        + PhysicsConfig.CULL_MARGIN);

        for (int i = first - 1; i <= last + 1; i++) {
            if (i < 0) continue;
            int maxChunk = (int) Math.ceil(
                    state.getLevelWidth()
                            / PhysicsConfig.CACHE_TILE_WIDTH);
            if (i >= maxChunk) continue;
            if (!terrainChunks.containsKey(i)) {
                terrainChunks.put(i,
                        buildChunk(state, theme, i,
                                viewportWidth, viewportHeight));
            }
        }

        Iterator<Map.Entry<Integer, WritableImage>> it =
                terrainChunks.entrySet().iterator();
        while (it.hasNext()) {
            int index = it.next().getKey();
            if (index < first - 2 || index > last + 2) it.remove();
        }
    }

    private void buildBackgrounds(String name, BiomeTheme theme,
                                  double w, double h) {
        WritableImage sky = buildImage((int) Math.max(1, w),
                (int) Math.max(1, h), (gc, ww, hh) ->
                        backgroundPainter.paintSky(gc, theme, ww, hh));
        int stripWidth = (int) Math.max(w * 2, 256);
        WritableImage far = buildImage(stripWidth,
                (int) h, (gc, ww, hh) ->
                        backgroundPainter.paintFar(gc, theme, 0, ww, hh));
        WritableImage mid = buildImage(stripWidth,
                (int) h, (gc, ww, hh) ->
                        backgroundPainter.paintMid(gc, theme, 0, ww, hh));
        WritableImage near = buildImage(stripWidth,
                (int) h, (gc, ww, hh) ->
                        backgroundPainter.paintNear(gc, theme, 0, ww, hh));
        backgrounds.put(name,
                new BackgroundImages(sky, far, mid, near));
    }

    private WritableImage buildChunk(PlatformerState state,
                                     BiomeTheme theme,
                                     int index,
                                     double viewportWidth,
                                     double viewportHeight) {
        int chunkWidth = (int) PhysicsConfig.CACHE_TILE_WIDTH;
        int chunkHeight = (int) Math.max(
                viewportHeight + PhysicsConfig.TERRAIN_BOTTOM_EXTENSION,
                PhysicsConfig.PLATFORMER_LEVEL_HEIGHT
                        + PhysicsConfig.TERRAIN_BOTTOM_EXTENSION);
        double worldX = index * PhysicsConfig.CACHE_TILE_WIDTH;
        Canvas canvas = new Canvas(chunkWidth, chunkHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        for (PlatformerTile tile : state.getTiles()) {
            if (tile.x() + tile.width() < worldX
                    || tile.x() > worldX + chunkWidth) continue;
            double localX = tile.x() - worldX;
            if (tile.kind() == PlatformerTile.Kind.GROUND) {
                terrainPainter.paintGround(gc, localX, tile.y(),
                        tile.width(), viewportHeight, theme);
            } else if (tile.kind() == PlatformerTile.Kind.PLATFORM) {
                terrainPainter.paintChunkyPlatform(
                        gc, localX, tile.y(), tile.width(),
                        theme, state, tile);
            }
        }

        for (PlatformerDecoration decoration :
                state.getDecorations()) {
            if (decoration.x() < worldX
                    || decoration.x() > worldX + chunkWidth) continue;
            String kind = extractPropKind(decoration.kind());
            propPainter.draw(gc, kind,
                    decoration.x() - worldX,
                    decoration.y(),
                    decoration.scale(), theme);
        }

        WritableImage image = new WritableImage(
                chunkWidth, chunkHeight);
        canvas.snapshot(null, image);
        return image;
    }

    private WritableImage buildImage(int width, int height,
                                     ImageBuilder builder) {
        Canvas canvas = new Canvas(width, height);
        builder.build(canvas.getGraphicsContext2D(), width, height);
        WritableImage image = new WritableImage(width, height);
        canvas.snapshot(null, image);
        return image;
    }

    public void drawBackground(GraphicsContext gc,
                               String biomeName,
                               double cameraX,
                               double viewportWidth,
                               double viewportHeight) {
        BackgroundImages images = backgrounds.get(biomeName);
        if (images == null) return;
        gc.drawImage(images.sky, 0, 0,
                viewportWidth, viewportHeight);

        drawRepeating(gc, images.far,
                wrapped(cameraX * 0.10,
                        viewportWidth * 2),
                viewportWidth, viewportHeight);
        drawRepeating(gc, images.mid,
                wrapped(cameraX * 0.30,
                        viewportWidth * 2),
                viewportWidth, viewportHeight);
        drawRepeating(gc, images.near,
                wrapped(cameraX * 0.55,
                        viewportWidth * 2),
                viewportWidth, viewportHeight);
    }

    private void drawRepeating(GraphicsContext gc, Image image,
                               double offset,
                               double viewportWidth,
                               double viewportHeight) {
        double stripWidth = image.getWidth();
        for (double x = offset - stripWidth;
                x < viewportWidth + stripWidth;
                x += stripWidth) {
            gc.drawImage(image, x, 0,
                    stripWidth, viewportHeight);
        }
    }

    private double wrapped(double offset, double width) {
        double wrapped = offset % width;
        return wrapped > 0 ? -wrapped : wrapped;
    }

    public void drawTerrain(GraphicsContext gc,
                            double cameraX,
                            double viewportWidth,
                            double viewportHeight) {
        int first = chunkIndex(
                cameraX - PhysicsConfig.CULL_MARGIN);
        int last = chunkIndex(
                cameraX + viewportWidth
                        + PhysicsConfig.CULL_MARGIN);
        for (int i = first; i <= last; i++) {
            WritableImage image = terrainChunks.get(i);
            if (image == null) continue;
            double screenX = i * PhysicsConfig.CACHE_TILE_WIDTH
                    - cameraX;
            gc.drawImage(image, screenX, 0,
                    image.getWidth(), image.getHeight());
        }
    }

    private int chunkIndex(double worldX) {
        return Math.max(0,
                (int) Math.floor(worldX
                        / PhysicsConfig.CACHE_TILE_WIDTH));
    }

    private String extractPropKind(String kind) {
        if (kind == null) return "rock";
        if (kind.contains("tree")) return "tree";
        if (kind.contains("flower")) return "flower";
        if (kind.contains("bush")
                || kind.contains("moss")
                || kind.contains("vine")) return "bush";
        if (kind.contains("crate")
                || kind.contains("wreck")) return "crate";
        if (kind.contains("sign")) return "sign";
        if (kind.contains("crystal")
                || kind.contains("ice")
                || kind.contains("spire")
                || kind.contains("ring-rock")) return "crystal";
        return "rock";
    }

    @FunctionalInterface
    private interface ImageBuilder {
        void build(GraphicsContext gc, double width, double height);
    }
}
