package pl.endernoch.optionsicon;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Settings, kept in config/options-icon.json. */
public final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("options-icon.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config instance;

	/** Where the Options icon goes in the row. */
	public enum Position {
		FIRST("first"),
		AFTER_GAME("after_game"),
		LAST("last");

		final String key;

		Position(String key) {
			this.key = key;
		}
	}

	/** Options as an icon in the row and Restart Game in its place; false leaves the title screen as it is. */
	public boolean iconInRow = true;
	public Position position = Position.AFTER_GAME;
	/** Restart Game in place of Options; false gives Quit Game the whole width instead. */
	public boolean restartButton = true;

	public static Config get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static Config load() {
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				Config config = GSON.fromJson(reader, Config.class);
				if (config != null) {
					if (config.position == null) {
						config.position = Position.AFTER_GAME;
					}
					return config;
				}
			} catch (IOException | RuntimeException e) {
				OptionsIcon.LOGGER.warn("Could not read {}, using defaults", FILE, e);
			}
		}
		return new Config();
	}

	public void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException e) {
			OptionsIcon.LOGGER.warn("Could not save {}", FILE, e);
		}
	}
}
