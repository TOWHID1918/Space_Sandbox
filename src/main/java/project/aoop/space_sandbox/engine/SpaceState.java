package project.aoop.space_sandbox.engine;

import org.springframework.stereotype.Component;

/**
 * Holds the delegated frame action used while space gameplay is active.
 */
@Component
public class SpaceState {

    private Runnable frameAction;

    public void setFrameAction(Runnable frameAction) {
        this.frameAction = frameAction;
    }

    public void update() {
        if (frameAction != null) frameAction.run();
    }
}
