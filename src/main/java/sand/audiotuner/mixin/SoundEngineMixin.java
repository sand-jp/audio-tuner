package sand.audiotuner.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.audio.Channel;
import java.util.function.Consumer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sand.audiotuner.Tuner;

@Mixin(SoundEngine.class)
abstract class SoundEngineMixin {
	/** After the game sets up the channel for a new sound, on the sound thread: route it through the effects. */
	@WrapOperation(method = "play", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/ChannelAccess$ChannelHandle;execute(Ljava/util/function/Consumer;)V"))
	private void audioTuner$route(ChannelAccess.ChannelHandle handle, Consumer<Channel> setup, Operation<Void> original,
			@Local(argsOnly = true) SoundInstance instance) {
		original.call(handle, setup);
		SoundSource source = instance.getSource();
		handle.execute(channel -> Tuner.started(channel, source));
	}
}
