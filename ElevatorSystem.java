import java.util.*;

enum Direction {
    UP, DOWN, IDLE
}

enum Status {
    IDLE, MOVING
}

class Elevator {
    String id;
    int currentFloor;
    Direction direction;
    Status status;

    Elevator(String id, int floor) {
        this.id = id;
        this.currentFloor = floor;
        this.direction = Direction.IDLE;
        this.status = Status.IDLE;
    }

    void moveTo(int floor) {
        if (floor == currentFloor) {
            System.out.println("Elevator " + id + " is already at floor " + floor);
            return;
        }

        status = Status.MOVING;

        if (floor > currentFloor) {
            direction = Direction.UP;
            System.out.println("Elevator " + id + " moving UP from " + currentFloor + " to " + floor);
        } else {
            direction = Direction.DOWN;
            System.out.println("Elevator " + id + " moving DOWN from " + currentFloor + " to " + floor);
        }

        currentFloor = floor;
        direction = Direction.IDLE;
        status = Status.IDLE;
    }
}

interface SelectElevatorStrategy {
    Elevator select(List<Elevator> elevators, int floor);
}

class SelectNearestElevatorStrategy implements SelectElevatorStrategy {
    @Override
    public Elevator select(List<Elevator> elevators, int floor) {
        if (elevators.isEmpty()) {
            throw new RuntimeException("No elevators available");
        }

        Elevator chosen = null;
        int minDistance = Integer.MAX_VALUE;

        for (Elevator elevator : elevators) {
            int distance = Math.abs(elevator.currentFloor - floor);
            if (distance < minDistance) {
                minDistance = distance;
                chosen = elevator;
            }
        }

        System.out.println("Elevator " + chosen.id + " assigned.");
        return chosen;
    }
}

class ElevatorService {
    List<Elevator> elevators;
    SelectElevatorStrategy strategy;
    static final int MIN_FLOOR = 0;
    static final int MAX_FLOOR = 20;

    ElevatorService(SelectElevatorStrategy strategy) {
        this.strategy = strategy;
        elevators = new ArrayList<>();
    }

    void addElevator(Elevator elevator) {
        elevators.add(elevator);
    }

    void requestElevator(int sourceFloor, int destinationFloor) {
        if (sourceFloor < MIN_FLOOR || sourceFloor > MAX_FLOOR ||
            destinationFloor < MIN_FLOOR || destinationFloor > MAX_FLOOR) {
            System.out.println("Invalid floor");
            return;
        }

        Elevator elevator = strategy.select(elevators, sourceFloor);

        elevator.moveTo(sourceFloor);
        System.out.println("Passenger entered Elevator " + elevator.id);

        elevator.moveTo(destinationFloor);
        System.out.println("Passenger reached floor " + destinationFloor);
    }
}

public class ElevatorSystem {
    public static void main(String[] args) {
        ElevatorService service = new ElevatorService(new SelectNearestElevatorStrategy());

        service.addElevator(new Elevator("E1", 2));
        service.addElevator(new Elevator("E2", 7));
        service.addElevator(new Elevator("E3", 12));
        service.addElevator(new Elevator("E4", 18));

        service.requestElevator(5, 15);
        System.out.println();
        service.requestElevator(10, 3);
    }
}