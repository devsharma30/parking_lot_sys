package parkinglot.model;  

import java.util.Objects;   // gives us Objects.hash(...) used in hashCode() below

/**
 * Parent class of Car, Bike and Truck. It holds what ALL vehicles share (the license plate).
 * "abstract" means: you can never write new Vehicle(...), only new Car(...), new Bike(...), etc.
 */
public abstract class Vehicle {                       // abstract class = an unfinished template for the children

    private final String licensePlate;                // the plate, e.g. "RJ20 AB 1234". private + final = safe and unchangeable

    protected Vehicle(String licensePlate) {          // constructor. protected = only child classes (Car, Bike, Truck) can call it
        if (licensePlate == null || licensePlate.isBlank()) {                       // reject missing or empty plates
            throw new IllegalArgumentException("License plate cannot be empty");    // stop with an error message
        }
        this.licensePlate = licensePlate.trim().toUpperCase();   // clean it: remove spaces at the ends, make CAPITALS ("rj20" == "RJ20")
    }

    public String getLicensePlate() {                 // getter: other classes can read the plate
        return licensePlate;                          // give it back
    }

    public abstract VehicleType getType();            // no body: every child MUST write this (Car says CAR, Bike says BIKE...)

    /** Factory method: you say WHAT you want (a type), it decides HOW to build it. */
    public static Vehicle of(VehicleType type, String licensePlate) {   // static = call it as Vehicle.of(...) without an object
        return switch (type) {                                          // pick the right child class based on the type
            case BIKE -> new Bike(licensePlate);                        // type is BIKE: make a Bike
            case CAR -> new Car(licensePlate);                          // type is CAR: make a Car
            case TRUCK -> new Truck(licensePlate);                      // type is TRUCK: make a Truck
        };
    }

    @Override                                         // tells Java: "I am replacing a method that every object already has"
    public boolean equals(Object o) {                 // decides when two vehicles count as "the same"
        if (this == o) return true;                   // same object in memory, so obviously equal
        if (!(o instanceof Vehicle other)) return false;   // not a Vehicle at all (or null), so not equal. If it is one, call it "other"
        return licensePlate.equals(other.licensePlate);    // equal when the plates match
    }

    @Override
    public int hashCode() {                           // number used by HashSet/HashMap to store this object
        return Objects.hash(licensePlate);            // built from the plate, the same field equals() uses (they must match)
    }

    @Override
    public String toString() {                        // text shown when you print a vehicle
        return getType() + "[" + licensePlate + "]";  // example: CAR[RJ20 AB 1234]
    }
}