package parkinglot.service;   // this file lives in parkinglot/service

import java.time.Clock;                     // the clock we ask for the current time
import java.time.Duration;                  // a length of time
import java.time.LocalDateTime;             // a date and time
import java.util.ArrayList;                 // a resizable list
import java.util.Collections;               // helper tools for collections
import java.util.Comparator;                // used to say how to compare spots
import java.util.EnumMap;                   // a map whose keys are enum values
import java.util.HashMap;                   // a map: key -> value
import java.util.HashSet;                   // a set: no duplicates
import java.util.List;                      // the List type
import java.util.Map;                       // the Map type
import java.util.Objects;                   // null-check helper
import java.util.Optional;                  // a box that may or may not hold a value
import java.util.Set;                       // the Set type
import java.util.stream.Collectors;         // used to group results in reports
import parkinglot.model.ParkingSpot;        // classes from the model folder
import parkinglot.model.Ticket;
import parkinglot.model.Vehicle;
import parkinglot.model.VehicleType;
import parkinglot.pricing.PricingStrategy;  // the pricing contract

/**
 * THE HEART OF THE PROJECT. Read it last.
 * The lot does not know HOW the fee is calculated (it only talks to PricingStrategy)
 * and it does not call the system clock itself (the Clock is handed to it).
 */

public class ParkingLot {

    private final String name;                 // name of the lot, e.g. "Campus Parking"
    private final PricingStrategy pricing;     // the object that calculates fees
    private final Clock clock;                 // the clock that tells the time

    private final List<ParkingSpot> spots = new ArrayList<>();                    // every spot in the lot
    private final Map<String, Ticket> activeTickets = new HashMap<>();            // ticket id -> ticket, for vehicles inside now
    private final Set<String> insidePlates = new HashSet<>();                     // plates inside now (fast "already inside?" check)
    private final List<Ticket> history = new ArrayList<>();                       // finished visits, used for reports
    private int ticketCounter = 0;                                                // counts tickets to make T-0001, T-0002...

    public ParkingLot(String name, PricingStrategy pricing, Clock clock) {        // main constructor
        this.name = name;                  // store the three values handed in
        this.pricing = pricing;
        this.clock = clock;
    }

    public ParkingLot(String name, PricingStrategy pricing) {                     // shortcut constructor: uses the real clock
        this(name, pricing, Clock.systemDefaultZone());                           // "this(...)" calls the main constructor above
    }

    /** Creates spots on a floor. Example: addSpots(1, CAR, 3) makes F1-CAR-01, F1-CAR-02, F1-CAR-03. */
    public void addSpots(int floor, VehicleType type, int count) {
        for (int i = 1; i <= count; i++) {                                        // repeat 'count' times
            String id = String.format("F%d-%s-%02d", floor, type, i);             // build the name like F1-CAR-01
            spots.add(new ParkingSpot(id, floor, type));                          // create the spot and add it to the list
        }
    }

    // ------------------------------------------------------------------ core operations

    /** A vehicle arrives: find a spot, park it, return a ticket. "synchronized" = one thread at a time, so no double booking. */
    public synchronized Ticket enter(Vehicle vehicle) throws ParkingException {   // "throws" = this method may raise a ParkingException
        Objects.requireNonNull(vehicle, "vehicle");                               // stop if someone passed null
        if (insidePlates.contains(vehicle.getLicensePlate())) {                   // is this plate already inside?
            throw new ParkingException(vehicle + " is already inside the lot");   // yes: refuse
        }
        ParkingSpot spot = findSpot(vehicle)                                      // look for the best free spot
                .orElseThrow(() -> new ParkingException("No free spot for " + vehicle));   // none found: lot is full, refuse

        spot.park(vehicle);                                                       // put the vehicle in the spot
        ticketCounter++;                                                          // next ticket number
        Ticket ticket = new Ticket(String.format("T-%04d", ticketCounter),        // id like T-0001
                vehicle, spot, LocalDateTime.now(clock));                         // entry time comes from our clock
        activeTickets.put(ticket.getId(), ticket);                                // remember the ticket by its id
        insidePlates.add(vehicle.getLicensePlate());                              // remember the plate is inside
        return ticket;                                                            // give the ticket back to the caller
    }

    /** A vehicle leaves: calculate the fee, free the spot, store the visit in history. */
    public synchronized Ticket exit(String ticketId) throws ParkingException {
        Ticket ticket = activeTickets.get(ticketId);                              // find the ticket by id
        if (ticket == null) {                                                     // no such active ticket
            throw new ParkingException("Invalid ticket: " + ticketId);            // refuse
        }
        LocalDateTime now = LocalDateTime.now(clock);                             // current time from our clock
        Duration stayed = Duration.between(ticket.getEntryTime(), now);           // how long they stayed
        double fee = pricing.calculateFee(ticket.getVehicle().getType(), stayed); // ask the pricing strategy for the fee

        ticket.getSpot().unpark();                                                // free the spot
        ticket.close(now, fee);                                                   // finish the ticket
        activeTickets.remove(ticketId);                                           // it is no longer active
        insidePlates.remove(ticket.getVehicle().getLicensePlate());               // plate is no longer inside
        history.add(ticket);                                                      // keep it for reports
        return ticket;                                                            // return it so the caller can show the fee
    }

    /** Best fit: the SMALLEST free spot that fits; if tied, the lowest floor. Written with a stream. */
    private Optional<ParkingSpot> findSpot(Vehicle vehicle) {                     // Optional = "maybe there is a spot, maybe not"
        return spots.stream()                                                     // look at all spots one by one
                .filter(s -> s.canFit(vehicle))                                   // keep only free spots that fit this vehicle
                .min(Comparator.comparing(ParkingSpot::getType)                   // pick the smallest spot type...
                        .thenComparing(ParkingSpot::getFloor));                   // ...and on a tie the lowest floor
    }

    // ------------------------------------------------------------------ reports

    /** How many free spots of each type. */
    public synchronized Map<VehicleType, Long> getFreeSpots() {
        Map<VehicleType, Long> result = new EnumMap<>(VehicleType.class);         // a map that keeps BIKE, CAR, TRUCK in order
        for (VehicleType t : VehicleType.values()) {                              // go through each type
            result.put(t, spots.stream().filter(s -> s.getType() == t && s.isFree()).count());   // count free spots of that type
        }
        return result;                                                            // e.g. {BIKE=1, CAR=5, TRUCK=0}
    }

    /** Total money earned from all finished visits. */
    public synchronized double totalRevenue() {
        return history.stream().mapToDouble(Ticket::getFee).sum();                // take each ticket's fee and add them up
    }

    /** Money earned per vehicle type. */
    public synchronized Map<VehicleType, Double> revenueByType() {
        return history.stream().collect(Collectors.groupingBy(                    // group tickets into buckets...
                t -> t.getVehicle().getType(),                                    // ...by vehicle type
                () -> new EnumMap<>(VehicleType.class),                           // keep the buckets in enum order
                Collectors.summingDouble(Ticket::getFee)));                       // add up the fees inside each bucket
    }

    public synchronized List<Ticket> getActiveTickets() {                         // vehicles currently inside
        return List.copyOf(activeTickets.values());                               // a read-only copy
    }

    public synchronized List<Ticket> getHistory() {                               // all finished visits
        return Collections.unmodifiableList(new ArrayList<>(history));            // a read-only copy
    }

    public String getName() {                                                     // name of the lot
        return name;
    }
}

