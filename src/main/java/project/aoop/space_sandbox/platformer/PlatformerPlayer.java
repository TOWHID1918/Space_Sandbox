package project.aoop.space_sandbox.platformer;

import project.aoop.space_sandbox.config.PhysicsConfig;

/**
 * Mutable platformer player state, including position, velocity, facing, and timers.
 */
public class PlatformerPlayer {

    private double x;
    private double y;
    private double vx;
    private double vy;
    private final double width = PhysicsConfig.PLATFORMER_PLAYER_WIDTH;
    private final double height = PhysicsConfig.PLATFORMER_PLAYER_HEIGHT;
    private final double crouchHeight = PhysicsConfig.PLATFORMER_CROUCH_HEIGHT;
    private int facing = 1;
    private boolean grounded;
    private double coyoteTimer;
    private double jumpBufferTimer;
    private double projectileCooldown;
    private boolean jumping;

    public PlatformerPlayer(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void updateTimers(double dt) {
        if (coyoteTimer > 0) coyoteTimer = Math.max(0, coyoteTimer - dt);
        if (jumpBufferTimer > 0) jumpBufferTimer = Math.max(0, jumpBufferTimer - dt);
        if (projectileCooldown > 0) projectileCooldown = Math.max(0, projectileCooldown - dt);
    }

    public void moveX(double amount) {
        x += amount;
    }

    public void moveY(double amount) {
        y += amount;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getVx() { return vx; }
    public double getVy() { return vy; }
    public double getWidth() { return width; }
    public double getHeight() { return crouching() ? crouchHeight : height; }
    public int getFacing() { return facing; }
    public boolean isGrounded() { return grounded; }
    public double getCoyoteTimer() { return coyoteTimer; }
    public double getJumpBufferTimer() { return jumpBufferTimer; }
    public double getProjectileCooldown() { return projectileCooldown; }
    public boolean isJumping() { return jumping; }

    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public void setVx(double vx) { this.vx = vx; }
    public void setVy(double vy) { this.vy = vy; }
    public void setFacing(int facing) { if (facing != 0) this.facing = facing; }
    public void setGrounded(boolean grounded) {
        this.grounded = grounded;
        if (grounded) coyoteTimer = PhysicsConfig.PLATFORMER_COYOTE_TIME;
    }
    public void setCoyoteTimer(double timer) { coyoteTimer = timer; }
    public void setJumpBufferTimer(double timer) { jumpBufferTimer = timer; }
    public void setProjectileCooldown(double timer) { projectileCooldown = timer; }
    public void setJumping(boolean jumping) { this.jumping = jumping; }

    private boolean crouching;

    public boolean isCrouching() { return crouching; }
    public void setCrouching(boolean crouching) {
        if (this.crouching == crouching) return;
        double feetY = y + getHeight();
        this.crouching = crouching;
        y = feetY - getHeight();
    }
    private boolean crouching() { return crouching; }

    public void reset(double x, double y) {
        this.x = x;
        this.y = y;
        vx = 0;
        vy = 0;
        facing = 1;
        grounded = false;
        coyoteTimer = 0;
        jumpBufferTimer = 0;
        projectileCooldown = 0;
        jumping = false;
        crouching = false;
    }
}
