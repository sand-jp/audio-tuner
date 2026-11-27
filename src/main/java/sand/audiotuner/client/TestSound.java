package sand.audiotuner.client;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import sand.audiotuner.mixin.ChannelHandleAccessor;
import sand.audiotuner.mixin.SoundEngineAccessor;
import sand.audiotuner.mixin.SoundManagerAccessor;
import sand.audiotuner.GameCalls;

/**
 * Sounds to hear the settings by, from the settings screens: each kind starts with a press and stops with the next, and
 * kinds can play together. In the master category, which is always tuned, and at the listener, not in the world.
 * Timed by the screens' ticks: the game's own delayed sounds wait while it is paused. The same every time: which of a
 * sound's variants plays, and its pitch and volume where they vary, come from a random of a fixed seed.
 */
public final class TestSound {
	/** One for all of this mod's screens, so a test sound goes on while a preset is chosen. */
	public static final TestSound INSTANCE = new TestSound();

	public enum Kind {
		/** Note block sounds, low to high. */
		INSTRUMENTS,
		/** One loud explosion. */
		EXPLOSION,
		/** Quiet steps, over and over. */
		STEPS,
		/** The title screen's music: two channels, so the stereo width is heard too. */
		MUSIC,
		/** A villager's voice: the middle, where voices are. */
		VOICE,
		/** Rain: a wide noise, the highs. */
		RAIN,
		/** A bell to the left, the front, the right and the back: where sounds are, under the reverb and the width. */
		DIRECTION
	}

	/** Steps go on this long at most, in ticks. */
	private static final int STEPS_LENGTH = 20 * 20;
	/** Rain goes on this long, in ticks. */
	private static final int RAIN_LENGTH = 10 * 20;

	/** Where to the listener: x to the right, z to the back; both 0 is at the listener. */
	private record Step(int tick, SoundEvent sound, float volume, float pitch, long seed, float x, float z) {
		Step(int tick, SoundEvent sound, float volume, float pitch, long seed) {
			this(tick, sound, volume, pitch, seed, 0, 0);
		}
	}

	private final Map<Kind, List<Step>> queues = new EnumMap<>(Kind.class);
	private final Map<Kind, List<SoundInstance>> playing = new EnumMap<>(Kind.class);
	private int ticks;

	private TestSound() {
		for (Kind k : Kind.values()) {
			queues.put(k, new ArrayList<>());
			playing.put(k, new ArrayList<>());
		}
	}

	public boolean playing(Kind kind) {
		if (!queues.get(kind).isEmpty()) {
			return true;
		}
		Minecraft mc = Minecraft.getInstance();
		playing.get(kind).removeIf(s -> !mc.getSoundManager().isActive(s) || pausedAndEnded(mc, s));
		return !playing.get(kind).isEmpty();
	}

	/**
	 * While the game is paused, it does not let go of the sounds that have ended, and they count as playing: asked of the
	 * channel then. (Not while it runs: the channel may be let go of on the sound thread meanwhile.)
	 */
	private static boolean pausedAndEnded(Minecraft mc, SoundInstance sound) {
		if (!mc.isPaused()) {
			return false;
		}
		ChannelAccess.ChannelHandle handle = ((SoundEngineAccessor) ((SoundManagerAccessor) mc.getSoundManager()).audioTuner$engine())
			.audioTuner$instances().get(sound);
		Channel channel = handle == null ? null : ((ChannelHandleAccessor) handle).audioTuner$channel();
		return channel != null && channel.stopped();
	}

	/** Out of this mod's screens by any way (not only by their buttons): what is playing or waiting stops. */
	public void outside(Minecraft mc) {
		var screen = GameCalls.screen(mc);
		if (screen instanceof TunerBaseScreen || screen instanceof ConfirmScreen) {
			return;
		}
		for (Kind kind : Kind.values()) {
			if (!queues.get(kind).isEmpty() || !playing.get(kind).isEmpty()) {
				stop(mc);
				return;
			}
		}
	}

