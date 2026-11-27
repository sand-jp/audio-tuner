package sand.audiotuner;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Audio Tuner: shapes the game's sound for the listener's speakers or headphones. */
public final class AudioTuner implements ClientModInitializer {
	public static final String MOD_ID = "audio_tuner";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		Tuner.settings();
	}
}
