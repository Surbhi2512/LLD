package ParkingLot;

public class EntranceGate {
    ParkingLot parkingLot;

    public EntranceGate(ParkingLot parkingLot)
    {
        this.parkingLot=parkingLot;
    }

    public ParkingSpot findParkingSpot(VehicleType vehicleType){
        for(ParkingSpot spot:parkingLot.list)
        {
            if(spot.isEmpty && spot.vehicleType==vehicleType)
            {
                return spot;
            }
        }
        return null;
    }

    public Ticket generateTicket(Vehicle vehicle){
        ParkingSpot spot=findParkingSpot(vehicle.vehicleType);
        spot.ParkVehicle(vehicle);
        Ticket ticket =new Ticket(spot,vehicle);
        System.out.println("Vehicle parked at spot id: " + spot.id + " and type: " + spot.vehicleType);
        return ticket;
    }
}
