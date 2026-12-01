package io.github.rollylindenshnizzer.nexuscore.api.client.glitch;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.CommandEncoder;
import io.github.rollylindenshnizzer.nexuscore.NexusCore;
import io.github.rollylindenshnizzer.nexuscore.api.integration.NexusIntegrations;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public final class NexusFramebufferGlitches {
    private static final Map<Identifier, RegisteredEffect> REGISTERED = new LinkedHashMap<>();
    private static final List<GlitchRequest> FRAME_REQUESTS = new ArrayList<>();
    private static TextureTarget scratch;

    private NexusFramebufferGlitches() {
    }

    // register the effect
    public static synchronized void register(String ownerModId, Identifier id, BooleanSupplier condition, Supplier<NexusGlitchBounds> bounds, DoubleSupplier intensity, Supplier<String> reason) {
        REGISTERED.put(id, new RegisteredEffect(condition, bounds, intensity, reason));
        NexusIntegrations.featureUsed(ownerModId, "framebuffer_glitch");
        NexusCore.LOGGER.info("Registered NexusCore framebuffer glitch {} for {}", id, ownerModId);
    }

    public static synchronized void unregister(Identifier id) {
        REGISTERED.remove(id);
    }

    public static synchronized void request(String ownerModId, Identifier id, NexusGlitchBounds bounds, double intensity, String reason) {
        if (bounds.width() <= 0 || bounds.height() <= 0 || intensity <= 0.0D) {
            return;
        }
        FRAME_REQUESTS.add(new GlitchRequest(id, bounds, clampIntensity(intensity), reason == null ? "" : reason));
        NexusIntegrations.featureUsed(ownerModId, "framebuffer_glitch");
    }

    public static void renderFrame() {
        List<GlitchRequest> requests = new ArrayList<>();
        synchronized (NexusFramebufferGlitches.class) {
            REGISTERED.forEach((id, effect) -> {
                try {
                    if (effect.condition().getAsBoolean()) {
                        NexusGlitchBounds bounds = effect.bounds().get();
                        double intensity = clampIntensity(effect.intensity().getAsDouble());
                        if (bounds != null && bounds.width() > 0 && bounds.height() > 0 && intensity > 0.0D) {
                            requests.add(new GlitchRequest(id, bounds, intensity, effect.reason().get()));
                        }
                    }
                } catch (RuntimeException exception) {
                    NexusCore.LOGGER.error("Failed to evaluate NexusCore framebuffer glitch {}", id, exception);
                }
            });
            requests.addAll(FRAME_REQUESTS);
            FRAME_REQUESTS.clear();
        }
        if (requests.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget main = minecraft.gameRenderer.mainRenderTarget();
        if (main == null || main.width <= 0 || main.height <= 0) {
            return;
        }
        ensureScratch(main);
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        encoder.copyTextureToTexture(main.getColorTexture(), scratch.getColorTexture(), 0, 0, 0, 0, 0, main.width, main.height);
        int guiWidth = Math.max(1, minecraft.getWindow().getGuiScaledWidth());
        int guiHeight = Math.max(1, minecraft.getWindow().getGuiScaledHeight());
        for (GlitchRequest request : requests) {
            renderRequest(encoder, main, scratch, request, guiWidth, guiHeight);
        }
        
    }

    private static void renderRequest(CommandEncoder encoder, RenderTarget main, RenderTarget source, GlitchRequest request, int guiWidth, int guiHeight) {
        double sx = main.width / (double) guiWidth;
        double sy = main.height / (double) guiHeight;
        NexusGlitchBounds bounds = request.bounds();
        int left = clamp((int) Math.floor(bounds.x() * sx), 0, main.width);
        int right = clamp((int) Math.ceil((bounds.x() + bounds.width()) * sx), 0, main.width);
        int bottom = clamp((int) Math.floor(bounds.y() * sy), 0, main.height);
        int top = clamp((int) Math.ceil((bounds.y() + bounds.height()) * sy), 0, main.height);
        if (right <= left || top <= bottom) {
            return;
        }
        int regionWidth = right - left;
        int regionHeight = top - bottom;
        int strips = Math.max(2, 2 + (int) Math.round(request.intensity() * 10.0D));
        int maxShift = Math.max(1, (int) Math.round(2.0D + request.intensity() * Math.min(16.0D, regionWidth * 0.2D)));
        long time = Util.getMillis() / 45L;
        for (int i = 0; i < strips; i++) {
            int y0 = bottom + i * regionHeight / strips;
            int y1 = bottom + (i + 1) * regionHeight / strips;
            int shift = Math.floorMod(Long.hashCode(time * 31L + request.id().hashCode() * 17L + i * 101L), maxShift * 2 + 1) - maxShift;
            copyStrip(encoder, main, source, left, right, y0, y1, shift);
        }
        if (request.intensity() > 0.55D) {
            int split = bottom + Math.floorMod(Long.hashCode(time + request.id().hashCode()), Math.max(1, regionHeight));
            int height = Math.max(1, Math.min(regionHeight / 6, 2 + (int) (request.intensity() * 6)));
            int y1 = Math.min(top, split + height);
            copyStrip(encoder, main, source, left, right, split, y1, -maxShift);
        }
    }

    private static void copyStrip(CommandEncoder encoder, RenderTarget main, RenderTarget source, int left, int right, int y0, int y1, int shift) {
        int destLeft = Math.max(left, left + shift);
        int destRight = Math.min(right, right + shift);
        if (destRight <= destLeft || y1 <= y0) return;
        encoder.copyTextureToTexture(source.getColorTexture(), main.getColorTexture(), 0, destLeft, y0, destLeft - shift, y0, destRight - destLeft, y1 - y0);
    }

    private static void ensureScratch(RenderTarget main) {
        int width = main.width;
        int height = main.height;
        if (scratch == null || scratch.getColorTexture().getFormat() != main.getColorTexture().getFormat()) {
            if (scratch != null) scratch.destroyBuffers();
            if (scratch != null) scratch.destroyBuffers();
            scratch = new TextureTarget("NexusCore glitch scratch", width, height, false, main.getColorTexture().getFormat());
        } else if (scratch.width != width || scratch.height != height) {
            scratch.resize(width, height);
        }
    }

    private static double clampIntensity(double intensity) {
        return Math.max(0.0D, Math.min(1.0D, intensity));
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private record RegisteredEffect(BooleanSupplier condition, Supplier<NexusGlitchBounds> bounds,
                                    DoubleSupplier intensity, Supplier<String> reason) {
    }

    private record GlitchRequest(Identifier id, NexusGlitchBounds bounds, double intensity, String reason) {
    }
}
