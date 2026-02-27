import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

interface Bookable {
    void bookSeat(int seatNumber, Passenger passenger) throws Exception;
}

interface Reportable {
    void generateDailyReport();
}

//  ABSTRACT CLASS
abstract class Person {
    private String name;
    private String id;

    public Person(String name, String id) {
        this.name = name;
        this.id = id;
    }

    public String getName() { return name; }
    public String getId() { return id; }

    public abstract void displayRole();
}

// PASSENGER CLASS
class Passenger extends Person {

    public Passenger(String name, String id) {
        super(name, id);
    }

    @Override
    public void displayRole() {
        System.out.println("Role: Passenger");
    }
}

// ADMIN CLASS
class Admin extends Person {

    public Admin(String name, String id) {
        super(name, id);
    }

    @Override
    public void displayRole() {
        System.out.println("Role: Admin");
    }
}

//  CUSTOM EXCEPTION
class SeatAlreadyBookedException extends Exception {
    public SeatAlreadyBookedException(String message) {
        super(message);
    }
}

//  SEAT CLASS
class Seat {
    private int seatNumber;
    private boolean isBooked;

    public Seat(int seatNumber, boolean isBooked) {
        this.seatNumber = seatNumber;
        this.isBooked = isBooked;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void book() {
        isBooked = true;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }
}

//  BUS CLASS
class Bus implements Bookable, Reportable {

    private List<Seat> seats = new ArrayList<>();
    private final String seatFile = "seats.txt";
    private final double ticketPrice = 500.0;

    public Bus() {
        loadSeats();
    }

    // Load seats from file
    private void loadSeats() {
        File file = new File(seatFile);

        if (!file.exists()) {
            try (FileWriter fw = new FileWriter(seatFile)) {
                for (int i = 1; i <= 20; i++) {
                    fw.write(i + ",false\n");
                }
            } catch (IOException e) {
                System.out.println("Error creating seat file.");
            }
        }

        try (BufferedReader br = new BufferedReader(new FileReader(seatFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                seats.add(new Seat(
                        Integer.parseInt(data[0]),
                        Boolean.parseBoolean(data[1])
                ));
            }
        } catch (IOException e) {
            System.out.println("Error loading seats.");
        }
    }

    // Save seats
    private void saveSeats() {
        try (FileWriter fw = new FileWriter(seatFile)) {
            for (Seat seat : seats) {
                fw.write(seat.getSeatNumber() + "," + seat.isBooked() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving seats.");
        }
    }

    // Show seats
    public void showSeats() {
        System.out.println("\n--- SEAT STATUS ---");
        for (Seat seat : seats) {
            String status = seat.isBooked() ? "Booked" : "Available";
            System.out.println("Seat " + seat.getSeatNumber() + " - " + status);
        }
    }

    //  BOOK SEAT
    @Override
    public void bookSeat(int seatNumber, Passenger passenger) throws Exception {

        Seat seat = seats.stream()
                .filter(s -> s.getSeatNumber() == seatNumber)
                .findFirst()
                .orElseThrow(() -> new Exception("Invalid Seat Number!"));

        if (seat.isBooked()) {
            throw new SeatAlreadyBookedException("Seat already booked!");
        }

        Scanner sc = new Scanner(System.in);

        System.out.println("Ticket Price: Rs. " + ticketPrice);
        System.out.print("Enter payment amount: ");
        double payment = sc.nextDouble();

        if (payment < ticketPrice) {
            System.out.println("Insufficient payment! Booking cancelled.");
            return;
        }

        double change = payment - ticketPrice;
        if (change > 0) {
            System.out.println("Change returned: Rs. " + change);
        }

        seat.book();
        saveSeats();

        String todayFile = "bookings_" + LocalDate.now() + ".txt";

        try (FileWriter fw = new FileWriter(todayFile, true)) {
            fw.write("Seat: " + seatNumber +
                    ", Passenger: " + passenger.getName() +
                    ", ID: " + passenger.getId() +
                    ", Time: " + LocalTime.now() +
                    ", Paid: Rs." + ticketPrice +
                    "\n");
        }

        System.out.println("Seat booked successfully!");
    }

    //  CANCEL SEAT
    public void cancelSeat(int seatNumber, Passenger passenger) throws Exception {

        Seat seat = seats.stream()
                .filter(s -> s.getSeatNumber() == seatNumber)
                .findFirst()
                .orElseThrow(() -> new Exception("Invalid Seat Number!"));

        if (!seat.isBooked()) {
            System.out.println("Seat is already available.");
            return;
        }

        seat.setBooked(false);
        saveSeats();

        String todayFile = "bookings_" + LocalDate.now() + ".txt";

        try (FileWriter fw = new FileWriter(todayFile, true)) {
            fw.write("Seat: " + seatNumber +
                    " CANCELLED by Passenger: " +
                    passenger.getName() +
                    ", ID: " + passenger.getId() +
                    ", Time: " + LocalTime.now() +
                    "\n");
        }

        System.out.println("Booking cancelled successfully!");
    }

    // DAILY REPORT
    @Override
    public void generateDailyReport() {
        String todayFile = "bookings_" + LocalDate.now() + ".txt";
        int count = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(todayFile))) {
            while (br.readLine() != null) {
                count++;
            }
            System.out.println("Total transactions today: " + count);
            System.out.println("Total Revenue: Rs. " + (count * ticketPrice));
        } catch (IOException e) {
            System.out.println("No transactions found for today.");
        }
    }
}

// MAIN CLASS
public class BusTicketBookingSystem {

    static Scanner scanner = new Scanner(System.in);
    static Bus bus = new Bus();

    public static void main(String[] args) {

        System.out.print("Enter your name: ");
        String name = scanner.nextLine();

        System.out.print("Enter your ID: ");
        String id = scanner.nextLine();

        Passenger passenger = new Passenger(name, id);
        passenger.displayRole();

        while (true) {
            System.out.println("\n===== BUS TICKET BOOKING SYSTEM =====");
            System.out.println("1. Show Available Seats");
            System.out.println("2. Book Ticket");
            System.out.println("3. Cancel Ticket");
            System.out.println("4. Show Total Transactions Today");
            System.out.println("5. Exit");
            System.out.print("Choose option: ");

            int choice = scanner.nextInt();

            switch (choice) {

                case 1 -> bus.showSeats();

                case 2 -> {
                    try {
                        bus.showSeats();
                        System.out.print("Enter seat number to book: ");
                        int seatNo = scanner.nextInt();
                        bus.bookSeat(seatNo, passenger);
                    } catch (SeatAlreadyBookedException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }

                case 3 -> {
                    try {
                        bus.showSeats();
                        System.out.print("Enter seat number to cancel: ");
                        int seatNo = scanner.nextInt();
                        bus.cancelSeat(seatNo, passenger);
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }

                case 4 -> bus.generateDailyReport();

                case 5 -> {
                    System.out.println("Exiting...");
                    System.exit(0);
                }

                default -> System.out.println("Invalid option!");
            }
        }
    }
}