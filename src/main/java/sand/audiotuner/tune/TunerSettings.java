package sand.audiotuner.tune;

import java.util.LinkedHashMap;
import java.util.Map;

/** What the listener chose. Plain fields, saved as they are; read through {@link #clamped()} before use. */
public final class TunerSettings {
	/** The game's sound categories, by their names in the options. */
	public static final String[] CATEGORIES = {"music", "record", "weather", "block", "hostile", "neutral", "player", "ambient", "voice", "ui"};

	public static final float GAIN_MIN_DB = -18;
	public static final float GAIN_MAX_DB = 18;
	/** Stereo width in percent of the game's. */
	public static final float WIDTH_MAX = 300;

	public boolean enabled = true;

	/** Equalizer: a low shelf, two mid bands, a high shelf. Gains in dB, frequencies in Hz. Off is flat, the bands kept. */
	public boolean equalizer = true;
	public float lowGain = 0;
	public float mid1Gain = 0;
	public float mid2Gain = 0;
	public float highGain = 0;
	public float lowFreq = 200;
	public float mid1Freq = 500;
	public float mid2Freq = 3000;
	public float highFreq = 6000;

	public boolean reverb = false;
	/** 0 to 1. */
	public float reverbAmount = 0.3f;

	public boolean echo = false;
	public float echoAmount = 0.3f;

	/** Sounds with two channels (music and the like) wider or narrower. Off is the game's width. */
	public boolean widthOn = false;
	/** Percent of the game's width. */
	public float width = 100;

	/** The compressor: quiet sounds lifted, loud ones not, so they come closer together. */
	public boolean compressor = false;
	/** 0 to 1: how low the level where it starts holding back, and how much quiet sounds are lifted. */
	public float nightStrength = 0.5f;

	/** The preset last put on or saved ({@link Presets#key}), to name the settings by when they were changed from it. */
	public String preset;

	/** Categories left as the game plays them. All are tuned at first. */
	public Map<String, Boolean> categories = new LinkedHashMap<>();

	public boolean tunes(String category) {
		return categories == null || categories.getOrDefault(category, true);
	}

	public boolean equalizerFlat() {
		return !equalizer || (lowGain == 0 && mid1Gain == 0 && mid2Gain == 0 && highGain == 0);
	}

	/** Whether the sound is sent through the effects that shape it (the equalizer and what follows), not straight out. */
	public boolean shapes() {
		return enabled && (!equalizerFlat() || compressor);
	}

	public TunerSettings copy() {
		TunerSettings c = new TunerSettings();
		c.set(this);
		return c;
	}

	public void set(TunerSettings o) {
		enabled = o.enabled;
		preset = o.preset;
		setSound(o);
		categories = o.categories == null ? new LinkedHashMap<>() : new LinkedHashMap<>(o.categories);
	}

	/** The sound settings, which a preset holds: not the main switch or the categories. */
	public void setSound(TunerSettings o) {
		equalizer = o.equalizer;
		lowGain = o.lowGain;
		mid1Gain = o.mid1Gain;
		mid2Gain = o.mid2Gain;
		highGain = o.highGain;
		lowFreq = o.lowFreq;
		mid1Freq = o.mid1Freq;
		mid2Freq = o.mid2Freq;
		highFreq = o.highFreq;
		reverb = o.reverb;
		reverbAmount = o.reverbAmount;
		echo = o.echo;
		echoAmount = o.echoAmount;
		widthOn = o.widthOn;
		width = o.width;
		compressor = o.compressor;
		nightStrength = o.nightStrength;
	}

	public boolean sameSound(TunerSettings b) {
		return equalizer == b.equalizer && lowGain == b.lowGain && mid1Gain == b.mid1Gain && mid2Gain == b.mid2Gain && highGain == b.highGain
			&& lowFreq == b.lowFreq && mid1Freq == b.mid1Freq && mid2Freq == b.mid2Freq && highFreq == b.highFreq
			&& reverb == b.reverb && reverbAmount == b.reverbAmount && echo == b.echo && echoAmount == b.echoAmount
			&& widthOn == b.widthOn && width == b.width && compressor == b.compressor && nightStrength == b.nightStrength;
	}

	/** Within the ranges the effects take; a number that is not one becomes the default. */
	public TunerSettings clamped() {
		TunerSettings d = new TunerSettings();
		TunerSettings c = copy();
		c.lowGain = clamp(c.lowGain, GAIN_MIN_DB, GAIN_MAX_DB, 0);
		c.mid1Gain = clamp(c.mid1Gain, GAIN_MIN_DB, GAIN_MAX_DB, 0);
		c.mid2Gain = clamp(c.mid2Gain, GAIN_MIN_DB, GAIN_MAX_DB, 0);
		c.highGain = clamp(c.highGain, GAIN_MIN_DB, GAIN_MAX_DB, 0);
		c.lowFreq = clamp(c.lowFreq, 50, 800, d.lowFreq);
		c.mid1Freq = clamp(c.mid1Freq, 200, 3000, d.mid1Freq);
		c.mid2Freq = clamp(c.mid2Freq, 1000, 8000, d.mid2Freq);
		c.highFreq = clamp(c.highFreq, 4000, 16000, d.highFreq);
		c.reverbAmount = clamp(c.reverbAmount, 0, 1, d.reverbAmount);
		c.echoAmount = clamp(c.echoAmount, 0, 1, d.echoAmount);
		c.width = clamp(c.width, 0, WIDTH_MAX, d.width);
		c.nightStrength = clamp(c.nightStrength, 0, 1, d.nightStrength);
		return c;
	}

	private static float clamp(float v, float min, float max, float otherwise) {
		if (Float.isNaN(v)) {
			return otherwise;
		}
		return Math.max(min, Math.min(max, v));
	}
}
