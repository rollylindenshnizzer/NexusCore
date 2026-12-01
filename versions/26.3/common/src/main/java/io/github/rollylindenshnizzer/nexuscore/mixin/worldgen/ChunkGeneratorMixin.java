package io.github.rollylindenshnizzer.nexuscore.mixin.worldgen;

import io.github.rollylindenshnizzer.nexuscore.api.worldgen.NexusWorldgen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    @Inject(method = "createStructures", at = @At("HEAD"), cancellable = true)
    private void nexuscore$createStructures(RegistryAccess registryAccess, ChunkGeneratorStructureState structureState, StructureManager structureManager, ChunkAccess chunk, StructureTemplateManager templateManager, ResourceKey<Level> level, CallbackInfo ci) {
        if (NexusWorldgen.cancelStructures((ChunkGenerator) (Object) this, registryAccess, structureState, structureManager, chunk, templateManager)) {
            ci.cancel();
        }
    }

    @Unique
    private static final ThreadLocal<RandomState> nexuscore$randomState = new ThreadLocal<>();

    @Inject(method = "doCreateBiomes", at = @At("HEAD"))
    private void nexuscore$captureRandomState(Blender blender, RandomState randomState, ChunkAccess chunk, CallbackInfo ci) {
        nexuscore$randomState.set(randomState);
    }

    @ModifyArg(method = "doCreateBiomes", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;decorateBiomeResolver(Lnet/minecraft/world/level/levelgen/blending/Blender;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/biome/BiomeResolver;)Lnet/minecraft/world/level/biome/BiomeResolver;"), index = 2)
    private BiomeResolver nexuscore$modifyBiomeResolver(BiomeResolver original) {
        return NexusWorldgen.modifyBiomeResolver((ChunkGenerator) (Object) this, original, nexuscore$randomState.get());
    }

    @Inject(method = "doCreateBiomes", at = @At("RETURN"))
    private void nexuscore$clearRandomState(Blender blender, RandomState randomState, ChunkAccess chunk, CallbackInfo ci) {
        nexuscore$randomState.remove();
    }
}
