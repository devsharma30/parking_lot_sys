package parkinglot.model;   // this file lives in parkinglot/model

import java.time.Duration;        // a length of time, like "75 minutes"
import java.time.LocalDateTime;   // a date and time, like 2026-12-01 09:00

/** The paper slip for one visit. Created when a vehicle enters, "closed" when it leaves. */
public class Ticket {

    private final String id;               // ticket number like "T-0001"
    private final Vehicle vehicle;         // who parked
    private final ParkingSpot spot;        // where they parked
    private final LocalDateTime entryTime; // when they came in
    private LocalDateTime exitTime;        // when they left; null while the vehicle is still inside
    private double fee;                    // money to pay; filled in at exit

    public Ticket(String id, Vehicle vehicle, ParkingSpot spot, LocalDateTime entryTime) {   // builds a new ticket at entry
        this.id = id;                      // store each value in its field
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = entryTime;
    }

    public boolean isActive() {            // is the vehicle still inside?
        return exitTime == null;           // no exit time yet means still inside
    }

    public void close(LocalDateTime exitTime, double fee) {   // called at exit to finish the ticket
        if (!isActive()) {                                    // a ticket can only be closed once
            throw new IllegalStateException("Ticket " + id + " is already closed");
        }
        this.exitTime = exitTime;          // save when they left
        this.fee = fee;                    // save how much they must pay
    }

    public Duration getDuration() {                           // how long the vehicle stayed
        return Duration.between(entryTime, exitTime);         // exit time minus entry time
    }

    public String getId() { return id; }                      // getters: read the private fields
    public Vehicle getVehicle() { return vehicle; }
    public ParkingSpot getSpot() { return spot; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public LocalDateTime getExitTime() { return exitTime; }
    public double getFee() { return fee; }

    @Override
    public String toString() {                                // text shown when you print a ticket
        return id + " " + vehicle + " @" + spot.getId() + " in=" + entryTime
                + (isActive() ? " (active)" : " out=" + exitTime + " fee=" + fee);   // add exit info only if it has left
    }
}