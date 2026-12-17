# Parking Lot System (Java)

A console application that simulates a multi-floor parking lot: vehicles enter and get a ticket,
leave and pay a fee based on how long they stayed, and the lot reports its revenue.
Built with plain Java (no frameworks) to practise object-oriented design.

## Features
- Bikes, cars and trucks; each parks in the smallest free spot that fits (best fit)
- Ticket on entry, fee on exit (hourly pricing, per started hour, minimum one hour)
- Rejects a full lot, a duplicate vehicle, and an invalid ticket with custom exceptions
- Revenue report: total and per vehicle type (Java Streams)
- Swappable pricing through a `PricingStrategy` (even a one-line lambda)
- Simulated clock so time-based behaviour can be tested and demoed instantly
- Thread-safe `enter()` / `exit()`
- 15 automated checks

## Tech
Java 17+, plain `javac`, no external libraries.

## OOP concepts and patterns used
| Concept | Where |
|---|---|
| Encapsulation | `ParkingSpot` hides its state behind `park()` / `unpark()` |
| Abstraction + inheritance | `Vehicle` (abstract) with `Car`, `Bike`, `Truck` |
| Polymorphism | `Vehicle.getType()`, `PricingStrategy.calculateFee()` |
| Interface + Strategy pattern | `PricingStrategy` with `HourlyPricing` or a lambda |
| Static factory method | `Vehicle.of(type, plate)` |
| Dependency injection | `ParkingLot` receives its `PricingStrategy` and `Clock` |
| Custom checked exception | `ParkingException` |
| Collections | `List`, `Set`, `Map`, `EnumMap` |
| Streams and lambdas | best-fit spot search, revenue reports |
| Synchronization | `synchronized` `enter()` / `exit()` |

## Project structure
```
src/parkinglot/
  model/     VehicleType, Vehicle, Car, Bike, Truck, ParkingSpot, Ticket
  pricing/   PricingStrategy, HourlyPricing
  service/   ParkingLot, ParkingException
  util/      SimulatedClock
  app/       Main
  test/      ParkingLotTest
```

## Class diagram
```mermaid
classDiagram
    class Vehicle {
        <<abstract>>
        -licensePlate
        +getType() VehicleType
        +of(type, plate)$ Vehicle
    }
    Vehicle <|-- Car
    Vehicle <|-- Bike
    Vehicle <|-- Truck
    class PricingStrategy {
        <<interface>>
        +calculateFee(type, duration) double
    }
    PricingStrategy <|.. HourlyPricing
    class ParkingLot {
        +enter(vehicle) Ticket
        +exit(ticketId) Ticket
        +totalRevenue() double
    }
    ParkingLot o-- ParkingSpot
    ParkingLot --> PricingStrategy
    ParkingLot --> Ticket
    Ticket --> Vehicle
    Ticket --> ParkingSpot
    ParkingSpot --> Vehicle
```

## Run it
```
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out parkinglot.app.Main demo          # scripted demo
java -cp out parkinglot.app.Main               # interactive menu
java -cp out parkinglot.test.ParkingLotTest    # tests
```

## Sample output (demo)
```
Parked: F1-CAR-01, F1-BIKE-01, F1-TRUCK-01
Free spots: {BIKE=1, CAR=5, TRUCK=0}
Car leaves after 75 min -> fee 40.0
Truck leaves after 3h15 -> fee 160.0
```

## Ideas for next versions
- Save ticket history to a CSV file
- Observer pattern for a live display board
- JUnit 5 tests and Maven
- REST API with Spring Boot
