package ParkingLot;

public class ParkingSpot {
    String id;
    boolean isEmpty;
    Vehicle vehicle;
    VehicleType vehicleType;
    int price;

    public ParkingSpot(){
        id=Double.toString(Math.random());
        isEmpty=true;
    }

    public void ParkVehicle(Vehicle v)
    {
        vehicle=v;
        isEmpty=false;
    }

    public void RemoveVehicle()
    {
        vehicle=null;
        isEmpty=true;
    }
}
