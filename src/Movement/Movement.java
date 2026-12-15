package Movement;

import java.util.Random;
import robocode.*;

public class Movement {
    private Robot robot;
    private int moveDirection = 1;
    private Random random = new Random();

    private static final int DANCE_DISTANCE = 150;
    private static final int DANCE_TURN_ANGLE = 30;
    private static final int REVERSE_DISTANCE = 100;

    public Movement(Robot robot) {
        this.robot = robot;
    }

    public void dance() {
        robot.ahead((DANCE_DISTANCE + random.nextInt(100)) * moveDirection);
        robot.turnRight(DANCE_TURN_ANGLE + random.nextInt(30));
    }

    public void onHitWall(HitWallEvent e) {
        robot.out.println("Movement: hit of the wall");
        reverseDirection();
    }

    public void onHitRobot(HitRobotEvent e) {
        robot.out.println("Movement: hit with tank");
        reverseDirection();
    }

    private void reverseDirection() {
        moveDirection *= -1;
        robot.ahead(REVERSE_DISTANCE * moveDirection);
    }
}
