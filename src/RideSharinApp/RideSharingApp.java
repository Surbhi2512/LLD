package RideSharinApp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Rider {

    private String id;
    private String name;
    private List<Ride> rideHistory;

    public Rider(String id, String name) {
        this.id = id;
        this.name = name;
        this.rideHistory = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void addRide(Ride ride) {
        rideHistory.add(ride);
    }

    public List<Ride> getRideHistory() {
        return rideHistory;
    }

    public String getName() {
        return name;
    }
}

class Driver {

    private String id;
    private String name;
    private Location location;
    private boolean online;
    private DriverStatus status;

    public Driver(String id, String name, Location location) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.online = false;
        this.status = DriverStatus.AVAILABLE;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public boolean isAvailable() {
        return online && status == DriverStatus.AVAILABLE;
    }

    public void goOnline() {
        this.online = true;
    }

    public void goOffline() {
        this.online = false;
    }

    public void updateLocation(Location location) {
        this.location = location;
    }

    public void assignRide() {
        this.status = DriverStatus.ON_RIDE;
    }

    public void completeRide() {
        this.status = DriverStatus.AVAILABLE;
    }
}

class Ride {

    private String id;
    private Rider rider;
    private Driver driver;
    private Location pickup;
    private Location drop;
    private double fare;
    private RideState state;

    public Ride(String id,
                Rider rider,
                Driver driver,
                Location pickup,
                Location drop) {

        this.id = id;
        this.rider = rider;
        this.driver = driver;
        this.pickup = pickup;
        this.drop = drop;
        this.state = new AssignedState();
    }

    public String getId() {
        return id;
    }

    public Driver getDriver() {
        return driver;
    }

    public Location getPickup() {
        return pickup;
    }

    public Location getDrop() {
        return drop;
    }

    public void setState(RideState state) {
        this.state = state;
    }

    public void setFare(double fare) {
        this.fare = fare;
    }

    public void startRide() {
        state.start(this);
    }

    public void completeRide() {
        state.complete(this);
    }

    public void cancelRide() {
        state.cancel(this);
    }
}

class Location {

    private int x;
    private int y;

    public Location(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public double distanceTo(Location other) {
        int dx = x - other.x;
        int dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }
}

enum DriverStatus {
    AVAILABLE,
    ON_RIDE
}

interface DriverMatchingStrategy {
    Driver matchDriver(Location pickup, List<Driver> drivers);
}

class NearestDriverStrategy implements DriverMatchingStrategy {

    public Driver matchDriver(Location pickup, List<Driver> drivers) {

        Driver selectedDriver = null;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : drivers) {

            if (driver.isAvailable()) {

                double distance =
                        driver.getLocation().distanceTo(pickup);

                if (distance < minDistance) {
                    minDistance = distance;
                    selectedDriver = driver;
                }
            }
        }
        return selectedDriver;
    }
}

interface RideState {
    void start(Ride ride);
    void complete(Ride ride);
    void cancel(Ride ride);
}

class AssignedState implements RideState {

    public void start(Ride ride) {
        ride.setState(new StartedState());
        System.out.println("Ride Started");
    }

    public void complete(Ride ride) {
        System.out.println("Start ride first");
    }

    public void cancel(Ride ride) {
        ride.getDriver().completeRide();
        ride.setState(new CancelledState());
        System.out.println("Ride Cancelled");
    }
}

class StartedState implements RideState {

    public void start(Ride ride) {
        System.out.println("Already started");
    }

    public void complete(Ride ride) {

        double fare =
                ride.getPickup().distanceTo(
                        ride.getDrop()
                ) * 10;

        ride.setFare(fare);
        ride.getDriver().completeRide();
        ride.setState(new CompletedState());

        System.out.println("Ride Completed Fare = " + fare);
    }

    public void cancel(Ride ride) {
        System.out.println("Cannot cancel now");
    }
}

class CompletedState implements RideState {

    public void start(Ride ride) { }

    public void complete(Ride ride) { }

    public void cancel(Ride ride) { }
}

class CancelledState implements RideState {

    public void start(Ride ride) { }

    public void complete(Ride ride) { }

    public void cancel(Ride ride) { }
}

class DriverService {

    private Map<String, Driver> driverMap;

    public DriverService() {
        this.driverMap = new HashMap<>();
    }

    public void registerDriver(Driver driver) {
        driverMap.put(driver.getId(), driver);
    }

    public void goOnline(String driverId) {
        driverMap.get(driverId).goOnline();
    }

    public void goOffline(String driverId) {
        driverMap.get(driverId).goOffline();
    }

    public void updateLocation(String driverId,
                               Location location) {

        driverMap.get(driverId).updateLocation(location);
    }

    public List<Driver> getAllDrivers() {
        return new ArrayList<>(driverMap.values());
    }
}

class RideService {

    private DriverService driverService;
    private DriverMatchingStrategy strategy;
    private Map<String, Ride> rideMap;
    private int rideCounter;

    public RideService(DriverService driverService,
                       DriverMatchingStrategy strategy) {

        this.driverService = driverService;
        this.strategy = strategy;
        this.rideMap = new HashMap<>();
        this.rideCounter = 1;
    }

    public Ride requestRide(Rider rider,
                            Location pickup,
                            Location drop) {

        Driver driver =
                strategy.matchDriver(
                        pickup,
                        driverService.getAllDrivers()
                );

        if (driver == null) {
            System.out.println("No Driver Available");
            return null;
        }

        driver.assignRide();

        Ride ride =
                new Ride(
                        "RIDE-" + rideCounter++,
                        rider,
                        driver,
                        pickup,
                        drop
                );

        rideMap.put(ride.getId(), ride);
        rider.addRide(ride);

        System.out.println(
                "Ride Assigned To " + driver.getName()
        );

        return ride;
    }

    public List<Ride> getRideHistory(Rider rider) {
        return rider.getRideHistory();
    }
}

public class RideSharingApp {

    public static void main(String[] args) {

        DriverService driverService =
                new DriverService();

        RideService rideService =
                new RideService(
                        driverService,
                        new NearestDriverStrategy()
                );

        Driver d1 =
                new Driver(
                        "D1",
                        "Amit",
                        new Location(1, 1)
                );

        Driver d2 =
                new Driver(
                        "D2",
                        "Rahul",
                        new Location(8, 8)
                );

        driverService.registerDriver(d1);
        driverService.registerDriver(d2);

        driverService.goOnline("D1");
        driverService.goOnline("D2");

        Rider rider =
                new Rider("U1", "Prateek");

        Ride ride =
                rideService.requestRide(
                        rider,
                        new Location(0, 0),
                        new Location(5, 5)
                );

        ride.startRide();
        ride.completeRide();
    }
}