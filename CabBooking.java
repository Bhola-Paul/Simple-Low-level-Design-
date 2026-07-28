import java.util.*;

class Location {
    int x;
    int y;

    Location(int x, int y) {
        this.x = x;
        this.y = y;
    }

    double distance(Location other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }
}

class Person {
    int id;
    String name;
    Location location;

    Person(int id, String name, Location location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }
}

class User extends Person {

    User(int id, String name, Location location) {
        super(id, name, location);
    }
}

class Driver extends Person {

    boolean available = true;

    Driver(int id, String name, Location location) {
        super(id, name, location);
    }
}

enum RideStatus {
    REQUESTED,
    ASSIGNED,
    STARTED,
    COMPLETED,
    CANCELLED
}

enum PaymentStatus {
    PENDING,
    SUCCESS,
    FAILED
}

class RideRequest {

    User user;
    Location source;
    Location destination;

    RideRequest(User user, Location destination) {
        this.user = user;
        this.source = user.location;
        this.destination = destination;
    }
}

class Ride {

    String id;
    RideRequest request;
    Driver driver;
    double fare;

    RideStatus status;
    PaymentStatus paymentStatus;

    Ride(RideRequest request, Driver driver, double fare) {
        id = UUID.randomUUID().toString();
        this.request = request;
        this.driver = driver;
        this.fare = fare;

        status = RideStatus.ASSIGNED;
        paymentStatus = PaymentStatus.PENDING;
    }
}

interface DriverAssignmentStrategy {
    Driver assign(List<Driver> drivers, RideRequest request);
}

class NearestDriverStrategy implements DriverAssignmentStrategy {

    @Override
    public Driver assign(List<Driver> drivers, RideRequest request) {

        Driver nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : drivers) {

            if (!driver.available)
                continue;

            double distance = driver.location.distance(request.source);

            if (distance < minDistance) {
                minDistance = distance;
                nearest = driver;
            }
        }

        if (nearest != null)
            nearest.available = false;

        return nearest;
    }
}

interface PaymentStrategy {
    void pay(double amount);
}

class UpiPaymentStrategy implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Paid Rs. " + amount + " via UPI");
    }
}

class CashPaymentStrategy implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Paid Rs. " + amount + " via Cash");
    }
}
class CabBookingService {

    List<Driver> drivers = new ArrayList<>();
    DriverAssignmentStrategy assignmentStrategy;
    PaymentStrategy paymentStrategy;

    CabBookingService(DriverAssignmentStrategy assignmentStrategy,
                      PaymentStrategy paymentStrategy) {

        this.assignmentStrategy = assignmentStrategy;
        this.paymentStrategy = paymentStrategy;
    }

    void registerDriver(Driver driver) {
        drivers.add(driver);
        System.out.println(driver.name + " registered.");
    }

    Ride requestRide(User user, Location destination) {

        RideRequest request = new RideRequest(user, destination);

        Driver driver = assignmentStrategy.assign(drivers, request);

        if (driver == null) {
            System.out.println("No Driver Available");
            return null;
        }

        double fare = request.source.distance(destination) * 10;

        Ride ride = new Ride(request, driver, fare);

        System.out.println(driver.name + " assigned to the ride.");

        return ride;
    }

    void startRide(Ride ride) {

        if (ride == null)
            return;

        ride.status = RideStatus.STARTED;

        System.out.println("Ride Started");
    }

    synchronized void completeRide(Ride ride) {

        if (ride == null)
            return;

        paymentStrategy.pay(ride.fare);

        ride.paymentStatus = PaymentStatus.SUCCESS;
        ride.status = RideStatus.COMPLETED;

        ride.driver.available = true;
        ride.driver.location = ride.request.destination;

        System.out.println("Ride Completed");
    }

    void cancelRide(Ride ride) {

        if (ride == null)
            return;

        ride.status = RideStatus.CANCELLED;
        ride.driver.available = true;

        System.out.println("Ride Cancelled");
    }
}

public class CabBooking {

    public static void main(String[] args) {

        CabBookingService service = new CabBookingService(
                new NearestDriverStrategy(),
                new UpiPaymentStrategy()
        );

        Driver d1 = new Driver(1, "Amit",
                new Location(1, 1));

        Driver d2 = new Driver(2, "Rahul",
                new Location(6, 5));

        service.registerDriver(d1);
        service.registerDriver(d2);

        User user = new User(
                101,
                "Bhola",
                new Location(2, 2)
        );

        Ride ride = service.requestRide(
                user,
                new Location(8, 9)
        );

        service.startRide(ride);

        service.completeRide(ride);

        System.out.println();

        System.out.println("Ride Status : " + ride.status);
        System.out.println("Payment Status : " + ride.paymentStatus);
        System.out.println("Driver Available : " + ride.driver.available);
    }
}