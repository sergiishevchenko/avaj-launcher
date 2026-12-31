package avaj.simulator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import avaj.exceptions.AvajException;
import avaj.exceptions.InvalidCoordinatesException;
import avaj.exceptions.InvalidScenarioException;
import avaj.exceptions.ScenarioReadException;

public class ScenarioParser {
	private static final int FIELD_COUNT = 5;

	public Scenario parse(String fileName) throws AvajException {
		List<String> lines = readLines(fileName);
		if (lines.isEmpty())
			throw new InvalidScenarioException("Empty scenario file");

		int runs = parseRuns(lines.get(0).strip());
		int end = lines.size();
		while (end > 1 && lines.get(end - 1).isBlank())
			end--;
		if (end == 1)
			throw new InvalidScenarioException("Scenario must contain at least one aircraft");

		List<Flyable> aircraft = new ArrayList<>();
		for (int i = 1; i < end; i++) {
			try {
				aircraft.add(parseAircraft(lines.get(i).strip()));
			} catch (AvajException e) {
				throw new InvalidScenarioException("Line " + (i + 1) + ": " + e.getMessage(), e);
			}
		}
		return new Scenario(runs, aircraft);
	}

	private List<String> readLines(String fileName) throws ScenarioReadException {
		try {
			return Files.readAllLines(Path.of(fileName));
		} catch (IOException | InvalidPathException e) {
			throw new ScenarioReadException("Cannot read scenario file: " + fileName, e);
		}
	}

	private int parseRuns(String value) throws InvalidScenarioException {
		Integer runs = parseNumber(value);
		if (runs == null || runs <= 0)
			throw new InvalidScenarioException("Simulation count must be a positive integer: " + value);
		return runs;
	}

	private Flyable parseAircraft(String line) throws AvajException {
		if (line.isEmpty())
			throw new InvalidScenarioException("Empty line");
		String[] fields = line.split("\\s+");
		if (fields.length != FIELD_COUNT)
			throw new InvalidScenarioException("Expected TYPE NAME LONGITUDE LATITUDE HEIGHT");

		Coordinates coordinates = new Coordinates(
				parseCoordinate("longitude", fields[2]),
				parseCoordinate("latitude", fields[3]),
				parseCoordinate("height", fields[4]));
		return AircraftFactory.getInstance().newAircraft(fields[0], fields[1], coordinates);
	}

	private int parseCoordinate(String name, String value) throws InvalidCoordinatesException {
		Integer coordinate = parseNumber(value);
		if (coordinate == null)
			throw new InvalidCoordinatesException("Invalid " + name + ": " + value);
		return coordinate;
	}

	private Integer parseNumber(String value) {
		if (!value.matches("[0-9]+"))
			return null;
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
