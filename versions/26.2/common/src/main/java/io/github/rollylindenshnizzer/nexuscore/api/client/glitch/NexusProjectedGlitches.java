package io.github.rollylindenshnizzer.nexuscore.api.client.glitch;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class NexusProjectedGlitches {
    private NexusProjectedGlitches() {
    }

    public static void request(String owner, Identifier id, PoseStack pose, float radius, double intensity, String description) {
        Matrix4f projection = NexusProjectionTracker.current();
        if (projection == null) return;
        request(owner, id, pose, projection, new Matrix4f(RenderSystem.getModelViewMatrixCopy()), radius, intensity, description);
    }

    public static void request(String owner, Identifier id, PoseStack pose, Matrix4f projection, Matrix4f modelView, float radius, double intensity, String description) {
        if (intensity <= 0 || radius <= 0) return;
        Minecraft client = Minecraft.getInstance();
        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();
        if (width <= 0 || height <= 0) return;
        Matrix4f transform = new Matrix4f(projection).mul(modelView).mul(pose.last().pose());
        float left = Float.POSITIVE_INFINITY, top = Float.POSITIVE_INFINITY;
        float right = Float.NEGATIVE_INFINITY, bottom = Float.NEGATIVE_INFINITY;
        for (int x = -1; x <= 1; x += 2) {
            for (int y = -1; y <= 1; y += 2) {
                for (int z = -1; z <= 1; z += 2) {
                    Vector4f projected = transform.transform(new Vector4f(radius * x, radius * y, radius * z, 1.0F));
                    if (projected.w <= 0.005F || !Float.isFinite(projected.w)) return;
                    float sx = (projected.x / projected.w * 0.5F + 0.5F) * width;
                    float sy = (0.5F - projected.y / projected.w * 0.5F) * height;
                    left = Math.min(left, sx);
                    right = Math.max(right, sx);
                    top = Math.min(top, sy);
                    bottom = Math.max(bottom, sy);
                }
            }
        }
        int x = Math.max(0, (int) Math.floor(left) - 2);
        int y = Math.max(0, (int) Math.floor(top) - 2);
        int x2 = Math.min(width, (int) Math.ceil(right) + 2);
        int y2 = Math.min(height, (int) Math.ceil(bottom) + 2);
        if (x2 <= x || y2 <= y || x2 - x > width * 0.8F || y2 - y > height * 0.8F) return;
        NexusFramebufferGlitches.request(owner, id, new NexusGlitchBounds(x, y, x2 - x, y2 - y), intensity, description);
    }
}
