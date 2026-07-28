import java.util.*;

class User {
    String id;
    String name;

    User(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
    }
}

class Seat {
    String id;
    boolean isAvailable;

    Seat() {
        this.id = UUID.randomUUID().toString();
        isAvailable = true;
    }
}

class Movie {
    String id;
    String title;
    String genre;
    String leadActor;

    Movie(String genre, String leadActor, String title) {
        this.id = UUID.randomUUID().toString();
        this.genre = genre;
        this.leadActor = leadActor;
        this.title = title;
    }
}

class Show {
    Movie movie;
    double price;
    List<Seat> seats;

    Show(Movie movie, double price, List<Seat> seats) {
        this.movie = movie;
        this.price = price;
        this.seats = seats;
    }
}

class Booking {
    String id;
    User user;
    Show show;
    List<Seat> seats;

    Booking(User user, Show show, List<Seat> seats) {
        this.id = UUID.randomUUID().toString();
        this.user = user;
        this.show = show;
        this.seats = seats;
    }
}

interface PaymentStrategy {
    boolean pay(double amount);
}

class GpayPaymentStrategy implements PaymentStrategy {
    public boolean pay(double amount) {
        try {
            System.out.println("Paid via Gpay");
            return true;
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return false;
        }

    }
}

class TicketBooking {
    List<Show> shows;
    Map<String, Booking> activeBookings;

    TicketBooking() {
        shows = new ArrayList<>();
        activeBookings = new HashMap<>();
    }

    void addMovie(Show show) {
        shows.add(show);
    }

    void bookTickets(User user, Show show, List<Seat> seats, PaymentStrategy strategy) {
        synchronized (show) {
            for (Seat seat : seats) {
                for (Seat s : show.seats) {
                    if (seat.id.equals(s.id) && s.isAvailable == false) {
                        System.out.println("Seats are already Booked");
                        return;
                    }
                }
            }
            double amount = seats.size() * show.price;
            boolean paid = strategy.pay(amount);
            // if (paid) {
            // synchronized (this) {
            for (Seat seat : seats) {
                for (Seat s : show.seats) {
                    if (seat.id.equals(s.id)) {
                        s.isAvailable = false;
                    }
                }
            }
            if (!paid) {

            }
            Booking booking = new Booking(user, show, seats);
            activeBookings.put(booking.id, booking);
        }

        // }
        // }

    }
}

public class MovieTicketBooking {
    public static void main(String[] args) {
        Movie movie = new Movie("Action", "Tom Cruise", "Mission Impossible");

        List<Seat> seats = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            seats.add(new Seat());
        }

        Show show = new Show(movie, 250.0, seats);
        TicketBooking bookingSystem = new TicketBooking();
        bookingSystem.addMovie(show);

        User user1 = new User("Alice");
        User user2 = new User("Bob");

        PaymentStrategy payment = new GpayPaymentStrategy();

        List<Seat> selectedSeats1 = new ArrayList<>();
        selectedSeats1.add(seats.get(0));
        selectedSeats1.add(seats.get(1));

        System.out.println("User1 Booking:");
        bookingSystem.bookTickets(user1, show, selectedSeats1, payment);

        List<Seat> selectedSeats2 = new ArrayList<>();
        selectedSeats2.add(seats.get(0));
        selectedSeats2.add(seats.get(1));

        System.out.println("\nUser2 Booking:");
        bookingSystem.bookTickets(user2, show, selectedSeats2, payment);

        List<Seat> selectedSeats3 = new ArrayList<>();
        selectedSeats3.add(seats.get(2));
        selectedSeats3.add(seats.get(3));

        System.out.println("\nUser2 Booking Different Seats:");
        bookingSystem.bookTickets(user2, show, selectedSeats3, payment);

        System.out.println("\nSeat Status:");
        for (int i = 0; i < seats.size(); i++) {
            System.out.println("Seat " + (i + 1) + " : " + (seats.get(i).isAvailable ? "Available" : "Booked"));
        }
    }
}
