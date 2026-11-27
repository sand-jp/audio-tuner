package sand.audiotuner.tune;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** The presets that come with the mod, and a list of presets to choose from. */
public final class Presets {
	private Presets() {
	}

	/** A named set of sound settings. Those that come with the mod have an id for their translated name. */
	public static final class Preset {
		public String id;
		public String name;
		public TunerSettings sound;

		public Preset(String id, String name, TunerSettings sound) {
			this.id = id;
			this.name = name;
			this.sound = sound;
		}
	}

	/** The presets as they come: a fresh copy each time. */
	public static List<Preset> builtIn() {
		List<Preset> all = new ArrayList<>();
		all.add(of("flat", s -> {}));
		// For headphones or a system equalizer tuned for music with heavy bass: the game's lows back down, its highs up a little
		all.add(of("bass_heavy", s -> {
			s.lowGain = -6;
			s.mid1Gain = -1;
			s.mid2Gain = 1;
			s.highGain = 2;
		}));
		// Small speakers that lose the lows and sound thin
		all.add(of("speakers", s -> {
			s.lowGain = 5;
			s.lowFreq = 250;
			s.mid1Gain = -1;
			s.highGain = -1;
		}));
		// Late at night: loud and quiet sounds closer together, less rumble
		all.add(of("night", s -> {
			s.compressor = true;
			s.lowGain = -4;
			s.mid2Gain = 2;
		}));
		// Steps, voices and the like clearer
		all.add(of("clear", s -> {
			s.lowGain = -3;
			s.mid2Gain = 3;
			s.highGain = 1;
		}));
		return all;
	}

	private static Preset of(String id, Consumer<TunerSettings> setup) {
		TunerSettings s = new TunerSettings();
		setup.accept(s);
		return new Preset(id, null, s);
	}

	/** What a preset is known by in the settings: its id, or its name for one of the player's own. */
	public static String key(Preset p) {
		return p.id != null ? p.id : "custom:" + p.name;
	}

	public static Preset find(List<Preset> presets, String key) {
		if (key != null) {
			for (Preset p : presets) {
				if (key.equals(key(p))) {
					return p;
				}
			}
		}
		return null;
	}

	/**
	 * The preset the settings are of: the last one put on while they still sound like it, else the first that they sound
	 * like, else the last one put on (changed since, see {@link #changed}), else null.
	 */
	public static Preset base(List<Preset> presets, TunerSettings settings) {
		Preset last = find(presets, settings.preset);
		if (last != null && !changed(last, settings)) {
			return last;
		}
		Preset same = matching(presets, settings);
		return same != null ? same : last;
	}

	public static boolean changed(Preset p, TunerSettings settings) {
		return p.sound == null || !p.sound.clamped().sameSound(settings.clamped());
	}

	/** The first preset these settings sound like, or null when they were changed from every one. */
	public static Preset matching(List<Preset> presets, TunerSettings settings) {
		for (Preset p : presets) {
			if (p.sound != null && p.sound.clamped().sameSound(settings.clamped())) {
				return p;
			}
		}
		return null;
	}
}
