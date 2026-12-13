package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Small flower prop.
 */
public class FlowerProp implements Prop {
    @Override
    public void draw(GraphicsContext gc, double x, double baseY,
                     double scale, BiomeTheme theme) {
        gc.setStroke(theme.surface());
        gc.setLineWidth(2);
        gc.strokeLine(x, baseY, x, baseY - 18 * scale);
        gc.setFill(theme.highlight());
        gc.fillOval(x - 5 * scale, baseY - 24 * scale,
                10 * scale, 10 * scale);
    }
}
