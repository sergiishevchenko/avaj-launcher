package avaj.simulator;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import avaj.exceptions.SimulationWriteException;

public class SimulationLogger {
	private static final SimulationLogger INSTANCE = new SimulationLogger();
	private BufferedWriter writer;
	private IOException failure;
	private String fileName;

	private SimulationLogger() {
	}

	public static SimulationLogger getInstance() {
		return INSTANCE;
	}

	public void open(String fileName) throws SimulationWriteException {
		this.fileName = fileName;
		failure = null;
		try {
			writer = Files.newBufferedWriter(Path.of(fileName));
		} catch (IOException e) {
			throw writeError(e);
		}
	}

	public void log(String message) {
		if (failure != null)
			return;
		try {
			writer.write(message);
			writer.newLine();
		} catch (IOException e) {
			failure = e;
		}
	}

	public void checkErrors() throws SimulationWriteException {
		if (failure != null)
			throw writeError(failure);
	}

	public void close() throws SimulationWriteException {
		try {
			writer.close();
		} catch (IOException e) {
			if (failure == null)
				failure = e;
		}
		checkErrors();
	}

	private SimulationWriteException writeError(IOException e) {
		return new SimulationWriteException("Cannot write to " + fileName + ": " + e, e);
	}
}
