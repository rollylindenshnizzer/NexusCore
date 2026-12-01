package io.github.rollylindenshnizzer.nexuscore.mixin.worldgen;

import io.github.rollylindenshnizzer.nexuscore.api.worldgen.NexusWorldgen;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {
    @Inject(method = "generateCarvers", at = @At("HEAD"), cancellable = true)
    private void nexuscore$generateCarvers(ChunkAccess chunk, net.minecraft.world.level.levelgen.blending.Blender blender, net.minecraft.world.level.levelgen.NoiseChunk noiseChunk, RandomState randomState, BiomeManager biomeManager, WorldGenRegion region, net.minecraft.world.level.levelgen.material.rule.MaterialRule materialRule, CallbackInfo ci) {
        if (NexusWorldgen.cancelCarvers((NoiseBasedChunkGenerator) (Object) this, region, randomState, chunk)) {
            ci.cancel();
        }
    }
}
