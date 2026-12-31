package avaj.exceptions;

public class UnknownAircraftException extends AvajException {
	public UnknownAircraftException(String type) {
		super("Unknown aircraft type: " + type);
	}
}
