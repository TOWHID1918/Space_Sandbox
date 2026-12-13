package project.aoop.space_sandbox.engine;

import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.entity.Planet;
import project.aoop.space_sandbox.entity.Ship;
import project.aoop.space_sandbox.entity.SpaceReturnPoint;
import project.aoop.space_sandbox.input.InputHandler;
import project.aoop.space_sandbox.service.ShipService;
import project.aoop.space_sandbox.config.PhysicsConfig;

/**
 * Handles planet landing confirmation and the No return behavior.
 */
@Component
public class LandingPromptState {

    private Planet planet;
    private boolean yesHeld;
    private boolean noHeld;

    private final GameStateManager stateManager;
    private final LandingAnimationState landingAnimation;
    private final ShipService shipService;
    private final InputHandler input;

    public LandingPromptState(GameStateManager stateManager,
                              LandingAnimationState landingAnimation,
                              ShipService shipService,
                              InputHandler input) {
        this.stateManager = stateManager;
        this.landingAnimation = landingAnimation;
        this.shipService = shipService;
        this.input = input;
    }

    public void enter(Planet planet) {
        this.planet = planet;
        yesHeld = false;
        noHeld = false;
        stateManager.enterLandingPrompt();
    }

    public void update(double width, double height) {
        if (planet == null) return;

        if (input.yesKey()) {
            if (!yesHeld) accept();
            yesHeld = true;
        } else {
            yesHeld = false;
        }

        if (input.noKey()) {
            if (!noHeld) decline();
            noHeld = true;
        } else {
            noHeld = false;
        }

        if (!input.isMouseJustReleased()) return;

        double mx = input.getMouseX();
        double my = input.getMouseY();
        double boxWidth = PhysicsConfig.LANDING_PROMPT_WIDTH;
        double boxHeight = PhysicsConfig.LANDING_PROMPT_HEIGHT;
        double x = width / 2 - boxWidth / 2;
        double y = height / 2 - boxHeight / 2;
        double yesX = x + PhysicsConfig.LANDING_PROMPT_SIDE_MARGIN;
        double noX = x + boxWidth - PhysicsConfig.LANDING_PROMPT_SIDE_MARGIN
                - PhysicsConfig.LANDING_PROMPT_BUTTON_WIDTH;
        double buttonY = y + boxHeight
                - PhysicsConfig.LANDING_PROMPT_BUTTON_BOTTOM_MARGIN;

        if (mx >= yesX
                && mx <= yesX + PhysicsConfig.LANDING_PROMPT_BUTTON_WIDTH
                && my >= buttonY
                && my <= buttonY + PhysicsConfig.LANDING_PROMPT_BUTTON_HEIGHT) {
            accept();
        } else if (mx >= noX
                && mx <= noX + PhysicsConfig.LANDING_PROMPT_BUTTON_WIDTH
                && my >= buttonY
                && my <= buttonY + PhysicsConfig.LANDING_PROMPT_BUTTON_HEIGHT) {
            decline();
        }
    }

    private void accept() {
        Ship ship = shipService.getShip();
        SpaceReturnPoint returnPoint = SpaceReturnPoint.from(planet, ship);
        landingAnimation.enter(planet, returnPoint);
    }

    private void decline() {
        Ship ship = shipService.getShip();
        double gateDx = ship.getX() - planet.getGate().getCenterX();
        double gateDy = ship.getY() - planet.getGate().getCenterY();
        double gateDistance = Math.hypot(gateDx, gateDy);
        if (gateDistance < 1e-6) {
            gateDx = 1;
            gateDy = 0;
            gateDistance = 1;
        }
        double targetDistance = planet.getGate().getCollisionRadius()
                + PhysicsConfig.PLANET_GATE_NUDGE_MARGIN;
        ship.setX(planet.getGate().getCenterX()
                + gateDx / gateDistance * targetDistance);
        ship.setY(planet.getGate().getCenterY()
                + gateDy / gateDistance * targetDistance);
        ship.setVx(0);
        ship.setVy(0);
        planet.getGate().disarm();
        planet = null;
        stateManager.enterSpace();
    }

    public Planet getPlanet() {
        return planet;
    }
}
