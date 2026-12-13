package project.aoop.space_sandbox.entity;

import javafx.scene.paint.Color;
import project.aoop.space_sandbox.config.PhysicsConfig;

public class Planet extends CelestialBody {

    private final double semiMajorAxis;  // longest radius of ellipse
    private final double semiMinorAxis;  // shortest radius of ellipse
    private final double orbitalPeriod;  // seconds for one full orbit
    private final Color  color;          // fallback if no texture
    private double orbitalAngle = 0;     // current position on orbit
    private final PlanetGate gate;

    public Planet(String name, double mass, double radius,
                  double semiMajorAxis, double semiMinorAxis,
                  double orbitalPeriod, Color color) {
        this(name, mass, radius, semiMajorAxis, semiMinorAxis,
                orbitalPeriod, color, false);
    }

    public Planet(String name, double mass, double radius,
                  double semiMajorAxis, double semiMinorAxis,
                  double orbitalPeriod, Color color, boolean hasGate) {
        this(name, mass, radius, semiMajorAxis, semiMinorAxis,
                orbitalPeriod, color, hasGate, 0);
    }

    public Planet(String name, double mass, double radius,
                  double semiMajorAxis, double semiMinorAxis,
                  double orbitalPeriod, Color color, boolean hasGate,
                  double initialOrbitalAngle) {
        super(name, mass, radius);
        this.semiMajorAxis = semiMajorAxis;
        this.semiMinorAxis = semiMinorAxis;
        this.orbitalPeriod = orbitalPeriod;
        this.color         = color;
        this.orbitalAngle  = initialOrbitalAngle;
        this.gate          = hasGate
                ? new PlanetGate(
                        PhysicsConfig.PLANET_GATE_COLLISION_RADIUS,
                        radius + PhysicsConfig.PLANET_GATE_OFFSET,
                        0)
                : null;
    }

    public double getSemiMajorAxis()       { return semiMajorAxis; }
    public double getSemiMinorAxis()       { return semiMinorAxis; }
    public double getOrbitalPeriod()       { return orbitalPeriod; }
    public Color  getColor()               { return color; }
    public double getOrbitalAngle()        { return orbitalAngle; }
    public void   setOrbitalAngle(double a) { this.orbitalAngle = a; }
    public PlanetGate getGate()             { return gate; }
}