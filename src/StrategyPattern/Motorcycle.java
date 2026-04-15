package StrategyPattern;

import StrategyPattern.Drive.DriveStrategy;
import StrategyPattern.Drive.SpecialDriveStrategy;

public class Motorcycle extends Vehicle{

    public Motorcycle() {
        super(new SpecialDriveStrategy());
    }
}
