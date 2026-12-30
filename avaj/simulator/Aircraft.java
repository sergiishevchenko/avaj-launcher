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

	protected void react(int dLon, int dLat, int dH, String msg) {
		Simulator.log(this + ": " + msg);
		int h = coordinates.getHeight() + dH;
		if (h > 100)
			h = 100;
		coordinates = new Coordinates(
				coordinates.getLongitude() + dLon,
				coordinates.getLatitude() + dLat,
				Math.max(h, 0));
		if (h <= 0) {
			Simulator.log(this + " landing.");
			weatherTower.unregister(this);
		}
	}
}
