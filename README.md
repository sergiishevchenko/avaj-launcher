# Avaj Launcher

Aircraft flight simulator in Java. The program reads a scenario file, runs a fixed number of weather changes, and writes the simulation log to `simulation.txt`.

## Requirements

- `javac`
- `java`

## Build and run

```sh
find * -name "*.java" > sources.txt
javac @sources.txt
java avaj.simulator.Simulator docs/scenario.txt
```

The program takes one argument: the path to a scenario file. On success it writes `simulation.txt`. On error it prints a message to standard output and exits with code 1.

## Scenario format

The first line is a positive integer: the number of weather changes.

Each following line describes one aircraft:

```text
TYPE NAME LONGITUDE LATITUDE HEIGHT
```

`TYPE` is `JetPlane`, `Helicopter`, or `Balloon`.

## Documentation

A detailed description of the design, weather rules, and validation is in [docs/HOW_IT_WORKS.md](docs/HOW_IT_WORKS.md).
