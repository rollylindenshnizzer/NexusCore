package io.github.rollylindenshnizzer.nexuscore.mixin.client;

import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextEffect;
import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextEffects;
import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsMixin {
    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void nexuscore$renderString(Font font, String text, int x, int y, int color, boolean dropShadow, CallbackInfo cir) {
        render(font, text, x, y, color, dropShadow, cir);
    }

    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void nexuscore$renderComponent(Font font, Component text, int x, int y, int color, boolean dropShadow, CallbackInfo cir) {
        render(font, text.getString(), x, y, color, dropShadow, cir);
    }

    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void nexuscore$renderFormatted(Font font, FormattedCharSequence text, int x, int y, int color, boolean dropShadow, CallbackInfo cir) {
        render(font, plainText(text), x, y, color, dropShadow, cir);
    }

    private void render(Font font, String text, int x, int y, int color, boolean shadow, CallbackInfo cir) {
        if (text == null || NexusTextRenderer.isRendering()) {
            return;
        }
        NexusTextEffect effect = NexusTextEffects.effectForText(text).orElse(null);
        if (effect != null) {
            NexusTextRenderer.render((GuiGraphicsExtractor) (Object) this, font, text, x, y, effect);
            cir.cancel();
        } else if (NexusTextEffects.findOccurrence(text, 0).isPresent()) {
            NexusTextRenderer.renderBoundText((GuiGraphicsExtractor) (Object) this, font, text, x, y, color, shadow);
            cir.cancel();
        }
    }

    private static String plainText(FormattedCharSequence text) {
        StringBuilder builder = new StringBuilder();
        text.accept((index, style, codePoint) -> {
            builder.appendCodePoint(codePoint);
            return true;
        });
        return builder.toString();
    }
}
