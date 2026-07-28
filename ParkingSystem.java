// package LLD;

import java.time.LocalTime;
import java.util.*;

enum VehicleType{
    Car,Bike
}
class Vehicle{
    int id;
    VehicleType type;
    Vehicle(int id,VehicleType type){
        this.id=id;
        this.type=type;
    }
}
class ParkingSpot{
    int id;
    Vehicle vehicle;
    VehicleType type;
    ParkingSpot(int id,VehicleType type){
        // System.err.println("inside spot");
        this.id=id;
        this.type=type;
        vehicle=null;
    }
    public boolean canPark(Vehicle vehicle){
        // System.out.println("wow");
        // return (vehicle.type==this.type && vehicle==null) ;
        return (vehicle.type == this.type && this.vehicle == null);
    }
    public void Park(Vehicle vehicle){
        this.vehicle=vehicle;
    }
    public void unPark(){
        this.vehicle=null;
    }
}

class ParkingLot{
    List<ParkingSpot>list=new ArrayList<>();
    ParkingLot(List<ParkingSpot>list){
        // System.err.println("inside parkinglot");
        this.list=list;
    }
}

class Ticket{
    String id;
    Vehicle vehicle;
    ParkingSpot parkingSpot;
    long entryTime;
    Ticket(String id,Vehicle vehicle, ParkingSpot parkingSpot){
        this.id=id;
        this.vehicle=vehicle;
        this.parkingSpot=parkingSpot;
    }
}
interface FeeStrategy{
    double Fee(Ticket ticket);
}
class PerHourFeeStrategy implements FeeStrategy{
    public double Fee(Ticket ticket){
        long curHour=LocalTime.now().getHour();
        return (curHour-ticket.entryTime)*10;
    }
}
class Parking{
    ParkingLot parkingLot;
    FeeStrategy feeStrategy;
    Map<String,Ticket>map;
    Parking (ParkingLot parkingLot,FeeStrategy feeStrategy){
        map=new HashMap<>();
        this.parkingLot=parkingLot;
        this.feeStrategy=feeStrategy;
    }
    String Park(Vehicle vehicle){
        // System.err.println("inside park");
        for(ParkingSpot spot:parkingLot.list){
            // System.out.println("Hello");
            if(spot.canPark(vehicle)){
                // System.out.println("Hii.");
                spot.Park(vehicle);
                Ticket ticket=new Ticket(UUID.randomUUID().toString(), vehicle, spot);
                map.put(ticket.id,ticket);
                System.err.println("Car Parked.");
                return ticket.id;
            }
        }
        System.err.println("No space!");
        return null;
    }
    void unPark(String id){
       Ticket ticket=map.get(id);
       double fee=feeStrategy.Fee(ticket);
       ticket.parkingSpot.unPark();
       System.err.println("Pay Rs. "+fee);
       System.out.println("Unparked");
    }
}
public class ParkingSystem {
    public static void main(String[] args) {
        // System.err.println("hello");
        FeeStrategy feeStrategy=new PerHourFeeStrategy();
        List<ParkingSpot>list=new ArrayList<>();
        // VehicleType type=VehicleType.CAR;
        //  System.err.println("hello2");
        list.add(new ParkingSpot(1,VehicleType.Bike));
        list.add(new ParkingSpot(2,VehicleType.Bike));
        list.add(new ParkingSpot(3,VehicleType.Car));
        list.add(new ParkingSpot(4,VehicleType.Car));
        //  System.err.println("hello3");
        ParkingLot parkingLot=new ParkingLot(list);
        Parking parking=new Parking(parkingLot, feeStrategy);
        String id=parking.Park(new Vehicle(1, VehicleType.Bike));
        String id2=parking.Park(new Vehicle(2, VehicleType.Bike));
        String id3=parking.Park(new Vehicle(3, VehicleType.Bike));
        if(id!=null) parking.unPark(id);
        String id4=parking.Park(new Vehicle(3, VehicleType.Bike));
    }
}
