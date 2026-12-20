package parkinglot.model;   // this file lives in parkinglot/model

/**
 * One parking spot. It protects its own state: the only way to put a vehicle in or take it out
 * is park() / unpark(), and those methods enforce the rules (this idea is called encapsulation).
 */
public class ParkingSpot {

    private final String id;           // name of the spot, like "F1-CAR-01" (floor 1, car spot, number 1)
    private final int floor;           // which floor it is on
    private final VehicleType type;    // the BIGGEST vehicle this spot was built for (BIKE, CAR or TRUCK)
    private Vehicle parked;            // the vehicle inside right now; null means the spot is free

    public ParkingSpot(String id, int floor, VehicleType type) {   // constructor: builds a spot
        this.id = id;              // store the name
        this.floor = floor;        // store the floor
        this.type = type;          // store the spot type
    }

    public boolean isFree() {      // is the spot empty?
        return parked == null;     // true when no vehicle is stored
    }

    public boolean canFit(Vehicle vehicle) {                    // could this vehicle park here right now?
        return isFree() && vehicle.getType().fitsIn(type);      // spot must be empty AND big enough
    }

    public void park(Vehicle vehicle) {                         // put a vehicle in the spot
        if (!canFit(vehicle)) {                                 // safety check: refuse if it cannot fit
            throw new IllegalStateException("Spot " + id + " cannot take " + vehicle);   // stop with an error
        }
        parked = vehicle;                                       // remember the vehicle: the spot is now taken
    }

    public void unpark() {                                      // take the vehicle out
        if (isFree()) {                                         // nothing to remove?
            throw new IllegalStateException("Spot " + id + " is already empty");   // that is a bug, so stop with an error
        }
        parked = null;                                          // clear it: the spot is free again
    }

    public String getId() { return id; }                        // getters: let other classes read the private fields
    public int getFloor() { return floor; }
    public VehicleType getType() { return type; }
    public Vehicle getParked() { return parked; }

    @Override
    public String toString() {                                  // text shown when you print a spot
        return id + (isFree() ? " (free)" : " (" + parked + ")");   // "F1-CAR-01 (free)" or "F1-CAR-01 (CAR[RJ20 AB 1])"
    }
}

