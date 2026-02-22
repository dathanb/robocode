package jedaway;

import org.apache.commons.math3.geometry.euclidean.twod.Vector2D;
import robocode.AdvancedRobot;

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
            out.println();
            setHeading();
            setAhead(40000);
            execute();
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
        CircularPath circularPath = new CircularPath(getBattleFieldWidth(), getBattleFieldHeight(), targetRadius);
        circularPath.setLogger(out);
        double heading = circularPath.getHeading(new Vector2D(getX(), getY()));

        // we can't tell the tank to go a direction, we tell the tank to turn left or right.
        // So calculate the amount we need to modify our current heading to go the desired direction.
        // To avoid weird
        double currentHeading = getHeadingRadians();
        out.printf("Current heading: %f%n", currentHeading);
        double turnAngle = CoordinateUtils.getRelativeAngle(heading, currentHeading);
        out.printf("Turning amount %f%n", turnAngle);
        setTurnRightRadians(turnAngle);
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

