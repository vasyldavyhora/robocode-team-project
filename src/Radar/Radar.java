package Radar;

import robocode.*;
import java.awt.Color;
import robocode.util.Utils;

public class Radar {
    private Robot robot;
    private int effect_Tick=0;
    private static final int effect_Max=10;
    private long seenTime=0;

    private  boolean lockedOn=false;
    private int radarDirection = 1;


    public Radar(Robot robot) {
        this.robot = robot;
    }


    public void setInitialColors() {
        robot.setBodyColor(Color.BLUE);
        robot.setGunColor(Color.YELLOW);
        robot.setRadarColor(Color.BLUE);
        robot.setBulletColor(Color.YELLOW);
        robot.setScanColor(Color.WHITE);
    }


    public void onBulletHit() {
        robot.setRadarColor(Color.GREEN);
        robot.out.println("Visuals: Target hit");
        effect_Tick=effect_Max;
    }


    public void onHitByBullet() {
        robot.setBodyColor(Color.RED);
        robot.out.println("Visuals: Damage received");
        effect_Tick=effect_Max;
    }


    public void resetColors() {
        robot.setBodyColor(Color.BLUE);
        robot.setGunColor(Color.YELLOW);
        robot.setRadarColor(Color.BLUE);
        robot.setBulletColor(Color.YELLOW);
        robot.setScanColor(Color.WHITE);
    }
    public void onScannedRobot(ScannedRobotEvent e){
        robot.setRadarColor(Color.ORANGE);
        robot.setScanColor(Color.RED);
        effect_Tick=effect_Max;

        seenTime= robot.getTime();
        lockedOn=true;

        double absouluteAngle= robot.getHeading()+e.getBearing();
        double radarTurn = Utils.normalRelativeAngleDegrees(absouluteAngle - robot.getRadarHeading());
        radarDirection=-radarDirection;

        robot.turnRadarRight(radarTurn*1.1);


    }
    public void scanAround() {

        if((robot.getTime()-seenTime)>30){
            lockedOn = false;

        }
        if (!lockedOn) {
            robot.turnRadarRight(360);
        }else if(lockedOn){

        }


    }
    public void updateColors(){
        if(effect_Tick>0){
            effect_Tick--;
        }else{
            resetColors();
        }
    }
}