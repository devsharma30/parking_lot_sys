package parkinglot.model;   // this file lives in parkinglot/model

/** A Bike is a kind of Vehicle (inheritance: "Bike IS-A Vehicle"). */
public class Bike extends Vehicle {                   // "extends Vehicle" = get everything Vehicle has (plate, equals, toString...)

    public Bike(String licensePlate) {                // constructor: runs when you write new Bike("...")
        super(licensePlate);                        // "super" = call the parent's constructor to store the plate
    }

    @Override
    public VehicleType getType() {                  // fills in the abstract method that Vehicle demanded
        return VehicleType.BIKE;                      // this child always reports its own type
    }
}

