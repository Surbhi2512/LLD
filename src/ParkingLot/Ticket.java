package ParkingLot;

import java.time.LocalDateTime;

public class Ticket {
    LocalDateTime time;
    ParkingSpot parkingSpot;
    Vehicle vehicle;

    public Ticket(ParkingSpot parkingSpot, Vehicle vehicle)
    {
        this.time=LocalDateTime.now();
        this.parkingSpot=parkingSpot;
        this.vehicle=vehicle;
    }
}
