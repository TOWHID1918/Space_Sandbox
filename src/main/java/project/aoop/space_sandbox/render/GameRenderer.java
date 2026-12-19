package project.aoop.space_sandbox.render;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.camera.GameCamera;
import project.aoop.space_sandbox.entity.Planet;
import project.aoop.space_sandbox.entity.Ship;
import project.aoop.space_sandbox.entity.Star;
import project.aoop.space_sandbox.input.InputHandler;
import project.aoop.space_sandbox.engine.PlatformerState;
import project.aoop.space_sandbox.platformer.PlatformerPlayer;
import project.aoop.space_sandbox.platformer.PlatformerCamera;
import project.aoop.space_sandbox.platformer.PlatformerProjectile;
import project.aoop.space_sandbox.platformer.PlatformerTile;
import project.aoop.space_sandbox.platformer.Biome;
import project.aoop.space_sandbox.service.CombatService;
import project.aoop.space_sandbox.service.EnemyService;
import project.aoop.space_sandbox.service.LevelService;
import project.aoop.space_sandbox.service.NavigationService;
import project.aoop.space_sandbox.config.AnimationConfig;
import project.aoop.space_sandbox.config.PhysicsConfig;
import project.aoop.space_sandbox.platformer.BiomeRegistry;
import project.aoop.space_sandbox.platformer.PlatformerEnemy;
import project.aoop.space_sandbox.platformer.PlatformerEnemyAnimation;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class GameRenderer {

    private Canvas          canvas;
    private GraphicsContext gc;

    private final GameCamera               camera;
    private final StarfieldRenderer        starfieldRenderer;
    private final ShipRenderer             shipRenderer;
    private final PlanetRenderer           planetRenderer;
    private final MinimapRenderer          minimapRenderer;
    private final HUDRenderer              hudRenderer;
    private final SolarSystemMap           solarSystemMap;
    private final ProceduralPlanetRenderer proceduralRenderer;
    private final BulletRenderer           bulletRenderer;
    private final EnemyRenderer            enemyRenderer;
    private final NavigationService        navigationService;
    private final LevelService             levelService;
    private final CombatService            combatService;
    private final EnemyService            enemyService;
    private final Star                     star;
    private final List<Planet>             planets;
    private final AsteroidRenderer         asteroidRenderer;
    private final AsteroidWarningRenderer  asteroidWarningRenderer;
    private final RemoteShipRenderer       remoteShipRenderer;
    private final CoopHudRenderer          coopHudRenderer;
    private final TempMenu                 tempMenu;
    private final BoostHudRenderer         boostHudRenderer;
    private final AmmoHudRenderer ammoHudRenderer;
    private final PlatformerRenderCache platformerRenderCache;
    private final InputHandler inputHandler;
    private boolean earthWasActive;
    private boolean marsWasActive;
    private boolean venusWasActive;
    private boolean uranusWasActive;
    private boolean mercuryWasActive;
    private record PlatformerActor(PlatformerEnemy enemy, double feetY,
                                   double screenX, double y) {
        private boolean isPlayer() { return enemy == null; }
    }

    private record EnemyPose(double legSwing, double armSwing, double bob,
                             double lean, double recoil) {
        private EnemyPose blendWith(EnemyPose next, double amount) {
            return new EnemyPose(
                    legSwing + (next.legSwing - legSwing) * amount,
                    armSwing + (next.armSwing - armSwing) * amount,
                    bob + (next.bob - bob) * amount,
                    lean + (next.lean - lean) * amount,
                    recoil + (next.recoil - recoil) * amount);
        }
    }

    public GameRenderer(GameCamera camera, StarfieldRenderer starfieldRenderer,
                        ShipRenderer shipRenderer, PlanetRenderer planetRenderer,
                        MinimapRenderer minimapRenderer, HUDRenderer hudRenderer,
                        SolarSystemMap solarSystemMap,
                        ProceduralPlanetRenderer proceduralRenderer,
                        BulletRenderer bulletRenderer,
                        EnemyRenderer enemyRenderer,
                        NavigationService navigationService,
                        LevelService levelService,
                        CombatService combatService,
                        EnemyService enemyService,
                        AsteroidRenderer asteroidRenderer,
                        AsteroidWarningRenderer asteroidWarningRenderer,
                        RemoteShipRenderer remoteShipRenderer,
                        CoopHudRenderer coopHudRenderer,
                        TempMenu tempMenu,
                        BoostHudRenderer boostHudRenderer,
                        AmmoHudRenderer ammoHudRenderer,
                        PlatformerRenderCache platformerRenderCache,
                        InputHandler inputHandler,
                        Star star, List<Planet> planets) {
        this.camera                  = camera;
        this.starfieldRenderer       = starfieldRenderer;
        this.shipRenderer            = shipRenderer;
        this.planetRenderer          = planetRenderer;
        this.minimapRenderer         = minimapRenderer;
        this.hudRenderer             = hudRenderer;
        this.solarSystemMap          = solarSystemMap;
        this.proceduralRenderer      = proceduralRenderer;
        this.bulletRenderer          = bulletRenderer;
        this.enemyRenderer           = enemyRenderer;
        this.navigationService       = navigationService;
        this.levelService            = levelService;
        this.combatService           = combatService;
        this.enemyService            = enemyService;
        this.star                    = star;
        this.asteroidRenderer        = asteroidRenderer;
        this.asteroidWarningRenderer = asteroidWarningRenderer;
        this.remoteShipRenderer      = remoteShipRenderer;
        this.coopHudRenderer         = coopHudRenderer;
        this.tempMenu                = tempMenu;
        this.boostHudRenderer        = boostHudRenderer;
        this.ammoHudRenderer         = ammoHudRenderer;
        this.platformerRenderCache   = platformerRenderCache;
        this.inputHandler            = inputHandler;
        this.planets                 = planets;
    }

    public void setCanvas(Canvas canvas) {
        this.canvas = canvas;
        this.gc     = canvas.getGraphicsContext2D();
    }

    // ── Restart ──────────────────────────────────────────────────────────

    private void doRestart() {
        asteroidWarningRenderer.resetAnimation();
        solarSystemMap.close();
        navigationService.clearTarget();
    }

    // Called by JavaFXLauncher on mouse release
    // Handles restart button, map and minimap — shooting is handled by InputHandler
    public void handleClick(double x, double y) {
        if (canvas == null) return;

        // Restart the game when the destroyed-state button is clicked.
        if (asteroidWarningRenderer.isRestartButtonHit(x, y)) {
            doRestart();
            return;
        }

        double w = canvas.getWidth(), h = canvas.getHeight();

        if (solarSystemMap.isOpen()) {
            solarSystemMap.handleClick(x, y, w, h, planets, navigationService);
        } else if (minimapRenderer.isClickOnMinimap(x, y, w, h)) {
            solarSystemMap.open();
        }
    }
    public void render(Ship ship, boolean thrusting) {
        if (gc == null) return;
        double w = canvas.getWidth(), h = canvas.getHeight();

        // World layers — back to front
        starfieldRenderer.render(gc, camera, w, h);
        planetRenderer.drawOrbitRings(gc, planets);
        // Draw ALL gravity zones — color tells the player exactly what each planet is
        for (Planet planet : planets) {
            drawPlanetGravityZone(gc, planet, ship);
        }
        drawSunGravityZone(gc, ship);
        proceduralRenderer.drawSun(gc, star);
        // Kuiper belt
        proceduralRenderer.drawKuiperBelt(gc, star, planets, System.nanoTime() / 1e9);
        planets.forEach(p -> proceduralRenderer.drawPlanet(gc, p));
        drawPlanetGates();
        asteroidRenderer.render(gc);
        bulletRenderer.render(gc, combatService.getBullets()); // bullets behind ship
        enemyRenderer.render(gc, ship);
        shipRenderer.render(gc, camera, ship, thrusting);
        remoteShipRenderer.render(gc);

        // HUD — always on top
        minimapRenderer.render(gc, w, h, ship, star, planets);
        hudRenderer.render(gc, ship, planets);
        hudRenderer.drawLockWarnings(gc, ship, planets);
        solarSystemMap.render(gc, w, h, ship, star, planets, navigationService);
        asteroidWarningRenderer.render(gc, ship);
        coopHudRenderer.render(gc, w, h);
        boostHudRenderer.render(gc, w, h);
        ammoHudRenderer.render(gc, w, h);
        Planet nearbyGate = getNearbyPlanetGate(ship);
        if (nearbyGate != null) drawGateLandingHint(nearbyGate);
        drawCrosshair();
    }

    private void drawCrosshair() {
        if (!inputHandler.hasMouse() || solarSystemMap.isOpen()) return;
        double x = inputHandler.getMouseX();
        double y = inputHandler.getMouseY();
        gc.save();
        gc.setStroke(Color.color(0.35, 1.0, 0.83, 0.9));
        gc.setFill(Color.color(0.35, 1.0, 0.83, 0.9));
        gc.setLineWidth(1.4);
        gc.strokeOval(x - 7, y - 7, 14, 14);
        gc.strokeLine(x - 12, y, x - 4, y);
        gc.strokeLine(x + 4, y, x + 12, y);
        gc.strokeLine(x, y - 12, x, y - 4);
        gc.strokeLine(x, y + 4, x, y + 12);
        gc.fillOval(x - 1.5, y - 1.5, 3, 3);
        gc.restore();
    }

    public void renderMenu() {
        if (gc == null) return;
        double w = canvas.getWidth(), h = canvas.getHeight();
        starfieldRenderer.render(gc, camera, w, h);
        tempMenu.render(gc, w, h);
    }

    public void renderPaused(Ship ship, boolean thrusting, double w, double h) {
        if (gc == null) return;
        render(ship, thrusting);
        tempMenu.render(gc, w, h);
    }

    public void renderPauseOverlay(double w, double h) {
        if (gc == null) return;
        tempMenu.render(gc, w, h);
    }

    public void drawPlanetGates() {
        if (gc == null || enemyService.hasLivingEnemies()) return;
        double time = System.nanoTime() / 1e9;
        for (Planet planet : planets) {
            if (planet.getGate() == null) continue;
            double sx = camera.toScreenX(planet.getGate().getCenterX());
            double sy = camera.toScreenY(planet.getGate().getCenterY());
            double radius = Math.max(2,
                    planet.getGate().getCollisionRadius() * camera.getZoom());
            if (sx + radius < 0 || sx - radius > canvas.getWidth()
                    || sy + radius < 0 || sy - radius > canvas.getHeight()) continue;

            double pulse = pulse(time, planet);
            gc.save();
            gc.setLineWidth(1);
            gc.setStroke(Color.color(0.3, 1.0, 0.8,
                    0.35 + pulse * 0.25));
            gc.strokeOval(sx - radius, sy - radius,
                    radius * 2, radius * 2);
            gc.restore();
        }
    }

    public Planet getNearbyPlanetGate(Ship ship) {
        if (enemyService.hasLivingEnemies() || solarSystemMap.isOpen()) return null;
        for (Planet planet : planets) {
            if (planet.getGate() != null
                    && planet.getGate().isWithinInteractionRange(
                    ship.getX(), ship.getY())) {
                return planet;
            }
        }
        return null;
    }

    private void drawGateLandingHint(Planet planet) {
        String text = "press F to land";
        double width = 126;
        double height = 28;
        double gateX = camera.toScreenX(planet.getGate().getCenterX());
        double gateY = camera.toScreenY(planet.getGate().getCenterY());
        double x = gateX - width / 2;
        double y = gateY - height - 12;
        if (x + width > canvas.getWidth()) x = gateX - width / 2;
        if (x < 0) x = 8;
        if (y < 0) y = gateY + 12;
        if (y + height > canvas.getHeight()) y = canvas.getHeight() - height - 8;
        gc.save();
        gc.setFill(Color.color(0.02, 0.04, 0.10, 0.94));
        gc.fillRoundRect(x, y, width, height, 8, 8);
        gc.setStroke(Color.color(0.3, 1.0, 0.8, 0.8));
        gc.setLineWidth(1);
        gc.strokeRoundRect(x, y, width, height, 8, 8);
        gc.setFill(Color.web("#4dffc8"));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 13));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, x + width / 2, y + 18);
        gc.restore();
    }

    private double pulse(double time, Planet planet) {
        return 0.5 + 0.5 * Math.sin(time * 3 + planet.getOrbitalAngle());
    }

    public void renderLandingAnimation(Ship ship, Planet planet, double progress,
                                       double w, double h) {
        if (gc == null) return;
        // the next landing starts a new day
        earthWasActive = false;
        marsWasActive = false;
        venusWasActive = false;
        uranusWasActive = false;
        mercuryWasActive = false;
        renderBiomeSkyAndGround(planet.getName(), w, h);

        double groundY = h * AnimationConfig.GROUND_LINE_FRACTION;
        double startY = -AnimationConfig.SHIP_HEIGHT;
        double endY = groundY - AnimationConfig.SHIP_HEIGHT * 0.82;
        double eased = 1 - Math.pow(1 - Math.min(1, progress), 3);
        double y = startY + (endY - startY) * eased;
        if (progress > 0.82) {
            y += Math.sin(progress * Math.PI * 5)
                    * (1 - progress) * 5.0;
        }

        boolean engineOn = progress < AnimationConfig.LANDING_DUST_START
                + 0.12;
        shipRenderer.renderAtScreen(gc, ship, w / 2,
                y + AnimationConfig.SHIP_HEIGHT * 0.28,
                -Math.PI / 2,
                AnimationConfig.SHIP_WIDTH / 22.0, engineOn);

        if (progress >= AnimationConfig.LANDING_DUST_START) {
            double dustProgress = (progress - AnimationConfig.LANDING_DUST_START)
                    / (AnimationConfig.LANDING_DUST_END
                    - AnimationConfig.LANDING_DUST_START);
            drawDustPuff(w / 2, groundY,
                    Math.clamp(dustProgress, 0, 1));
        }

        drawTransitionLabel("DESCENDING TO " + planet.getName().toUpperCase(),
                w / 2, h * 0.10, 0.9);
        drawTransitionFade(progress, w, h);
    }

    public void renderPlatformer(PlatformerState state, double w, double h) {
        renderPlatformer(state, w, h, 0);
    }

    public void renderPlatformer(
            PlatformerState state, double w, double h, double dt) {
        if (gc == null) return;
        String planetName = state.getPlanetName();
        Biome biome = state.getBiome();
        boolean earth = "Earth".equals(biome.name());
        boolean mars = "Mars".equals(biome.name());
        boolean venus = "Venus".equals(biome.name());
        boolean uranus = "Uranus".equals(biome.name());
        boolean mercury = "Mercury".equals(biome.name());

        gc.save();
        var camera2d = state.getCamera();
        double interpolationAlpha = state.getInterpolationAlpha();
        platformerRenderCache.prepare(state, w, h);

        if (earth) {
            if (!earthWasActive) TerrainPainter.resetCycle();
            double groundY = earthGroundScreenY(state, camera2d.getX(), w);
            TerrainPainter.paintEarthBackground(
                    gc, camera2d.getX(), w, h, groundY);
        } else if (mars) {
            if (!marsWasActive) TerrainPainter.resetCycle();
            double groundY = earthGroundScreenY(state, camera2d.getX(), w);
            TerrainPainter.paintMarsBackground(
                    gc, camera2d.getX(), w, h, groundY);
        } else if (venus) {
            if (!venusWasActive) TerrainPainter.resetCycle();
            double groundY = earthGroundScreenY(state, camera2d.getX(), w);
            TerrainPainter.paintVenusBackground(
                    gc, camera2d.getX(), w, h, groundY);
        } else if (mercury) {
            if (!mercuryWasActive) TerrainPainter.resetCycle();
            double groundY = earthGroundScreenY(state, camera2d.getX(), w);
            TerrainPainter.paintMercuryBackground(
                    gc, camera2d.getX(), w, h, groundY);
        } else if (uranus) {
            if (!uranusWasActive) TerrainPainter.resetCycle();
            double groundY = earthGroundScreenY(state, camera2d.getX(), w);
            TerrainPainter.paintUranusBackground(
                    gc, camera2d.getX(), w, h, groundY);
        } else {
            platformerRenderCache.drawBackground(
                    gc, biome.name(), camera2d.getX(), w, h);
        }
        earthWasActive = earth;
        marsWasActive = mars;
        venusWasActive = venus;
        uranusWasActive = uranus;
        mercuryWasActive = mercury;
        platformerRenderCache.drawTerrain(
                gc, camera2d.getX(), w, h);

        PlatformerPlayer player = state.getPlayer();
        double px = camera2d.toScreenX(player.getX());
        double py = player.getY();

        for (PlatformerProjectile projectile : state.getProjectiles()) {
            double sx = camera2d.toScreenX(projectile.getX());
            gc.setStroke(Color.web("#fff1a8"));
            gc.setLineWidth(4);
            gc.strokeLine(sx - 10 * player.getFacing(),
                    projectile.getY(),
                    sx + 10 * player.getFacing(),
                    projectile.getY());
            gc.setFill(Color.web("#ffd166"));
            gc.fillOval(sx - projectile.getRadius(),
                    projectile.getY() - projectile.getRadius(),
                    projectile.getRadius() * 2,
                    projectile.getRadius() * 2);
        }

        for (var laser : state.getLasers()) {
            double sx = camera2d.toScreenX(laser.getX());
            double sy = laser.getY();
            double vx = laser.getVx();
            double vy = laser.getVy();
            double length = Math.hypot(vx, vy);
            double tailX = length > 0 ? sx - vx / length * 18 : sx - 18;
            double tailY = length > 0 ? sy - vy / length * 18 : sy;

            gc.setStroke(Color.web("#ff4d78", 0.35));
            gc.setLineWidth(8);
            gc.strokeLine(tailX, tailY, sx, sy);
            gc.setStroke(Color.web("#ffb3c2"));
            gc.setLineWidth(3);
            gc.strokeLine(tailX, tailY, sx, sy);
            gc.setFill(Color.WHITE);
            gc.fillOval(sx - 2, sy - 2, 4, 4);
        }

        List<PlatformerActor> actors = new ArrayList<>();
        actors.add(new PlatformerActor(
                null, py + player.getHeight(), px, py));
        for (var enemy : state.getNearbyEnemies()) {
            double enemyX = enemy.getInterpolatedX(interpolationAlpha);
            double enemyY = enemy.getInterpolatedY(interpolationAlpha);
            boolean visible = enemyX + enemy.getWidth() >= camera2d.getX()
                    && enemyX <= camera2d.getX() + w
                    && enemyY + enemy.getHeight() >= camera2d.getY()
                    && enemyY <= camera2d.getY() + h;
            if (!visible) continue;
            actors.add(new PlatformerActor(
                    enemy, enemyY + enemy.getHeight(),
                    camera2d.toScreenX(enemyX), enemyY));
        }
        actors.sort(Comparator.comparingDouble(PlatformerActor::feetY)
                .thenComparingInt(actor -> actor.isPlayer() ? 1 : 0));

        for (PlatformerActor actor : actors) {
            double ey = actor.y();
            double ex = actor.screenX();
            if (actor.isPlayer()) {
                if (!player.isInvincible() || player.isFlashVisible()) {
                    drawHumanPlatformerPlayer(gc, px, py,
                            player.getWidth(), player.getHeight(),
                            player.getFacing(), player.isCrouching());
                }
                continue;
            }

            PlatformerEnemy enemy = actor.enemy();
            if (enemy.getState()
                    == project.aoop.space_sandbox.platformer.PlatformerEnemy.State.DEAD) {
                double progress = enemy.getDeathProgress();
                gc.save();
                gc.setGlobalAlpha(1 - progress);
                drawPlatformerEnemy(gc, enemy, ex, ey);
                gc.setStroke(Color.web("#ffb45a"));
                gc.setLineWidth(3);
                gc.strokeOval(ex - 10 * progress,
                        ey - 10 * progress,
                        enemy.getWidth() + 20 * progress,
                        enemy.getHeight() + 20 * progress);
                gc.restore();
                continue;
            }

            drawEnemyLandingEffect(
                    gc, enemy, ex + enemy.getWidth() / 2,
                    ey + enemy.getHeight());
            drawPlatformerEnemy(gc, enemy, ex, ey);

            double barWidth = enemy.getWidth();
            double healthFraction = (double) enemy.getHealth()
                    / enemy.getMaxHealth();
            gc.setFill(Color.color(0, 0, 0, 0.75));
            gc.fillRect(ex, ey - 9, barWidth, 5);
            gc.setFill(healthFraction > 0.5
                    ? Color.web("#43d17a")
                    : healthFraction > 0.25
                            ? Color.web("#f0c84b")
                            : Color.web("#e84b4b"));
            gc.fillRect(ex, ey - 9, barWidth * healthFraction, 5);
            if (PhysicsConfig.DEBUG_DRAW) {
                drawEnemyMovementGizmos(gc, camera2d, enemy);
            }
        }

        double portalX = camera2d.toScreenX(state.getPortalX());
        gc.setStroke(Color.web("#4dffc8"));
        gc.setLineWidth(5);
        gc.strokeOval(portalX, state.getPortalY(),
                state.getPortalWidth(), state.getPortalHeight());
        gc.setLineWidth(1);
        gc.setStroke(Color.color(0.3, 1.0, 0.8, 0.35));
        gc.strokeOval(portalX - 8, state.getPortalY() - 8,
                state.getPortalWidth() + 16,
                state.getPortalHeight() + 16);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.color(1, 1, 1, 0.95));
        if (earth) {
            drawEarthBanner(w);
        } else if (mars) {
            drawMarsBanner(w);
        } else if (venus) {
            drawBanner(w, "VENUS \u2014 ACID CLOUD REFINERIES");
        } else if (mercury) {
            drawBanner(w, "MERCURY \u2014 SOLAR-SIPHON CRUST");
        } else if (uranus) {
            drawBanner(w, "URANUS \u2014 FLOATING CRYO-HAZE LISTENING POSTS");
        } else {
            gc.setFont(Font.font("Courier New", FontWeight.BOLD, 24));
            gc.fillText(planetName + " Surface", w / 2, 38);
        }

        gc.setFont(Font.font("Courier New", 14));
        gc.setFill(Color.color(1, 1, 1, 0.95));
        gc.fillText("A/D Move  W Jump  S Crouch  P Attack  H Test Damage  J Test Laser  I Takeoff",
                w / 2, earth || mars || venus || uranus || mercury ? 86 : 62);
        gc.setFill(Color.color(1, 1, 1, 0.65));
        gc.fillText("ESC - Pause", w / 2, h - 28);
        drawPlatformerHealthBar(gc, player);
        gc.restore();
    }

    private void drawPlatformerEnemy(
            GraphicsContext gc,
            PlatformerEnemy enemy,
            double x,
            double y) {
        PlatformerEnemyAnimation animation = enemy.getAnimation();
        EnemyPose pose = poseFor(enemy, animation.getFromState())
                .blendWith(poseFor(enemy, animation.getState()),
                        animation.getBlend());

        gc.save();
        gc.translate(x + enemy.getWidth() / 2,
                y + enemy.getHeight());
        gc.scale(enemy.getSpriteFacing(), 1);
        gc.translate(pose.lean(), 0);
        gc.setLineCap(StrokeLineCap.ROUND);

        double feetOffset = -enemy.getHeight();
        double bodyOffset = feetOffset + pose.bob();
        double legSwing = pose.legSwing();
        double armSwing = pose.armSwing();
        gc.setStroke(Color.web("#382331"));
        gc.setLineWidth(4.5);
        gc.strokeLine(-5, feetOffset + 34,
                -5 - legSwing * 0.45, feetOffset + 40);
        gc.strokeLine(-5 - legSwing * 0.45, feetOffset + 40,
                -5 - legSwing, feetOffset + 44);
        gc.strokeLine(5, feetOffset + 34,
                5 + legSwing * 0.45, feetOffset + 40);
        gc.strokeLine(5 + legSwing * 0.45, feetOffset + 40,
                5 + legSwing, feetOffset + 44);

        gc.setStroke(Color.web("#c79c82"));
        gc.setLineWidth(3.2);
        gc.strokeLine(-8, bodyOffset + 22,
                -11, bodyOffset + 25 + armSwing);
        gc.strokeLine(-11, bodyOffset + 25 + armSwing,
                -12, bodyOffset + 29 + armSwing);
        gc.strokeLine(8, bodyOffset + 22,
                10, bodyOffset + 24 - armSwing);
        gc.strokeLine(10, bodyOffset + 24 - armSwing,
                5, bodyOffset + 24 - armSwing);

        gc.setFill(Color.web("#4a2638"));
        gc.fillOval(-8, bodyOffset + 2, 16, 16);
        gc.setFill(Color.web("#c79c82"));
        gc.fillOval(-6, bodyOffset + 4, 12, 12);
        Color torsoColor = animation.getState()
                == PlatformerEnemyAnimation.State.HIT
                ? Color.web("#c94b55") : Color.web("#6f304a");
        gc.setFill(torsoColor);
        gc.fillRoundRect(-10, bodyOffset + 17, 20, 19, 5, 5);
        gc.setFill(Color.web("#ff4d78"));
        gc.fillRect(-9, bodyOffset + 20, 18, 3);
        gc.setFill(Color.web("#251a28"));
        gc.fillRoundRect(-9 - legSwing, feetOffset + 42, 8, 4, 3, 3);
        gc.fillRoundRect(1 + legSwing, feetOffset + 42, 8, 4, 3, 3);
        gc.setFill(Color.web("#302333"));
        gc.fillRoundRect(5, bodyOffset + 22 - pose.recoil(),
                9, 4, 2, 2);
        gc.setFill(Color.web("#ffcf85"));
        gc.fillOval(12, bodyOffset + 23 - pose.recoil(), 2, 2);
        double flashAlpha = animation.getHitFlashAlpha();
        if (flashAlpha > 0) {
            gc.save();
            gc.setGlobalAlpha(flashAlpha);
            gc.setFill(Color.WHITE);
            gc.fillOval(-6, bodyOffset + 4, 12, 12);
            gc.fillRoundRect(-10, bodyOffset + 17, 20, 19, 5, 5);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(4.5);
            gc.strokeLine(-5, feetOffset + 34,
                    -5 - legSwing * 0.45, feetOffset + 40);
            gc.strokeLine(5, feetOffset + 34,
                    5 + legSwing * 0.45, feetOffset + 40);
            gc.restore();
        }
        gc.restore();
    }

    private void drawEnemyLandingEffect(
            GraphicsContext gc, PlatformerEnemy enemy,
            double centerX, double feetY) {
        PlatformerEnemyAnimation animation = enemy.getAnimation();
        if (!animation.isLandingEffectActive()) return;

        double progress = Math.max(0,
                Math.min(1, animation.getLandingProgress()));
        double alpha = 0.42 * (1 - progress);
        double spread = 4 + progress * 10;
        double lift = progress * 3;
        gc.setFill(Color.color(0.78, 0.84, 0.87, alpha));
        gc.fillOval(centerX - spread - 5, feetY - 3 - lift, 10, 4);
        gc.fillOval(centerX + spread - 5, feetY - 3 - lift, 10, 4);
        gc.fillOval(centerX - 2, feetY - 2 - lift, 4, 3);
    }

    private EnemyPose poseFor(
            PlatformerEnemy enemy, PlatformerEnemyAnimation.State state) {
        double phase = enemy.getAnimation().getGaitPhase();
        double speedAmount = Math.min(1,
                Math.abs(enemy.getHorizontalVelocity())
                        / PhysicsConfig.PLATFORMER_ENEMY_RUN_SPEED);
        double legSwing = 0;
        double armSwing = 0;
        double bob = 0;
        double lean = 0;
        double recoil = 0;
        switch (state) {
            case WALK -> {
                legSwing = Math.sin(phase) * 4.5 * speedAmount;
                armSwing = Math.sin(phase + Math.PI) * 2.5 * speedAmount;
                bob = Math.abs(Math.cos(phase)) * speedAmount;
            }
            case RUN -> {
                legSwing = Math.sin(phase) * 6.5 * speedAmount;
                armSwing = Math.sin(phase + Math.PI) * 3.5 * speedAmount;
                bob = Math.abs(Math.cos(phase)) * 1.6 * speedAmount;
                lean = 1.2;
            }
            case JUMP_RISE -> {
                legSwing = -2;
                armSwing = -2;
                bob = -1;
            }
            case FALL -> {
                legSwing = 2.5;
                armSwing = 2;
            }
            case LAND -> {
                legSwing = 2;
                armSwing = 1.5;
                bob = 1;
            }
            case SHOOT -> {
                PlatformerEnemyAnimation.State locomotion =
                        enemy.getAnimation().getLocomotionState();
                if (locomotion == PlatformerEnemyAnimation.State.WALK
                        || locomotion == PlatformerEnemyAnimation.State.RUN) {
                    legSwing = Math.sin(phase)
                            * (locomotion == PlatformerEnemyAnimation.State.RUN
                                    ? 6.5 : 4.5) * speedAmount;
                }
                recoil = enemy.getAnimation().getShootRecoil();
            }
            case HIT -> lean = -1.5;
            case DEATH -> lean = -3;
            case IDLE -> { }
        }
        return new EnemyPose(legSwing, armSwing, bob, lean, recoil);
    }

    private void drawEnemyMovementGizmos(
            GraphicsContext gc, PlatformerCamera camera2d,
            PlatformerEnemy enemy) {
        double feetY = enemy.getY() + enemy.getHeight();
        double groundX = camera2d.toScreenX(
                enemy.getDebugGroundProbeX());
        gc.setLineWidth(2);
        gc.setStroke(enemy.isDebugGroundCheckHit()
                ? Color.LIMEGREEN : Color.RED);
        gc.strokeLine(groundX, feetY, groundX,
                feetY + PhysicsConfig.PLATFORMER_ENEMY_GROUND_CHECK_DEPTH);

        gc.setStroke(enemy.isDebugWallCheckHit()
                ? Color.ORANGERED : Color.DEEPSKYBLUE);
        gc.strokeLine(
                camera2d.toScreenX(enemy.getDebugWallStartX()),
                enemy.getDebugWallY(),
                camera2d.toScreenX(enemy.getDebugWallEndX()),
                enemy.getDebugWallY());

        Color gapColor = enemy.isDebugGapLandingFound()
                ? Color.LIMEGREEN
                : enemy.isDebugGapDetected() ? Color.ORANGERED
                        : Color.DEEPSKYBLUE;
        gc.setStroke(gapColor);
        gc.strokeLine(
                camera2d.toScreenX(enemy.getDebugGapStartX()),
                enemy.getDebugGapY() + 2,
                camera2d.toScreenX(enemy.getDebugGapEndX()),
                enemy.getDebugGapY() + 2);
        gc.setFill(gapColor);
        gc.fillOval(camera2d.toScreenX(enemy.getDebugGapEndX()) - 3,
                enemy.getDebugGapY() - 1, 6, 6);
    }

    private void drawPlatformerHealthBar(GraphicsContext gc,
                                         PlatformerPlayer player) {
        double x = 14;
        double y = 14;
        double width = 220;
        double height = 26;
        double fraction = Math.max(0, Math.min(1,
                player.getHealthFraction()));

        gc.setFill(Color.color(0, 0, 0, 0.72));
        gc.fillRoundRect(x, y, width, height, 8, 8);
        gc.setStroke(Color.color(1, 1, 1, 0.35));
        gc.strokeRoundRect(x, y, width, height, 8, 8);

        Color barColor;
        if (fraction > 0.60) {
            barColor = Color.web("#43d17a");
        } else if (fraction > 0.30) {
            barColor = Color.web("#f0c84b");
        } else {
            barColor = Color.web("#e84b4b");
        }
        gc.setFill(barColor);
        gc.fillRoundRect(x + 3, y + 3,
                (width - 6) * fraction, height - 6, 6, 6);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(player.getHealth() + " / " + player.getMaxHealth(),
                x + width / 2, y + 18);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    /** Screen Y of the main ground surface under the middle of the view. */
    private double earthGroundScreenY(PlatformerState state,
                                      double cameraX, double w) {
        double probe = cameraX + w * 0.5;
        for (PlatformerTile tile : state.getTiles()) {
            if (tile.kind() == PlatformerTile.Kind.GROUND
                    && probe >= tile.x()
                    && probe <= tile.x() + tile.width()) {
                return tile.y();
            }
        }
        return 584.0;
    }

    private void drawEarthBanner(double w) {
        drawBanner(w, "EARTH \u2014 CONTESTED RUINS");
    }

    private void drawMarsBanner(double w) {
        drawBanner(w, "MARS \u2014 RUSTED OUTPOST");
    }

    private void drawBanner(double w, String title) {
        boolean night = TerrainPainter.nightFactor() > 0.5;
        String text = title + " ["
                + (night ? "NIGHT" : "DAY") + "]";
        double bw = 520, bh = 50, cut = 28, y = 14;
        double x = (w - bw) / 2;

        gc.setStroke(Color.web("#3f6285", 0.8));
        gc.setLineWidth(2);
        gc.strokeLine(0, y + 16, x - 24, y + 16);
        gc.strokeLine(x + bw + 24, y + 16, w, y + 16);

        double[] xs = {x, x + bw, x + bw - cut, x + cut};
        double[] ys = {y, y, y + bh, y + bh};
        gc.setFill(Color.web("#1b2d44", 0.94));
        gc.fillPolygon(xs, ys, 4);
        gc.setStroke(Color.web("#5f86ad"));
        gc.setLineWidth(2);
        gc.strokePolygon(xs, ys, 4);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, w / 2, y + 33);
    }

    private void drawHumanPlatformerPlayer(GraphicsContext gc,
                                           double px, double py,
                                           double width, double height,
                                           int facing, boolean crouching) {
        gc.save();
        gc.translate(px + width / 2, py);
        gc.scale(facing, 1);

        double scale = height / 44.0;
        double headRadius = 7.5 * scale;
        double headY = crouching ? 8 * scale : 9 * scale;
        double torsoTop = crouching ? 15 * scale : 17 * scale;
        double torsoBottom = crouching ? 30 * scale : 34 * scale;

        gc.setFill(Color.web("#18243a"));
        gc.fillOval(-headRadius, headY - headRadius,
                headRadius * 2, headRadius * 2);
        gc.setFill(Color.web("#d8b08c"));
        gc.fillOval(-headRadius + 2 * scale, headY - headRadius + 2 * scale,
                headRadius * 2 - 4 * scale,
                headRadius * 2 - 3 * scale);

        gc.setFill(Color.web("#263b5f"));
        gc.fillRoundRect(-9 * scale, torsoTop,
                18 * scale, torsoBottom - torsoTop,
                5 * scale, 5 * scale);
        gc.setFill(Color.web("#4dffc8"));
        gc.fillRect(-8 * scale, torsoTop + 3 * scale,
                16 * scale, 3 * scale);
        gc.setFill(Color.web("#31546f"));
        gc.fillRect(-10 * scale, torsoBottom - 5 * scale,
                20 * scale, 5 * scale);

        gc.setStroke(Color.web("#d8b08c"));
        gc.setLineWidth(4 * scale);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(-8 * scale, torsoTop + 4 * scale,
                -14 * scale, torsoTop + 13 * scale);
        gc.strokeLine(8 * scale, torsoTop + 4 * scale,
                14 * scale, torsoTop + 8 * scale);

        double gunY = torsoTop + 7 * scale;
        gc.setFill(Color.web("#202634"));
        gc.fillRoundRect(10 * scale, gunY,
                18 * scale, 6 * scale,
                2 * scale, 2 * scale);
        gc.setFill(Color.web("#8ea1b8"));
        gc.fillRect(24 * scale, gunY + 1 * scale,
                8 * scale, 2 * scale);
        gc.setFill(Color.web("#0f1420"));
        gc.fillRect(31 * scale, gunY + 1 * scale,
                5 * scale, 2 * scale);

        gc.setStroke(Color.web("#263b5f"));
        gc.setLineWidth(7 * scale);
        gc.setLineCap(StrokeLineCap.ROUND);
        if (crouching) {
            gc.strokeLine(-5 * scale, torsoBottom,
                    -10 * scale, height - 4 * scale);
            gc.strokeLine(5 * scale, torsoBottom,
                    10 * scale, height - 4 * scale);
        } else {
            gc.strokeLine(-5 * scale, torsoBottom,
                    -7 * scale, height - 5 * scale);
            gc.strokeLine(5 * scale, torsoBottom,
                    7 * scale, height - 5 * scale);
        }

        gc.setFill(Color.web("#101827"));
        gc.fillRoundRect(-13 * scale, height - 7 * scale,
                11 * scale, 7 * scale,
                3 * scale, 3 * scale);
        gc.fillRoundRect(2 * scale, height - 7 * scale,
                11 * scale, 7 * scale,
                3 * scale, 3 * scale);

        gc.restore();
    }

    public void renderTakeoff(Ship ship, String planetName, double progress,
                              double w, double h) {
        if (gc == null) return;
        renderBiomeSkyAndGround(planetName, w, h);

        double groundY = h * AnimationConfig.GROUND_LINE_FRACTION;
        double groundShipY = groundY - AnimationConfig.SHIP_HEIGHT * 0.82;
        double shake = 0;
        if (progress >= AnimationConfig.TAKEOFF_SHAKE_START
                && progress <= AnimationConfig.TAKEOFF_SHAKE_END) {
            shake = Math.sin(progress * 90) * 4.5;
        }

        double scale = 1.0;
        double y = groundShipY;
        if (progress >= AnimationConfig.TAKEOFF_EXIT_START) {
            double exit = (progress - AnimationConfig.TAKEOFF_EXIT_START)
                    / (1 - AnimationConfig.TAKEOFF_EXIT_START);
            y = groundShipY - exit * (groundShipY + 180);
            scale = 1 - exit * 0.78;
        }

        boolean enginesOn = progress >= AnimationConfig.TAKEOFF_SHAKE_START;
        shipRenderer.renderAtScreen(gc, ship, w / 2 + shake,
                y + AnimationConfig.SHIP_HEIGHT * 0.28 * scale,
                -Math.PI / 2,
                AnimationConfig.SHIP_WIDTH / 22.0 * scale, enginesOn);

        if (progress < 0.38) {
            double dustProgress = progress / 0.38;
            drawDustPuff(w / 2, groundY,
                    1 - dustProgress);
        }

        drawTransitionLabel("TAKING OFF FROM " + planetName.toUpperCase(),
                w / 2, h * 0.18, 0.95);
        drawTransitionFade(progress, w, h);
    }

    private void drawTransitionLabel(String text, double x, double y,
                                     double opacity) {
        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.color(1, 1, 1, opacity));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 22));
        gc.fillText(text, x, y);
        gc.restore();
    }

    private void drawTransitionFade(double progress, double w, double h) {
        if (progress < AnimationConfig.FADE_START) return;
        double fade = (progress - AnimationConfig.FADE_START)
                / (1 - AnimationConfig.FADE_START);
        gc.setFill(Color.web("#ffffff",
                Math.clamp(fade * 0.85, 0, 0.85)));
        gc.fillRect(0, 0, w, h);
    }

    private void renderBiomeSkyAndGround(String planetName, double w, double h) {
        Biome biome = BiomeRegistry.forPlanet(planetName);
        if (biome == null) {
            biome = BiomeRegistry.forPlanet("Earth");
        }

        gc.save();
        LinearGradient sky = new LinearGradient(
                0, 0, 0, h, false, CycleMethod.NO_CYCLE,
                new Stop(0, biome.skyTop()),
                new Stop(1, biome.skyBottom()));
        gc.setFill(sky);
        gc.fillRect(0, 0, w, h);

        double groundY = h * AnimationConfig.GROUND_LINE_FRACTION;
        gc.setFill(biome.ground());
        gc.fillRect(0, groundY, w, h - groundY);
        gc.setFill(biome.platform());
        gc.fillRect(0, groundY, w, 10);
        gc.setStroke(biome.accent());
        gc.setLineWidth(2);
        gc.strokeLine(0, groundY, w, groundY);
        gc.restore();
    }

    private void drawDustPuff(double cx, double groundY, double strength) {
        gc.save();
        gc.setFill(Color.web("#e3d2b3",
                Math.max(0, strength * 0.75)));
        for (int i = -3; i <= 3; i++) {
            double size = 10 + Math.abs(i) * 2;
            double rise = (1 - strength) * (8 + Math.abs(i) * 3);
            gc.fillOval(cx + i * 13 - size / 2,
                    groundY - size - rise,
                    size, size * 0.55);
        }
        gc.restore();
    }

    private void drawPlanetGravityZone(GraphicsContext gc, Planet p, Ship ship) {
        double sx = camera.toScreenX(p.getX());
        double sy = camera.toScreenY(p.getY());
        double r  = p.getGravityRadius() * camera.getZoom();

        double dx      = ship.getX() - p.getX();
        double dy      = ship.getY() - p.getY();
        double dist    = Math.sqrt(dx*dx + dy*dy);
        boolean inside = dist < p.getGravityRadius();

        String name = p.getName();

        if (levelService.isMastered(name)) {
            gc.setStroke(Color.color(1, 1, 1, inside ? 0.35 : 0.08));
            gc.setLineWidth(1.0);
            gc.setLineDashes(4);
            gc.strokeOval(sx - r, sy - r, r*2, r*2);
            gc.setLineDashes(0);

        } else if (levelService.isGravityActive(name)) {
            gc.setStroke(inside
                    ? Color.color(0.3, 0.7, 1.0, 0.85)
                    : Color.color(0.3, 0.7, 1.0, 0.25));
            gc.setLineWidth(inside ? 2.0 : 1.0);
            gc.setLineDashes(inside ? 0 : 5);
            gc.strokeOval(sx - r, sy - r, r*2, r*2);
            gc.setLineDashes(0);

            if (inside) {
                gc.setStroke(Color.color(0.3, 0.7, 1.0, 0.12));
                gc.setLineWidth(6);
                gc.strokeOval(sx - r, sy - r, r*2, r*2);
            }

        } else if (levelService.isLocked(name)) {
            if (inside) {
                double pulse = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() * 0.008);

                gc.setStroke(Color.color(1, 0.1, 0.1, 0.15 + pulse * 0.3));
                gc.setLineWidth(10);
                gc.strokeOval(sx - r, sy - r, r*2, r*2);

                gc.setStroke(Color.color(1, 0.2, 0.2, 0.8));
                gc.setLineWidth(2);
                gc.strokeOval(sx - r, sy - r, r*2, r*2);

                double labelY = sy
                        - p.getRadius() * camera.getZoom() - 18;
                gc.setFill(Color.color(1, 0.2, 0.2, 0.85));
                gc.setFont(javafx.scene.text.Font.font(
                        "Courier New", javafx.scene.text.FontWeight.BOLD, 11));
                gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
                gc.fillText("DANGER — LOCKED", sx, labelY);
                gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);

            } else {
                gc.setStroke(Color.color(1, 0.2, 0.2, 0.18));
                gc.setLineWidth(1.0);
                gc.setLineDashes(5);
                gc.strokeOval(sx - r, sy - r, r*2, r*2);
                gc.setLineDashes(0);
            }
        }
    }

    private void drawSunGravityZone(GraphicsContext gc, Ship ship) {
        double sx = camera.toScreenX(star.getX());
        double sy = camera.toScreenY(star.getY());
        double r  = star.getGravityRadius() * camera.getZoom();

        double dx      = ship.getX() - star.getX();
        double dy      = ship.getY() - star.getY();
        boolean inside = Math.sqrt(dx*dx + dy*dy) < star.getGravityRadius();

        gc.setStroke(inside
                ? Color.color(1, 0.4, 0.0, 0.8)
                : Color.color(1, 0.5, 0.1, 0.12));
        gc.setLineWidth(inside ? 2.0 : 1.0);
        gc.setLineDashes(inside ? 0 : 6);
        gc.strokeOval(sx - r, sy - r, r*2, r*2);
        gc.setLineDashes(0);
    }
}