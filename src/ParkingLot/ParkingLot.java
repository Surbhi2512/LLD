package ParkingLot;
import java.util.*;

public class ParkingLot {
    List<ParkingSpot> list;

    public ParkingLot()
    {
        this.list=new ArrayList<>();
    }

    public void addParkingSpot(VehicleType vehicleType){
        ParkingSpot parkingSpot;
        if(vehicleType==VehicleType.TWO_WHEELER)
        {
            parkingSpot = new TwoWheelerSpot();
        }
        else
        {
            parkingSpot = new FourWheelerSpot();
        }
        list.add(parkingSpot);
    }

    public void removeParkingSpot(ParkingSpot spot){
        list.remove(spot);
    }

    public ParkingSpot findParkingSpot(){
        for(ParkingSpot spot:list)
        {
            if(spot.isEmpty) return spot;
        }
        return null;
    }
}
