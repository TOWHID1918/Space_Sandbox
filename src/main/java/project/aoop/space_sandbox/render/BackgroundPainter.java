package project.aoop.space_sandbox.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Paints three seamless parallax background layers for every biome.
 */
@Component
public class BackgroundPainter {

    public void paintSky(GraphicsContext gc, BiomeTheme theme,
                         double w, double h) {
        LinearGradient sky = new LinearGradient(
                0, 0, 0, h, false, CycleMethod.NO_CYCLE,
                new Stop(0, theme.skyTop()),
                new Stop(1, theme.skyBottom()));
        gc.setFill(sky);
        gc.fillRect(0, 0, w, h);
    }

    public void paint(GraphicsContext gc, BiomeTheme theme,
                      double cameraX, double viewportWidth,
                      double viewportHeight) {
        double farOffset = wrap(cameraX * theme.farParallax(),
                viewportWidth);
        double midOffset = wrap(cameraX * theme.midParallax(),
                viewportWidth);
        double nearOffset = wrap(cameraX * theme.nearParallax(),
                viewportWidth);

        paintFar(gc, theme, farOffset,
                viewportWidth, viewportHeight);
        paintMid(gc, theme, midOffset,
                viewportWidth, viewportHeight);
        paintNear(gc, theme, nearOffset,
                viewportWidth, viewportHeight);
    }

    private double wrap(double offset, double width) {
        double wrapped = offset % width;
        return wrapped > 0 ? -wrapped : wrapped;
    }

    public void paintFar(GraphicsContext gc, BiomeTheme theme,
                          double offset, double w, double h) {
        double tile = Math.max(480, w * 0.72);
        gc.save();
        for (double x = -tile + offset; x < w + tile; x += tile) {
            if (theme.farMotif().contains("cloud")) {
                gc.setFill(Color.web("#ffffff", 0.55));
                gc.fillRoundRect(x + tile * 0.12, h * 0.18,
                        tile * 0.28, tile * 0.08,
                        tile * 0.04, tile * 0.04);
            } else if (theme.farMotif().contains("stars")) {
                gc.setFill(theme.farAccent());
                for (int i = 0; i < 8; i++) {
                    gc.fillRect(x + tile * (0.08 + i * 0.11),
                            h * (0.10 + (i * 37 % 17) / 100.0),
                            3, 3);
                }
            } else if (theme.farMotif().contains("ring")) {
                gc.setStroke(theme.farAccent());
                gc.setLineWidth(8);
                gc.strokeArc(x + tile * 0.18, h * 0.06,
                        tile * 0.64, tile * 0.34,
                        12, 156, javafx.scene.shape.ArcType.OPEN);
            } else {
                gc.setFill(theme.farAccent());
                gc.fillRoundRect(x + tile * 0.12, h * 0.18,
                        tile * 0.36, tile * 0.08,
                        tile * 0.04, tile * 0.04);
            }
        }
        gc.restore();
    }

    public void paintMid(GraphicsContext gc, BiomeTheme theme,
                          double offset, double w, double h) {
        double tile = Math.max(520, w * 0.68);
        gc.save();
        gc.setFill(theme.midAccent());
        for (double x = -tile + offset; x < w + tile; x += tile) {
            gc.beginPath();
            gc.moveTo(x, h * 0.66);
            gc.bezierCurveTo(x + tile * 0.18, h * 0.48,
                    x + tile * 0.34, h * 0.58,
                    x + tile * 0.50, h * 0.52);
            gc.bezierCurveTo(x + tile * 0.66, h * 0.46,
                    x + tile * 0.82, h * 0.60,
                    x + tile, h * 0.66);
            gc.closePath();
            gc.fill();
        }
        gc.restore();
    }

    public void paintNear(GraphicsContext gc, BiomeTheme theme,
                           double offset, double w, double h) {
        double tile = Math.max(420, w * 0.58);
        gc.save();
        gc.setFill(theme.nearAccent());
        for (double x = -tile + offset; x < w + tile; x += tile) {
            gc.fillRoundRect(x + tile * 0.10,
                    h * 0.56, tile * 0.18, h * 0.10,
                    18, 18);
            gc.fillRoundRect(x + tile * 0.64,
                    h * 0.50, tile * 0.24, h * 0.16,
                    24, 24);
        }
        gc.restore();
    }
}
