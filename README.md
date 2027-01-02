# Avaj Launcher

Aircraft flight simulator in Java. The program reads a scenario file, creates the listed aircraft, applies a fixed number of weather changes, and writes the simulation log to `simulation.txt`.

The design follows the UML class diagram in `docs/avaj_uml.png` and uses the Observer, Singleton, and Factory patterns.

## Requirements

- `javac`
- `java`

## Build and run

```sh
find * -name "*.java" > sources.txt
javac @sources.txt
java avaj.simulator.Simulator docs/scenario.txt
```

The program takes exactly one argument: the path to a scenario file. On success it writes `simulation.txt` in the current directory and prints nothing. On error it prints a message to standard output and exits with code 1.

Example log lines:

```text
Tower says: Balloon#B1(1) registered to weather tower.
Balloon#B1(1): Let's enjoy the good weather and take some pics.
Balloon#B1(1) landing.
Tower says: Balloon#B1(1) unregistered from weather tower.
```

## Scenario format

The first line is a positive integer: the number of weather changes.

Each following line describes one aircraft:

```text
TYPE NAME LONGITUDE LATITUDE HEIGHT
```

`TYPE` is `JetPlane`, `Helicopter`, or `Balloon`. Coordinates must be non-negative integers. Height is kept in the range `0`–`100`. An example scenario is in `docs/scenario.txt`.

The program validates the whole file before the simulation starts. An invalid file stops execution and prints the reason, including the line number when the error is inside the file.

## Tests

```sh
find avaj -name "*.java" > sources.txt
javac @sources.txt
java avaj.simulator.AvajTest
```

## Project layout

```text
avaj/simulator/     simulation classes and tests
avaj/exceptions/    custom exceptions
docs/               subject, scenario, and UML diagram
docs/ru/            detailed description in Russian
```
