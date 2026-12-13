package project.aoop.space_sandbox.engine;

import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.entity.Planet;
import project.aoop.space_sandbox.entity.Ship;
import project.aoop.space_sandbox.entity.SpaceReturnPoint;
import project.aoop.space_sandbox.input.InputHandler;
import project.aoop.space_sandbox.service.ShipService;
import project.aoop.space_sandbox.config.PhysicsConfig;
import project.aoop.space_sandbox.platformer.PlatformerCamera;
import project.aoop.space_sandbox.platformer.PlatformerPlayer;
import project.aoop.space_sandbox.platformer.PlatformerProjectile;
import project.aoop.space_sandbox.platformer.PlatformerTile;
import project.aoop.space_sandbox.platformer.Biome;
import project.aoop.space_sandbox.platformer.BiomeRegistry;
import project.aoop.space_sandbox.platformer.GeneratedLevel;
import project.aoop.space_sandbox.platformer.LevelGenerator;
import project.aoop.space_sandbox.platformer.LevelCompleted;
import project.aoop.space_sandbox.platformer.PlatformerDecoration;
import project.aoop.space_sandbox.render.PlatformerRenderCache;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Runs fixed-step platformer physics, input, rendering state, and portal completion.
 */
@Component
public class PlatformerState {

    private final GameStateManager stateManager;
    private final ShipService shipService;
    private final InputHandler input;
    private Planet planet;
    private SpaceReturnPoint returnPoint;
    private boolean escapeHeld;
    private final PlatformerPlayer player = new PlatformerPlayer(
            START_PLAYER_X, 0);
    private final PlatformerCamera camera = new PlatformerCamera(
            PhysicsConfig.PLATFORMER_VIEWPORT_WIDTH,
            PhysicsConfig.PLATFORMER_VIEWPORT_HEIGHT);
    private final List<PlatformerTile> tiles = new ArrayList<>();
    private final List<PlatformerProjectile> projectiles = new ArrayList<>();
    private final TakeoffTransitionState takeoffTransition;
    private double accumulator;
    private static final double START_PLAYER_X = PhysicsConfig.PLATFORMER_START_X;
    private static final double START_PLAYER_Y = PhysicsConfig.PLATFORMER_START_Y;
    private GeneratedLevel generatedLevel;
    private LevelCompleted completion;
    private final LevelGenerator levelGenerator;
    private final PlatformerRenderCache renderCache;
    private final LevelCompletedHandler levelCompletedHandler;

    public PlatformerState(GameStateManager stateManager,
                           ShipService shipService,
                           InputHandler input,
                           TakeoffTransitionState takeoffTransition,
                           LevelGenerator levelGenerator,
                           LevelCompletedHandler levelCompletedHandler,
                           PlatformerRenderCache renderCache) {
        this.stateManager = stateManager;
        this.shipService = shipService;
        this.input = input;
        this.takeoffTransition = takeoffTransition;
        this.levelGenerator = levelGenerator;
        this.levelCompletedHandler = levelCompletedHandler;
        this.renderCache = renderCache;
    }

    public void enter(Planet planet, SpaceReturnPoint returnPoint) {
        this.planet = planet;
        this.returnPoint = returnPoint;
        escapeHeld = false;
        accumulator = 0;
        Biome biome = BiomeRegistry.forPlanet(planet.getName());
        if (planet.getGate() == null || biome == null) {
            stateManager.enterSpace();
            return;
        }
        generatedLevel = levelGenerator.generate(biome);
        tiles.clear();
        tiles.addAll(generatedLevel.tiles());
        completion = new LevelCompleted(biome.name(), biome.levelSeed());
        player.reset(START_PLAYER_X, START_PLAYER_Y);
        projectiles.clear();
        stateManager.enterPlatformer();
    }

    public void update(double dt, double viewportWidth, double viewportHeight) {
        if (input.takeoffPressed()) startTakeoff();

        camera.setViewport(viewportWidth, viewportHeight);
        renderCache.prepare(this, viewportWidth, viewportHeight);
        accumulator = Math.min(accumulator + dt,
                PhysicsConfig.PLATFORMER_FIXED_STEP * 8);
        while (accumulator >= PhysicsConfig.PLATFORMER_FIXED_STEP) {
            updateFixed(PhysicsConfig.PLATFORMER_FIXED_STEP);
            accumulator -= PhysicsConfig.PLATFORMER_FIXED_STEP;
        }
    }

