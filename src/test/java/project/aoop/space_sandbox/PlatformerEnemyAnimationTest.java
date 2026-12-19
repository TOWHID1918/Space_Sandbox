package project.aoop.space_sandbox;

import org.junit.jupiter.api.Test;
import project.aoop.space_sandbox.platformer.PlatformerEnemyAnimation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlatformerEnemyAnimationTest {

    @Test
    void locomotionStatesFollowVelocityAndGroundContact() {
        PlatformerEnemyAnimation animation = new PlatformerEnemyAnimation();

        for (int i = 0; i < 30; i++) {
            animation.update(0.01, 40, 0, true, false, () -> { });
        }
        assertEquals(PlatformerEnemyAnimation.State.WALK,
                animation.getState());

        for (int i = 0; i < 30; i++) {
            animation.update(0.01, 180, 0, true, false, () -> { });
        }
        assertEquals(PlatformerEnemyAnimation.State.RUN,
                animation.getState());

        for (int i = 0; i < 30; i++) {
            animation.update(0.01, 0, -100, false, false, () -> { });
        }
        assertEquals(PlatformerEnemyAnimation.State.JUMP_RISE,
                animation.getState());

        for (int i = 0; i < 20; i++) {
            animation.update(0.01, 0, 100, false, false, () -> { });
        }
        assertEquals(PlatformerEnemyAnimation.State.FALL,
                animation.getState());
        animation.update(0.01, 0, 0, true, true, () -> { });
        assertEquals(PlatformerEnemyAnimation.State.LAND,
                animation.getState());
    }

    @Test
    void locomotionRequiresStableInputBeforeChanging() {
        PlatformerEnemyAnimation animation = new PlatformerEnemyAnimation();

        animation.update(0.05, 40, 0, true, false, () -> { });
        animation.update(0.05, 0, 0, true, false, () -> { });
        assertEquals(PlatformerEnemyAnimation.State.IDLE,
                animation.getState());
    }

    @Test
    void stateTransitionBlendsOverTime() {
        PlatformerEnemyAnimation animation = new PlatformerEnemyAnimation();
        for (int i = 0; i < 40
                && animation.getState() != PlatformerEnemyAnimation.State.WALK;
                i++) {
            animation.update(0.01, 40, 0, true, false, () -> { });
        }

        assertEquals(PlatformerEnemyAnimation.State.WALK,
                animation.getState());
        assertTrue(animation.getBlend() > 0);
        assertTrue(animation.getBlend() < 1);
        animation.update(0.04, 40, 0, true, false, () -> { });
        assertTrue(animation.getBlend() > 0.5);
    }

    @Test
    void shotFiresAtItsAnimationEventAndCanFinishWhileMoving() {
        PlatformerEnemyAnimation animation = new PlatformerEnemyAnimation();
        int[] shots = {0};
        animation.requestShot();

        animation.update(0.10, 180, 0, true, false,
                () -> shots[0]++);
        assertEquals(PlatformerEnemyAnimation.State.SHOOT,
                animation.getState());
        assertEquals(0, shots[0]);

        animation.update(0.03, 180, 0, true, false,
                () -> shots[0]++);
        assertEquals(1, shots[0]);
        assertTrue(animation.getGaitPhase() > 0);

        animation.update(0.22, 180, 0, true, false,
                () -> shots[0]++);
        assertFalse(animation.isShotPending());
        assertEquals(1, shots[0]);
    }

    @Test
    void hitAndDeathAreEventDrivenStates() {
        PlatformerEnemyAnimation animation = new PlatformerEnemyAnimation();
        animation.hit();
        assertTrue(animation.getHitFlashAlpha() > 0);
        animation.update(0.01, 0, 0, true, false, () -> { });
        assertEquals(PlatformerEnemyAnimation.State.HIT,
                animation.getState());

        animation.die();
        assertEquals(PlatformerEnemyAnimation.State.DEATH,
                animation.getState());
    }

    @Test
    void landingStartsATemporaryVisualEffect() {
        PlatformerEnemyAnimation animation = new PlatformerEnemyAnimation();
        animation.update(0.01, 0, 0, true, true, () -> { });

        assertTrue(animation.isLandingEffectActive());
        assertTrue(animation.getLandingProgress() > 0);
        assertTrue(animation.getLandingProgress() < 1);
    }
}
