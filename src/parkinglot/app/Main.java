package parkinglot.app;   // this file lives in parkinglot/app

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Scanner;                    // reads what you type in the terminal
import parkinglot.model.Ticket;
import parkinglot.model.Vehicle;
import parkinglot.model.VehicleType;
import parkinglot.pricing.HourlyPricing;
import parkinglot.service.ParkingException;
import parkinglot.service.ParkingLot;
import parkinglot.util.SimulatedClock;

/**
 * Where the program starts.
 *   run with no argument  -> interactive menu you type into
 *   run with "demo"       -> a short scripted story that prints the results
 */
public class Main {

    public static void main(String[] args) {                 // Java always starts here
        SimulatedClock clock = new SimulatedClock(           // a fake clock so we can skip time
                LocalDateTime.of(2026, 12, 1, 9, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);   // starts 1 Dec 2026, 09:00

        ParkingLot lot = new ParkingLot("Campus Parking", new HourlyPricing(), clock);   // create the lot with hourly pricing
        lot.addSpots(1, VehicleType.BIKE, 2);                // floor 1: 2 bike spots
        lot.addSpots(1, VehicleType.CAR, 3);                 // floor 1: 3 car spots
        lot.addSpots(1, VehicleType.TRUCK, 1);               // floor 1: 1 truck spot
        lot.addSpots(2, VehicleType.CAR, 3);                 // floor 2: 3 car spots

        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {   // was "demo" typed after the program name?
            runDemo(lot, clock);                             // yes: run the scripted story
        } else {
            runMenu(lot, clock);                             // no: run the interactive menu
        }
    }

    private static void runDemo(ParkingLot lot, SimulatedClock clock) {
        try {                                                // "try" = attempt this; if a ParkingException happens, jump to catch
            Ticket car = lot.enter(Vehicle.of(VehicleType.CAR, "RJ20 AB 1234"));      // a car arrives
            Ticket bike = lot.enter(Vehicle.of(VehicleType.BIKE, "AS01 XY 9999"));    // a bike arrives
            Ticket truck = lot.enter(Vehicle.of(VehicleType.TRUCK, "RJ14 TR 0001"));  // a truck arrives
            System.out.println("Parked: " + car.getSpot().getId() + ", " + bike.getSpot().getId() + ", " + truck.getSpot().getId());   // show their spots
            System.out.println("Free spots: " + lot.getFreeSpots());                  // show what is left

            clock.advance(Duration.ofMinutes(75));           // jump 75 minutes forward
            System.out.println("Car leaves after 75 min -> fee " + lot.exit(car.getId()).getFee());   // car leaves, print its fee
            clock.advance(Duration.ofHours(2));              // jump 2 more hours
            System.out.println("Truck leaves after 3h15 -> fee " + lot.exit(truck.getId()).getFee()); // truck leaves, print its fee

            System.out.println("\nTrying things that must fail:");
            try { lot.enter(Vehicle.of(VehicleType.BIKE, "as01 xy 9999")); }         // same bike again (different letter case)
            catch (ParkingException e) { System.out.println("  error: " + e.getMessage()); }   // prints "already inside"
            try { lot.exit("T-9999"); }                                               // a ticket that does not exist
            catch (ParkingException e) { System.out.println("  error: " + e.getMessage()); }   // prints "Invalid ticket"

            System.out.println("\nRevenue: " + lot.totalRevenue() + " " + lot.revenueByType());   // total money and per-type money
        } catch (ParkingException e) {                       // anything unexpected from the first part lands here
            System.out.println("Unexpected: " + e.getMessage());
        }
    }

    private static void runMenu(ParkingLot lot, SimulatedClock clock) {
        Scanner in = new Scanner(System.in);                 // reads your typing
        boolean running = true;                              // the loop keeps going while this is true
        while (running) {                                    // show the menu again and again
            System.out.println("\n=== " + lot.getName() + " ===");
            System.out.println("1) Park  2) Exit  3) Free spots  4) Parked vehicles  5) Revenue  6) Skip time  0) Quit");
            System.out.print("> ");                          // prompt
            String choice = in.nextLine().trim();            // read one line you typed
            try {
                switch (choice) {                            // do something based on the choice
                    case "1" -> {                            // PARK
                        System.out.print("Type (bike/car/truck): ");
                        VehicleType type = VehicleType.valueOf(in.nextLine().trim().toUpperCase());   // text -> enum ("car" -> CAR)
                        System.out.print("License plate: ");
                        Ticket t = lot.enter(Vehicle.of(type, in.nextLine()));                         // park it
                        System.out.println("Ticket " + t.getId() + " -> spot " + t.getSpot().getId());
                    }
                    case "2" -> {                            // EXIT
                        System.out.print("Ticket id (e.g. T-0001): ");
                        Ticket t = lot.exit(in.nextLine().trim());                                     // finish the visit
                        System.out.println("Pay Rs " + t.getFee());
                    }
                    case "3" -> System.out.println(lot.getFreeSpots());                                // FREE SPOTS
                    case "4" -> lot.getActiveTickets().forEach(t -> System.out.println("  " + t));     // PARKED VEHICLES: print each ticket
                    case "5" -> System.out.println("Total " + lot.totalRevenue() + "  by type " + lot.revenueByType());   // REVENUE
                    case "6" -> {                            // SKIP TIME
                        System.out.print("Skip how many minutes? ");
                        clock.advance(Duration.ofMinutes(Long.parseLong(in.nextLine().trim())));       // move the fake clock
                        System.out.println("Time moved forward.");
                    }
                    case "0" -> running = false;             // QUIT: stop the loop
                    default -> System.out.println("Unknown option");   // anything else
                }
            } catch (ParkingException e) {                   // a normal parking problem (full, duplicate, bad ticket)
                System.out.println("  [ERROR] " + e.getMessage());
            } catch (IllegalArgumentException e) {           // typing mistake (wrong type name, empty plate, not a number)
                System.out.println("  [BAD INPUT] " + e.getMessage());
            }
        }
        System.out.println("Bye!");
    }
}

