package project.aoop.space_sandbox.engine;

import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.entity.SpaceReturnPoint;
import project.aoop.space_sandbox.platformer.LevelCompleted;

/**
 * Consumes level-completion events and starts the surface-to-space transition.
 */
@Component
public class LevelCompletedHandler {

    private final TakeoffTransitionState takeoffTransition;

    public LevelCompletedHandler(TakeoffTransitionState takeoffTransition) {
        this.takeoffTransition = takeoffTransition;
    }

    public void handle(LevelCompleted event, SpaceReturnPoint returnPoint) {
        takeoffTransition.enter(returnPoint);
    }
}
