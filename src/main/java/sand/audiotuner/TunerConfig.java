package sand.audiotuner;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import sand.audiotuner.tune.Presets;
import sand.audiotuner.tune.TunerSettings;

/** The files in the config folder: {@code audio_tuner.json} for the settings, {@code audio_tuner_presets.json} for the presets. */
public final class TunerConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type PRESETS = new TypeToken<List<Presets.Preset>>() {}.getType();

	private TunerConfig() {
	}

	private static Path path(String name) {
		return FabricLoader.getInstance().getConfigDir().resolve(name + ".json");
	}

	public static TunerSettings load() {
		TunerSettings read = read(path(AudioTuner.MOD_ID), TunerSettings.class);
		return read == null ? new TunerSettings() : read.clamped();
	}

	public static void save(TunerSettings settings) {
		write(path(AudioTuner.MOD_ID), settings);
	}

	/** Those that come with the mod when there is no file yet. Entries without settings are dropped. */
	public static List<Presets.Preset> loadPresets() {
		List<Presets.Preset> read = read(path(AudioTuner.MOD_ID + "_presets"), PRESETS);
		if (read == null) {
			return Presets.builtIn();
		}
		List<Presets.Preset> kept = new ArrayList<>();
		for (Presets.Preset p : read) {
			if (p != null && p.sound != null && (p.id != null || p.name != null)) {
				p.sound = p.sound.clamped();
				kept.add(p);
			}
		}
		return kept;
	}

	public static void savePresets(List<Presets.Preset> presets) {
		write(path(AudioTuner.MOD_ID + "_presets"), presets);
	}

	/** Null when there is no file, or when it cannot be read: it is then kept aside, not written over. */
	private static <T> T read(Path path, Type type) {
		if (!Files.exists(path)) {
			return null;
		}
		try {
			return GSON.fromJson(Files.readString(path), type);
		} catch (IOException | JsonParseException | IllegalStateException e) {
			Path kept = path.resolveSibling(path.getFileName() + ".broken");
			AudioTuner.LOGGER.warn("Could not read {}; it is kept as {} and the defaults are used", path, kept, e);
			try {
				Files.copy(path, kept, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException copyFailed) {
				AudioTuner.LOGGER.warn("Could not keep {}", path, copyFailed);
			}
			return null;
		}
	}

	private static void write(Path path, Object value) {
		try {
			Files.createDirectories(path.getParent());
			// Beside it first, then moved over it: a crash mid-write leaves the old file whole
			Path written = path.resolveSibling(path.getFileName() + ".tmp");
			Files.writeString(written, GSON.toJson(value));
			try {
				Files.move(written, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(written, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException | RuntimeException e) {
			AudioTuner.LOGGER.warn("Could not write {}", path, e);
		}
	}
}
