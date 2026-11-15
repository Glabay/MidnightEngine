package dev.midnightcoder.engine.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Boundary} random position generation.
 */
@DisplayName("Boundary Tests")
class BoundaryTest {

    @Test
    @DisplayName("Random position is within bounds")
    void randomPositionWithinBounds() {
        Boundary boundary = new Boundary(new Vec2i(0, 0), new Vec2i(100, 100));
        for (int i = 0; i < 1000; i++) {
            Vec2i pos = boundary.getRandomPosition();
            assertTrue(pos.getX() >= 0 && pos.getX() < 100,
                "X should be in [0, 100), got " + pos.getX());
            assertTrue(pos.getY() >= 0 && pos.getY() < 100,
                "Y should be in [0, 100), got " + pos.getY());
        }
    }

    @Test
    @DisplayName("Random position covers range")
    void randomPositionCoversRange() {
        Boundary boundary = new Boundary(new Vec2i(0, 0), new Vec2i(10, 10));
        boolean[] xSeen = new boolean[10];
        boolean[] ySeen = new boolean[10];
        for (int i = 0; i < 10000; i++) {
            Vec2i pos = boundary.getRandomPosition();
            xSeen[pos.getX()] = true;
            ySeen[pos.getY()] = true;
        }
        for (int i = 0; i < 10; i++) {
            assertTrue(xSeen[i], "X value " + i + " should have been seen");
            assertTrue(ySeen[i], "Y value " + i + " should have been seen");
        }
    }

    @Test
    @DisplayName("Boundary with negative coordinates")
    void negativeCoordinates() {
        Boundary boundary = new Boundary(new Vec2i(-50, -50), new Vec2i(50, 50));
        for (int i = 0; i < 1000; i++) {
            Vec2i pos = boundary.getRandomPosition();
            assertTrue(pos.getX() >= -50 && pos.getX() < 50);
            assertTrue(pos.getY() >= -50 && pos.getY() < 50);
        }
    }
}
