package Fire;

import robocode.*;

public class Fire {
    private Robot robot;

    public Fire(Robot robot) {
        this.robot = robot;
    }

    public double getFirePower(double distance) {
        if (distance < 150) {
            return 3.0; // Максимальна потужність
        } else if (distance < 400) {
            return 2.0; // Середня
        } else {
            return 1.0; // Економія
        }
    }

    //Gun Ready method
    public boolean isGunReady() {
        return robot.getGunHeat() == 0;
    }

    public void onHitRobot(HitRobotEvent e) {
        // If the enemy in front of ous
        if (e.getBearing() > -10 && e.getBearing() < 10) {
            robot.fire(3.0);
        }
        // Not to block movement
        robot.back(20);
    }

    public boolean shouldFire() {
        // Don't shoot if energy below 10
        return isGunReady() && robot.getEnergy() > 10;
    }

    //Angle method
    public double normalizeAngle(double angle) {
        while (angle > 180) angle -= 360;
        while (angle < -180) angle += 360;
        return angle;
    }

    public void aimAndFire(ScannedRobotEvent e) {
        double bulletPower = getFirePower(e.getDistance());
        double bulletSpeed = 20 - 3 * bulletPower;

        // Direct angle to an enemy
        double absoluteBearing = robot.getHeading() + e.getBearing();

        // Predicting the movement
        double extraTurn = (e.getDistance() / bulletSpeed) * e.getVelocity() * Math.sin(Math.toRadians(e.getHeading() - absoluteBearing));

        // Calculating the angle
        double gunTurn = normalizeAngle(absoluteBearing - robot.getGunHeading() + extraTurn);

        robot.turnGunRight(gunTurn);

        if (shouldFire()) {
            robot.fire(bulletPower);
        }
    }
}
