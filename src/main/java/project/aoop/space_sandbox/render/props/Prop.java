package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import project.aoop.space_sandbox.platformer.BiomeTheme;

/**
 * Draws one reusable grounded platformer prop.
 */
public interface Prop {
    /**
     * Draws the prop with its base at the supplied surface Y.
     */
    void draw(GraphicsContext gc, double x, double baseY,
              double scale, BiomeTheme theme);
}
