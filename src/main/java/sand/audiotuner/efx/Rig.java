package sand.audiotuner.efx;

import static org.lwjgl.openal.EXTEfx.*;

import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTStereoAngles;
import org.lwjgl.openal.SOFTEffectTarget;
import sand.audiotuner.AudioTuner;
import sand.audiotuner.tune.EfxMath;
import sand.audiotuner.tune.TunerSettings;

/**
 * The effects of one OpenAL context, made in the context current to the calling thread.
 *
 * <p>A shaped sound goes only through send 0, into the equalizer, whose output runs through the compressor when it is
 * on; its direct path is silenced. Reverb is on send 1 and feeds the equalizer, so it is shaped
 * too. Echo has send 2 when the device gives three, else it takes the reverb's send while reverb is off.
 */
public final class Rig {
	public final int sends;
	public final boolean chains;
	public final boolean stereoAngles;

	private final int mute;
	private final int equalizer;
	private final int equalizerSlot;
	private final int compressor;
	private final int compressorSlot;
	private final int reverb;
	private final int reverbSlot;
	private final int echo;
	private final int echoSlot;

	private TunerSettings settings = new TunerSettings();

	private Rig(int sends, boolean chains, boolean stereoAngles) {
		this.sends = sends;
		this.chains = chains;
		this.stereoAngles = stereoAngles;
		mute = alGenFilters();
		alFilteri(mute, AL_FILTER_TYPE, AL_FILTER_LOWPASS);
		alFilterf(mute, AL_LOWPASS_GAIN, 0);
		alFilterf(mute, AL_LOWPASS_GAINHF, 0);

		equalizer = effect(AL_EFFECT_EQUALIZER);
		equalizerSlot = slot(equalizer);
		compressor = chains ? effect(AL_EFFECT_COMPRESSOR) : 0;
		compressorSlot = chains ? slot(compressor) : 0;
		reverb = sends >= 2 ? reverbEffect() : 0;
		reverbSlot = sends >= 2 ? slot(reverb) : 0;
		echo = sends >= 2 ? effect(AL_EFFECT_ECHO) : 0;
		echoSlot = sends >= 2 ? slot(echo) : 0;
		if (echo != 0) {
			alEffectf(echo, AL_ECHO_DELAY, 0.12f);
			alEffectf(echo, AL_ECHO_LRDELAY, 0.09f);
			alEffectf(echo, AL_ECHO_DAMPING, 0.5f);
			alEffectf(echo, AL_ECHO_FEEDBACK, 0.35f);
			alEffectf(echo, AL_ECHO_SPREAD, -1);
			// A slot holds a copy of the effect as it was when put in: put in again for these numbers to count
			alAuxiliaryEffectSloti(echoSlot, AL_EFFECTSLOT_EFFECT, echo);
		}
	}

	/** In the current context; null when it has no EFX. */
	public static Rig create() {
		long context = ALC10.alcGetCurrentContext();
		if (context == 0) {
			return null;
		}
		long device = ALC10.alcGetContextsDevice(context);
		if (!ALC10.alcIsExtensionPresent(device, "ALC_EXT_EFX")) {
			AudioTuner.LOGGER.warn("The sound device has no EFX: sounds are left as they are");
			return null;
		}
		int sends = ALC10.alcGetInteger(device, ALC_MAX_AUXILIARY_SENDS);
		boolean chains = AL10.alIsExtensionPresent("AL_SOFT_effect_target");
		boolean angles = AL10.alIsExtensionPresent("AL_EXT_STEREO_ANGLES");
		AL10.alGetError();
		Rig rig = new Rig(sends, chains, angles);
		int error = AL10.alGetError();
		if (error != AL10.AL_NO_ERROR) {
			AudioTuner.LOGGER.warn("Setting up the effects failed (OpenAL error {}): sounds are left as they are", error);
			rig.destroy();
			return null;
		}
		AudioTuner.LOGGER.info("Effects ready: {} sends, chains {}", sends, chains);
		return rig;
	}

