package io.github.rollylindenshnizzer.nexuscore.api.client.glitch;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import java.util.Map;
import java.util.WeakHashMap;

public final class NexusProjectionTracker {
    private static final Map<GpuBufferSlice, Matrix4f> MATRICES = new WeakHashMap<>();

    private NexusProjectionTracker() {}

    public static synchronized void record(GpuBufferSlice slice, Matrix4fc matrix) {
        if (slice != null) MATRICES.put(slice, new Matrix4f(matrix));
    }

    public static synchronized Matrix4f current() {
        Matrix4f matrix = MATRICES.get(RenderSystem.getProjectionMatrixBuffer());
        return matrix == null ? null : new Matrix4f(matrix);
    }
}
