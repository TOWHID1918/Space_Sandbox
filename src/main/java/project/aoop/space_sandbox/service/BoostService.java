package project.aoop.space_sandbox.service;

import org.springframework.stereotype.Service;
import project.aoop.space_sandbox.config.PhysicsConfig;

/** Shared fuel tank for held boost and the evasive-drift ability. */
@Service
public class BoostService {

    public static final double MIN_TO_START = 0.25;
    private double fuel = 1.0; // 0..1
    private boolean active;
    private boolean held;
    private double evasiveCooldown;
    private double burstTimer;

    public void setHeld(boolean held) {
        this.held = held;
        if (held) {
            if (!active && fuel >= MIN_TO_START) active = true;
        } else {
            active = false;
        }
    }

    public void toggle() {
        if (active) {
            active = false;
            held = false;
        } else if (fuel >= MIN_TO_START) {
            active = true;
            held = true;
        }
    }

    public void update(double dt) {
        if (evasiveCooldown > 0) evasiveCooldown = Math.max(0, evasiveCooldown - dt);
        if (burstTimer > 0) burstTimer = Math.max(0, burstTimer - dt);
        if (held && !active && fuel >= MIN_TO_START) active = true;
        if (active) {
            fuel = Math.max(0, fuel - dt / PhysicsConfig.BOOST_DURATION);
            if (fuel <= 0) active = false;
        } else if (fuel < 1.0) {
            fuel = Math.min(1.0, fuel + dt / PhysicsConfig.BOOST_REFUEL_TIME);
        }
    }

    public boolean tryEvasiveDodge() {
        if (evasiveCooldown > 0 || fuel < PhysicsConfig.EVASIVE_FUEL_COST) return false;
        fuel -= PhysicsConfig.EVASIVE_FUEL_COST;
        evasiveCooldown = PhysicsConfig.EVASIVE_COOLDOWN;
        burstTimer = PhysicsConfig.EVASIVE_BURST_DURATION;
        return true;
    }

    public void reset() {
        fuel = 1.0;
        active = false;
        held = false;
        evasiveCooldown = 0;
        burstTimer = 0;
    }

    public boolean isActive() { return active; }
    public boolean isEvasiveActive() { return burstTimer > 0; }
    public boolean isReady()  { return !active && fuel >= MIN_TO_START; }
    public boolean isEvasiveReady() {
        return evasiveCooldown <= 0 && fuel >= PhysicsConfig.EVASIVE_FUEL_COST;
    }
    public double  getFuel()  { return fuel; }
    public double  getEvasiveCooldown() { return evasiveCooldown; }
}