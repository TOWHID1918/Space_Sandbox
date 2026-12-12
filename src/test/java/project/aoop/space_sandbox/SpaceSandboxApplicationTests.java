package project.aoop.space_sandbox;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import project.aoop.space_sandbox.engine.GameState;
import project.aoop.space_sandbox.engine.GameStateManager;
import project.aoop.space_sandbox.entity.Planet;
import project.aoop.space_sandbox.entity.PlanetGate;
import project.aoop.space_sandbox.entity.Ship;
import project.aoop.space_sandbox.entity.SpaceReturnPoint;
import project.aoop.space_sandbox.platformer.PlatformerCamera;
import project.aoop.space_sandbox.platformer.PlatformerPlayer;
import project.aoop.space_sandbox.platformer.PlatformerProjectile;
import project.aoop.space_sandbox.platformer.Biome;
import project.aoop.space_sandbox.platformer.BiomeRegistry;
import project.aoop.space_sandbox.platformer.SeededLevelGenerator;
import project.aoop.space_sandbox.platformer.GeneratedLevel;
import project.aoop.space_sandbox.config.PhysicsConfig;
import project.aoop.space_sandbox.config.AnimationConfig;
import project.aoop.space_sandbox.platformer.LevelReachabilityRules;
import project.aoop.space_sandbox.platformer.PlatformerTile;

