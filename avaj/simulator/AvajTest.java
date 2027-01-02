package avaj.simulator;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import avaj.exceptions.AvajException;
import avaj.exceptions.InvalidScenarioException;
import avaj.exceptions.ScenarioReadException;

public class AvajTest {
	private static int passed;
	private static int failed;
	private static Path workDir;

	public static void main(String[] args) throws Exception {
		workDir = Files.createTempDirectory("avaj-test");
		try {
			testCoordinatesClampHeight();
			testWeatherIsStableAndKnown();
			testFactoryCreatesTypesAndUniqueIds();
			testFactoryRejectsUnknownTypeWithoutConsumingId();
			testParserAcceptsValidScenario();
			testParserRejectsInvalidFiles();
			testAircraftMovesAndLands();
			testHeightStaysAtMostHundred();
			testGroundedAircraftLandsOnRegister();
			testSimulatorRejectsBadArguments();
			testSimulatorWritesLogForValidScenario();
			testSimulatorStopsOnInvalidScenario();
		} finally {
			deleteTree(workDir);
		}
		System.out.println(passed + " passed, " + failed + " failed");
		if (failed > 0)
			System.exit(1);
	}

	private static void testCoordinatesClampHeight() {
		check("height above 100 becomes 100", new Coordinates(1, 2, 768).getHeight() == 100);
		check("negative height becomes 0", new Coordinates(1, 2, -4).getHeight() == 0);
		check("height inside range stays unchanged", new Coordinates(1, 2, 42).getHeight() == 42);
	}

	private static void testWeatherIsStableAndKnown() {
		WeatherProvider provider = WeatherProvider.getInstance();
		String first = provider.getCurrentWeather(new Coordinates(2, 3, 20));
		String second = provider.getCurrentWeather(new Coordinates(2, 3, 20));
		check("same coordinates always give the same weather", first.equals(second));
		check("weather is one of the four known values", isKnownWeather(first));
	}

	private static void testFactoryCreatesTypesAndUniqueIds() throws Exception {
		AircraftFactory factory = AircraftFactory.getInstance();
		Flyable first = factory.newAircraft("Balloon", "B1", new Coordinates(1, 1, 10));
		Flyable second = factory.newAircraft("JetPlane", "J1", new Coordinates(1, 1, 10));
		Flyable third = factory.newAircraft("Helicopter", "H1", new Coordinates(1, 1, 10));
		check("factory creates Balloon", first instanceof Balloon);
		check("factory creates JetPlane", second instanceof JetPlane);
		check("factory creates Helicopter", third instanceof Helicopter);
		check("aircraft ids are unique",
				idOf(first) != idOf(second) && idOf(second) != idOf(third) && idOf(first) != idOf(third));
		check("aircraft label uses type, name and id", first.toString().startsWith("Balloon#B1("));
	}

	private static void testFactoryRejectsUnknownTypeWithoutConsumingId() throws Exception {
		AircraftFactory factory = AircraftFactory.getInstance();
		Flyable before = factory.newAircraft("Balloon", "Before", new Coordinates(1, 1, 10));
		boolean rejected = false;
		try {
			factory.newAircraft("Ufo", "U1", new Coordinates(1, 1, 10));
		} catch (AvajException e) {
			rejected = e.getMessage().contains("Unknown aircraft type: Ufo");
		}
		Flyable after = factory.newAircraft("Balloon", "After", new Coordinates(1, 1, 10));
		check("unknown type is rejected", rejected);
		check("failed creation does not consume an id", idOf(after) == idOf(before) + 1);
	}

	private static void testParserAcceptsValidScenario() throws Exception {
		Path file = writeScenario("valid.txt", """
				2
				Balloon B1 2 3 20
				JetPlane J2 11 99 768

				""");
		Scenario scenario = new ScenarioParser().parse(file.toString());
		check("parser keeps the run count", scenario.getRuns() == 2);
		check("parser creates every aircraft", scenario.getAircraft().size() == 2);
		check("parser clamps height above 100",
				((JetPlane) scenario.getAircraft().get(1)).coordinates.getHeight() == 100);
	}

