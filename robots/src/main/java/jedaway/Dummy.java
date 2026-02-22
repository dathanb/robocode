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

    // TODO: instead of tweaking our heading to try to spiral closer to the circular path that we want to follow,
    //  pick a point and always steer toward it instead.
    // That should take care of the case where we get stuck on the wall without having to treat it as a special case.
    // Also if we detect our theta and then pick a point that's slightly farther along our ideal path, then we can use the same logic to
    // do our normal motion, too.
    // We'll probably run into weird cases where we pick a point that we can't get to because we just describe a circle around it; we can
    // deal with that when that happens.
    // TODO: introduce a standard interface for handling mapping to and from the robocode coordinate system (especially headings) and a classic Euclidean coordinate system
    // We should accept as input the robocode coordinates and angles, and immediately translate them into classic angles.
    // Internally we always use Euclidean.
    // When setting values to send to the robocode engine, we always translate back to robocode coordinates.

    // Rambling:
    // I kind of envision the path planning component as a slope field graph that covers the battlefield.
    // If we had an interface where we actually calculate a slope field graph, then we could have a generic tank that plugged into that and could use
    // it for path planning. Then even if the path planning were relatively slow (e.g., powered by a neural net or deep learning model), the tank
    // could use the slope field model to operate independently.
    // So path planning isn't just "how to steer the tank now," it actually returns a plan that can be referenced in the future --
    // and periodically we can update that plan.
    // I think that helps with the velocity component, too -- we can calculate multiple slope fields for different velocities; or we can return a
    // single one for a given velocity (e.g., max velocity), and the tank can slow down if it's too far off of the direction indicated by the slope
    // field at that point, and then speed up once it's aligned.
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

