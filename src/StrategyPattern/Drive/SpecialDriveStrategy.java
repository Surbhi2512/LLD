package StrategyPattern.Drive;

public class SpecialDriveStrategy implements DriveStrategy{
    @Override
    public void Drive(){
        System.out.println("Special Drive Capability");
    }
}
