package jedaway;

import org.apache.commons.math3.util.MathUtils;

/**
 * Utilities to handle translating between the classic Euclidean coordinate system and the battlefield
 * coordinate system. Primarily that means translating from the polar angular system to the battlefield
 * angular system.
 */
public class CoordinateUtils {
    /**
     * Convert the given Euclidean angle to a battlefield coordinate system angle.
     * @param euclideanRadians the angle in the Euclidean coordinate system
     * @return the battlefield angle, in the range [-PI, PI]
     */
    public static double toBattlefieldRadians(double angle) {
        angle = -1 * angle;
        // now `angle` measures radians clockwise from the positive X axis
        // so add pi/2 to align axes
        angle += Math.PI / 2;
        // and now normalize to the range [-PI, PI]
        return MathUtils.normalizeAngle(angle, 0);
    }

    /**
     * Convert the given battlefield angle to Euclidean coordinate system angle.
     * @return the Euclidean angle, in the range [-PI, PI]
     */
    public static double toEuclideanRadians(double battlefieldRadians) {
        throw new RuntimeException("Not implemented yet");
    }

    /**
     * Returns the absolute angle angle relative to the reference angle. i.e., return the amount you need to add to the reference angle to achieve
     * an angle _congruent_ with the absolute angle, clamped to the range [-PI, PI].
     */
    public static double getRelativeAngle(double absolute, double reference) {
        return MathUtils.normalizeAngle(absolute, reference) - reference;
    }
}
