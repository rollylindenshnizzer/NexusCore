package io.github.rollylindenshnizzer.nexuscore.mixin.client;

import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Font.class)
public abstract class FontMixin {
    @Inject(method = "drawInBatch(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I", at = @At("HEAD"))
    private void nexuscore$glitchBoundNames(FormattedCharSequence sequence, float x, float y, int color, boolean shadow, Matrix4f matrix, MultiBufferSource buffers, Font.DisplayMode mode, int background, int light, CallbackInfoReturnable<Integer> cir) {
        NexusTextRenderer.requestBatchGlitches(sequence, (Font) (Object) this, x, y, matrix, mode, light);
    }

    @ModifyVariable(method = "drawInBatch(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private FormattedCharSequence nexuscore$styleBoundNames(FormattedCharSequence original) {
        return NexusTextRenderer.colorize(original);
    }
}
