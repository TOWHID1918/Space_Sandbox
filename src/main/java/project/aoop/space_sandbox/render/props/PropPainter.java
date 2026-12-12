package project.aoop.space_sandbox.render.props;

import javafx.scene.canvas.GraphicsContext;
import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.platformer.BiomeTheme;
import java.util.Map;

/**
 * Dispatches reusable prop types through one painter.
 */
@Component
public class PropPainter {

    private final Map<String, Prop> props = Map.of(
            "tree", new TreeProp(),
            "rock", new RockProp(),
            "bush", new BushProp(),
            "flower", new FlowerProp(),
            "crystal", new CrystalProp(),
            "crate", new CrateProp(),
            "sign", new SignProp(),
            "spire", new SpireProp());

    public void draw(GraphicsContext gc, String kind,
                     double x, double baseY, double scale,
                     BiomeTheme theme) {
        Prop prop = props.get(kind);
        if (prop == null) prop = props.get("rock");
        prop.draw(gc, x, baseY, scale, theme);
    }
}