	private static void testParserRejectsInvalidFiles() throws Exception {
		checkParseFails("missing file", workDir.resolve("missing.txt").toString(), ScenarioReadException.class);
		checkParseFails("empty file", writeScenario("empty.txt", "").toString(), InvalidScenarioException.class);
		checkParseFails("zero runs", writeScenario("zero.txt", "0\nBalloon B 1 1 1\n").toString(),
				InvalidScenarioException.class);
		checkParseFails("plus sign", writeScenario("plus.txt", "+2\nBalloon B 1 1 1\n").toString(),
				InvalidScenarioException.class);
		checkParseFails("no aircraft", writeScenario("only.txt", "3\n").toString(), InvalidScenarioException.class);
		checkParseFails("negative coordinate", writeScenario("neg.txt", "1\nBalloon B -1 1 1\n").toString(),
				InvalidScenarioException.class);
		checkParseFails("unknown type", writeScenario("ufo.txt", "1\nUfo U 1 1 1\n").toString(),
				InvalidScenarioException.class);
		checkParseFails("blank line in the middle", writeScenario("blank.txt", "1\n\nBalloon B 1 1 1\n").toString(),
				InvalidScenarioException.class);
		checkParseFails("short line", writeScenario("short.txt", "1\nBalloon B 1 1\n").toString(),
				InvalidScenarioException.class);
		checkParseFails("overflow", writeScenario("big.txt", "1\nBalloon B 1 1 99999999999\n").toString(),
				InvalidScenarioException.class);
	}

	private static void testAircraftMovesAndLands() throws Exception {
		Path log = workDir.resolve("move-log.txt");
		SimulationLogger logger = SimulationLogger.getInstance();
		logger.open(log.toString());
		WeatherTower tower = new WeatherTower();
		Balloon balloon = new Balloon(1, "B1", new Coordinates(2, 3, 6));
		balloon.registerTower(tower);
		Coordinates previous = balloon.coordinates;
		boolean movementOk = true;
		for (int i = 0; i < 20 && tower.hasObservers(); i++) {
			tower.changeWeather();
			Coordinates current = balloon.coordinates;
			if (current.getLongitude() < previous.getLongitude()
					|| current.getLatitude() < previous.getLatitude()
					|| current.getHeight() < 0
					|| current.getHeight() > 100)
				movementOk = false;
			previous = current;
		}
		logger.close();
		String output = Files.readString(log);
		check("aircraft movement stays within the rules", movementOk);
		check("landed balloon leaves the tower", !tower.hasObservers());
		check("landing is logged", output.contains("Balloon#B1(1) landing."));
		check("unregister is logged", output.contains("Tower says: Balloon#B1(1) unregistered from weather tower."));
	}

	private static void testHeightStaysAtMostHundred() throws Exception {
		Path log = workDir.resolve("height-log.txt");
		SimulationLogger logger = SimulationLogger.getInstance();
		logger.open(log.toString());
		WeatherTower tower = new WeatherTower();
		JetPlane plane = new JetPlane(2, "J1", new Coordinates(23, 44, 99));
		plane.registerTower(tower);
		boolean capped = true;
		for (int i = 0; i < 15 && tower.hasObservers(); i++) {
			tower.changeWeather();
			if (plane.coordinates.getHeight() > 100)
				capped = false;
		}
		logger.close();
		check("jet height never exceeds 100", capped);
	}

	private static void testGroundedAircraftLandsOnRegister() throws Exception {
		Path log = workDir.resolve("ground-log.txt");
		SimulationLogger logger = SimulationLogger.getInstance();
		logger.open(log.toString());
		WeatherTower tower = new WeatherTower();
		Helicopter helicopter = new Helicopter(3, "H1", new Coordinates(1, 1, 0));
		helicopter.registerTower(tower);
		logger.close();
		String output = Files.readString(log);
		check("aircraft at height 0 leaves immediately", !tower.hasObservers());
		check("grounded aircraft logs landing", output.contains("Helicopter#H1(3) landing."));
	}

