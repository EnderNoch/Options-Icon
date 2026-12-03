package pl.endernoch.optionsicon;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import sun.misc.Signal;

/**
 * Restart Game that works with any launcher.
 *
 * <p>A launcher watches the one Java process it started: while that process lives, the game is
 * "running" (play time, log, Stop button). So that process never goes away during a restart.
 * The first restart closes the game the normal way (window and all); then, at the end of the game's
 * main method, the process stays as a small keeper (on macOS it also leaves the Dock): it starts the game again as its own child, with the same Java
 * settings, account, profile folder and mods, passes the child's log through to the launcher, and
 * waits. When the child is restarted too, it only leaves a marker file and closes; the keeper sees
 * the marker and starts the game once more. When the child closes for good, the keeper ends with the
 * child's exit code, and the launcher sees the game closed. Stop in the launcher ends the keeper,
 * and the child closes with it.
 */
public final class Restart {
	private static final String KNOT_CLIENT = "net.fabricmc.loader.impl.launch.knot.KnotClient";

	/** Set on a game started by the keeper: the keeper's process id. */
	private static final String KEEPER_PID = "options-icon.keeper";
	/** Set on a game started by the keeper: the file it creates to ask the keeper for another restart. */
	private static final String RESTART_MARKER = "options-icon.restart-marker";

	/** Set by Restart Game in the launcher's own process; {@link #keepIfRestarting} runs it after the game has closed. */
	private static volatile List<String> pendingCommand;

	private Restart() {
	}

	/**
	 * Called from the end of the game's main method (MainMixin), on the main thread, after the window is
	 * closed and before the game's shutdown watchdog starts. Without a pending restart it does nothing.
	 */
	public static void keepIfRestarting() {
		List<String> command = pendingCommand;
		if (command == null) {
			return;
		}
		MacApp.leaveDock();
		System.exit(keep(command));
	}

	/**
	 * In a game started by the keeper: close the game when the keeper is gone (Stop in the launcher).
	 * The keeper holds the write end of this game's standard input; when the keeper ends for any reason
	 * the system closes it and the read below returns end of file. (ProcessHandle.onExit on the keeper
	 * fired while the keeper was still waiting, 2026-12-03, so it is not used.)
	 */
	static void watchKeeper() {
		String keeper = System.getProperty(KEEPER_PID);
		if (keeper == null) {
			return;
		}
		OptionsIcon.LOGGER.info("Started by the restart keeper (pid {}), {}", keeper,
			ProcessHandle.of(parsePid(keeper)).map(h -> "keeper is alive").orElse("ProcessHandle cannot see the keeper"));
		Thread watcher = new Thread(() -> {
			try {
				byte[] buffer = new byte[256];
				while (System.in.read(buffer) >= 0) {
					// The keeper never writes; just wait for the pipe to close.
				}
			} catch (IOException e) {
				OptionsIcon.LOGGER.warn("Lost the restart keeper's pipe", e);
			}
			keeperGone();
		}, "Options Icon keeper watch");
		watcher.setDaemon(true);
		watcher.start();
	}

