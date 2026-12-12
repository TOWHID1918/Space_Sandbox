package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Crystal or ice-spire prop.
 */
public class CrystalProp implements Prop {
    @Override
    public void draw(GraphicsContext gc, double x, double baseY,
                     double scale, BiomeTheme theme) {
        gc.setFill(theme.highlight());
        gc.fillPolygon(
                new double[]{x - 14 * scale, x, x + 14 * scale},
                new double[]{baseY, baseY - 46 * scale, baseY},
                3);
    }
}
