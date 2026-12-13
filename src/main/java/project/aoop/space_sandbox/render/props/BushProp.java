package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Compact bush prop.
 */
public class BushProp implements Prop {
    @Override
    public void draw(GraphicsContext gc, double x, double baseY,
                     double scale, BiomeTheme theme) {
        gc.setFill(theme.surface());
        gc.fillOval(x - 24 * scale, baseY - 18 * scale,
                20 * scale, 18 * scale);
        gc.fillOval(x - 12 * scale, baseY - 24 * scale,
                24 * scale, 24 * scale);
        gc.fillOval(x + 8 * scale, baseY - 17 * scale,
                19 * scale, 17 * scale);
    }
}
