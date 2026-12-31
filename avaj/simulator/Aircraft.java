package avaj.simulator;

public abstract class Aircraft extends Flyable {
	protected long id;
	protected String name;
	protected Coordinates coordinates;

	protected Aircraft(long id, String name, Coordinates coordinates) {
		this.id = id;
		this.name = name;
		this.coordinates = coordinates;
	}

	@Override
	public String toString() {
		return getClass().getSimpleName() + "#" + name + "(" + id + ")";
	}

	@Override
	public void registerTower(WeatherTower weatherTower) {
		super.registerTower(weatherTower);
		if (coordinates.getHeight() == 0)
			land();
	}

	protected void react(int dLon, int dLat, int dH, String msg) {
		SimulationLogger.getInstance().log(this + ": " + msg);
		coordinates = new Coordinates(
				advance(coordinates.getLongitude(), dLon),
				advance(coordinates.getLatitude(), dLat),
				coordinates.getHeight() + dH);
		if (coordinates.getHeight() == 0)
			land();
	}

	private int advance(int value, int delta) {
		return (int) Math.min((long) value + delta, Integer.MAX_VALUE);
	}

	private void land() {
		SimulationLogger.getInstance().log(this + " landing.");
		weatherTower.unregister(this);
	}
}
