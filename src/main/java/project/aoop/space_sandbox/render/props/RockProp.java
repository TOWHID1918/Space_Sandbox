package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Rounded rock prop.
 */
public class RockProp implements Prop {
    @Override
    public void draw(GraphicsContext gc, double x, double baseY,
                     double scale, BiomeTheme theme) {
        gc.setFill(theme.stone());
        gc.fillOval(x - 20 * scale, baseY - 22 * scale,
                40 * scale, 22 * scale);
        gc.setFill(theme.highlight());
        gc.fillOval(x - 10 * scale, baseY - 18 * scale,
                16 * scale, 8 * scale);
    }
}
