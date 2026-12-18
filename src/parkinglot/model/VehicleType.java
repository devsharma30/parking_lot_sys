package parkinglot.model;   // says which folder this file lives in: parkinglot/model

/**
 * The kinds of vehicle our parking lot accepts.
 * An enum is a FIXED list of named values. Nobody can invent a 4th type by accident.
 */

public enum VehicleType {                  // "enum" = a fixed list of allowed values
    BIKE(10), CAR(20), TRUCK(40);          // each value stores its price per hour (Rs). Order matters: BIKE < CAR < TRUCK

    private final double hourlyRate;       // price per hour. private = hidden from other classes, final = never changes

    VehicleType(double hourlyRate) {       // constructor: Java runs it once for each value above (BIKE, CAR, TRUCK)
        this.hourlyRate = hourlyRate;      // "this.hourlyRate" is the field, "hourlyRate" is the number passed in
    }

    public double getHourlyRate() {        // getter: lets other classes READ the rate
        return hourlyRate;                 // hand back the stored number
    }

    public boolean fitsIn(VehicleType spotType) {      // can this vehicle park in a spot built for 'spotType'?
        return this.ordinal() <= spotType.ordinal();   // ordinal() = position in the list (BIKE=0, CAR=1, TRUCK=2); smaller-or-equal fits
    }
}
