package io.github.rollylindenshnizzer.nexuscore.api.client.text;

import io.github.rollylindenshnizzer.nexuscore.api.client.glitch.NexusFramebufferGlitches;
import io.github.rollylindenshnizzer.nexuscore.api.client.glitch.NexusGlitchBounds;
import io.github.rollylindenshnizzer.nexuscore.api.client.particle.NexusGuiParticles;
import io.github.rollylindenshnizzer.nexuscore.api.integration.NexusIntegrations;
import net.minecraft.util.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.resources.Identifier;

public final class NexusTextRenderer {
    private static final ThreadLocal<Integer> RENDER_DEPTH = ThreadLocal.withInitial(() -> 0);

    private NexusTextRenderer() {
    }

    public static boolean isRendering() {
        return RENDER_DEPTH.get() > 0;
    }

    public static int render(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, Identifier effectId) {
        return render(graphics, font, text.getString(), x, y, effectId);
    }

    public static int render(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, Identifier effectId) {
        NexusTextEffect effect = NexusTextEffects.effect(effectId).orElse(null);
        if (effect == null) {
            graphics.text(font, text, x, y, 0xFFFFFFFF, true);
            return x + font.width(text);
        }
        NexusIntegrations.featureUsed(effectId.getNamespace(), "text_effects");
        return render(graphics, font, text, x, y, effect);
    }

    public static int render(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, NexusTextEffect effect) {
        RENDER_DEPTH.set(RENDER_DEPTH.get() + 1);
        try {
            long time = Util.getMillis();
            int cursor = x;
            for (int i = 0; i < text.length(); i++) {
                String character = String.valueOf(text.charAt(i));
                int width = font.width(character);
                double wave = effect.waveAmplitude() == 0.0D ? 0.0D : Math.sin(time / Math.max(1.0D, effect.waveSpeed()) + i * effect.wavePhase()) * effect.waveAmplitude();
                int jitterX = jitter(time, i, effect.jitterPeriod(), effect.jitterX(), 17);
                int jitterY = jitter(time, i, effect.jitterPeriod(), effect.jitterY(), 31);
                int drawX = cursor + jitterX;
                int drawY = y + (int) Math.round(wave) + jitterY;
                int rgb = colorAt(effect, text.length(), i, time);
                int color = 0xFF000000 | rgb;
                if ((effect.ghostColor() & 0xFFFFFF) != 0) {
                    graphics.text(font, character, drawX + effect.ghostOffsetX(), drawY + effect.ghostOffsetY(), 0xFF000000 | effect.ghostColor(), false);
                }
                graphics.text(font, character, drawX, drawY, color, effect.shadow());
                cursor += width;
            }
            if (effect.particleStyle() != null && effect.particleCount() > 0) {
                int padding = effect.particlePadding();
                NexusGuiParticles.render(graphics, effect.particleStyle(), x - padding, y - padding, Math.max(1, font.width(text) + padding * 2), font.lineHeight + padding * 2, effect.particleCount(), text.hashCode());
            }
            if (effect.glitchIntensity() > 0.0D) {
                int padding = effect.glitchPadding();
                NexusFramebufferGlitches.request(effect.id().getNamespace(), effect.id(), new NexusGlitchBounds(x - padding, y - padding, Math.max(1, font.width(text) + padding * 2), font.lineHeight + padding * 2), effect.glitchIntensity(), "text_effect:" + effect.id());
            }
            return cursor;
        } finally {
            int depth = RENDER_DEPTH.get() - 1;
            if (depth <= 0) {
                RENDER_DEPTH.remove();
            } else {
                RENDER_DEPTH.set(depth);
            }
        }
    }

