package project.aoop.space_sandbox.platformer;

import project.aoop.space_sandbox.config.PhysicsConfig;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Reuses inactive platformer laser instances.
 */
public class LaserPool {

    private final Deque<PlatformerLaser> available = new ArrayDeque<>();
    private final List<PlatformerLaser> active = new ArrayList<>();

    public LaserPool() {
        this(PhysicsConfig.PLATFORMER_LASER_POOL_SIZE);
    }

    public LaserPool(int initialSize) {
        for (int i = 0; i < initialSize; i++) {
            available.add(new PlatformerLaser());
        }
    }

    public PlatformerLaser acquire(double originX, double originY,
                                   double targetX, double targetY) {
        return acquire(originX, originY, targetX, targetY,
                PhysicsConfig.PLATFORMER_LASER_DAMAGE);
    }

    public PlatformerLaser acquire(double originX, double originY,
                                   double targetX, double targetY, int damage) {
        PlatformerLaser laser = available.poll();
        if (laser == null) laser = new PlatformerLaser();
        laser.reset(originX, originY, targetX, targetY, damage);
        active.add(laser);
        return laser;
    }

    public void release(PlatformerLaser laser) {
        if (laser == null || !laser.isActive()) return;
        laser.deactivate();
        active.remove(laser);
        available.offer(laser);
    }

    public void clear() {
        for (PlatformerLaser laser : List.copyOf(active)) {
            release(laser);
        }
    }

    public List<PlatformerLaser> getActive() {
        return List.copyOf(active);
    }
}