	private static long parsePid(String pid) {
		try {
			return Long.parseLong(pid);
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private static void keeperGone() {
		OptionsIcon.LOGGER.info("The launcher stopped the game, closing");
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft != null) {
			minecraft.execute(minecraft::stop);
		} else {
			System.exit(0);
		}
	}

	static void restart() {
		String marker = System.getProperty(RESTART_MARKER);
		if (marker != null) {
			// Started by the keeper: it does the restart once this game has closed.
			try {
				Files.createFile(Path.of(marker));
			} catch (IOException e) {
				OptionsIcon.LOGGER.error("Could not ask for a restart", e);
				return;
			}
		} else {
			List<String> command = command();
			if (command == null) {
				OptionsIcon.LOGGER.error("Could not read the game's command line, so the game is not restarted");
				return;
			}
			pendingCommand = command;
		}
		OptionsIcon.LOGGER.info("Restarting the game");
		Minecraft.getInstance().stop();
	}

	/** Runs in the launcher's own process after the game has closed; returns the exit code to end with. */
	private static int keep(List<String> command) {
		int exitCode = 0;
		try {
			Path marker = Files.createTempDirectory("options-icon").resolve("restart");
			List<String> childCommand = new ArrayList<>(command);
			// JVM options go before the main class.
			int main = childCommand.indexOf(KNOT_CLIENT);
			childCommand.add(main, "-D" + RESTART_MARKER + "=" + marker);
			childCommand.add(main, "-D" + KEEPER_PID + "=" + ProcessHandle.current().pid());
			if (System.getProperty("os.name", "").startsWith("Windows")) {
				childCommand = withArgFile(childCommand, marker.resolveSibling("java-options.txt"));
			}
			File directory = new File(System.getProperty("user.dir"));

			// The old game's memory is not needed while waiting.
			System.gc();
			recordKeeperExit();

			while (true) {
				Files.deleteIfExists(marker);
				Process child = new ProcessBuilder(childCommand).directory(directory).inheritIO()
					.redirectInput(ProcessBuilder.Redirect.PIPE).start();
				keeperLog("started the game again, pid " + child.pid());
				stopChildOnSignals(child);
				exitCode = child.waitFor();
				if (!Files.exists(marker)) {
					break;
				}
				OptionsIcon.LOGGER.info("Restarting the game again");
			}
			keeperLog("the game closed with exit code " + exitCode + ", keeper ends");
			Files.deleteIfExists(marker);
			Files.deleteIfExists(marker.resolveSibling("java-options.txt"));
			Files.deleteIfExists(marker.getParent());
		} catch (Exception e) {
			OptionsIcon.LOGGER.error("Could not start the game again", e);
		}
		return exitCode;
	}

	/**
	 * Windows limits a command line to 32767 characters, and the game's class path alone can come close
	 * (launchers often pass it in a file for that reason). So the Java options and class path go into
	 * an argument file (java @file); the game arguments stay on the command line.
	 */
	private static List<String> withArgFile(List<String> command, Path file) throws IOException {
		int main = command.indexOf(KNOT_CLIENT);
		List<String> lines = new ArrayList<>();
		for (String argument : command.subList(1, main)) {
			lines.add('"' + argument.replace("\\", "\\\\").replace("\"", "\\\"") + '"');
		}
		// The java launcher reads the file in the system's own encoding, not UTF-8 (user names with accents).
		Files.write(file, lines, java.nio.charset.Charset.forName(
			System.getProperty("native.encoding", "UTF-8"), java.nio.charset.StandardCharsets.UTF_8));
		List<String> result = new ArrayList<>();
		result.add(command.getFirst());
		result.add("@" + file);
		result.addAll(command.subList(main, command.size()));
		return result;
	}

	/** Stop in a launcher sends the keeper a signal (macOS, Linux): pass it on and end with the child. */
	private static void stopChildOnSignals(Process child) {
		for (String name : List.of("TERM", "INT", "HUP")) {
			try {
				Signal.handle(new Signal(name), signal -> {
					child.destroy();
					try {
						child.waitFor();
					} catch (InterruptedException ignored) {
						Thread.currentThread().interrupt();
					}
					Runtime.getRuntime().halt(128 + signal.getNumber());
				});
			} catch (IllegalArgumentException ignored) {
				// Signal not available on this system (Windows has no HUP).
			}
		}
	}

	/**
	 * The game's command line, rebuilt from this JVM: its options, class path, Fabric's main class and
	 * the game arguments. The launcher's own wrapper (if it has one) is left out, so the game starts
	 * straight away instead of waiting for the launcher.
	 */
	private static List<String> command() {
		String classPath = System.getProperty("java.class.path");
		if (classPath == null || classPath.isEmpty()) {
			return null;
		}
		boolean windows = System.getProperty("os.name", "").startsWith("Windows");
		List<String> command = new ArrayList<>();
		command.add(Path.of(System.getProperty("java.home"), "bin", windows ? "java.exe" : "java").toString());
		for (String argument : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
			// The Modrinth App's wrapper (theseus) waits for the app's go-ahead, which a game started here never gets.
			if (argument.startsWith("-javaagent:") && argument.contains("theseus")
					|| argument.startsWith("-Dmodrinth.internal.")
					|| argument.startsWith("-D" + KEEPER_PID + "=")
					|| argument.startsWith("-D" + RESTART_MARKER + "=")) {
				continue;
			}
			command.add(argument);
		}
		// The java launcher keeps some options to itself, so they are missing from the JVM's own list:
		// -XstartOnFirstThread above all, without which the game cannot open a window on macOS.
		List<String> launcherOptions = ProcessHandle.current().info().arguments()
			.map(arguments -> Arrays.stream(arguments)
				.filter(argument -> argument.equals("-XstartOnFirstThread") || argument.startsWith("-Xdock:"))
				.toList())
			.orElse(List.of());
		command.addAll(1, launcherOptions);
		if (System.getProperty("os.name", "").startsWith("Mac") && !command.contains("-XstartOnFirstThread")) {
			command.add(1, "-XstartOnFirstThread");
		}
		command.add("-cp");
		command.add(Arrays.stream(classPath.split(File.pathSeparator))
			.filter(entry -> !entry.endsWith("theseus.jar"))
			.collect(Collectors.joining(File.pathSeparator)));
		command.add(KNOT_CLIENT);
		command.addAll(Arrays.asList(FabricLoader.getInstance().getLaunchArguments(false)));
		return command;
	}

	/** The keeper's own notes, in logs/options-icon-keeper.log (the game's log is closed by then). */
	private static void keeperLog(String line) {
		try {
			Path file = Path.of(System.getProperty("user.dir"), "logs", "options-icon-keeper.log");
			Files.writeString(file, java.time.LocalTime.now().withNano(0) + " [keeper pid " + ProcessHandle.current().pid() + "] " + line + System.lineSeparator(),
				java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
		} catch (IOException ignored) {
			// Only a diagnostic.
		}
	}

	/**
	 * If something in the old game's process ends it while it waits, write down which thread did it
	 * (the thread that called System.exit is still inside it while the shutdown hooks run). A process
	 * killed from outside runs no hooks, so then the note is missing.
	 */
	private static void recordKeeperExit() {
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			StringBuilder note = new StringBuilder("keeper process is shutting down");
			Thread.getAllStackTraces().forEach((thread, stack) -> {
				if (Arrays.stream(stack).anyMatch(frame -> frame.getClassName().equals("java.lang.Shutdown"))) {
					note.append(System.lineSeparator()).append("  called by thread \"").append(thread.getName()).append('"');
					for (StackTraceElement frame : stack) {
						note.append(System.lineSeparator()).append("    at ").append(frame);
					}
				}
			});
			keeperLog(note.toString());
		}, "Options Icon keeper exit note"));
	}
}
