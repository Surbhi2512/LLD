package ParkingLot;

public class ExitGate {
    ParkingLot parkingLot;

    public ExitGate(ParkingLot parkingLot){
        this.parkingLot=parkingLot;
    }

    public int getPrice(Ticket ticket){
        removeVehicle(ticket);
        int pr=ticket.parkingSpot.price;
        System.out.println("Price for parking vehicle: " + pr);
        return pr;
    }

    public void removeVehicle(Ticket ticket){
        ParkingSpot spot=ticket.parkingSpot;
        System.out.println("Removing vehicle from spot id: " + spot.id);
        spot.RemoveVehicle();
    }


}