	private static int effect(int type) {
		int e = alGenEffects();
		alEffecti(e, AL_EFFECT_TYPE, type);
		return e;
	}

	private static int slot(int effect) {
		int s = alGenAuxiliaryEffectSlots();
		alAuxiliaryEffectSloti(s, AL_EFFECTSLOT_EFFECT, effect);
		return s;
	}

	/** A room of middle size: the EAX reverb when there is one, else the plain one, with the same numbers. */
	private static int reverbEffect() {
		int e = alGenEffects();
		alEffecti(e, AL_EFFECT_TYPE, AL_EFFECT_EAXREVERB);
		if (AL10.alGetError() == AL10.AL_NO_ERROR) {
			alEffectf(e, AL_EAXREVERB_DENSITY, 1);
			alEffectf(e, AL_EAXREVERB_DIFFUSION, 1);
			alEffectf(e, AL_EAXREVERB_GAIN, 0.32f);
			alEffectf(e, AL_EAXREVERB_GAINHF, 0.7f);
			alEffectf(e, AL_EAXREVERB_DECAY_TIME, 1.5f);
			alEffectf(e, AL_EAXREVERB_DECAY_HFRATIO, 0.6f);
			alEffectf(e, AL_EAXREVERB_REFLECTIONS_DELAY, 0.012f);
			alEffectf(e, AL_EAXREVERB_LATE_REVERB_DELAY, 0.02f);
			return e;
		}
		alEffecti(e, AL_EFFECT_TYPE, AL_EFFECT_REVERB);
		alEffectf(e, AL_REVERB_DENSITY, 1);
		alEffectf(e, AL_REVERB_DIFFUSION, 1);
		alEffectf(e, AL_REVERB_GAIN, 0.32f);
		alEffectf(e, AL_REVERB_GAINHF, 0.7f);
		alEffectf(e, AL_REVERB_DECAY_TIME, 1.5f);
		alEffectf(e, AL_REVERB_DECAY_HFRATIO, 0.6f);
		return e;
	}

	/** New settings for the effects; the sounds are routed again by the caller. */
	public void apply(TunerSettings next) {
		TunerSettings s = next.clamped();
		settings = s;
		boolean bands = s.equalizer;
		alEffectf(equalizer, AL_EQUALIZER_LOW_GAIN, EfxMath.eqGain(bands ? s.lowGain : 0));
		alEffectf(equalizer, AL_EQUALIZER_LOW_CUTOFF, s.lowFreq);
		alEffectf(equalizer, AL_EQUALIZER_MID1_GAIN, EfxMath.eqGain(bands ? s.mid1Gain : 0));
		alEffectf(equalizer, AL_EQUALIZER_MID1_CENTER, s.mid1Freq);
		alEffectf(equalizer, AL_EQUALIZER_MID2_GAIN, EfxMath.eqGain(bands ? s.mid2Gain : 0));
		alEffectf(equalizer, AL_EQUALIZER_MID2_CENTER, s.mid2Freq);
		alEffectf(equalizer, AL_EQUALIZER_HIGH_GAIN, EfxMath.eqGain(bands ? s.highGain : 0));
		alEffectf(equalizer, AL_EQUALIZER_HIGH_CUTOFF, s.highFreq);
		alAuxiliaryEffectSloti(equalizerSlot, AL_EFFECTSLOT_EFFECT, equalizer);

		if (chains) {
			int out = AL_EFFECTSLOT_NULL;
			if (s.compressor) {
				alEffecti(compressor, AL_COMPRESSOR_ONOFF, 1);
				alAuxiliaryEffectSloti(compressorSlot, AL_EFFECTSLOT_EFFECT, compressor);
				alAuxiliaryEffectSloti(compressorSlot, SOFTEffectTarget.AL_EFFECTSLOT_TARGET_SOFT, out);
				alAuxiliaryEffectSlotf(compressorSlot, AL_EFFECTSLOT_GAIN, EfxMath.nightTrim(s.nightStrength));
				out = compressorSlot;
			}
			alAuxiliaryEffectSloti(equalizerSlot, SOFTEffectTarget.AL_EFFECTSLOT_TARGET_SOFT, out);
			if (reverbSlot != 0) {
				int into = s.shapes() ? equalizerSlot : AL_EFFECTSLOT_NULL;
				alAuxiliaryEffectSloti(reverbSlot, SOFTEffectTarget.AL_EFFECTSLOT_TARGET_SOFT, into);
				alAuxiliaryEffectSloti(echoSlot, SOFTEffectTarget.AL_EFFECTSLOT_TARGET_SOFT, into);
			}
		}
		if (reverbSlot != 0) {
			alAuxiliaryEffectSlotf(reverbSlot, AL_EFFECTSLOT_GAIN, s.reverbAmount);
			alAuxiliaryEffectSlotf(echoSlot, AL_EFFECTSLOT_GAIN, s.echoAmount);
		}
	}

