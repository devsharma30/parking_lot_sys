package parkinglot.pricing;   // this file lives in parkinglot/pricing

import java.time.Duration;                // a length of time
import parkinglot.model.VehicleType;      // we use VehicleType from the model folder

/**
 * An INTERFACE is a contract: "anything that calls itself a PricingStrategy must have calculateFee".
 * ParkingLot only knows this contract, not the details, so you can change how prices work
 * (hourly, flat, weekend...) without touching ParkingLot. This idea is the Strategy pattern.
 */
@FunctionalInterface                      // exactly one method, so a short lambda like (type, d) -> 50.0 can be used too
public interface PricingStrategy {
    double calculateFee(VehicleType type, Duration parkedFor);   // no body: given vehicle type + time parked, return the fee
}
