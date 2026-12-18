package parkinglot.model;   // this file lives in parkinglot/model

/** A Truck is a kind of Vehicle (inheritance: "Truck IS-A Vehicle"). */
public class Truck extends Vehicle {                   // "extends Vehicle" = get everything Vehicle has (plate, equals, toString...)

    public Truck(String licensePlate) {                // constructor: runs when you write new Truck("...")
        super(licensePlate);                        // "super" = call the parent's constructor to store the plate
    }

    @Override
    public VehicleType getType() {                  // fills in the abstract method that Vehicle demanded
        return VehicleType.TRUCK;                      // this child always reports its own type
    }
}

