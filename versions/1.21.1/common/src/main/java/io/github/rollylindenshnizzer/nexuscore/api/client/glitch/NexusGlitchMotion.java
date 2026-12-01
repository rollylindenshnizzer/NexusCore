package io.github.rollylindenshnizzer.nexuscore.api.client.glitch;

public final class NexusGlitchMotion {
    public record Signal(float horizontal, float vertical, float split, float pulse) {
    }

    private NexusGlitchMotion() {
    }

    public static Signal sample(long milliseconds, int seed, float intensity) {
        float strength = Math.max(0.0F, Math.min(1.0F, intensity));
        long tick = Math.floorDiv(milliseconds, 58L);
        long noise = scramble(tick * 0x9e3779b97f4a7c15L + seed * 0x632be59bd9b4e019L);
        float burst = (noise & 31) < 6 ? 1.0F : 0.15F;
        float offsetX = (((noise >>> 12) & 1023) / 511.5F - 1.0F) * strength * burst;
        float offsetY = (((noise >>> 24) & 1023) / 511.5F - 1.0F) * strength * burst;
        float split = ((noise >>> 36) & 1023) / 1023.0F;
        return new Signal(offsetX, offsetY, split, strength * burst);
    }

    private static long scramble(long value) {
        value = (value ^ (value >>> 30)) * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27)) * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }
}
