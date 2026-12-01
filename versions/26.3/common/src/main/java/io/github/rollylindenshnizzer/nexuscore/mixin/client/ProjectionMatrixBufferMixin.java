package io.github.rollylindenshnizzer.nexuscore.mixin.client;

import io.github.rollylindenshnizzer.nexuscore.api.client.glitch.NexusProjectionTracker;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.Projection;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ProjectionMatrixBuffer.class)
public abstract class ProjectionMatrixBufferMixin {
    @Inject(method = "getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;", at = @At("RETURN"))
    private void nexuscore$recordMatrix(Matrix4f matrix, CallbackInfoReturnable<GpuBufferSlice> cir) {
        NexusProjectionTracker.record(cir.getReturnValue(), matrix);
    }

    @Inject(method = "getBuffer(Lnet/minecraft/client/renderer/Projection;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;", at = @At("RETURN"))
    private void nexuscore$recordProjection(Projection projection, CallbackInfoReturnable<GpuBufferSlice> cir) {
        NexusProjectionTracker.record(cir.getReturnValue(), projection.getMatrix(new Matrix4f()));
    }
}
