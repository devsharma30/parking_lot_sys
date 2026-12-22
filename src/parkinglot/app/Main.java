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

