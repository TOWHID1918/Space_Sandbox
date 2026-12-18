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
import project.aoop.space_sandbox.platformer.PlatformerProjectile;
import project.aoop.space_sandbox.platformer.PlatformerTile;
import project.aoop.space_sandbox.platformer.Biome;
import project.aoop.space_sandbox.service.CombatService;
import project.aoop.space_sandbox.service.EnemyService;
import project.aoop.space_sandbox.service.LevelService;
import project.aoop.space_sandbox.service.NavigationService;
import project.aoop.space_sandbox.config.AnimationConfig;
import project.aoop.space_sandbox.platformer.BiomeRegistry;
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
        drawHumanPlatformerPlayer(gc, px, py,
                player.getWidth(), player.getHeight(),
                player.getFacing(), player.isCrouching());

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
        gc.fillText("A/D Move  W Jump  S Crouch  P Attack  I Takeoff",
                w / 2, earth || mars || venus || uranus || mercury ? 86 : 62);
        gc.setFill(Color.color(1, 1, 1, 0.65));
        gc.fillText("ESC - Pause", w / 2, h - 28);
        gc.restore();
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