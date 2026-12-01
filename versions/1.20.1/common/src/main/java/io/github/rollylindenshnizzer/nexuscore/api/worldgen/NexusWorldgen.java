package io.github.rollylindenshnizzer.nexuscore.api.worldgen;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.Optional;

public final class NexusWorldgen {
    private static final List<EndBiomeOverlay> END_BIOME_OVERLAYS = new CopyOnWriteArrayList<>();
    private static final List<BiomeResolverModifier> BIOME_RESOLVER_MODIFIERS = new CopyOnWriteArrayList<>();
    private static final List<CarverRule> CARVER_RULES = new CopyOnWriteArrayList<>();
    private static final List<NoiseGeneratorSettingsModifier> NOISE_GENERATOR_SETTINGS_MODIFIERS = new CopyOnWriteArrayList<>();
    private static final List<StructureRule> STRUCTURE_RULES = new CopyOnWriteArrayList<>();
    private static final List<Supplier<ResourceKey<WorldPreset>>> DEFAULT_WORLD_PRESET_PROVIDERS = new CopyOnWriteArrayList<>();

    private NexusWorldgen() {
    }

    public static void registerEndBiomeOverlay(ResourceKey<Biome> biome, EndBiomeSelector selector) {
        Objects.requireNonNull(selector, "selector");
        registerEndBiomeOverlay(biome, (x, z, original, sampler) -> selector.matches(x, z, original));
    }

    public static void registerEndBiomeOverlay(ResourceKey<Biome> biome, EndBiomeContextSelector selector) {
        END_BIOME_OVERLAYS.add(new EndBiomeOverlay(Objects.requireNonNull(biome), Objects.requireNonNull(selector)));
    }

    public static Holder<Biome> resolveEndBiome(HolderGetter<Biome> biomes, int quartX, int quartZ, Holder<Biome> original) {
        return resolveEndBiome(biomes, quartX, quartZ, null, original);
    }

    public static Holder<Biome> resolveEndBiome(HolderGetter<Biome> biomes, int quartX, int quartZ, Climate.Sampler sampler, Holder<Biome> original) {
        if (biomes == null) {
            return original;
        }
        for (EndBiomeOverlay overlay : END_BIOME_OVERLAYS) {
            if (overlay.selector().matches(quartX * 4, quartZ * 4, original, sampler)) {
                Optional<Holder.Reference<Biome>> target = biomes.get(overlay.biome());
                if (target.isPresent()) {
                    return target.get();
                }
            }
        }
        return original;
    }

    public static Stream<Holder<Biome>> extraEndBiomes(HolderGetter<Biome> biomes) {
        if (biomes == null) {
            return Stream.empty();
        }
        return END_BIOME_OVERLAYS.stream().map(overlay -> biomes.get(overlay.biome())).flatMap(Optional::stream).map(holder -> (Holder<Biome>) holder);
    }

    public record EndBiomeOverlay(ResourceKey<Biome> biome, EndBiomeContextSelector selector) {
    }

    @FunctionalInterface
    public interface EndBiomeSelector {
        boolean matches(int blockX, int blockZ, Holder<Biome> vanillaBiome);
    }

    @FunctionalInterface
    public interface EndBiomeContextSelector {
        boolean matches(int blockX, int blockZ, Holder<Biome> vanillaBiome, Climate.Sampler sampler);
    }

    public static void registerBiomeResolverModifier(BiomeResolverModifier modifier) {
        BIOME_RESOLVER_MODIFIERS.add(Objects.requireNonNull(modifier, "modifier"));
    }

    public static void registerCarverRule(CarverRule rule) {
        CARVER_RULES.add(Objects.requireNonNull(rule, "rule"));
    }

    public static void registerNoiseGeneratorSettingsModifier(NoiseGeneratorSettingsModifier modifier) {
        NOISE_GENERATOR_SETTINGS_MODIFIERS.add(Objects.requireNonNull(modifier, "modifier"));
    }

    public static void registerStructureRule(StructureRule rule) {
        STRUCTURE_RULES.add(Objects.requireNonNull(rule, "rule"));
    }

    public static void registerDefaultWorldPresetProvider(Supplier<ResourceKey<WorldPreset>> provider) {
        DEFAULT_WORLD_PRESET_PROVIDERS.add(Objects.requireNonNull(provider, "provider"));
    }

    public static BiomeResolver modifyBiomeResolver(ChunkGenerator generator, BiomeResolver original, RandomState randomState) {
        BiomeResolver result = original;
        for (BiomeResolverModifier modifier : BIOME_RESOLVER_MODIFIERS) {
            BiomeResolver modified = modifier.modify(generator, result, randomState);
            if (modified != null) {
                result = modified;
            }
        }
        return result;
    }

    public static boolean cancelCarvers(NoiseBasedChunkGenerator generator, WorldGenRegion region, long seed, RandomState randomState, StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
        for (CarverRule rule : CARVER_RULES) {
            if (rule.cancel(generator, region, seed, randomState, structureManager, chunk, step)) {
                return true;
            }
        }
        return false;
    }

    public static boolean cancelStructures(ChunkGenerator generator, RegistryAccess registryAccess, ChunkGeneratorStructureState structureState, StructureManager structureManager, ChunkAccess chunk, StructureTemplateManager templateManager) {
        for (StructureRule rule : STRUCTURE_RULES) {
            if (rule.cancel(generator, registryAccess, structureState, structureManager, chunk, templateManager)) {
                return true;
            }
        }
        return false;
    }

    public static NoiseGeneratorSettings modifyNoiseGeneratorSettings(HolderGetter.Provider registries, ResourceKey<NoiseGeneratorSettings> key, NoiseGeneratorSettings original) {
        NoiseGeneratorSettings result = original;
        for (NoiseGeneratorSettingsModifier modifier : NOISE_GENERATOR_SETTINGS_MODIFIERS) {
            NoiseGeneratorSettings modified = modifier.modify(registries, key, result);
            if (modified != null) {
                result = modified;
            }
        }
        return result;
    }

    public static ResourceKey<WorldPreset> defaultWorldPreset() {
        for (int i = DEFAULT_WORLD_PRESET_PROVIDERS.size() - 1; i >= 0; i--) {
            ResourceKey<WorldPreset> key = DEFAULT_WORLD_PRESET_PROVIDERS.get(i).get();
            if (key != null) {
                return key;
            }
        }
        return null;
    }

    @FunctionalInterface
    public interface BiomeResolverModifier {
        BiomeResolver modify(ChunkGenerator generator, BiomeResolver original, RandomState randomState);
    }

    @FunctionalInterface
    public interface CarverRule {
        boolean cancel(NoiseBasedChunkGenerator generator, WorldGenRegion region, long seed, RandomState randomState, StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step);
    }

    @FunctionalInterface
    public interface StructureRule {
        boolean cancel(ChunkGenerator generator, RegistryAccess registryAccess, ChunkGeneratorStructureState structureState, StructureManager structureManager, ChunkAccess chunk, StructureTemplateManager templateManager);
    }

    @FunctionalInterface
    public interface NoiseGeneratorSettingsModifier {
        NoiseGeneratorSettings modify(HolderGetter.Provider registries, ResourceKey<NoiseGeneratorSettings> key, NoiseGeneratorSettings original);
    }
}
