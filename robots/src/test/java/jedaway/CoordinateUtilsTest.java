package jedaway;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import static org.junit.jupiter.api.Assertions.*;

class CoordinateUtilsTest {
    @Test
    public void testToBattlefieldRadians() {
        assertEquals(0, CoordinateUtils.toBattlefieldRadians(Math.PI / 2), 0.01, "Positive Y axis in Euclidean coordinates should be 0 in battlefield coordinates");
        assertEquals(Math.PI / 2, CoordinateUtils.toBattlefieldRadians(0), 0.01, "X axis in Euclidean coordinates should be PI/2 in battlefield coordinates");
        assertEquals(-1 * Math.PI, CoordinateUtils.toBattlefieldRadians(3 * Math.PI / 2), 0.01, "Negative Y axis in Euclidean coordinates should be -PI in battlefield coordinates");
        assertEquals(-1 * Math.PI / 2, CoordinateUtils.toBattlefieldRadians(Math.PI), 0.01, "Negative X axis in Euclidean coordinates should be -PI/2 in battlefield coordinates");
        assertEquals(-1 * Math.PI / 2, CoordinateUtils.toBattlefieldRadians(-1 * Math.PI), 0.01, "Negative X axis in Euclidean coordinates should be -PI/2 in battlefield coordinates");
    }

    @Test
    public void getGetRelativeAngle() {
        assertEquals(-1 * Math.PI, CoordinateUtils.getRelativeAngle(Math.PI, 0), 0.01);
        assertEquals(Math.PI/2, CoordinateUtils.getRelativeAngle(Math.PI, Math.PI/2), 0.01);
    }

}