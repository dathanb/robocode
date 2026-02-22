package jedaway;

import org.apache.commons.math3.geometry.euclidean.twod.Vector2D;

import java.io.PrintStream;

/**
 * Constructs a slope field that guides a tank toward a clockwise circular path around the center of the battlefield.
 */
public class CircularPath {
    private final double projectionDistance;
    private final double battlefieldWidth;
    private final double battlefieldHeight;
    private final double radius;
    private final Vector2D centroid;
    private PrintStream logger = new PrintStream(new NullOutputStream());

    /**
     * Creatae a circuar path plan.
     *
     * @param radius The radius of the circle the path should trace.
     */
    public CircularPath(double battlefieldWidth, double battlefieldHeight, double radius) {
        this.battlefieldWidth = battlefieldWidth;
        this.battlefieldHeight = battlefieldHeight;
        this.radius = radius;
        this.centroid = new Vector2D(battlefieldWidth / 2, battlefieldHeight / 2);
        this.projectionDistance = calculateProjectionDistance();
    }

    /**
     * Calculate the heading the tank should take to follow the path.
     * The algorithm is roughly
     * 1. Find the closest point on the circle to the tank's current coordinates.
     * 2. Calculate the tangent vector to the circle at that point.
     * 3. Project that vector out some distance.
     * 4. Navigate the tank toward that projected point.
     * @return The heading the tank should adopt, in the battlefield coordinate system.
     */
    public double getHeading(Vector2D tankCoordinates) {
        logger.printf("Tank coordinates: %s%n", tankCoordinates);
        Vector2D closestPointOnCircle = findClosestPointOnCircle(tankCoordinates);
        logger.printf("Closest point on circle: %s%n", closestPointOnCircle);
        Vector2D tangentVector = getTangentVectorAt(closestPointOnCircle);
        logger.printf("Tangent vector: %s%n", tangentVector);
        Vector2D targetPoint = closestPointOnCircle.add(tangentVector.scalarMultiply(projectionDistance));
        logger.printf("Target point: %s%n", targetPoint);

        // now the vector from the tank to the closest circle point and the vector from the circle point to the projected tangent point
        // make a right triangle. The heading from the tank to the projected point can be found with arctan.
        double adjacentSideLength = tankCoordinates.subtract(closestPointOnCircle).getNorm();
        double oppositeSideLength = targetPoint.subtract(closestPointOnCircle).getNorm();
        double interiorAngle = Math.atan2(oppositeSideLength, adjacentSideLength);
        logger.printf("Interior angle: %f%n", interiorAngle);

        // Now get the heading from the tank to the centroid
        Vector2D vectorToCenter = centroid.subtract(tankCoordinates);
        double centerHeading = Math.atan2(vectorToCenter.getY(), vectorToCenter.getX());
        logger.printf("Center heading: %f%n", centerHeading);
        double targetHeading = centerHeading - interiorAngle;
        logger.printf("Target heading (Euclidean): %f%n", targetHeading);

        double battlefieldRadians = CoordinateUtils.toBattlefieldRadians(targetHeading);
        logger.printf("Target heading (Battlefield): %f%n", battlefieldRadians);

        return battlefieldRadians;
    }

    private double calculateProjectionDistance() {
        double semimajorLength = Math.min(battlefieldWidth / 2, battlefieldHeight / 2);
        return (semimajorLength - radius) / 2;
    }

    private Vector2D findClosestPointOnCircle(Vector2D tankCoordinates) {
        return tankCoordinates.subtract(centroid).normalize().scalarMultiply(radius).add(centroid);
    }

    private Vector2D getTangentVectorAt(Vector2D closestPointOnCircle) {
        Vector2D radiusVector = closestPointOnCircle.subtract(centroid);
        // the tangent vector is just a 90 degree counter-clockwise rotation of the radiusVector
        return new Vector2D(-1 * radiusVector.getY(), radiusVector.getX()).normalize();
    }

    public void setLogger(PrintStream logger) {
        this.logger = logger;
    }
}
