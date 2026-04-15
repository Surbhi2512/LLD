package StrategyPattern;

import StrategyPattern.Drive.NormalDriveStrategy;

public class Bike extends Vehicle{
    public Bike() {
        super(new NormalDriveStrategy());
    }
}
