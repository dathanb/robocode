package jedaway;

import robocode.AdvancedRobot;
import robocode.Condition;
import robocode.Event;
import robocode.TurnCompleteCondition;

import java.awt.*;
import java.util.Vector;

public class Dummy extends AdvancedRobot {
    private State currentState = State.BATTLE_STARTED;

    @Override
    public void run() {
        setBodyColor(new Color(0, 200, 0));
        setGunColor(new Color(0, 150, 50));
        setRadarColor(new Color(0, 100, 100));
        setBulletColor(new Color(255, 255, 100));
        setScanColor(new Color(255, 200, 200));

        /*
        Plan:
            Tank just tries to go forward all the time.
         */
        while(true) {
            if (currentState == State.BATTLE_STARTED) {
                out.println(getAllEvents());
                setAhead(40000);
                waitFor(new TurnCompleteCondition(this));
            }
        }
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

