package sand.audiotuner;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.sounds.SoundSource;
import sand.audiotuner.efx.Rig;
import sand.audiotuner.mixin.SoundEngineAccessor;
import sand.audiotuner.mixin.SoundManagerAccessor;
import sand.audiotuner.tune.Presets;
import sand.audiotuner.tune.TunerSettings;
import java.util.List;

/**
 * Where the settings meet the game's sound. The effects live on the sound device; sounds are routed through them as they
 * start, and all playing ones again when the settings change.
 */
public final class Tuner {
	private static TunerSettings settings;
	private static List<Presets.Preset> presets;
	private static volatile TunerSettings inUse = new TunerSettings();
	private static volatile Rig rig;
	private static boolean comparing;

	private Tuner() {
	}

	/** The saved settings, to change: call {@link #changed()} after. */
	public static synchronized TunerSettings settings() {
		if (settings == null) {
			settings = TunerConfig.load();
			inUse = effective();
		}
		return settings;
	}

	public static Rig rig() {
		return rig;
	}

	private static TunerSettings effective() {
		TunerSettings s = settings.clamped();
		if (comparing) {
			s.enabled = false;
		}
		return s;
	}

	/** After the settings were changed: the effects and every playing sound follow. */
	public static synchronized void changed() {
		settings();
		inUse = effective();
		ChannelAccess channels = channels();
		if (channels != null) {
			// On the sound thread, where the sounds are
			channels.executeOnChannels(all -> {
				Rig r = rig;
				if (r != null) {
					r.apply(inUse);
					all.forEach(Tuner::route);
				}
			});
		}
	}

	public static void save() {
		TunerConfig.save(settings());
	}

	/** The presets to choose from, to change: call {@link #savePresets()} after. */
	public static synchronized List<Presets.Preset> presets() {
		if (presets == null) {
			presets = TunerConfig.loadPresets();
		}
		return presets;
	}

	public static void savePresets() {
		TunerConfig.savePresets(presets());
	}

	/** Back to the presets that come with the mod; the player's own are gone. */
	public static synchronized void resetPresets() {
		presets = Presets.builtIn();
		savePresets();
	}

	/** While held, sounds play as the game makes them. */
	public static void compare(boolean held) {
		if (held != comparing) {
			comparing = held;
			changed();
		}
	}

	private static ChannelAccess channels() {
		Minecraft mc = Minecraft.getInstance();
		if (mc == null || mc.getSoundManager() == null) {
			return null;
		}
		return ((SoundEngineAccessor) ((SoundManagerAccessor) mc.getSoundManager()).audioTuner$engine()).audioTuner$channels();
	}

	/** The device was opened (also after a change of device). */
	public static void opened() {
		settings();
		Rig r = Rig.create();
		if (r != null) {
			r.apply(inUse);
		}
		rig = r;
	}

	/** Before the device closes. */
	public static void closing() {
		Rig r = rig;
		rig = null;
		if (r != null) {
			r.destroy();
		}
	}

	/** A sound starts on this channel. On the sound thread. */
	public static void started(Channel channel, SoundSource source) {
		((TunedChannel) channel).audioTuner$setCategory(source.getName());
		route(channel);
	}

	private static void route(Channel channel) {
		Rig r = rig;
		TunedChannel c = (TunedChannel) channel;
		String category = c.audioTuner$category();
		if (r != null && category != null) {
			r.route(c.audioTuner$source(), inUse.tunes(category), c.audioTuner$volume());
		}
	}

	/** What the game's volume for this channel is multiplied by. On the sound thread. */
	public static float boost(Channel channel) {
		Rig r = rig;
		String category = ((TunedChannel) channel).audioTuner$category();
		return r == null || category == null ? 1 : r.boost(inUse.tunes(category));
	}

	/** What the mixin adds to the game's channel. */
	public interface TunedChannel {
		int audioTuner$source();

		String audioTuner$category();

		void audioTuner$setCategory(String category);

		/** The volume the game last gave the channel. */
		float audioTuner$volume();
	}
}
