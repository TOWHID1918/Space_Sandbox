package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Reusable sign prop.
 */
public class SignProp implements Prop {
    @Override
    public void draw(GraphicsContext gc, double x, double baseY,
                     double scale, BiomeTheme theme) {
        gc.setFill(theme.soilDark());
        gc.fillRect(x - 3 * scale, baseY - 42 * scale,
                6 * scale, 42 * scale);
        gc.setFill(theme.highlight());
        gc.fillRoundRect(x - 22 * scale, baseY - 52 * scale,
                44 * scale, 20 * scale, 4 * scale, 4 * scale);
    }
}
