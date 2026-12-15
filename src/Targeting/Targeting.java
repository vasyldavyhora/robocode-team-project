package Targeting;
import robocode.Robot;
import robocode.ScannedRobotEvent;

public class Targeting {
    private Robot robot;
    private double lastEnemyHeading = -1;
    private double totalVelocity = 0;
    private int scanCount = 0;

    public Targeting(Robot robot) {
        this.robot = robot;
    }

    public double getTargetingTurn(ScannedRobotEvent event, double bulletPower) {
        double bulletSpeed = 20 - 3 * bulletPower;

        double currentEnemyHeading = Math.toRadians(event.getHeading());
        double enemyAbsoluteBearing = Math.toRadians(robot.getHeading() + event.getBearing());

        scanCount++;
        totalVelocity += Math.abs(event.getVelocity());
        double averageVelocity = totalVelocity / scanCount;

        double turnRate = 0;
        if (lastEnemyHeading != -1) {
            turnRate = currentEnemyHeading - lastEnemyHeading;
            // Нормалізуємо turnRate (якщо ворог перетнув позначку 0/360 градусів)
            while (turnRate > Math.PI) turnRate -= 2 * Math.PI;
            while (turnRate < -Math.PI) turnRate += 2 * Math.PI;
        }
        lastEnemyHeading = currentEnemyHeading;

        boolean isLinear = Math.abs(turnRate) < Math.toRadians(0.5);

        double enemyX = robot.getX() + event.getDistance() * Math.sin(enemyAbsoluteBearing);
        double enemyY = robot.getY() + event.getDistance() * Math.cos(enemyAbsoluteBearing);
        double deltaTime = 0;
        double predictedX = enemyX;
        double predictedY = enemyY;
        double predictedHeading = currentEnemyHeading;

        double velocityForPrediction = (event.getVelocity() != 0) ? event.getVelocity() : averageVelocity;

        double maxSimulationTicks = calculateDistance(0, 0, robot.getBattleFieldWidth(), robot.getBattleFieldHeight()) / bulletSpeed;

        // Прогнозування позиції цілі
        while ((++deltaTime) * bulletSpeed < calculateDistance(robot.getX(), robot.getY(), predictedX, predictedY)) {

            if (!isLinear) {
                predictedHeading += turnRate;
            }

            predictedX += Math.sin(predictedHeading) * velocityForPrediction;
            predictedY += Math.cos(predictedHeading) * velocityForPrediction;

            predictedX = limitCoordinate(predictedX, 18, robot.getBattleFieldWidth() - 18);
            predictedY = limitCoordinate(predictedY, 18, robot.getBattleFieldHeight() - 18);

            if (deltaTime > maxSimulationTicks)
                break;
        }
        // Обчислюємо кут цілі
        double targetAngle = Math.toDegrees(Math.atan2(predictedX - robot.getX(), predictedY - robot.getY()));
        // Повертаємо нормалізований кут
        return normalizeAngle(targetAngle - robot.getGunHeading());
    }

    private double normalizeAngle(double angle) {
        double result = angle;
        while (result <= -180) result += 360;
        while (result > 180) result -= 360;
        return result;
    }

    private double calculateDistance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }

    private double limitCoordinate(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}