import javafx.scene.paint.Color;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SpaceSandboxApplicationTests {

	@Autowired
	private List<Planet> planets;

	@Test
	void contextLoads() {
	}

	@Test
	void pauseAndResumeRememberRunningState() {
		GameState state = new GameState();
		GameStateManager manager = new GameStateManager(state);

		state.setState(GameState.State.RUNNING);
		manager.pause();
		assertTrue(manager.isPaused());
		assertEquals(GameState.State.RUNNING, manager.getPreviousState());

		manager.resume();
		assertTrue(manager.isRunning());
		assertFalse(manager.isPaused());
	}

	@Test
	void planetHasGateAndGateDetectsCollision() {
		Planet planet = new Planet("Test", 100, 20, 500, 500, 1000, Color.GRAY, true);
		PlanetGate gate = planet.getGate();
		gate.update(100, 200,
				100 + PhysicsConfig.PLANET_GATE_OFFSET, 200);

		assertTrue(gate.contains(
				100 + PhysicsConfig.PLANET_GATE_OFFSET, 200));
		assertTrue(gate.contains(
				100 + PhysicsConfig.PLANET_GATE_OFFSET
						+ PhysicsConfig.PLANET_GATE_COLLISION_RADIUS,
				200));
		assertFalse(gate.contains(500, 500));

		gate.disarm();
		gate.update(100, 200, 110, 200);
		assertFalse(gate.contains(110, 200));

		gate.update(100, 200,
				100 + PhysicsConfig.PLANET_GATE_OFFSET
						+ PhysicsConfig.GATE_REARM_DISTANCE,
				200);
		assertTrue(gate.hasMovedAway());
		gate.update(100, 200,
				100 + PhysicsConfig.PLANET_GATE_OFFSET,
				200);
		assertFalse(gate.isDisarmed());
		assertTrue(gate.contains(
				100 + PhysicsConfig.PLANET_GATE_OFFSET, 200));
	}

	@Test
	void spaceReturnPointRestoresShipPositionAndMotion() {
		Planet planet = new Planet("Earth", 100, 20, 500, 500, 1000, Color.GRAY);
		Ship ship = new Ship();
		ship.setX(250);
		ship.setY(-300);
		ship.setVx(4);
		ship.setVy(-2);
		ship.setAngle(1.25);

		SpaceReturnPoint point = SpaceReturnPoint.from(planet, ship);
		ship.setX(0);
		ship.setY(0);
		ship.setVx(0);
		ship.setVy(0);
		point.restore(ship);

		assertEquals("Earth", point.planetId());
		assertEquals(250, ship.getX());
		assertEquals(-300, ship.getY());
		assertEquals(4, ship.getVx());
		assertEquals(-2, ship.getVy());
		assertEquals(1.25, ship.getAngle());
	}

	@Test
	void platformerProjectileMovesAndExpires() {
		PlatformerProjectile projectile =
				new PlatformerProjectile(10, 20, 100, 0, 0.25);

		projectile.update(0.1);
		assertEquals(20, projectile.getX());
		projectile.update(0.2);
		assertTrue(projectile.isExpired());
	}

	@Test
	void platformerProjectileStaysAliveUntilScreenEdge() {
		PlatformerProjectile projectile =
				new PlatformerProjectile(100, 20, 100, 0);

		projectile.update(0.1, 0, 500);
		assertFalse(projectile.isExpired());

		projectile.update(4.0, 0, 500);
		assertTrue(projectile.isExpired());
	}

	@Test
	void platformerCameraClampsToLevelBounds() {
		PlatformerCamera camera = new PlatformerCamera(1280, 720);
		PlatformerPlayer player = new PlatformerPlayer(1750, 540);
		player.setFacing(1);

		camera.follow(player, 1800, 1.0);

		assertEquals(520, camera.getX());
	}

	@Test
	void allEightPlanetBiomesAreRegisteredAndDistinct() {
		String[] planetNames = {
			"Earth", "Venus", "Mercury", "Mars",
			"Jupiter", "Saturn", "Uranus", "Neptune"
		};

		for (String name : planetNames) {
			assertEquals(name, BiomeRegistry.forPlanet(name).name());
		}
		assertEquals(8, BiomeRegistry.all().size());
	}

	@Test
	void exactlyEightPlanetsHaveGates() {
		List<Planet> gated = planets.stream()
				.filter(planet -> planet.getGate() != null)
				.toList();
		Set<String> gatedNames = gated.stream()
				.map(Planet::getName)
				.collect(Collectors.toSet());

		assertEquals(8, gated.size());
		assertEquals(Set.of("Earth", "Venus", "Mercury", "Mars",
				"Jupiter", "Saturn", "Uranus", "Neptune"), gatedNames);
	}

	@Test
	void seededLevelIsIdenticalAndUsesTargetLengthFormula() {
		Biome biome = BiomeRegistry.forPlanet("Mars");
		SeededLevelGenerator generator = new SeededLevelGenerator();

		GeneratedLevel first = generator.generate(biome);
		GeneratedLevel second = generator.generate(biome);

		assertEquals(first, second);
		assertEquals(
				PhysicsConfig.PLATFORMER_MAX_SPEED
						* PhysicsConfig.TARGET_LEVEL_TIME_SECONDS
						* PhysicsConfig.LEVEL_LENGTH_JUMP_FACTOR,
				PhysicsConfig.LEVEL_LENGTH);
		assertEquals(PhysicsConfig.LEVEL_LENGTH, first.width());
	}

	@Test
	void crouchingPreservesPlatformerPlayerFeetPosition() {
		PlatformerPlayer player = new PlatformerPlayer(100, 500);

		double feetY = player.getY() + player.getHeight();
		player.setCrouching(true);
		assertEquals(feetY, player.getY() + player.getHeight());

		player.setCrouching(false);
		assertEquals(feetY, player.getY() + player.getHeight());
	}

	@Test
	void landingAndTakeoffAnimationsUseThreeSecondDurations() {
		assertEquals(3.0, AnimationConfig.LANDING_DURATION_SECONDS);
		assertEquals(3.0, AnimationConfig.TAKEOFF_DURATION_SECONDS);
	}

	@Test
	void allPlanetLevelsPassReachabilityValidation() {
		SeededLevelGenerator generator = new SeededLevelGenerator();
		for (Biome biome : BiomeRegistry.all()) {
			GeneratedLevel level = generator.generate(biome);
			assertTrue(
					LevelReachabilityRules.validate(level).isEmpty(),
					"Reachability failures for " + biome.name()
							+ ": " + LevelReachabilityRules.validate(level));
		}
	}

	@Test
	void everyDecorationIsAnchoredAndPlatformsAreSupported() {
		SeededLevelGenerator generator = new SeededLevelGenerator();

		for (Biome biome : BiomeRegistry.all()) {
			GeneratedLevel level = generator.generate(biome);
			assertTrue(PhysicsConfig.LEDGE_MIN_THICKNESS >= 48,
					"Chunky ledges must have a body");

			for (var decoration : level.decorations()) {
				double surfaceY = standableSurfaceAt(level, decoration.x());
				assertTrue(surfaceY < level.height(),
						biome.name() + " decoration " + decoration.kind()
								+ " has no standable surface");
				assertTrue(Math.abs(decoration.y() - surfaceY)
								<= PhysicsConfig.ANCHOR_TOLERANCE,
						biome.name() + " decoration " + decoration.kind()
								+ " is floating");
			}

			for (var platform : level.tiles()) {
				if (platform.kind() != PlatformerTile.Kind.PLATFORM) continue;
				assertTrue(platform.supported(),
						biome.name() + " platform at x=" + platform.x()
								+ " lacks support metadata");
				assertTrue(hasVisibleSupport(level, platform),
						biome.name() + " platform at x=" + platform.x()
								+ " lacks a support or tapered connection");
			}
		}
	}

	private static double standableSurfaceAt(
			GeneratedLevel level, double x) {
		double surface = level.height();
		for (var tile : level.tiles()) {
			if (tile.kind() == PlatformerTile.Kind.GROUND
					|| tile.kind() == PlatformerTile.Kind.PLATFORM) {
				if (x >= tile.x() && x <= tile.x() + tile.width()) {
					surface = Math.min(surface, tile.y());
				}
			}
		}
		return surface;
	}

	private static boolean hasVisibleSupport(
			GeneratedLevel level, PlatformerTile platform) {
		for (var below : level.tiles()) {
			if (below.y() <= platform.y() + 0.001) continue;
			if (below.kind() == PlatformerTile.Kind.GROUND
					|| below.kind() == PlatformerTile.Kind.PLATFORM) {
				double overlapStart = Math.max(platform.x(), below.x());
				double overlapEnd = Math.min(
						platform.x() + platform.width(),
						below.x() + below.width());
				if (overlapEnd > overlapStart) {
					return true;
				}
			}
		}
		return false;
	}

}
