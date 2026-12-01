package io.github.rollylindenshnizzer.nexuscore.api.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class NexusItemPlacement {
    private NexusItemPlacement() {
    }

    public static float progress(double elapsedTicks, float durationTicks) {
        float t = (float) Math.max(0, Math.min(1, elapsedTicks / Math.max(1, durationTicks)));
        return (float) ((1 - Math.exp(-5.5 * t)) / (1 - Math.exp(-5.5)));
    }

    public static void slide(PoseStack pose, double fromX, double fromZ, float progress) {
        double remaining = 1 - Math.max(0, Math.min(1, progress));
        pose.translate(fromX * remaining, 0, fromZ * remaining);
        double heading = Math.atan2(fromZ, fromX);
        pose.mulPose(Axis.YP.rotation((float) (Math.sin(progress * Math.PI * 1.5) * remaining * .065 * Math.sin(heading))));
    }

    public static void slide(PoseStack pose, double startX, double startY, double startZ, double progress) {
        double remaining = 1 - Math.max(0, Math.min(1, progress));
        pose.translate(startX * remaining, startY * remaining, startZ * remaining);
    }

    public static void slideWithInertia(PoseStack pose, double startX, double startZ, double fraction, double spinDegrees) {
        double t = Math.max(0, Math.min(1, fraction));
        double remaining = 1 - t;
        double distanceRemaining = remaining * remaining * remaining;
        double damping = remaining * remaining;
        double wobble = Math.sin(t * Math.PI * 4) * damping;
        double spin = spinDegrees * damping + 3.0 * wobble;
        pose.translate(startX * distanceRemaining, 0, startZ * distanceRemaining);
        pose.mulPose(Axis.YP.rotationDegrees((float) spin));
    }

    public static void renderFlatOnSurface(ItemStack item, PoseStack pose, MultiBufferSource buffers, Level level, int packedLight, float scale) {
        if (item.isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, pose, buffers, level, 0);
        pose.popPose();
    }

    public static void renderBrightOnSurface(ItemStack item, PoseStack pose, MultiBufferSource buffers, Level level, float scale) {
        renderFlatOnSurface(item, pose, buffers, level, LightTexture.FULL_BRIGHT, scale);
    }
}
