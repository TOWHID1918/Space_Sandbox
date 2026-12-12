package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Reusable narrow rock or ice spire prop.
 */
public class SpireProp implements Prop {
    @Override
    public void draw(GraphicsContext gc, double x, double baseY,
                     double scale, BiomeTheme theme) {
        gc.setFill(theme.stone());
        gc.fillPolygon(
                new double[]{x - 18 * scale, x, x + 18 * scale},
                new double[]{baseY, baseY - 70 * scale, baseY},
                3);
    }
}