	/**
	 * What a tuned or untuned sound's gain is multiplied by: night mode takes its sounds in louder (see
	 * {@link EfxMath#nightBoost}). Only on the way through the effects, whose direct path is silenced.
	 */
	public float boost(boolean tuned) {
		TunerSettings s = settings;
		return tuned && s.enabled && s.compressor && chains ? EfxMath.nightBoost(s.nightStrength) : 1;
	}

	/**
	 * Routes one source: through the effects when tuned, else as the game plays it. Call again when settings change.
	 * The volume is the one the game gave it.
	 */
	public void route(int source, boolean tuned, float volume) {
		TunerSettings s = settings;
		boolean on = tuned && s.enabled;
		boolean shaped = on && s.shapes();
		float boost = boost(tuned);
		AL10.alSourcef(source, AL10.AL_MAX_GAIN, Math.max(1, boost));
		AL10.alSourcef(source, AL10.AL_GAIN, volume * boost);
		AL10.alSourcei(source, AL_DIRECT_FILTER, shaped ? mute : AL_FILTER_NULL);
		// The sends fade with distance as the direct path does
		AL10.alSourcef(source, AL_ROOM_ROLLOFF_FACTOR, on ? 1 : 0);
		AL11.alSource3i(source, AL_AUXILIARY_SEND_FILTER, shaped ? equalizerSlot : AL_EFFECTSLOT_NULL, 0, AL_FILTER_NULL);
		if (sends >= 2) {
			boolean reverbOn = on && s.reverb && reverbSlot != 0;
			boolean echoOn = on && s.echo && echoSlot != 0;
			int second = reverbOn ? reverbSlot : echoOn && sends < 3 ? echoSlot : AL_EFFECTSLOT_NULL;
			AL11.alSource3i(source, AL_AUXILIARY_SEND_FILTER, second, 1, AL_FILTER_NULL);
			if (sends >= 3) {
				AL11.alSource3i(source, AL_AUXILIARY_SEND_FILTER, echoOn ? echoSlot : AL_EFFECTSLOT_NULL, 2, AL_FILTER_NULL);
			}
		}
		if (stereoAngles) {
			AL10.alSourcefv(source, EXTStereoAngles.AL_STEREO_ANGLES, EfxMath.stereoAngles(on && s.widthOn, s.width));
		}
	}

	public void destroy() {
		int[] slots = {equalizerSlot, compressorSlot, reverbSlot, echoSlot};
		for (int s : slots) {
			if (s != 0) {
				alAuxiliaryEffectSloti(s, AL_EFFECTSLOT_EFFECT, AL_EFFECT_NULL);
				alDeleteAuxiliaryEffectSlots(s);
			}
		}
		for (int e : new int[] {equalizer, compressor, reverb, echo}) {
			if (e != 0) {
				alDeleteEffects(e);
			}
		}
		alDeleteFilters(mute);
		AL10.alGetError();
	}
}
