package parkinglot.service;   // this file lives in parkinglot/service

/**
 * Our own error type for normal parking problems: lot full, vehicle already inside, wrong ticket.
 * It extends Exception, so it is a CHECKED exception: Java forces whoever calls our methods to handle it.
 */
public class ParkingException extends Exception {          // "extends Exception" = we are creating a new kind of error
    private static final long serialVersionUID = 1L;       // version number Java wants on exceptions; ignore it

    public ParkingException(String message) {              // constructor: takes the error message
        super(message);                                    // pass the message up to Exception, which stores it
    }
}
