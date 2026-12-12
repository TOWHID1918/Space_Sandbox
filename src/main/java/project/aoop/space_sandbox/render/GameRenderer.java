package project.aoop.space_sandbox.render;

import jakarta.annotation.PostConstruct;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.camera.GameCamera;
import project.aoop.space_sandbox.entity.CelestialBody;
import project.aoop.space_sandbox.entity.Planet;
import project.aoop.space_sandbox.entity.Ship;
import project.aoop.space_sandbox.entity.Star;
import project.aoop.space_sandbox.engine.PlatformerState;
import project.aoop.space_sandbox.platformer.PlatformerPlayer;
import project.aoop.space_sandbox.platformer.PlatformerProjectile;
import project.aoop.space_sandbox.platformer.PlatformerTile;
import project.aoop.space_sandbox.platformer.Biome;
import project.aoop.space_sandbox.platformer.PlatformerDecoration;
import project.aoop.space_sandbox.service.CombatService;
import project.aoop.space_sandbox.service.LevelService;
import project.aoop.space_sandbox.service.NavigationService;
import project.aoop.space_sandbox.config.PhysicsConfig;
import project.aoop.space_sandbox.config.AnimationConfig;
import project.aoop.space_sandbox.platformer.BiomeRegistry;
import project.aoop.space_sandbox.platformer.BiomeTerrainTheme;
import project.aoop.space_sandbox.platformer.BiomeBackgroundTheme;
import project.aoop.space_sandbox.platformer.BiomeTheme;
import project.aoop.space_sandbox.render.props.PropPainter;
import java.util.Random;

import java.io.InputStream;
import java.util.List;

@Component
public class GameRenderer {

    private Canvas          canvas;
    private GraphicsContext gc;
    private Image           sunImage;

    // Last mouse position — stored for map click handling
    private double lastMouseX, lastMouseY;

