package dev.midnightcoder.engine.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Vec2i} vector operations and distance calculation.
 */
@DisplayName("Vec2i Tests")
class Vec2iTest {

    @Nested
    @DisplayName("Construction")
    class Construction {

        @Test
        @DisplayName("Default constructor creates (0, 0)")
        void defaultConstructor() {
            Vec2i vec = new Vec2i();
            assertEquals(0, vec.getX());
            assertEquals(0, vec.getY());
        }

        @Test
        @DisplayName("Parameterized constructor sets values")
        void parameterizedConstructor() {
            Vec2i vec = new Vec2i(3, 4);
            assertEquals(3, vec.getX());
            assertEquals(4, vec.getY());
        }

        @Test
        @DisplayName("Copy constructor copies values")
        void copyConstructor() {
            Vec2i original = new Vec2i(5, 10);
            Vec2i copy = new Vec2i(original);
            assertEquals(5, copy.getX());
            assertEquals(10, copy.getY());
        }
    }

    @Nested
    @DisplayName("Addition")
    class Addition {

        @Test
        @DisplayName("Add vector modifies in place")
        void addVector() {
            Vec2i vec = new Vec2i(1, 2);
            vec.add(new Vec2i(3, 4));
            assertEquals(4, vec.getX());
            assertEquals(6, vec.getY());
        }

        @Test
        @DisplayName("AddX modifies x coordinate")
        void addX() {
            Vec2i vec = new Vec2i(5, 10);
            vec.addX(3);
            assertEquals(8, vec.getX());
            assertEquals(10, vec.getY());
        }

        @Test
        @DisplayName("AddY modifies y coordinate")
        void addY() {
            Vec2i vec = new Vec2i(5, 10);
            vec.addY(3);
            assertEquals(5, vec.getX());
            assertEquals(13, vec.getY());
        }

        @Test
        @DisplayName("Add returns self for chaining")
        void addReturnsSelf() {
            Vec2i vec = new Vec2i(1, 2);
            assertSame(vec, vec.add(new Vec2i(3, 4)));
        }
    }

    @Nested
    @DisplayName("Subtraction")
    class Subtraction {

        @Test
        @DisplayName("Subtract vector modifies in place")
        void subtractVector() {
            Vec2i vec = new Vec2i(5, 10);
            vec.subtract(new Vec2i(3, 4));
            assertEquals(2, vec.getX());
            assertEquals(6, vec.getY());
        }

        @Test
        @DisplayName("Subtract returns self for chaining")
        void subtractReturnsSelf() {
            Vec2i vec = new Vec2i(5, 10);
            assertSame(vec, vec.subtract(new Vec2i(3, 4)));
        }
    }

    @Nested
    @DisplayName("Set operations")
    class SetOperations {

        @Test
        @DisplayName("Set updates both coordinates")
        void set() {
            Vec2i vec = new Vec2i(1, 2);
            vec.set(10, 20);
            assertEquals(10, vec.getX());
            assertEquals(20, vec.getY());
        }

        @Test
        @DisplayName("SetX updates x and returns self")
        void setX() {
            Vec2i vec = new Vec2i(1, 2);
            assertSame(vec, vec.setX(5));
            assertEquals(5, vec.getX());
            assertEquals(2, vec.getY());
        }

        @Test
        @DisplayName("SetY updates y and returns self")
        void setY() {
            Vec2i vec = new Vec2i(1, 2);
            assertSame(vec, vec.setY(5));
            assertEquals(1, vec.getX());
            assertEquals(5, vec.getY());
        }
    }

    @Nested
    @DisplayName("Distance calculation")
    class DistanceCalculation {

        @Test
        @DisplayName("Distance from point to itself is 0")
        void distanceToSelfIsZero() {
            Vec2i vec = new Vec2i(5, 5);
            assertEquals(0.0, Vec2i.getDistance(vec, vec), 0.001);
        }

        @Test
        @DisplayName("Horizontal distance")
        void horizontalDistance() {
            Vec2i v1 = new Vec2i(0, 0);
            Vec2i v2 = new Vec2i(10, 0);
            assertEquals(10.0, Vec2i.getDistance(v1, v2), 0.001);
        }

        @Test
        @DisplayName("Vertical distance")
        void verticalDistance() {
            Vec2i v1 = new Vec2i(0, 0);
            Vec2i v2 = new Vec2i(0, 10);
            assertEquals(10.0, Vec2i.getDistance(v1, v2), 0.001);
        }

        @Test
        @DisplayName("Diagonal distance (3-4-5 triangle)")
        void diagonalDistance345() {
            Vec2i v1 = new Vec2i(0, 0);
            Vec2i v2 = new Vec2i(3, 4);
            assertEquals(5.0, Vec2i.getDistance(v1, v2), 0.001);
        }

        @Test
        @DisplayName("Distance is symmetric")
        void distanceIsSymmetric() {
            Vec2i v1 = new Vec2i(1, 2);
            Vec2i v2 = new Vec2i(5, 6);
            assertEquals(
                Vec2i.getDistance(v1, v2),
                Vec2i.getDistance(v2, v1),
                0.001
            );
        }

        @Test
        @DisplayName("Distance with negative coordinates")
        void distanceWithNegativeCoords() {
            Vec2i v1 = new Vec2i(-3, -4);
            Vec2i v2 = new Vec2i(3, 4);
            assertEquals(10.0, Vec2i.getDistance(v1, v2), 0.001);
        }
    }

    @Nested
    @DisplayName("Equality")
    class Equality {

        @Test
        @DisplayName("Equal vectors return true")
        void equalVectors() {
            Vec2i v1 = new Vec2i(5, 10);
            Vec2i v2 = new Vec2i(5, 10);
            assertTrue(v1.equals(v2));
        }

        @Test
        @DisplayName("Different vectors return false")
        void differentVectors() {
            Vec2i v1 = new Vec2i(5, 10);
            Vec2i v2 = new Vec2i(5, 11);
            assertFalse(v1.equals(v2));
        }

        @Test
        @DisplayName("Comparing with null returns false")
        void comparingWithNull() {
            Vec2i vec = new Vec2i(5, 10);
            assertFalse(vec.equals(null));
        }

        @Test
        @DisplayName("Comparing with different type returns false")
        void comparingWithDifferentType() {
            Vec2i vec = new Vec2i(5, 10);
            assertFalse(vec.equals("not a vector"));
        }
    }

    @Nested
    @DisplayName("Width and Height aliases")
    class WidthHeightAliases {

        @Test
        @DisplayName("getWidth returns x")
        void getWidthReturnsX() {
            Vec2i vec = new Vec2i(10, 20);
            assertEquals(10, vec.getWidth());
        }

        @Test
        @DisplayName("getHeight returns y")
        void getHeightReturnsY() {
            Vec2i vec = new Vec2i(10, 20);
            assertEquals(20, vec.getHeight());
        }
    }

    @Nested
    @DisplayName("ToString")
    class ToString {

        @Test
        @DisplayName("ToString format is (x y)")
        void toStringFormat() {
            Vec2i vec = new Vec2i(3, 4);
            assertEquals("(3 4)", vec.toString());
        }
    }
}
