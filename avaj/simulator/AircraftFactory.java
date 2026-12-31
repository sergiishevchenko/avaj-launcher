package avaj.simulator;

import avaj.exceptions.UnknownAircraftException;

public class AircraftFactory {
	private static final AircraftFactory INSTANCE = new AircraftFactory();
	private long id;

	private AircraftFactory() {
	}

	public static AircraftFactory getInstance() {
		return INSTANCE;
	}

	public Flyable newAircraft(String type, String name, Coordinates coordinates) throws UnknownAircraftException {
		Flyable flyable = switch (type) {
			case "Helicopter" -> new Helicopter(id + 1, name, coordinates);
			case "JetPlane" -> new JetPlane(id + 1, name, coordinates);
			case "Balloon" -> new Balloon(id + 1, name, coordinates);
			default -> throw new UnknownAircraftException(type);
		};
		id++;
		return flyable;
	}
}