    private Runnable restartAction;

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
    private final Star                     star;
    private final List<Planet>             planets;
    private final AsteroidRenderer         asteroidRenderer;
    private final AsteroidWarningRenderer  asteroidWarningRenderer;
    private final RemoteShipRenderer       remoteShipRenderer;
    private final CoopHudRenderer          coopHudRenderer;
    private final TempMenu                 tempMenu;
    private final BoostHudRenderer         boostHudRenderer;
    private final AmmoHudRenderer ammoHudRenderer;
    private final TerrainPainter terrainPainter;
    private final BackgroundPainter backgroundPainter;
    private final PropPainter propPainter;
    private final PlatformerRenderCache platformerRenderCache;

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
                        AsteroidRenderer asteroidRenderer,
                        AsteroidWarningRenderer asteroidWarningRenderer,
                        RemoteShipRenderer remoteShipRenderer,
                        CoopHudRenderer coopHudRenderer,
                        TempMenu tempMenu,
                        BoostHudRenderer boostHudRenderer,
                        AmmoHudRenderer ammoHudRenderer,
                        TerrainPainter terrainPainter,
                        BackgroundPainter backgroundPainter,
                        PropPainter propPainter,
                        PlatformerRenderCache platformerRenderCache,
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
        this.star                    = star;
        this.asteroidRenderer        = asteroidRenderer;
        this.asteroidWarningRenderer = asteroidWarningRenderer;
        this.remoteShipRenderer      = remoteShipRenderer;
        this.coopHudRenderer         = coopHudRenderer;
        this.tempMenu                = tempMenu;
        this.boostHudRenderer        = boostHudRenderer;
        this.ammoHudRenderer         = ammoHudRenderer;
        this.terrainPainter          = terrainPainter;
        this.backgroundPainter       = backgroundPainter;
        this.propPainter             = propPainter;
        this.platformerRenderCache   = platformerRenderCache;
        this.planets                 = planets;
    }

    @PostConstruct
    public void init() {
        InputStream is = getClass().getResourceAsStream("/sprites/sun.jpg");
        if (is != null) sunImage = new Image(is);
    }

    public void setCanvas(Canvas canvas) {
        this.canvas = canvas;
        this.gc     = canvas.getGraphicsContext2D();
    }

    // ── Restart ──────────────────────────────────────────────────────────

    /** Launcher/main class theke set koro: ship, asteroid, level reset-er code */
    public void setRestartAction(Runnable r) { this.restartAction = r; }

    /** R key press-e call koro. true mane restart hoyeche */
    public boolean onKeyR() {
        if (asteroidWarningRenderer.isRestartButtonVisible()) {
            doRestart();
            return true;
        }
        return false;
    }

    private void doRestart() {
        if (restartAction != null) restartAction.run();
        asteroidWarningRenderer.resetAnimation();
        solarSystemMap.close();
    }

    // Called by JavaFXLauncher on mouse release
    // Handles restart button, map and minimap — shooting is handled by InputHandler
    public void handleClick(double x, double y) {
        if (canvas == null) return;

        // ship mara gele RESTART button click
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
        planets.forEach(p -> drawPlanetGravityZone(gc, p, ship));
        drawSunGravityZone(gc, ship);
        proceduralRenderer.drawSun(gc, star);
        // Kuiper belt
        proceduralRenderer.drawKuiperBelt(gc, star, planets, System.nanoTime() / 1e9);
        planets.forEach(p -> proceduralRenderer.drawPlanet(gc, p));
        drawPlanetGates();
        asteroidRenderer.render(gc);
        bulletRenderer.render(gc, combatService.getBullets()); // bullets behind ship
        enemyRenderer.render(gc);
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
        if (gc == null) return;
        double time = System.nanoTime() / 1e9;
        for (Planet planet : planets) {
            if (planet.getGate() == null) continue;
            double sx = camera.toScreenX(planet.getGate().getCenterX());
            double sy = camera.toScreenY(planet.getGate().getCenterY());
            double radius = planet.getGate().getCollisionRadius() * camera.getZoom();
            if (radius < 3 || sx + radius < 0 || sx - radius > canvas.getWidth()
                    || sy + radius < 0 || sy - radius > canvas.getHeight()) continue;

            double pulse = 0.5 + 0.5 * Math.sin(time * 3
                    + planet.getOrbitalAngle());
            gc.save();
            gc.setLineWidth(1.5);
            gc.setStroke(Color.color(0.3, 1.0, 0.8,
                    0.35 + pulse * 0.25));
            gc.strokeOval(sx - radius, sy - radius,
                    radius * 2, radius * 2);
            gc.setLineWidth(1);
            gc.setStroke(Color.color(0.3, 1.0, 0.8, 0.12));
            double structureRadius = radius + 8 + pulse * 3;
            gc.strokeOval(sx - structureRadius, sy - structureRadius,
                    structureRadius * 2, structureRadius * 2);
            gc.setFill(Color.color(0.3, 1.0, 0.8,
                    planet.getGate().isDisarmed() ? 0.08 : 0.18));
            gc.fillOval(sx - radius * 0.65, sy - radius * 0.65,
                    radius * 1.3, radius * 1.3);

            double pylonOffset = radius + 8;
            gc.setFill(Color.color(0.45, 0.75, 0.85, 0.9));
            gc.fillRoundRect(sx - pylonOffset - 3, sy - radius - 10,
                    6, radius * 2 + 20, 3, 3);
            gc.fillRoundRect(sx + pylonOffset - 3, sy - radius - 10,
                    6, radius * 2 + 20, 3, 3);
            gc.restore();
        }
    }

    public void renderLandingPrompt(String planetName, double w, double h,
                                     double mouseX, double mouseY) {
        if (gc == null) return;
        double boxWidth = PhysicsConfig.LANDING_PROMPT_WIDTH;
        double boxHeight = PhysicsConfig.LANDING_PROMPT_HEIGHT;
        double x = w / 2 - boxWidth / 2;
        double y = h / 2 - boxHeight / 2;
        double yesX = x + PhysicsConfig.LANDING_PROMPT_SIDE_MARGIN;
        double noX = x + boxWidth - PhysicsConfig.LANDING_PROMPT_SIDE_MARGIN
                - PhysicsConfig.LANDING_PROMPT_BUTTON_WIDTH;
        double buttonY = y + boxHeight
                - PhysicsConfig.LANDING_PROMPT_BUTTON_BOTTOM_MARGIN;

        gc.save();
        gc.setFill(Color.color(0, 0, 0.04, 0.78));
        gc.fillRect(0, 0, w, h);
        gc.setFill(Color.color(0.02, 0.04, 0.10, 0.96));
        gc.fillRoundRect(x, y, boxWidth, boxHeight, 18, 18);
        gc.setStroke(Color.color(0.3, 1.0, 0.8, 0.55));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x, y, boxWidth, boxHeight, 18, 18);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.color(1, 1, 1, 0.95));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 24));
        gc.fillText("Enter " + planetName + "?", w / 2, y + 58);

        drawDialogButton(gc, yesX, buttonY,
                PhysicsConfig.LANDING_PROMPT_BUTTON_WIDTH,
                PhysicsConfig.LANDING_PROMPT_BUTTON_HEIGHT,
                "YES", mouseX, mouseY);
        drawDialogButton(gc, noX, buttonY,
                PhysicsConfig.LANDING_PROMPT_BUTTON_WIDTH,
                PhysicsConfig.LANDING_PROMPT_BUTTON_HEIGHT,
                "NO", mouseX, mouseY);
        gc.setFill(Color.color(1, 1, 1, 0.45));
        gc.setFont(Font.font("Courier New", 12));
        gc.fillText("Y / ENTER = Yes    N / ESC = No", w / 2, y + 112);
        gc.restore();
    }

    private void drawDialogButton(GraphicsContext gc, double x, double y,
                                  double width, double height, String label,
                                  double mouseX, double mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + height;
        gc.setFill(hover ? Color.color(0.3, 1.0, 0.8, 0.22)
                : Color.color(1, 1, 1, 0.07));
        gc.fillRoundRect(x, y, width, height, 10, 10);
        gc.setStroke(hover ? Color.color(0.3, 1.0, 0.8, 0.9)
                : Color.color(1, 1, 1, 0.20));
        gc.strokeRoundRect(x, y, width, height, 10, 10);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(hover ? Color.web("#4dffc8")
                : Color.color(1, 1, 1, 0.92));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 16));
        gc.fillText(label, x + width / 2, y + height / 2 + 6);
    }

    public void renderLandingAnimation(Ship ship, Planet planet, double progress,
                                       double w, double h) {
        if (gc == null) return;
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

        double legProgress = smoothStep(0.52, 0.72, progress);
        boolean engineOn = progress < AnimationConfig.LANDING_DUST_START
                + 0.12;
        drawSideViewShip(w / 2, y, 1.0,
                legProgress, engineOn, 0);

        if (progress >= AnimationConfig.LANDING_DUST_START) {
            double dustProgress = (progress - AnimationConfig.LANDING_DUST_START)
                    / (AnimationConfig.LANDING_DUST_END
                    - AnimationConfig.LANDING_DUST_START);
            drawDustPuff(w / 2, groundY,
                    Math.max(0, Math.min(1, dustProgress)));
        }

        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#ffffff", 0.9));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 22));
        gc.fillText("DESCENDING TO " + planet.getName().toUpperCase(),
                w / 2, h * 0.10);
        gc.restore();

        if (progress >= AnimationConfig.FADE_START) {
            double fade = (progress - AnimationConfig.FADE_START)
                    / (1 - AnimationConfig.FADE_START);
            gc.setFill(Color.web("#ffffff",
                    Math.max(0, Math.min(0.85, fade * 0.85))));
            gc.fillRect(0, 0, w, h);
        }
    }

    public void renderPlatformer(PlatformerState state, double w, double h) {
        if (gc == null) return;
        String planetName = state.getPlanetName();
        Biome biome = state.getBiome();

        gc.save();
        var camera2d = state.getCamera();
        platformerRenderCache.drawBackground(
                gc, biome.name(), camera2d.getX(), w, h);
        platformerRenderCache.drawTerrain(
                gc, camera2d.getX(), w, h);

        PlatformerPlayer player = state.getPlayer();
        double px = camera2d.toScreenX(player.getX());
        double py = player.getY();
        drawHumanPlatformerPlayer(gc, px, py,
                player.getWidth(), player.getHeight(),
                player.getFacing(), player.isCrouching(),
                player.isGrounded());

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
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 24));
        gc.fillText(planetName + " Surface", w / 2, 38);
        gc.setFont(Font.font("Courier New", 14));
        gc.fillText("A/D Move  W Jump  S Crouch  P Attack  I Takeoff",
                w / 2, 62);
        gc.setFill(Color.color(1, 1, 1, 0.65));
        gc.fillText("ESC - Pause", w / 2, h - 28);
        gc.restore();
    }

    private void drawBiomeParallax(GraphicsContext gc, Biome biome,
                                   double cameraX, double levelWidth,
                                   double w, double h) {
        gc.save();
        BiomeBackgroundTheme theme = BiomeBackgroundTheme.forPlanet(
                biome.name());

        double farOffset = wrapOffset(
                cameraX * PhysicsConfig.FAR_PARALLAX,
                w);
        double midOffset = wrapOffset(
                cameraX * PhysicsConfig.MID_PARALLAX,
                w);
        double nearOffset = wrapOffset(
                cameraX * PhysicsConfig.NEAR_PARALLAX,
                w);

        drawFarBackground(gc, theme.farKind(), biome,
                farOffset, w, h);
        drawMidBackground(gc, theme.midKind(), biome,
                midOffset, w, h);
        drawNearBackground(gc, theme.nearKind(), biome,
                nearOffset, w, h);
        gc.restore();
    }

    private double wrapOffset(double worldOffset, double viewportWidth) {
        double width = Math.max(viewportWidth,
                PhysicsConfig.PLATFORMER_VIEWPORT_WIDTH);
        double wrapped = worldOffset % width;
        return wrapped > 0 ? -wrapped : wrapped;
    }

    private void drawFarBackground(GraphicsContext gc, String kind,
                                   Biome biome, double offset,
                                   double w, double h) {
        double tile = Math.max(480, w * 0.72);
        gc.save();
        for (double x = -tile + offset; x < w + tile; x += tile) {
            switch (kind) {
                case "cloud-sun" -> {
                    gc.setFill(Color.web("#fff4b8", 0.62));
                    gc.fillOval(x + tile * 0.72,
                            h * 0.10, tile * 0.14, tile * 0.14);
                    gc.setFill(Color.web("#ffffff", 0.62));
                    drawRepeatingCloud(gc, x + tile * 0.12,
                            h * 0.18, tile * 0.28);
                    drawRepeatingCloud(gc, x + tile * 0.48,
                            h * 0.30, tile * 0.22);
                }
                case "storm-bands", "storm-stars" ->
                        drawStormFar(gc, x, tile, h, biome);
                case "ring-arc" ->
                        drawRingFar(gc, x, tile, h, biome);
                case "stars", "ice-stars" ->
                        drawStarFar(gc, x, tile, h, biome);
                default -> drawAtmosphericFar(
                        gc, x, tile, h, biome);
            }
        }
        gc.restore();
    }

    private void drawRepeatingCloud(GraphicsContext gc,
                                    double x, double y, double size) {
        gc.setFill(Color.web("#ffffff", 0.55));
        gc.fillRoundRect(x, y,
                size, size * 0.22, size * 0.11, size * 0.11);
        gc.fillRoundRect(x + size * 0.18, y - size * 0.10,
                size * 0.36, size * 0.30,
                size * 0.15, size * 0.15);
        gc.fillRoundRect(x + size * 0.48, y - size * 0.04,
                size * 0.34, size * 0.24,
                size * 0.12, size * 0.12);
    }

    private void drawStormFar(GraphicsContext gc, double x,
                              double tile, double h, Biome biome) {
        gc.setStroke(biome.accent().deriveColor(
                0, 1, 1, 0.20));
        gc.setLineWidth(10);
        gc.strokeLine(x + tile * 0.05, h * 0.18,
                x + tile * 0.95, h * 0.23);
        gc.setLineWidth(6);
        gc.strokeLine(x + tile * 0.15, h * 0.28,
                x + tile * 0.85, h * 0.31);
    }

    private void drawRingFar(GraphicsContext gc, double x,
                             double tile, double h, Biome biome) {
        gc.setStroke(biome.accent().deriveColor(
                0, 1, 1, 0.24));
        gc.setLineWidth(8);
        gc.strokeArc(x + tile * 0.18, h * 0.06,
                tile * 0.64, tile * 0.34,
                12, 156, ArcType.OPEN);
    }

    private void drawStarFar(GraphicsContext gc, double x,
                             double tile, double h, Biome biome) {
        gc.setFill(biome.skyBottom().deriveColor(
                0, 1, 1, 0.58));
        for (int i = 0; i < 8; i++) {
            double sx = x + tile * (0.08 + i * 0.11);
            double sy = h * (0.10 + ((i * 37) % 17) / 100.0);
            gc.fillRect(sx, sy, 3, 3);
        }
    }

    private void drawAtmosphericFar(GraphicsContext gc, double x,
                                    double tile, double h,
                                    Biome biome) {
        gc.setFill(biome.accent().deriveColor(
                0, 1, 1, 0.14));
        drawRepeatingCloud(gc, x + tile * 0.12,
                h * 0.18, tile * 0.32);
        drawRepeatingCloud(gc, x + tile * 0.58,
                h * 0.28, tile * 0.24);
    }

    private void drawMidBackground(GraphicsContext gc, String kind,
                                   Biome biome, double offset,
                                   double w, double h) {
        double tile = Math.max(520, w * 0.68);
        gc.save();
        gc.setFill(biome.accent().deriveColor(
                0, 1, 1, 0.16));
        for (double x = -tile + offset; x < w + tile; x += tile) {
            gc.beginPath();
            gc.moveTo(x, h * 0.66);
            gc.bezierCurveTo(
                    x + tile * 0.18, h * 0.48,
                    x + tile * 0.34, h * 0.58,
                    x + tile * 0.50, h * 0.52);
            gc.bezierCurveTo(
                    x + tile * 0.66, h * 0.46,
                    x + tile * 0.82, h * 0.60,
                    x + tile, h * 0.66);
            gc.lineTo(x + tile, h * 0.66);
            gc.closePath();
            gc.fill();

            if (kind.contains("spires") || kind.contains("spires")) {
                gc.fillRect(x + tile * 0.18,
                        h * 0.54, 18, h * 0.12);
                gc.fillRect(x + tile * 0.72,
                        h * 0.58, 24, h * 0.08);
            } else if (kind.contains("mesas")) {
                gc.fillRoundRect(x + tile * 0.58,
                        h * 0.52, tile * 0.18, h * 0.14,
                        8, 8);
            } else if (kind.contains("ruins")) {
                gc.fillRect(x + tile * 0.28,
                        h * 0.52, tile * 0.18, h * 0.14);
            }
        }
        gc.restore();
    }

    private void drawNearBackground(GraphicsContext gc, String kind,
                                    Biome biome, double offset,
                                    double w, double h) {
        double tile = Math.max(420, w * 0.58);
        gc.save();
        gc.setFill(biome.ground().deriveColor(
                0, 1, 0.54, 0.30));
        for (double x = -tile + offset; x < w + tile; x += tile) {
            if (kind.contains("forest")) {
                drawNearForest(gc, x, tile, h);
            } else if (kind.contains("rock")
                    || kind.contains("basalt")
                    || kind.contains("glaciers")) {
                drawNearRockForms(gc, x, tile, h, biome);
            } else if (kind.contains("ridges")
                    || kind.contains("metal")) {
                drawNearRidges(gc, x, tile, h, biome);
            } else {
                drawNearRockForms(gc, x, tile, h, biome);
            }
        }
        gc.restore();
    }

    private void drawNearForest(GraphicsContext gc, double x,
                                double tile, double h) {
        gc.setFill(Color.web("#315c3f", 0.30));
        for (int i = 0; i < 3; i++) {
            double trunkX = x + tile * (0.12 + i * 0.28);
            gc.fillRect(trunkX, h * 0.54,
                    12, h * 0.12);
            gc.fillRoundRect(trunkX - 24, h * 0.46,
                    60, h * 0.14, 28, 28);
        }
    }

    private void drawNearRockForms(GraphicsContext gc, double x,
                                   double tile, double h,
                                   Biome biome) {
        gc.setFill(biome.ground().deriveColor(
                0, 1, 0.58, 0.34));
        gc.fillRoundRect(x + tile * 0.10,
                h * 0.56, tile * 0.18, h * 0.10,
                18, 18);
        gc.fillRoundRect(x + tile * 0.64,
                h * 0.50, tile * 0.24, h * 0.16,
                24, 24);
    }

    private void drawNearRidges(GraphicsContext gc, double x,
                                double tile, double h,
                                Biome biome) {
        gc.setFill(biome.ground().deriveColor(
                0, 1, 0.52, 0.34));
        gc.beginPath();
        gc.moveTo(x, h * 0.66);
        gc.bezierCurveTo(
                x + tile * 0.20, h * 0.58,
                x + tile * 0.34, h * 0.63,
                x + tile * 0.50, h * 0.54);
        gc.bezierCurveTo(
                x + tile * 0.64, h * 0.58,
                x + tile * 0.82, h * 0.62,
                x + tile, h * 0.66);
        gc.lineTo(x + tile, h * 0.66);
        gc.closePath();
        gc.fill();
    }

    private void drawGround(GraphicsContext gc, double x, double y,
                            double width, double viewWidth,
                            double viewHeight, Biome biome) {
        gc.save();
        BiomeTerrainTheme theme = BiomeTerrainTheme.from(biome);
        double bottom = Math.max(viewHeight,
                PhysicsConfig.PLATFORMER_LEVEL_HEIGHT
                        + PhysicsConfig.TERRAIN_BOTTOM_EXTENSION);

        gc.setFill(theme.surface());
        gc.fillRect(x, y, width, bottom - y);

        gc.setFill(theme.surface());
        gc.fillRect(x, y,
                width, PhysicsConfig.TOP_STRIP_HEIGHT);
        gc.setFill(theme.highlight());
        gc.fillRect(x, y + 1,
                width, 3);

        double soilLightStart = y + PhysicsConfig.TOP_STRIP_HEIGHT;
        double soilDarkStart = soilLightStart
                + PhysicsConfig.SOIL_BAND_HEIGHT;
        gc.setFill(theme.soilLight());
        gc.fillRect(x, soilLightStart,
                width, PhysicsConfig.SOIL_BAND_HEIGHT);
        gc.setFill(theme.soilDark());
        gc.fillRect(x, soilDarkStart,
                width, PhysicsConfig.STONE_BAND_HEIGHT);
        gc.setFill(theme.stone());
        gc.fillRect(x, soilDarkStart + PhysicsConfig.STONE_BAND_HEIGHT,
                width, bottom - soilDarkStart
                        - PhysicsConfig.STONE_BAND_HEIGHT);
        gc.setFill(theme.bedrock());
        gc.fillRect(x, bottom - 180,
                width, 180);

        drawBrickStrata(gc, x, y, width, bottom, theme);
        drawTopTufts(gc, x, y, width, theme);
        gc.restore();
    }

    private void drawBrickStrata(GraphicsContext gc, double x, double y,
                                 double width, double bottom,
                                 BiomeTerrainTheme theme) {
        long rowSeed = (long) (x * 0.31 + y * 0.17);
        Random random = new Random(rowSeed);

        for (double rowY = y + PhysicsConfig.TOP_STRIP_HEIGHT
                + PhysicsConfig.BRICK_HEIGHT;
                rowY < bottom;
                rowY += PhysicsConfig.BRICK_HEIGHT) {
            int row = (int) ((rowY - y)
                    / PhysicsConfig.BRICK_HEIGHT);
            double offset = (row % 2) == 0
                    ? 0
                    : PhysicsConfig.BRICK_WIDTH * 0.5;
            for (double brickX = x - offset;
                    brickX < x + width;
                    brickX += PhysicsConfig.BRICK_WIDTH) {
                gc.setStroke(theme.highlight().deriveColor(
                        0, 1, 1, 0.10));
                gc.setLineWidth(1);
                gc.strokeRect(brickX, rowY,
                        PhysicsConfig.BRICK_WIDTH - 2,
                        PhysicsConfig.BRICK_HEIGHT - 2);
                if (random.nextInt(11) == 0) {
                    gc.setFill(theme.bedrock().deriveColor(
                            0, 1, 1, 0.16));
                    gc.fillRect(brickX + 7, rowY + 5,
                            5, 3);
                }
            }
        }
    }

    private void drawTopTufts(GraphicsContext gc, double x, double y,
                              double width, BiomeTerrainTheme theme) {
        Random random = new Random((long) (x * 0.73 + y * 0.29));
        gc.setFill(theme.highlight());
        for (double tx = x;
                tx < x + width;
                tx += PhysicsConfig.TUFT_SPACING) {
            double offset = random.nextDouble()
                    * PhysicsConfig.TUFT_SPACING * 0.35;
            double tuftX = tx + offset;
            gc.fillRect(tuftX, y - PhysicsConfig.TUFT_HEIGHT,
                    3, PhysicsConfig.TUFT_HEIGHT);
            gc.fillPolygon(
                    new double[]{tuftX - 4, tuftX,
                            tuftX + 4},
                    new double[]{y, y - PhysicsConfig.TUFT_HEIGHT * 0.65,
                            y},
                    3);
        }
    }

    private void drawChunkyPlatform(GraphicsContext gc, double x, double y,
                                    double width, Biome biome,
                                    PlatformerState state,
                                    PlatformerTile tile) {
        gc.save();
        BiomeTerrainTheme theme = BiomeTerrainTheme.from(biome);
        gc.setFill(theme.surface());
        gc.fillRect(x, y,
                width, PhysicsConfig.LEDGE_MIN_THICKNESS);

        gc.setFill(theme.surface());
        gc.fillRect(x, y, width,
                PhysicsConfig.TOP_STRIP_HEIGHT);
        gc.setFill(theme.highlight());
        gc.fillRect(x, y + PhysicsConfig.TOP_STRIP_HEIGHT,
                width, 4);

        double bodyBottom = y + PhysicsConfig.LEDGE_MIN_THICKNESS;
        gc.setFill(theme.soilDark());
        gc.fillPolygon(
                new double[]{x + 8, x + width - 8,
                        x + width * 0.72, x + width * 0.28},
                new double[]{bodyBottom, bodyBottom,
                        bodyBottom + 18, bodyBottom + 18},
                4);

        double centerX = tile.x() + tile.width() * 0.5;
        double surfaceBelow = findSurfaceBelow(state, centerX, y);
        if (surfaceBelow < state.getLevelHeight()
                && surfaceBelow > bodyBottom) {
            gc.setFill(theme.stone());
            gc.fillRect(x + width * 0.42,
                    bodyBottom,
                    width * 0.16,
                    surfaceBelow - bodyBottom);
        }
        drawHangingDetails(gc, x, y, width, biome, theme);
        gc.restore();
    }

    private double findSurfaceBelow(PlatformerState state,
                                    double worldX, double platformY) {
        double best = state.getLevelHeight();
        for (PlatformerTile tile : state.getTiles()) {
            if (tile.y() <= platformY + 0.001) continue;
            if (worldX >= tile.x() && worldX <= tile.x() + tile.width()
                    && tile.y() < best) {
                best = tile.y();
            }
        }
        return best;
    }

    private void drawCliffFace(GraphicsContext gc, double x,
                               double top, double bottom,
                               double width, BiomeTerrainTheme theme,
                               boolean risingRight) {
        gc.save();
        gc.setFill(theme.stone());
        gc.fillRect(x - 4, top,
                Math.max(8, width * 0.08),
                bottom - top);

        gc.setFill(theme.soilDark());
        gc.fillRect(x - 2, top + 8,
                Math.max(5, width * 0.05),
                bottom - top - 8);

        gc.setStroke(theme.bedrock());
        gc.setLineWidth(2);
        gc.strokeLine(x + (risingRight ? 2 : 0),
                top + 14,
                x - (risingRight ? 8 : -8),
                top + 36);
        gc.strokeLine(x + (risingRight ? 8 : 0),
                top + 44,
                x - (risingRight ? 4 : -4),
                top + 68);
        gc.restore();
    }

    private void drawHangingDetails(GraphicsContext gc, double x, double y,
                                    double width, Biome biome,
                                    BiomeTerrainTheme theme) {
        Random random = new Random((long) (x * 0.61 + y * 0.43));
        gc.setStroke(theme.hanging());
        gc.setFill(theme.hanging());
        gc.setLineWidth(2);

        int detailCount = 2 + random.nextInt(3);
        for (int i = 0; i < detailCount; i++) {
            double detailX = x + 12
                    + random.nextDouble() * Math.max(1, width - 24);
            double detailHeight = 7
                    + random.nextDouble()
                    * PhysicsConfig.HANGING_DETAIL_HEIGHT;
            if ("Uranus".equals(biome.name())) {
                gc.fillPolygon(
                        new double[]{detailX - 3, detailX,
                                detailX + 3},
                        new double[]{y + PhysicsConfig.LEDGE_MIN_THICKNESS,
                                y + PhysicsConfig.LEDGE_MIN_THICKNESS
                                        + detailHeight,
                                y + PhysicsConfig.LEDGE_MIN_THICKNESS},
                        3);
            } else {
                gc.strokeLine(detailX,
                        y + PhysicsConfig.LEDGE_MIN_THICKNESS,
                        detailX,
                        y + PhysicsConfig.LEDGE_MIN_THICKNESS
                                + detailHeight);
            }
        }
    }

    private String extractPropKind(String decorationKind) {
        if (decorationKind == null) return "rock";
        if (decorationKind.contains("tree")) return "tree";
        if (decorationKind.contains("flower")) return "flower";
        if (decorationKind.contains("bush")
                || decorationKind.contains("moss")
                || decorationKind.contains("vine")) return "bush";
        if (decorationKind.contains("crate")
                || decorationKind.contains("wreck")) return "crate";
        if (decorationKind.contains("sign")) return "sign";
        if (decorationKind.contains("crystal")
                || decorationKind.contains("ice")
                || decorationKind.contains("spire")
                || decorationKind.contains("ring-rock")) return "crystal";
        if (decorationKind.contains("spire")) return "spire";
        return "rock";
    }

    private void drawHumanPlatformerPlayer(GraphicsContext gc,
                                           double px, double py,
                                           double width, double height,
                                           int facing, boolean crouching,
                                           boolean grounded) {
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
        double legTop = torsoBottom;
        if (crouching) {
            gc.strokeLine(-5 * scale, legTop,
                    -10 * scale, height - 4 * scale);
            gc.strokeLine(5 * scale, legTop,
                    10 * scale, height - 4 * scale);
        } else {
            gc.strokeLine(-5 * scale, legTop,
                    -7 * scale, height - 5 * scale);
            gc.strokeLine(5 * scale, legTop,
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

    private void drawAnchoredTree(GraphicsContext gc, double x, double baseY,
                                  double scale, Biome biome) {
        double trunkWidth = 10 * scale;
        double trunkHeight = 58 * scale;
        gc.setFill(biome.ground().deriveColor(0, 1, 0.58, 1));
        gc.fillRect(x - trunkWidth / 2, baseY - trunkHeight,
                trunkWidth, trunkHeight);
        gc.setFill(biome.accent());
        gc.fillOval(x - 30 * scale, baseY - 82 * scale,
                60 * scale, 42 * scale);
        gc.setFill(biome.platform());
        gc.fillOval(x - 20 * scale, baseY - 92 * scale,
                40 * scale, 34 * scale);
    }

    private void drawFlower(GraphicsContext gc, double x, double baseY,
                            double scale, Biome biome) {
        gc.setStroke(biome.accent());
        gc.setLineWidth(2);
        gc.strokeLine(x, baseY, x, baseY - 18 * scale);
        gc.setFill(Color.web("#ffd166"));
        gc.fillOval(x - 5 * scale, baseY - 24 * scale,
                10 * scale, 10 * scale);
    }

    private void drawBush(GraphicsContext gc, double x, double baseY,
                          double scale, Biome biome) {
        gc.setFill(biome.platform());
        gc.fillOval(x - 24 * scale, baseY - 18 * scale,
                20 * scale, 18 * scale);
        gc.fillOval(x - 12 * scale, baseY - 24 * scale,
                24 * scale, 24 * scale);
        gc.fillOval(x + 8 * scale, baseY - 17 * scale,
                19 * scale, 17 * scale);
    }

    private void drawCrate(GraphicsContext gc, double x, double baseY,
                           double scale, Biome biome) {
        double size = 34 * scale;
        gc.setFill(biome.ground().deriveColor(0, 1, 0.62, 1));
        gc.fillRect(x - size / 2, baseY - size, size, size);
        gc.setStroke(biome.accent());
        gc.setLineWidth(3);
        gc.strokeRect(x - size / 2, baseY - size, size, size);
        gc.strokeLine(x - size / 2, baseY - size,
                x + size / 2, baseY);
        gc.strokeLine(x + size / 2, baseY - size,
                x - size / 2, baseY);
    }

    private void drawCrystal(GraphicsContext gc, double x, double baseY,
                             double scale, Biome biome) {
        gc.setFill(biome.accent());
        gc.fillPolygon(
                new double[]{x - 14 * scale, x, x + 14 * scale},
                new double[]{baseY, baseY - 46 * scale, baseY},
                3);
        gc.setFill(biome.platform());
        gc.fillPolygon(
                new double[]{x - 6 * scale, x + 3 * scale, x + 8 * scale},
                new double[]{baseY, baseY - 34 * scale, baseY},
                3);
    }

    private void drawRock(GraphicsContext gc, double x, double baseY,
                          double scale, Biome biome) {
        gc.setFill(biome.ground().deriveColor(0, 1, 0.78, 1));
        gc.fillOval(x - 20 * scale, baseY - 22 * scale,
                40 * scale, 22 * scale);
        gc.setFill(biome.accent().deriveColor(0, 1, 1, 0.32));
        gc.fillOval(x - 10 * scale, baseY - 18 * scale,
                16 * scale, 8 * scale);
    }

    public void renderTakeoff(String planetName, double progress,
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
        double legProgress = 1 - smoothStep(
                0.28, 0.48, progress);
        drawSideViewShip(w / 2 + shake, y,
                scale, legProgress, enginesOn, shake);

        if (progress < 0.38) {
            double dustProgress = progress / 0.38;
            drawDustPuff(w / 2, groundY,
                    1 - dustProgress);
        }

        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.color(1, 1, 1, 0.95));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 22));
        gc.fillText("TAKING OFF FROM " + planetName.toUpperCase(),
                w / 2, h * 0.18);
        gc.restore();

        if (progress >= AnimationConfig.FADE_START) {
            double fade = (progress - AnimationConfig.FADE_START)
                    / (1 - AnimationConfig.FADE_START);
            gc.setFill(Color.web("#ffffff",
                    Math.max(0, Math.min(0.85, fade * 0.85))));
            gc.fillRect(0, 0, w, h);
        }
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

    private double smoothStep(double start, double end, double value) {
        double t = Math.max(0, Math.min(1,
                (value - start) / (end - start)));
        return t * t * (3 - 2 * t);
    }

    private void drawSideViewShip(double cx, double y,
                                  double scale, double legProgress,
                                  boolean enginesOn, double shake) {
        gc.save();
        gc.translate(cx + shake, y);
        gc.scale(scale, scale);

        double w = AnimationConfig.SHIP_WIDTH;
        double h = AnimationConfig.SHIP_HEIGHT;

        gc.setFill(AnimationConfig.SHIP_OUTLINE);
        gc.fillPolygon(
                new double[]{-w * 0.48, -w * 0.30, w * 0.30, w * 0.48,
                        w * 0.35, -w * 0.35},
                new double[]{-h * 0.10, -h * 0.48, -h * 0.48,
                        -h * 0.10, h * 0.38, h * 0.38},
                6);

        gc.setFill(AnimationConfig.SHIP_BODY);
        gc.fillPolygon(
                new double[]{-w * 0.40, -w * 0.24, w * 0.24, w * 0.40,
                        w * 0.28, -w * 0.28},
                new double[]{-h * 0.06, -h * 0.38, -h * 0.38,
                        -h * 0.06, h * 0.30, h * 0.30},
                6);

        gc.setFill(AnimationConfig.SHIP_LIGHT);
        gc.fillOval(-w * 0.12, -h * 0.31, w * 0.24, h * 0.20);
        gc.setFill(AnimationConfig.SHIP_OUTLINE);
        gc.fillOval(-w * 0.07, -h * 0.27, w * 0.14, h * 0.12);

        gc.setFill(AnimationConfig.SHIP_ACCENT);
        gc.fillRect(-w * 0.30, h * 0.02, w * 0.16, h * 0.08);
        gc.fillRect(w * 0.14, h * 0.02, w * 0.16, h * 0.08);

        if (enginesOn) {
            drawEngineFlame(0, h * 0.30,
                    AnimationConfig.ENGINE_FLAME_LENGTH);
        }

        if (legProgress > 0) {
            double legTop = h * 0.24;
            double legBottom = h * 0.24
                    + AnimationConfig.LANDING_LEG_LENGTH * legProgress;
            gc.setStroke(AnimationConfig.SHIP_OUTLINE);
            gc.setLineWidth(4);
            gc.strokeLine(-w * 0.24, legTop,
                    -w * 0.30, legBottom);
            gc.strokeLine(w * 0.24, legTop,
                    w * 0.30, legBottom);
            gc.setLineWidth(5);
            gc.strokeLine(-w * 0.38, legBottom,
                    -w * 0.22, legBottom);
            gc.strokeLine(w * 0.22, legBottom,
                    w * 0.38, legBottom);
        }
        gc.restore();
    }

    private void drawEngineFlame(double cx, double cy, double length) {
        gc.save();
        gc.setFill(AnimationConfig.FLAME_OUTER);
        gc.fillPolygon(
                new double[]{cx - 18, cx - 8, cx, cx + 8, cx + 18},
                new double[]{cy, cy + length * 0.62, cy + length,
                        cy + length * 0.62, cy},
                5);
        gc.setFill(AnimationConfig.FLAME_INNER);
        gc.fillPolygon(
                new double[]{cx - 8, cx, cx + 8},
                new double[]{cy, cy + length * 0.72, cy},
                3);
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

                double labelX = camera.toScreenX(p.getX());
                double labelY = camera.toScreenY(p.getY())
                        - p.getRadius() * camera.getZoom() - 18;
                gc.setFill(Color.color(1, 0.2, 0.2, 0.85));
                gc.setFont(javafx.scene.text.Font.font(
                        "Courier New", javafx.scene.text.FontWeight.BOLD, 11));
                gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
                gc.fillText("DANGER — LOCKED", labelX, labelY);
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

    private void drawGravityZone(CelestialBody body, Color baseColor, Ship ship) {
        double sx = camera.toScreenX(body.getX());
        double sy = camera.toScreenY(body.getY());
        double r  = body.getGravityRadius() * camera.getZoom();

        double dx      = ship.getX() - body.getX();
        double dy      = ship.getY() - body.getY();
        boolean inside = Math.sqrt(dx*dx + dy*dy) < body.getGravityRadius();

        Color ring = Color.color(baseColor.getRed(), baseColor.getGreen(),
                baseColor.getBlue(), inside ? 0.6 : 0.10);

        gc.setStroke(ring);
        gc.setLineWidth(inside ? 1.5 : 1.0);
        gc.setLineDashes(inside ? 0 : 6);
        gc.strokeOval(sx - r, sy - r, r*2, r*2);
        gc.setLineDashes(0);
    }

    private void drawSun() {
        double sx = camera.toScreenX(star.getX());
        double sy = camera.toScreenY(star.getY());
        double r  = star.getRadius() * camera.getZoom();

        gc.setFill(Color.color(1, 0.7, 0.1, 0.15));
        gc.fillOval(sx - r*2, sy - r*2, r*4, r*4);
        gc.setFill(Color.color(1, 0.8, 0.2, 0.25));
        gc.fillOval(sx - r*1.4, sy - r*1.4, r*2.8, r*2.8);

        if (sunImage != null) {
            gc.save();
            gc.beginPath();
            gc.arc(sx, sy, r, r, 0, 360);
            gc.clip();
            gc.drawImage(sunImage, sx - r, sy - r, r*2, r*2);
            gc.restore();
        } else {
            gc.setFill(Color.web("#ffe066"));
            gc.fillOval(sx - r, sy - r, r*2, r*2);
        }
    }
}