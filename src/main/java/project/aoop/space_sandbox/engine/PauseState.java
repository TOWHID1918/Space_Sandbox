package project.aoop.space_sandbox.engine;

import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.input.InputHandler;
import project.aoop.space_sandbox.render.GameRenderer;
import project.aoop.space_sandbox.render.TempMenu;
import project.aoop.space_sandbox.service.GameSession;
import project.aoop.space_sandbox.service.ShipService;

/**
 * Pauses gameplay and renders the pause overlay.
 */
@Component
public class PauseState {

    private final TempMenu tempMenu;
    private final GameRenderer renderer;
    private final InputHandler inputHandler;
    private final GameStateManager stateManager;
    private final GameSession gameSession;
    private final ShipService shipService;
    private final PlatformerState platformerState;

    public PauseState(TempMenu tempMenu, GameRenderer renderer, InputHandler inputHandler,
                      GameStateManager stateManager, GameSession gameSession,
                      ShipService shipService, PlatformerState platformerState) {
        this.tempMenu = tempMenu;
        this.renderer = renderer;
        this.inputHandler = inputHandler;
        this.stateManager = stateManager;
        this.gameSession = gameSession;
        this.shipService = shipService;
        this.platformerState = platformerState;
    }

    public void enter() {
        tempMenu.openPause();
    }

    public void update(double canvasWidth, double canvasHeight) {
        if (tempMenu.isOptionsOpen()) {
            tempMenu.update(canvasWidth, canvasHeight);
        } else {
            tempMenu.updatePause(canvasWidth, canvasHeight,
                    stateManager::resume,
                    () -> {
                        gameSession.leaveToMenu();
                        tempMenu.reset();
                        stateManager.enterMenu();
                    });
        }
    }

    public void render(double canvasWidth, double canvasHeight) {
        if (stateManager.getPreviousState() == GameState.State.PLATFORMER) {
            renderer.renderPlatformer(platformerState, canvasWidth, canvasHeight);
            renderer.renderPauseOverlay(canvasWidth, canvasHeight);
        } else {
            renderer.renderPaused(shipService.getShip(), false, canvasWidth, canvasHeight);
        }
    }

    public void clearFrameInput() {
        inputHandler.clearFrameState();
    }
}