	private static void testSimulatorRejectsBadArguments() {
		Result missing = runSimulator();
		Result extra = runSimulator("a", "b");
		check("missing argument fails", missing.exitCode == 1);
		check("missing argument prints usage",
				missing.output.contains("Usage: java avaj.simulator.Simulator <scenario>"));
		check("extra argument fails", extra.exitCode == 1);
	}

	private static void testSimulatorWritesLogForValidScenario() throws Exception {
		Path scenario = writeScenario("run.txt", """
				3
				Balloon B1 2 3 20
				Helicopter H1 4 5 10
				""");
		Result result = runSimulator(scenario.toString());
		Path log = workDir.resolve("simulation.txt");
		check("valid scenario succeeds", result.exitCode == 0);
		check("valid scenario creates simulation.txt", Files.exists(log));
		if (!Files.exists(log))
			return;
		String output = Files.readString(log);
		check("log contains registration", output.contains("Tower says: Balloon#"));
		check("log contains weather message", output.contains("Balloon#B1(") && output.contains(": "));
	}

	private static void testSimulatorStopsOnInvalidScenario() throws Exception {
		Path scenario = writeScenario("bad.txt", "1\nUfo U 1 1 1\n");
		Files.deleteIfExists(workDir.resolve("simulation.txt"));
		Result result = runSimulator(scenario.toString());
		check("invalid scenario fails", result.exitCode == 1);
		check("invalid scenario prints the line error", result.output.contains("Line 2: Unknown aircraft type: Ufo"));
		check("invalid scenario does not create simulation.txt", !Files.exists(workDir.resolve("simulation.txt")));
	}

	private static void checkParseFails(String name, String file, Class<? extends AvajException> type) {
		boolean matched = false;
		try {
			new ScenarioParser().parse(file);
		} catch (AvajException e) {
			matched = type.isInstance(e);
		}
		check(name, matched);
	}

	private static Result runSimulator(String... args) {
		try {
			ProcessBuilder builder = new ProcessBuilder(javaCommand(args));
			builder.directory(workDir.toFile());
			builder.redirectErrorStream(true);
			Process process = builder.start();
			String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
			return new Result(process.waitFor(), output);
		} catch (Exception e) {
			check("simulator process starts", false);
			return new Result(1, String.valueOf(e.getMessage()));
		}
	}

	private static List<String> javaCommand(String... args) {
		List<String> command = new ArrayList<>();
		command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
		command.add("-cp");
		command.add(absoluteClassPath());
		command.add(Simulator.class.getName());
		for (String arg : args)
			command.add(arg);
		return command;
	}

	private static String absoluteClassPath() {
		String[] entries = System.getProperty("java.class.path").split(File.pathSeparator);
		StringBuilder classPath = new StringBuilder();
		for (int i = 0; i < entries.length; i++) {
			if (i > 0)
				classPath.append(File.pathSeparator);
			classPath.append(Path.of(entries[i]).toAbsolutePath());
		}
		return classPath.toString();
	}

	private static Path writeScenario(String name, String content) throws IOException {
		Path file = workDir.resolve(name);
		Files.writeString(file, content);
		return file;
	}

	private static boolean isKnownWeather(String weather) {
		return weather.equals("RAIN") || weather.equals("FOG") || weather.equals("SUN") || weather.equals("SNOW");
	}

	private static long idOf(Flyable flyable) {
		String label = flyable.toString();
		int start = label.lastIndexOf('(') + 1;
		int end = label.lastIndexOf(')');
		return Long.parseLong(label.substring(start, end));
	}

	private static void check(String name, boolean condition) {
		if (condition) {
			passed++;
			return;
		}
		failed++;
		System.out.println("FAIL: " + name);
	}

	private static void deleteTree(Path root) throws IOException {
		if (!Files.exists(root))
			return;
		try (var paths = Files.walk(root)) {
			paths.sorted((left, right) -> right.compareTo(left)).forEach(path -> {
				try {
					Files.deleteIfExists(path);
				} catch (IOException e) {
					throw new RuntimeException(e);
				}
			});
		}
	}

	private record Result(int exitCode, String output) {
	}
}