    private void updateFixed(double dt) {
        player.updateTimers(dt);

        if (input.jumpPressed()) {
            player.setJumpBufferTimer(PhysicsConfig.PLATFORMER_JUMP_BUFFER);
        }

        if (player.isGrounded()) {
            player.setCoyoteTimer(PhysicsConfig.PLATFORMER_COYOTE_TIME);
        }

        double direction = (input.platformerRight() ? 1 : 0)
                - (input.platformerLeft() ? 1 : 0);
        if (direction != 0) player.setFacing((int) Math.signum(direction));

        boolean crouchInput = input.crouchHeld() && player.isGrounded();
        if (crouchInput) {
            player.setCrouching(true);
        } else if (player.isCrouching() && hasHeadroom()) {
            player.setCrouching(false);
        }
        boolean crouching = player.isCrouching();
        double maxSpeed = crouching
                ? PhysicsConfig.PLATFORMER_CROUCH_MAX_SPEED
                : PhysicsConfig.PLATFORMER_MAX_SPEED;
        double control = player.isGrounded()
                ? 1.0
                : PhysicsConfig.PLATFORMER_AIR_CONTROL;

        double targetVx = direction * maxSpeed;
        double difference = targetVx - player.getVx();
        double acceleration = direction == 0
                ? PhysicsConfig.PLATFORMER_DECEL
                : PhysicsConfig.PLATFORMER_ACCEL * control;
        double step = acceleration * dt;
        if (Math.abs(difference) <= step) {
            player.setVx(targetVx);
        } else {
            player.setVx(player.getVx()
                    + Math.signum(difference) * step);
        }

        if (player.getJumpBufferTimer() > 0
                && player.getCoyoteTimer() > 0) {
            player.setVy(-PhysicsConfig.PLATFORMER_JUMP_SPEED);
            player.setGrounded(false);
            player.setCoyoteTimer(0);
            player.setJumpBufferTimer(0);
            player.setJumping(true);
        }

        if (input.jumpReleased() && player.isJumping()
                && player.getVy() < 0) {
            player.setVy(player.getVy()
                    * PhysicsConfig.PLATFORMER_CUT_JUMP_MULTIPLIER);
            player.setJumping(false);
        }

        double gravity = player.getVy() < 0
                ? PhysicsConfig.PLATFORMER_RISING_GRAVITY
                : PhysicsConfig.PLATFORMER_FALLING_GRAVITY;
        player.setVy(Math.max(
                -PhysicsConfig.PLATFORMER_JUMP_SPEED,
                Math.min(PhysicsConfig.PLATFORMER_MAX_FALL_SPEED,
                        player.getVy() + gravity * dt)));

        player.setGrounded(false);
        movePlayerAxisX(dt);
        movePlayerAxisY(dt);

        if (input.attackPressed()
                && player.getProjectileCooldown() <= 0) {
            double px = player.getFacing() > 0
                    ? player.getX() + player.getWidth() / 2
                            + PhysicsConfig.PLATFORMER_GUN_MUZZLE_OFFSET
                    : player.getX() + player.getWidth() / 2
                            - PhysicsConfig.PLATFORMER_GUN_MUZZLE_OFFSET;
            double py = player.getY() + player.getHeight() * 0.54;
            projectiles.add(new PlatformerProjectile(
                    px,
                    py,
                    player.getFacing() * PhysicsConfig.PLATFORMER_PROJECTILE_SPEED,
                    0));
            player.setProjectileCooldown(
                    PhysicsConfig.PLATFORMER_PROJECTILE_COOLDOWN);
        }

        Iterator<PlatformerProjectile> it = projectiles.iterator();
        while (it.hasNext()) {
            PlatformerProjectile projectile = it.next();
            projectile.update(dt,
                    camera.getX(),
                    camera.getX() + camera.getViewportWidth());
            if (projectile.isExpired()) it.remove();
        }

        camera.follow(player, getLevelWidth(), dt);
        if (overlapsPortal()) completeLevel();
    }

