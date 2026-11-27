package sand.audiotuner.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.audio.Library;
import java.nio.IntBuffer;
import org.lwjgl.openal.EXTEfx;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sand.audiotuner.Tuner;

@Mixin(Library.class)
abstract class LibraryMixin {
	@Unique
	private static final int SENDS = 4;

	/** Asks for more effect sends than the default two, so echo has one of its own. A larger ask by another mod is kept. */
	@ModifyReturnValue(method = "createAttributes", at = @At("RETURN"))
	private IntBuffer audioTuner$sends(IntBuffer attributes, @Local(argsOnly = true) MemoryStack stack) {
		int length = 0;
		while (length + 1 < attributes.limit() && attributes.get(length) != 0) {
			if (attributes.get(length) == EXTEfx.ALC_MAX_AUXILIARY_SENDS) {
				attributes.put(length + 1, Math.max(SENDS, attributes.get(length + 1)));
				return attributes;
			}
			length += 2;
		}
		IntBuffer more = stack.callocInt(length + 3);
		for (int i = 0; i < length; i++) {
			more.put(attributes.get(i));
		}
		more.put(EXTEfx.ALC_MAX_AUXILIARY_SENDS).put(SENDS).put(0);
		return more.flip();
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void audioTuner$opened(CallbackInfo info) {
		Tuner.opened();
	}

	@Inject(method = "cleanup", at = @At("HEAD"))
	private void audioTuner$closing(CallbackInfo info) {
		Tuner.closing();
	}
}
