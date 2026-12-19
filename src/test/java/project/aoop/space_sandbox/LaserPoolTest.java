package project.aoop.space_sandbox;

import org.junit.jupiter.api.Test;
import project.aoop.space_sandbox.platformer.LaserPool;
import project.aoop.space_sandbox.platformer.PlatformerLaser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaserPoolTest {

    @Test
    void poolReusesReleasedLaserAndUpdatesStraightLineMovement() {
        LaserPool pool = new LaserPool(1);

        PlatformerLaser first = pool.acquire(0, 0, 100, 0);
        pool.release(first);
        PlatformerLaser reused = pool.acquire(10, 10, 10, 110);

        assertSame(first, reused);
        assertTrue(reused.isActive());
        assertEquals(0, reused.getVx());
        assertTrue(reused.getVy() > 0);

        double startY = reused.getY();
        reused.update(0.1);
        assertEquals(startY + reused.getVy() * 0.1, reused.getY(), 0.0001);
    }
}