    private void movePlayerAxisX(double dt) {
        player.moveX(player.getVx() * dt);
        for (PlatformerTile tile : tiles) {
            if (!overlaps(player, tile)) continue;
            if (player.getVx() > 0) {
                player.setX(tile.x() - player.getWidth());
            } else if (player.getVx() < 0) {
                player.setX(tile.x() + tile.width());
            }
            player.setVx(0);
        }
        player.setX(Math.max(0, Math.min(
                getLevelWidth() - player.getWidth(), player.getX())));
    }

    private void movePlayerAxisY(double dt) {
        player.moveY(player.getVy() * dt);
        for (PlatformerTile tile : tiles) {
            if (!overlaps(player, tile)) continue;
            if (player.getVy() > 0) {
                player.setY(tile.y() - player.getHeight());
                player.setVy(0);
                player.setGrounded(true);
                player.setJumping(false);
            } else if (player.getVy() < 0) {
                player.setY(tile.y() + tile.height());
                player.setVy(0);
                player.setJumping(false);
            }
        }
        if (player.getY() > getLevelHeight()
                + PhysicsConfig.PLATFORMER_PIT_RESET_MARGIN) {
            player.reset(START_PLAYER_X, START_PLAYER_Y);
        }
    }

    private boolean overlaps(PlatformerPlayer player, PlatformerTile tile) {
        return player.getX() < tile.x() + tile.width()
                && player.getX() + player.getWidth() > tile.x()
                && player.getY() < tile.y() + tile.height()
                && player.getY() + player.getHeight() > tile.y();
    }

    private boolean hasHeadroom() {
        double standingHeight = PhysicsConfig.PLATFORMER_PLAYER_HEIGHT;
        double standingTop = player.getY()
                - (standingHeight - player.getHeight());
        for (PlatformerTile tile : tiles) {
            boolean overlapsHead = player.getX() < tile.x() + tile.width()
                    && player.getX() + player.getWidth() > tile.x()
                    && standingTop < tile.y() + tile.height()
                    && standingTop + standingHeight > tile.y();
            if (overlapsHead) return false;
        }
        return true;
    }

    private boolean overlapsPortal() {
        var portal = generatedLevel.exitPortal();
        return portal.contains(
                player.getX(), player.getY(),
                player.getWidth(), player.getHeight());
    }

    private void completeLevel() {
        if (completion == null || returnPoint == null) return;
        levelCompletedHandler.handle(completion, returnPoint);
        input.clearAllKeyState();
    }

    private void startTakeoff() {
        if (returnPoint == null) return;
        LevelCompleted event = completion == null
                ? new LevelCompleted(getPlanetName(), 0)
                : completion;
        levelCompletedHandler.handle(event, returnPoint);
        input.clearAllKeyState();
    }

    public void returnToSpace() {
        Ship ship = shipService.getShip();
        if (returnPoint != null) returnPoint.restore(ship);
        stateManager.enterSpace();
        planet = null;
    }

    public String getPlanetName() {
        return planet == null ? "" : planet.getName();
    }

    public PlatformerPlayer getPlayer() { return player; }
    public PlatformerCamera getCamera() { return camera; }
    public List<PlatformerProjectile> getProjectiles() {
        return List.copyOf(projectiles);
    }
    public double getLevelWidth() {
        return generatedLevel == null ? PhysicsConfig.LEVEL_LENGTH
                : generatedLevel.width();
    }
    public double getLevelHeight() {
        return generatedLevel == null
                ? PhysicsConfig.PLATFORMER_LEVEL_HEIGHT
                : generatedLevel.height();
    }
    public double getPortalX() {
        return generatedLevel == null ? 0 : generatedLevel.exitPortal().x();
    }
    public double getPortalY() {
        return generatedLevel == null ? 0 : generatedLevel.exitPortal().y();
    }
    public double getPortalWidth() {
        return generatedLevel == null ? 52 : generatedLevel.exitPortal().width();
    }
    public double getPortalHeight() {
        return generatedLevel == null ? 104 : generatedLevel.exitPortal().height();
    }
    public List<PlatformerTile> getTiles() {
        return List.copyOf(tiles);
    }
    public List<PlatformerDecoration> getDecorations() {
        return generatedLevel == null
                ? List.of()
                : generatedLevel.decorations();
    }
    public Biome getBiome() {
        return planet == null
                ? BiomeRegistry.forPlanet("Earth")
                : BiomeRegistry.forPlanet(planet.getName());
    }
}
