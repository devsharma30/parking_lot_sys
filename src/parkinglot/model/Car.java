package parkinglot.model;   // this file lives in parkinglot/model

/** A Car is a kind of Vehicle (inheritance: "Car IS-A Vehicle"). */
public class Car extends Vehicle {                   // "extends Vehicle" = get everything Vehicle has (plate, equals, toString...)

    public Car(String licensePlate) {                // constructor: runs when you write new Car("...")
        super(licensePlate);                        // "super" = call the parent's constructor to store the plate
    }

    @Override
    public VehicleType getType() {                  // fills in the abstract method that Vehicle demanded
        return VehicleType.CAR;                      // this child always reports its own type
    }
}