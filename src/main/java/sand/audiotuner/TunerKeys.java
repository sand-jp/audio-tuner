package sand.audiotuner;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import sand.audiotuner.client.TunerScreen;

/** This mod's keys, put among the game's own as its options load. Without Fabric API. Neither has a key at first. */
public final class TunerKeys {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(AudioTuner.MOD_ID, "keys"));
	public static final KeyMapping COMPARE = new KeyMapping("key.audio_tuner.compare", InputConstants.UNKNOWN.getValue(), CATEGORY);
	public static final KeyMapping SETTINGS = new KeyMapping("key.audio_tuner.settings", InputConstants.UNKNOWN.getValue(), CATEGORY);
	private static final List<KeyMapping> ALL = List.of(COMPARE, SETTINGS);

	private TunerKeys() {
	}

	/** The game's keys with these after them, each once. */
	public static KeyMapping[] with(KeyMapping[] keys) {
		List<KeyMapping> all = new ArrayList<>(Arrays.asList(keys));
		for (KeyMapping key : ALL) {
			if (!all.contains(key)) {
				all.add(key);
			}
		}
		return all.toArray(KeyMapping[]::new);
	}

	public static void tick(Minecraft mc) {
		Tuner.compare(COMPARE.isDown());
		while (SETTINGS.consumeClick()) {
			if (GameCalls.screen(mc) == null) {
				GameCalls.setScreen(mc, new TunerScreen(null));
			}
		}
	}
}
