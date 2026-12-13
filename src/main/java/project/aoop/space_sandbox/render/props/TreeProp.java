package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Round-canopy tree prop.
 */
public class TreeProp implements Prop {
    @Override
    public void draw(GraphicsContext gc, double x, double baseY,
                     double scale, BiomeTheme theme) {
        gc.setFill(theme.soilDark());
        gc.fillRect(x - 5 * scale, baseY - 58 * scale,
                10 * scale, 58 * scale);
        gc.setFill(theme.surface());
        gc.fillOval(x - 30 * scale, baseY - 82 * scale,
                60 * scale, 42 * scale);
    }
}
