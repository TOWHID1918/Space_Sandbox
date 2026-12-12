package project.aoop.space_sandbox.engine;

import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.input.InputHandler;
import project.aoop.space_sandbox.render.GameRenderer;
import project.aoop.space_sandbox.render.TempMenu;

/**
 * Menu-only update and render boundary.
 */
@Component
public class MenuState {

    private final TempMenu tempMenu;
    private final GameRenderer renderer;
    private final InputHandler inputHandler;

    public MenuState(TempMenu tempMenu, GameRenderer renderer, InputHandler inputHandler) {
        this.tempMenu = tempMenu;
        this.renderer = renderer;
        this.inputHandler = inputHandler;
    }

    public void update(double canvasWidth, double canvasHeight) {
        tempMenu.update(canvasWidth, canvasHeight);
    }

    public void render(double canvasWidth, double canvasHeight) {
        renderer.renderMenu();
    }

    public void clearFrameInput() {
        inputHandler.clearFrameState();
    }
}
