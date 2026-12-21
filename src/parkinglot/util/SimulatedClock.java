package parkinglot.util;   // this file lives in parkinglot/util

import java.time.Clock;       // Java's built-in clock type
import java.time.Duration;    // a length of time
import java.time.Instant;     // one exact moment in time
import java.time.ZoneId;      // a time zone

/**
 * A fake clock that only moves when WE tell it to (advance). Real parking takes hours, but with
 * this clock the demo and the tests can say "75 minutes later" instantly.
 */
public class SimulatedClock extends Clock {       // our clock is a kind of Clock, so ParkingLot can use it

    private Instant now;           // the current fake time
    private final ZoneId zone;     // the time zone

    public SimulatedClock(Instant start, ZoneId zone) {   // constructor: choose the start time
        this.now = start;          // store the start time
        this.zone = zone;          // store the zone
    }

    public void advance(Duration amount) {   // move the fake time forward
        now = now.plus(amount);              // add the amount to the current time
    }

    @Override public ZoneId getZone() { return zone; }                                         // required by Clock: our zone
    @Override public Clock withZone(ZoneId newZone) { return new SimulatedClock(now, newZone); }   // required by Clock: copy with a new zone
    @Override public Instant instant() { return now; }                                         // required by Clock: "what time is it?"
}