    public static int renderBoundText(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color, boolean shadow) {
        RENDER_DEPTH.set(RENDER_DEPTH.get() + 1);
        try {
            int cursor = x;
            int from = 0;
            while (from < text.length()) {
                NexusTextEffects.BoundOccurrence binding = NexusTextEffects.findOccurrence(text, from).orElse(null);
                if (binding == null) {
                    graphics.text(font, text.substring(from), cursor, y, color, shadow);
                    cursor += font.width(text.substring(from));
                    break;
                }
                if (binding.start() > from) {
                    String plain = text.substring(from, binding.start());
                    graphics.text(font, plain, cursor, y, color, shadow);
                    cursor += font.width(plain);
                }
                cursor = render(graphics, font, text.substring(binding.start(), binding.end()), cursor, y, binding.effect());
                from = binding.end();
            }
            return cursor;
        } finally {
            int depth = RENDER_DEPTH.get() - 1;
            if (depth <= 0) {
                RENDER_DEPTH.remove();
            } else {
                RENDER_DEPTH.set(depth);
            }
        }
    }


    public static int colorAt(NexusTextEffect effect, int length, int index, long time) {
        float blend = index / (float) Math.max(1, length - 1);
        blend = (float) Math.max(0, Math.min(1, blend + Math.sin(time / effect.gradientMotionSpeed() + index * .35) * effect.gradientMotion()));
        int rgb = lerp(effect.startColor(), effect.endColor(), blend);
        if (effect.pulseStrength() > 0) {
            float pulse = (float) (((Math.sin(time / effect.pulseSpeed()) + 1) * .5) * effect.pulseStrength());
            rgb = lerp(rgb, 0xFFFFFF, pulse);
        }
        if (effect.sweepColor() != 0) {
            if (effect.randomizedSweep()) {
                long slot = Math.floorDiv(time, effect.sweepInterval());
                long seed = mix(slot ^ (long) effect.id().hashCode());
                long start = slot * effect.sweepInterval() + Math.floorMod(seed, 650);
                long duration = 420 + Math.floorMod(seed >>> 11, 520);
                double phase = (time - start) / (double) duration;
                if (phase >= 0 && phase <= 1) {
                    double startPos = Math.floorMod(seed >>> 24, Math.max(1, length));
                    double direction = (seed & 0x10000000000L) == 0 ? 1 : -1;
                    double travel = 1.4 + Math.floorMod(seed >>> 34, 150) / 100D;
                    double center = startPos + direction * travel * phase;
                    double width = .7 + Math.floorMod(seed >>> 48, 70) / 100D;
                    double coverage = Math.max(0, 1 - Math.abs(index - center) / width);
                    double fade = Math.sin(Math.PI * phase);
                    int flash = switch ((int) Math.floorMod(seed >>> 7, 3)) {
                        case 0 -> 0xFFB679;
                        case 1 -> 0xFFD29A;
                        default -> 0xE9A4A0;
                    };
                    rgb = lerp(rgb, flash, (float) (coverage * fade * .96));
                }
            } else if (time % effect.sweepInterval() < effect.sweepDuration()) {
                double position = (time % effect.sweepInterval()) / (double) effect.sweepDuration() * (length + effect.sweepWidth() * 2) - effect.sweepWidth();
                double coverage = Math.max(0, 1 - Math.abs(index - position) / effect.sweepWidth());
                rgb = lerp(rgb, effect.sweepColor(), (float) (coverage * .92));
            }
        }
        return rgb;
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27)) * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }

    public static void requestBatchGlitches(FormattedCharSequence original, Font font, float x, float y, Matrix4f matrix, Font.DisplayMode mode, int light) {
        if (isRendering() || original == null || mode != Font.DisplayMode.NORMAL || light != LightCoordsUtil.FULL_BRIGHT) {
            return;
        }
        if (Math.abs(matrix.m01()) > .01F || Math.abs(matrix.m10()) > .01F || matrix.m00() <= 0 || matrix.m11() <= 0) {
            return;
        }
        StringBuilder builder = new StringBuilder();
        original.accept((index, style, codePoint) -> {
            builder.appendCodePoint(codePoint);
            return true;
        });
        String raw = builder.toString();
        if (raw.isEmpty()) {
            return;
        }
        List<NexusTextEffects.BoundOccurrence> ranges = new ArrayList<>();
        NexusTextEffects.effectForText(raw).ifPresent(effect -> ranges.add(new NexusTextEffects.BoundOccurrence(0, raw.length(), effect)));
        if (ranges.isEmpty()) {
            int from = 0;
            while (from < raw.length()) {
                NexusTextEffects.BoundOccurrence binding = NexusTextEffects.findOccurrence(raw, from).orElse(null);
                if (binding == null) {
                    break;
                }
                ranges.add(binding);
                from = binding.end();
            }
        }
        if (ranges.isEmpty()) {
            return;
        }
        float left = matrix.m00() * x + matrix.m30();
        float top = matrix.m11() * y + matrix.m31();
        Minecraft minecraft = Minecraft.getInstance();
        if (left < -minecraft.getWindow().getGuiScaledWidth() || left > minecraft.getWindow().getGuiScaledWidth() * 2 || top < -minecraft.getWindow().getGuiScaledHeight() || top > minecraft.getWindow().getGuiScaledHeight() * 2) {
            return;
        }
        for (NexusTextEffects.BoundOccurrence range : ranges) {
            NexusTextEffect effect = range.effect();
            if (effect.glitchIntensity() <= 0) {
                continue;
            }
            float textX = left + matrix.m00() * font.width(raw.substring(0, range.start()));
            int textWidth = Math.max(1, Math.round(matrix.m00() * font.width(raw.substring(range.start(), range.end()))));
            int textHeight = Math.max(1, Math.round(matrix.m11() * font.lineHeight));
            int padding = effect.glitchPadding();
            NexusFramebufferGlitches.request(effect.id().getNamespace(), effect.id(), new NexusGlitchBounds((int) textX - padding, (int) top - padding, textWidth + padding * 2, textHeight + padding * 2), effect.glitchIntensity(), "font_text:" + effect.id());
        }
    }

    public static FormattedCharSequence colorize(FormattedCharSequence original) {
        if (isRendering()) {
            return original;
        }
        StringBuilder text = new StringBuilder();
        original.accept((index, style, codepoint) -> {
            text.appendCodePoint(codepoint);
            return true;
        });
        String raw = text.toString();
        List<NexusTextEffects.BoundOccurrence> ranges = new ArrayList<>();
        NexusTextEffects.effectForText(raw).ifPresent(effect -> ranges.add(new NexusTextEffects.BoundOccurrence(0, raw.length(), effect)));
        if (ranges.isEmpty()) {
            int from = 0;
            while (from < raw.length()) {
                NexusTextEffects.BoundOccurrence binding = NexusTextEffects.findOccurrence(raw, from).orElse(null);
                if (binding == null) {
                    break;
                }
                ranges.add(binding);
                from = binding.end();
            }
        }
        if (ranges.isEmpty()) {
            return original;
        }
        long time = Util.getMillis();
        return consumer -> original.accept((index, style, codePoint) -> {
            for (var range : ranges) {
                if (index >= range.start() && index < range.end()) {
                    int rgb = colorAt(range.effect(), range.end() - range.start(), index - range.start(), time);
                    return consumer.accept(index, style.withColor(rgb), codePoint);
                }
            }
            return consumer.accept(index, style, codePoint);
        });
    }

    public static int lerp(int start, int end, float amount) {
        int sr = start >> 16 & 255;
        int sg = start >> 8 & 255;
        int sb = start & 255;
        int er = end >> 16 & 255;
        int eg = end >> 8 & 255;
        int eb = end & 255;
        int r = Math.round(sr + (er - sr) * amount);
        int g = Math.round(sg + (eg - sg) * amount);
        int b = Math.round(sb + (eb - sb) * amount);
        return r << 16 | g << 8 | b;
    }

    private static int jitter(long time, int index, long period, int amplitude, int salt) {
        if (amplitude <= 0) {
            return 0;
        }
        long step = time / Math.max(1L, period);
        int range = amplitude * 2 + 1;
        int hash = Long.hashCode(step * 73428767L + index * 912931L + salt);
        return Math.floorMod(hash, range) - amplitude;
    }
}
