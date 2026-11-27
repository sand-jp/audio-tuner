package sand.audiotuner.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.audio.Channel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import sand.audiotuner.Tuner;

@Mixin(Channel.class)
abstract class ChannelMixin implements Tuner.TunedChannel {
	@Shadow
	@Final
	private int source;

	/** The category of the sound playing here; null before the first. */
	@Unique
	private volatile String audioTuner$category;

	@Unique
	private volatile float audioTuner$volume = 1;

	/** Kept as the game gave it, and raised on the way into night mode. */
	@WrapOperation(method = "setVolume", at = @At(value = "INVOKE", target = "Lorg/lwjgl/openal/AL10;alSourcef(IIF)V"))
	private void audioTuner$keepVolume(int source, int param, float volume, Operation<Void> original) {
		audioTuner$volume = volume;
		original.call(source, param, volume * Tuner.boost((Channel) (Object) this));
	}

	@Override
	public int audioTuner$source() {
		return source;
	}

	@Override
	public String audioTuner$category() {
		return audioTuner$category;
	}

	@Override
	public void audioTuner$setCategory(String category) {
		audioTuner$category = category;
	}

	@Override
	public float audioTuner$volume() {
		return audioTuner$volume;
	}
}
