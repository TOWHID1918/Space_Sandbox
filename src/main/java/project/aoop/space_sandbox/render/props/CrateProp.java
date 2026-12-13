package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Reusable crate or wreckage prop.
 */
public class CrateProp implements Prop {
    @Override
    public void draw(GraphicsContext gc, double x, double baseY,
                     double scale, BiomeTheme theme) {
        double size = 34 * scale;
        gc.setFill(theme.soilDark());
        gc.fillRect(x - size / 2, baseY - size, size, size);
        gc.setStroke(theme.highlight());
        gc.setLineWidth(3);
        gc.strokeRect(x - size / 2, baseY - size, size, size);
        gc.strokeLine(x - size / 2, baseY - size,
                x + size / 2, baseY);
        gc.strokeLine(x + size / 2, baseY - size,
                x - size / 2, baseY);
    }
}
