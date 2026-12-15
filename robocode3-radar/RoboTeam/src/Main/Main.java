package Main;

import Fire.Fire;
import Movement.Movement;
import Radar.Radar;
import Targeting.Targeting;
import robocode.*;

public class Main extends Robot {
    Targeting targeting = new Targeting(this);
    Movement movement = new Movement(this);
    Fire fire = new Fire(this);
    Radar radar = new Radar(this);

    @Override
    public void run() {
        radar.setInitialColors();

        while (true) {
            movement.dance();
            radar.scanAround();
            radar.updateColors();
        }
    }

    @Override
    public void onScannedRobot(ScannedRobotEvent e) {
        double power = fire.getFirePower(e.getDistance());
        double angle = targeting.getTargetingTurn(e, power);

        turnGunRight(angle);
        radar.onScannedRobot(e);
        fire(power);
    }

    @Override
    public void onHitWall(HitWallEvent e) {
        movement.onHitWall(e);
    }

    @Override
    public void onHitRobot(HitRobotEvent e) {
        movement.onHitRobot(e);
        fire.onHitRobot(e);
    }

    @Override
    public void onHitByBullet(HitByBulletEvent e) {
        radar.onHitByBullet();
    }

    @Override
    public void onBulletHit(BulletHitEvent e) {
        radar.onBulletHit();
    }
}