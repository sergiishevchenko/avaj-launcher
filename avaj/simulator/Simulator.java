package avaj.simulator;

import avaj.exceptions.AvajException;
import avaj.exceptions.InvalidArgumentsException;
import avaj.exceptions.SimulationWriteException;

public class Simulator {
	private static final String OUTPUT_FILE = "simulation.txt";

	public static void main(String[] args) {
		try {
			if (args.length != 1)
				throw new InvalidArgumentsException("Usage: java avaj.simulator.Simulator <scenario>");
			run(new ScenarioParser().parse(args[0]));
		} catch (AvajException e) {
			System.out.println("Error: " + e.getMessage());
			System.exit(1);
		}
	}

	private static void run(Scenario scenario) throws SimulationWriteException {
		SimulationLogger logger = SimulationLogger.getInstance();
		logger.open(OUTPUT_FILE);
		try {
			WeatherTower tower = new WeatherTower();
			for (Flyable flyable : scenario.getAircraft())
				flyable.registerTower(tower);
			for (int i = 0; i < scenario.getRuns() && tower.hasObservers(); i++) {
				tower.changeWeather();
				logger.checkErrors();
			}
		} finally {
			logger.close();
		}
	}
}
