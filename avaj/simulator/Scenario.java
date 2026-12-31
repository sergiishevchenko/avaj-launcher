package avaj.simulator;

import java.util.List;

public class Scenario {
	private final int runs;
	private final List<Flyable> aircraft;

	Scenario(int runs, List<Flyable> aircraft) {
		this.runs = runs;
		this.aircraft = aircraft;
	}

	public int getRuns() {
		return runs;
	}

	public List<Flyable> getAircraft() {
		return aircraft;
	}
}
