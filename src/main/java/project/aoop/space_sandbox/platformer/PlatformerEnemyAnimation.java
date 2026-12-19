package project.aoop.space_sandbox.platformer;

import project.aoop.space_sandbox.config.PhysicsConfig;

/**
 * Physics-timed animation state and event sequencing for a platformer enemy.
 */
public final class PlatformerEnemyAnimation {

    public enum State {
        IDLE, WALK, RUN, JUMP_RISE, FALL, LAND, SHOOT, HIT, DEATH
    }

    private State state = State.IDLE;
    private State fromState = State.IDLE;
    private State locomotionState = State.IDLE;
    private State locomotionCandidate = State.IDLE;
    private double stateElapsed;
    private double locomotionCandidateElapsed;
    private double blendElapsed =
            PhysicsConfig.PLATFORMER_ENEMY_ANIMATION_BLEND_SECONDS;
    private double gaitPhase;
    private double shootElapsed;
    private double shootRemaining;
    private double hitRemaining;
    private double landRemaining;
    private boolean shotPending;
    private boolean shotFired;

    public void requestShot() {
        if (state == State.DEATH || shotPending) return;
        shotPending = true;
        shotFired = false;
        shootElapsed = 0;
        shootRemaining =
                PhysicsConfig.PLATFORMER_ENEMY_SHOOT_ANIMATION_SECONDS;
    }

    public void hit() {
        if (state == State.DEATH) return;
        hitRemaining = PhysicsConfig.PLATFORMER_ENEMY_HIT_ANIMATION_SECONDS;
    }

    public void die() {
        shotPending = false;
        hitRemaining = 0;
        landRemaining = 0;
        transitionTo(State.DEATH);
        blendElapsed =
                PhysicsConfig.PLATFORMER_ENEMY_ANIMATION_BLEND_SECONDS;
    }

    public void update(double dt, double horizontalVelocity, double vy,
                       boolean grounded, boolean landed, Runnable fireShot) {
        if (state == State.DEATH) return;

        updateLocomotion(dt, horizontalVelocity, vy, grounded);
        if (landed) {
            landRemaining =
                    PhysicsConfig.PLATFORMER_ENEMY_LAND_ANIMATION_SECONDS;
        }
        hitRemaining = Math.max(0, hitRemaining - dt);
        landRemaining = Math.max(0, landRemaining - dt);
        updateShot(dt, fireShot);

        State nextState = hitRemaining > 0 ? State.HIT
                : shotPending ? State.SHOOT
                : landRemaining > 0 ? State.LAND
                : locomotionState;
        if (nextState != state) {
            boolean eventTransition = nextState == State.HIT
                    || nextState == State.SHOOT
                    || nextState == State.LAND;
            if (eventTransition
                    || stateElapsed
                            >= PhysicsConfig.PLATFORMER_ENEMY_ANIMATION_MIN_STATE_SECONDS) {
                transitionTo(nextState);
            } else {
                stateElapsed += dt;
            }
        } else {
            stateElapsed += dt;
        }

        blendElapsed = Math.min(
                PhysicsConfig.PLATFORMER_ENEMY_ANIMATION_BLEND_SECONDS,
                blendElapsed + dt);
        double strideDistance =
                PhysicsConfig.PLATFORMER_ENEMY_GAIT_CYCLE_DISTANCE;
        gaitPhase += Math.abs(horizontalVelocity) * dt
                * Math.PI * 2 / strideDistance;
    }

    private void updateLocomotion(double dt, double horizontalVelocity,
                                  double vy, boolean grounded) {
        State physicalState;
        if (!grounded) {
            physicalState = vy < 0 ? State.JUMP_RISE : State.FALL;
        } else if (Math.abs(horizontalVelocity)
                >= PhysicsConfig.PLATFORMER_ENEMY_RUN_ANIMATION_THRESHOLD) {
            physicalState = State.RUN;
        } else if (Math.abs(horizontalVelocity) > 2.0) {
            physicalState = State.WALK;
        } else {
            physicalState = State.IDLE;
        }

        if (physicalState != locomotionCandidate) {
            locomotionCandidate = physicalState;
            locomotionCandidateElapsed = 0;
        }
        locomotionCandidateElapsed += dt;
        if (locomotionCandidate != locomotionState
                && locomotionCandidateElapsed
                        >= PhysicsConfig.PLATFORMER_ENEMY_ANIMATION_MIN_STATE_SECONDS) {
            locomotionState = locomotionCandidate;
            locomotionCandidateElapsed = 0;
        }
    }

    private void updateShot(double dt, Runnable fireShot) {
        if (!shotPending) return;
        shootElapsed += dt;
        shootRemaining = Math.max(0,
                PhysicsConfig.PLATFORMER_ENEMY_SHOOT_ANIMATION_SECONDS
                        - shootElapsed);
        if (!shotFired && shootElapsed
                >= PhysicsConfig.PLATFORMER_ENEMY_SHOOT_FIRE_FRAME_SECONDS) {
            shotFired = true;
            fireShot.run();
        }
        if (shootRemaining == 0) shotPending = false;
    }

    private void transitionTo(State nextState) {
        if (nextState == state) return;
        fromState = state;
        state = nextState;
        stateElapsed = 0;
        blendElapsed = 0;
    }

    public State getState() { return state; }
    public State getFromState() { return fromState; }
    public State getLocomotionState() { return locomotionState; }
    public double getGaitPhase() { return gaitPhase; }
    public double getShootProgress() {
        if (!shotPending) return 0;
        return Math.min(1, shootElapsed
                / PhysicsConfig.PLATFORMER_ENEMY_SHOOT_ANIMATION_SECONDS);
    }
    public double getShootRecoil() {
        return Math.sin(Math.min(1, getShootProgress() * 2.5) * Math.PI)
                * PhysicsConfig.PLATFORMER_ENEMY_SHOOT_RECOIL_PIXELS;
    }
    public boolean isLandingEffectActive() { return landRemaining > 0; }
    public double getLandingProgress() {
        return 1 - landRemaining
                / PhysicsConfig.PLATFORMER_ENEMY_LAND_ANIMATION_SECONDS;
    }
    public double getHitFlashAlpha() {
        if (hitRemaining <= 0) return 0;
        double flashDuration =
                PhysicsConfig.PLATFORMER_ENEMY_HIT_ANIMATION_SECONDS * 0.65;
        double elapsed =
                PhysicsConfig.PLATFORMER_ENEMY_HIT_ANIMATION_SECONDS
                        - hitRemaining;
        double fade = Math.max(0, 1 - elapsed / flashDuration);
        return 0.72 * fade;
    }
    public boolean isShotPending() { return shotPending; }
    public double getBlend() {
        double duration =
                PhysicsConfig.PLATFORMER_ENEMY_ANIMATION_BLEND_SECONDS;
        double progress = duration == 0 ? 1
                : Math.min(1, blendElapsed / duration);
        return progress * progress * (3 - 2 * progress);
    }
}
