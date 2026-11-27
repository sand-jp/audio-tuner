package sand.audiotuner.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sand.audiotuner.TunerKeys;
import sand.audiotuner.client.TestSound;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void audioTuner$tick(CallbackInfo info) {
		TunerKeys.tick((Minecraft) (Object) this);
		TestSound.INSTANCE.outside((Minecraft) (Object) this);
	}
}
