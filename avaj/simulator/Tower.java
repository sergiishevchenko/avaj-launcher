package avaj.simulator;

import java.util.ArrayList;
import java.util.List;

public class Tower {
	private List<Flyable> observers = new ArrayList<>();

	public void register(Flyable flyable) {
		observers.add(flyable);
		SimulationLogger.getInstance().log("Tower says: " + flyable + " registered to weather tower.");
	}

	public void unregister(Flyable flyable) {
		observers.remove(flyable);
		SimulationLogger.getInstance().log("Tower says: " + flyable + " unregistered from weather tower.");
	}

	public boolean hasObservers() {
		return !observers.isEmpty();
	}

	protected void conditionChanged() {
		for (Flyable flyable : new ArrayList<>(observers))
			flyable.updateConditions();
	}
}
