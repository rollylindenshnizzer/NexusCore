package io.github.rollylindenshnizzer.nexuscore.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.rollylindenshnizzer.nexuscore.NexusCoreConfig;
import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextEffect;
import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextEffects;
import io.github.rollylindenshnizzer.nexuscore.client.NexusWorldTextRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Shadow
    public abstract Font getFont();

    @Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;I)V", at = @At("HEAD"), cancellable = true)
    private void nexuscore$submitStyledNameTag(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, int offset, CallbackInfo ci) {
        if (state.entityType != EntityTypes.PLAYER || state.nameTag == null || state.nameTagAttachment == null || !NexusCoreConfig.NAMEPLATE_EFFECTS.get()) return;
        Identifier effectId = Identifier.tryParse(NexusCoreConfig.NAMEPLATE_EFFECT.get());
        NexusTextEffect effect = effectId == null ? null : NexusTextEffects.effect(effectId).orElse(null);
        if (effect == null || state.distanceToCameraSq > 4096.0D) return;
        Vec3 attachment = state.nameTagAttachment;
        boolean visible = !state.isDiscrete;
        String name = state.nameTag.getString();
        poseStack.pushPose();
        try {
            poseStack.translate(attachment.x, attachment.y + 0.5D, attachment.z);
            poseStack.mulPose(camera.orientation);
            poseStack.scale(0.025F, -0.025F, 0.025F);
            int background = (int) (Minecraft.getInstance().options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
            Font font = getFont();
            float x = -font.width(name) / 2.0F;
            NexusWorldTextRenderer.render(font, name, x, offset, poseStack, collector, visible ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, background, state.lightCoords, effect);
            if (visible) NexusWorldTextRenderer.render(font, name, x, offset, poseStack, collector, Font.DisplayMode.NORMAL, 0, state.lightCoords, effect);
        } finally {
            poseStack.popPose();
        }
        ci.cancel();
    }
}
