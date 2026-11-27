package sand.audiotuner.tune;

/** Numbers for the effects, from the settings. No game or OpenAL here. */
public final class EfxMath {
	/** What an equalizer band takes: about −18 to +18 dB. */
	public static final float EQ_GAIN_MIN = 0.126f;
	public static final float EQ_GAIN_MAX = 7.943f;
	/** The game's angle for each side of a sound with two channels. */
	public static final float GAME_STEREO_DEGREES = 30;
	/** Night mode at full strength starts holding back sounds this much quieter than at none. */
	public static final float NIGHT_RANGE_DB = 24;
	/** Quiet sounds are lifted this much at full strength. */
	public static final float NIGHT_LIFT_DB = 6;

	private EfxMath() {
	}

	public static float eqGain(float db) {
		return Math.max(EQ_GAIN_MIN, Math.min(EQ_GAIN_MAX, (float) Math.pow(10, db / 20)));
	}

	/** Stereo angles in radians, left first (counter-clockwise is positive). */
	public static float[] stereoAngles(boolean on, float widthPercent) {
		float degrees = on ? GAME_STEREO_DEGREES * widthPercent / 100 : GAME_STEREO_DEGREES;
		float a = (float) Math.toRadians(Math.max(0, Math.min(90, degrees)));
		return new float[] {a, -a};
	}

	/*
	 * The OpenAL Soft compressor lifts what is quieter than about half of full scale by 6 dB, and holds what is louder at
	 * about that level (measured). Alone it mostly makes everything 6 dB louder. So the sounds go in louder by the boost,
	 * moving the level where it starts holding back down, and the output is lowered by the trim, so quiet sounds come out
	 * lifted only by the strength's share of NIGHT_LIFT_DB.
	 */

	/** What a sound's gain is multiplied by on its way into night mode. */
	public static float nightBoost(float strength) {
		return (float) Math.pow(10, NIGHT_RANGE_DB * clamp01(strength) / 20);
	}

	/** The gain of night mode's output. */
	public static float nightTrim(float strength) {
		float lift = (float) Math.pow(10, NIGHT_LIFT_DB * clamp01(strength) / 20);
		return lift / (2 * nightBoost(strength));
	}

	private static float clamp01(float v) {
		return Float.isNaN(v) ? 0 : Math.max(0, Math.min(1, v));
	}
}
