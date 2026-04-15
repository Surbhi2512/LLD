package StrategyPattern;

public class Main {
    public static void main(String[] args) {
        Vehicle vehicle = new Motorcycle();
        vehicle.driveStrategy.Drive();
    }
}
