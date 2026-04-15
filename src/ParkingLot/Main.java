package ParkingLot;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Vehicle scooty=new Vehicle("MH31ER9928", VehicleType.TWO_WHEELER);
        Vehicle bike=new Vehicle("KA01JS2849",VehicleType.TWO_WHEELER);
        Vehicle car=new Vehicle("KA01JS2847",VehicleType.FOUR_WHEELER);

//        List<ParkingSpot> list = new ArrayList<>();
        ParkingLot parkingLot = new ParkingLot();

        parkingLot.addParkingSpot(VehicleType.TWO_WHEELER);
        parkingLot.addParkingSpot(VehicleType.TWO_WHEELER);
        parkingLot.addParkingSpot(VehicleType.FOUR_WHEELER);
        parkingLot.addParkingSpot(VehicleType.FOUR_WHEELER);

        EntranceGate entranceGate = new EntranceGate(parkingLot);

        Ticket ticket1=entranceGate.generateTicket(scooty);
        Ticket ticket2=entranceGate.generateTicket(bike);
        Ticket ticket3=entranceGate.generateTicket(car);

        ExitGate exitGate = new ExitGate(parkingLot);
        exitGate.getPrice(ticket1);
        exitGate.getPrice(ticket3);

    }
}
