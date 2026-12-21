package parkinglot.pricing;   // this file lives in parkinglot/pricing

import java.time.Duration;                // a length of time
import parkinglot.model.VehicleType;      // we need the hourly rate stored in VehicleType

/** Charges per STARTED hour, with a minimum of one hour. Example: 61 minutes counts as 2 hours. */
public class HourlyPricing implements PricingStrategy {     // "implements" = I promise to follow the PricingStrategy contract

    @Override
    public double calculateFee(VehicleType type, Duration parkedFor) {   // the method the contract demands
        long seconds = parkedFor.getSeconds();                           // total time parked, in seconds
        long startedHours = Math.max(1, (seconds + 3599) / 3600);        // round UP to whole hours (3600 sec = 1 hour), at least 1
        return startedHours * type.getHourlyRate();                      // hours x the price per hour of this vehicle type
    }
}
