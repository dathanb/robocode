package jedaway;

import org.apache.commons.math3.geometry.euclidean.twod.Vector2D;
import robocode.AdvancedRobot;
import robocode.TurnCompleteCondition;

import java.awt.*;

public class Dummy extends AdvancedRobot {
    private double targetRadius = 36; // default to the width of the tank; really tight circle
    private static final double TURN_INCREMENT = 0.1;

    @Override
    public void run() {
        setBodyColor(new Color(0, 200, 0));
        setGunColor(new Color(0, 150, 50));
        setRadarColor(new Color(0, 100, 100));
        setBulletColor(new Color(255, 255, 100));
        setScanColor(new Color(255, 200, 200));

        planPath();

        /*
        Plan:
            Go around the middle of the map in a circle of radius `radius`.
         */
        while (true) {
            setHeading();
            setAhead(40000);
            waitFor(new TurnCompleteCondition(this));
            out.println("Turn completed");


        }
    }

    private void planPath() {
        double height = getBattleFieldHeight();
        double width = getBattleFieldWidth();
        double maxRadius = Math.min(height/2, width/2);
        // let's do a circle roughly 2/3 of the available radius
        targetRadius = maxRadius * 0.666;
    }

    private void setHeading() {
        Vector2D currentPosition = new Vector2D(getX(), getY());
        out.printf("Current position: %s%n", currentPosition);

        // move perpendicular to the middle of the battlefield, counter-clockwise
        // but if we're closer to the middle of the battlefield than our target radius, angle outward just a bit
        // and if we're closer to the edge of the battlefield tha our target radius, angle inward just a bit.
        out.printf("Battlefield size: %f X %f%n", getBattleFieldWidth(), getBattleFieldHeight());
        Vector2D battlefieldCenter = new Vector2D(getBattleFieldWidth() / 2, getBattleFieldHeight() / 2);
        out.printf("Battlefield center: %s%n", battlefieldCenter);
        out.printf("Current tank position: (%f, %f)%n", getX(), getY());


        // calculate the vector from the tank to the origin (middle of the battlefield)
        Vector2D vectorToCenter = battlefieldCenter.subtract(currentPosition);
        out.printf("Vector to center: %s%n", vectorToCenter);
        out.printf("Normalize vector to center: %s%n", vectorToCenter.normalize());

        // and normalize it
        double currentRadius = vectorToCenter.getNorm();
        vectorToCenter = vectorToCenter.normalize();
        out.printf("Current radius from center: %f%n", currentRadius);
        out.printf("Target radius: %f%n", targetRadius);

        // 90 degree clockwise rotation; that's the vector we want to follow to circle around the center
        var perpendicularVector = new Vector2D(vectorToCenter.getY(), -1 * vectorToCenter.getX());
        out.printf("Perpendicular vector:  %s%n", perpendicularVector);

        // determine the radian orientation of that vector
        double targetHeadingRads = Math.atan2(perpendicularVector.getY(), perpendicularVector.getX());
        out.printf("Target heading rads: %f%n", targetHeadingRads);
        // Math.atan2 gives radians in a normal polar coordinate theta context, where
        // 0 is the positive x axis -- east
        // pi/2 is the positive y axis -- north
        // pi is the negative x axis -- west
        // 3*pi/2 is the negative y axis -- south
        // But the robocode heading uses a compass orientation:
        // 0 is the positive y axis -- north
        // pi/2 is the positive x axis -- east
        // pi is the negative y axis -- south
        // 3*pi/2 is the negative x axis -- west
        // So we need to translate between the two.
        // first, reverse the orientation
        targetHeadingRads = -1 * targetHeadingRads;
        // now targetHeadingRads measures radians clockwise from the positive X axis
        // so add pi/2 to align axes
        targetHeadingRads += Math.PI / 2;
        // now the negative X axis is -PI/2 instead of 3*PI/2; let's add 2*PI to get everything positive
        targetHeadingRads += 2* Math.PI;
        // and now clamp to the range [0,PI>
        targetHeadingRads -= 2*Math.PI * Math.floor(targetHeadingRads / (2*Math.PI));
        out.printf("Target heading (robocode coordinate space): %f%n", targetHeadingRads);

        // calculate the difference between the planned vector heading and our current heading
        double heading = getHeadingRadians();
        out.printf("Current heading: %f%n", heading);
        double headingDiff = heading - targetHeadingRads;
        out.printf("Diff between current and target heading: %f%n", headingDiff);

        // tweak that based on whether we're closer or farther away than our target radius
        if (currentRadius > targetRadius) {
            headingDiff -= 0.01;
            out.printf("We're farther away (%f) than we want to be (%f); tweaking the heading: %f%n", currentRadius, targetRadius, headingDiff);
        } else if (currentRadius < targetRadius) {
            headingDiff += 0.01;
            out.printf("We're closer (%f) than we want to be (%f); tweaking the heading: %f%n", currentRadius, targetRadius, headingDiff);
        }

        // we run into a bad situation where when we hit a wall the tweaked angle isn't enough to get us off the wall.
        // TODO: detect when we're on a wall as a special case and just turn to move away from the wall

        setTurnLeftRadians(headingDiff * TURN_INCREMENT);
    }


    /**
     * States that the Dummy can be in.
     */
    enum State {
        BATTLE_STARTED,
        RUNNING,
        BATTLE_ENDED,
    }
}

