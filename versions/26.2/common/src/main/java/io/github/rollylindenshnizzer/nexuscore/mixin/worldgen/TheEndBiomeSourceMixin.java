package io.github.rollylindenshnizzer.nexuscore.mixin.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.rollylindenshnizzer.nexuscore.api.worldgen.NexusWorldgen;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

@Mixin(value = TheEndBiomeSource.class, priority = 900)
public abstract class TheEndBiomeSourceMixin {
    @Shadow
    @Final
    @Mutable
    private static MapCodec<TheEndBiomeSource> CODEC;
    @Unique
    private HolderGetter<Biome> nexuscore$biomes;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void nexuscore$installRegistryAwareCodec(CallbackInfo ci) {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryOps.retrieveGetter(Registries.BIOME)).apply(instance, instance.stable(TheEndBiomeSource::create)));
    }

    @Inject(method = "create", at = @At("RETURN"))
    private static void nexuscore$setBiomeLookup(HolderGetter<Biome> biomes, CallbackInfoReturnable<TheEndBiomeSource> cir) {
        ((TheEndBiomeSourceMixin) (Object) cir.getReturnValue()).nexuscore$biomes = biomes;
    }

    @Inject(method = "getNoiseBiome", at = @At("RETURN"), cancellable = true)
    private void nexuscore$resolve(int quartX, int quartY, int quartZ, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        cir.setReturnValue(NexusWorldgen.resolveEndBiome(nexuscore$biomes, quartX, quartZ, sampler, cir.getReturnValue()));
    }

    @Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true)
    private void nexuscore$possibleBiomes(CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
        cir.setReturnValue(Stream.concat(cir.getReturnValue(), NexusWorldgen.extraEndBiomes(nexuscore$biomes)));
    }
}