	public void toggle(Minecraft mc, Kind kind) {
		if (playing(kind)) {
			stop(mc, kind);
			return;
		}
		List<Step> queue = queues.get(kind);
		int t = ticks;
		switch (kind) {
			case INSTRUMENTS -> {
				float[] scale = {0.5f, 0.63f, 0.75f, 1f};
				for (float p : scale) {
					queue.add(new Step(t, SoundEvents.NOTE_BLOCK_BASS.value(), 1, p, 0));
					t += 5;
				}
				for (float p : scale) {
					queue.add(new Step(t, SoundEvents.NOTE_BLOCK_HARP.value(), 1, p, 0));
					queue.add(new Step(t, SoundEvents.NOTE_BLOCK_HARP.value(), 1, p * 2, 0));
					t += 5;
				}
				for (float p : scale) {
					queue.add(new Step(t, SoundEvents.NOTE_BLOCK_BELL.value(), 1, p * 2, 0));
					t += 5;
				}
				for (int i = 0; i < 4; i++) {
					queue.add(new Step(t, SoundEvents.NOTE_BLOCK_HAT.value(), 1, 1, 0));
					t += 3;
				}
			}
			case EXPLOSION -> queue.add(new Step(t, SoundEvents.GENERIC_EXPLODE.value(), 1, 1, 0));
			case STEPS -> {
				for (int i = 0; i < STEPS_LENGTH; i += 6) {
					queue.add(new Step(t + i, SoundEvents.STONE_STEP, 0.15f, 1, i));
				}
			}
			case MUSIC -> queue.add(new Step(t, SoundEvents.MUSIC_MENU.value(), 1, 1, 0));
			case VOICE -> {
				for (int i = 0; i < 3; i++) {
					queue.add(new Step(t + i * 30, SoundEvents.VILLAGER_AMBIENT, 1, 1, i));
				}
			}
			case RAIN -> {
				for (int i = 0; i < RAIN_LENGTH; i += 20) {
					queue.add(new Step(t + i, SoundEvents.WEATHER_RAIN, 0.5f, 1, i));
				}
			}
			case DIRECTION -> {
				float[][] around = {{-2, 0}, {0, -2}, {2, 0}, {0, 2}};
				for (int i = 0; i < around.length; i++) {
					queue.add(new Step(t + i * 25, SoundEvents.BELL_BLOCK, 0.6f, 1, 0, around[i][0], around[i][1]));
				}
			}
		}
		due(mc);
	}

	public void tick(Minecraft mc) {
		due(mc);
		ticks++;
	}

	/** Plays what is due by now. */
	private void due(Minecraft mc) {
		for (Kind kind : Kind.values()) {
			List<Step> due = new ArrayList<>();
			queues.get(kind).removeIf(step -> {
				if (step.tick() <= ticks) {
					due.add(step);
					return true;
				}
				return false;
			});
			for (Step step : due) {
				SoundInstance sound = new Fixed(step);
				playing.get(kind).add(sound);
				mc.getSoundManager().play(sound);
			}
		}
	}

	/**
	 * The same every time: the variant from a random of the step's seed, and the volume and pitch, which the game draws
	 * anew at each asking (and how often it asks can change, as with subtitles on), from a fresh one of the same seed.
	 */
	private static final class Fixed extends SimpleSoundInstance {
		private final long seed;

		Fixed(Step step) {
			super(step.sound().location(), SoundSource.MASTER, step.volume(), step.pitch(), RandomSource.create(step.seed()), false, 0,
				SoundInstance.Attenuation.NONE, step.x(), 0, step.z(), true);
			this.seed = step.seed();
		}

		@Override
		public float getVolume() {
			return volume * sound.getVolume().sample(RandomSource.create(seed));
		}

		@Override
		public float getPitch() {
			return pitch * sound.getPitch().sample(RandomSource.create(seed + 1));
		}
	}

	private void stop(Minecraft mc, Kind kind) {
		queues.get(kind).clear();
		for (SoundInstance s : playing.get(kind)) {
			mc.getSoundManager().stop(s);
		}
		playing.get(kind).clear();
	}

	public void stop(Minecraft mc) {
		for (Kind kind : Kind.values()) {
			stop(mc, kind);
		}
	}
}
