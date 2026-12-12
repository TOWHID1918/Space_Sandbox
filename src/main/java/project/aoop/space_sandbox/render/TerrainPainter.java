package project.aoop.space_sandbox.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.platformer.BiomeTheme;
import project.aoop.space_sandbox.platformer.PlatformerTile;
import project.aoop.space_sandbox.engine.PlatformerState;

import java.util.Random;

/**
 * Renders terrain for every biome from shared theme data.
 */
@Component
public class TerrainPainter {

    private static final double BRICK_WIDTH = 32;
    private static final double BRICK_HEIGHT = 18;
    private static final double TUFT_SPACING = 54;
    private static final double HANGING_HEIGHT = 22;

    public void paintGround(GraphicsContext gc, double x, double y,
                            double width, double viewHeight,
                            BiomeTheme theme) {
        gc.save();
        double bottom = viewHeight + 800;

        gc.setFill(theme.surface());
        gc.fillRect(x, y, width, bottom - y);
        gc.setFill(theme.surface());
        gc.fillRect(x, y, width, theme.topStripHeight());
        gc.setFill(theme.highlight());
        gc.fillRect(x, y + 1, width, 3);

        gc.setFill(theme.soilLight());
        gc.fillRect(x, y + theme.topStripHeight(), width, 34);
        gc.setFill(theme.soilDark());
        gc.fillRect(x, y + theme.topStripHeight() + 34,
                width, 90);
        gc.setFill(theme.stone());
        gc.fillRect(x, y + theme.topStripHeight() + 124,
                width, bottom - y - theme.topStripHeight() - 124);
        gc.setFill(theme.bedrock());
        gc.fillRect(x, bottom - 180, width, 180);

        paintBrickRows(gc, x, y, width, bottom, theme);
        paintTufts(gc, x, y, width, theme);
        gc.restore();
    }

    private void paintBrickRows(GraphicsContext gc, double x, double y,
                                double width, double bottom,
                                BiomeTheme theme) {
        Random random = new Random((long) (x * 0.31 + y * 0.17));
        for (double rowY = y + theme.topStripHeight() + BRICK_HEIGHT;
                rowY < bottom;
                rowY += BRICK_HEIGHT) {
            int row = (int) ((rowY - y) / BRICK_HEIGHT);
            double offset = (row % 2) == 0 ? 0 : BRICK_WIDTH * 0.5;
            for (double brickX = x - offset;
                    brickX < x + width;
                    brickX += BRICK_WIDTH) {
                gc.setStroke(theme.highlight().deriveColor(
                        0, 1, 1, 0.12));
                gc.setLineWidth(1);
                gc.strokeRect(brickX, rowY,
                        BRICK_WIDTH - 2, BRICK_HEIGHT - 2);
                if (random.nextInt(11) == 0) {
                    gc.setFill(theme.bedrock().deriveColor(
                            0, 1, 1, 0.18));
                    gc.fillRect(brickX + 7, rowY + 5, 5, 3);
                }
            }
        }
    }

    private void paintTufts(GraphicsContext gc, double x, double y,
                            double width, BiomeTheme theme) {
        Random random = new Random((long) (x * 0.73 + y * 0.29));
        gc.setFill(theme.highlight());
        for (double tx = x; tx < x + width; tx += TUFT_SPACING) {
            double tuftX = tx + random.nextDouble()
                    * TUFT_SPACING * 0.35;
            gc.fillRect(tuftX, y - 8, 3, 8);
            gc.fillPolygon(
                    new double[]{tuftX - 4, tuftX, tuftX + 4},
                    new double[]{y, y - 5.2, y}, 3);
        }
    }

    public void paintChunkyPlatform(GraphicsContext gc, double x, double y,
                                    double width, BiomeTheme theme,
                                    PlatformerState state,
                                    PlatformerTile tile) {
        gc.save();
        gc.setFill(theme.surface());
        gc.fillRect(x, y, width, theme.ledgeThickness());
        gc.setFill(theme.surface());
        gc.fillRect(x, y, width, theme.topStripHeight());
        gc.setFill(theme.highlight());
        gc.fillRect(x, y + theme.topStripHeight(), width, 4);

        double bodyBottom = y + theme.ledgeThickness();
        gc.setFill(theme.soilDark());
        gc.fillPolygon(
                new double[]{x + 8, x + width - 8,
                        x + width * 0.72, x + width * 0.28},
                new double[]{bodyBottom, bodyBottom,
                        bodyBottom + 18, bodyBottom + 18},
                4);

        double surfaceBelow = findSurfaceBelow(
                state, tile.x() + tile.width() * 0.5, y);
        if (surfaceBelow > bodyBottom) {
            gc.setFill(theme.stone());
            gc.fillRect(x + width * 0.42, bodyBottom,
                    width * 0.16, surfaceBelow - bodyBottom);
        }
        paintHangingDetails(gc, x, y, width, theme);
        gc.restore();
    }

    private double findSurfaceBelow(PlatformerState state,
                                    double worldX, double platformY) {
        double best = state.getLevelHeight();
        for (PlatformerTile tile : state.getTiles()) {
            if (tile.y() <= platformY + 0.001) continue;
            if (worldX >= tile.x()
                    && worldX <= tile.x() + tile.width()
                    && tile.y() < best) {
                best = tile.y();
            }
        }
        return best;
    }

    private void paintHangingDetails(GraphicsContext gc, double x, double y,
                                     double width, BiomeTheme theme) {
        Random random = new Random((long) (x * 0.61 + y * 0.43));
        gc.setStroke(theme.hanging());
        gc.setFill(theme.hanging());
        gc.setLineWidth(2);
        int count = 2 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            double detailX = x + 12
                    + random.nextDouble() * Math.max(1, width - 24);
            double detailHeight = 7
                    + random.nextDouble() * HANGING_HEIGHT;
            gc.strokeLine(detailX,
                    y + theme.ledgeThickness(),
                    detailX,
                    y + theme.ledgeThickness() + detailHeight);
        }
    }
}
