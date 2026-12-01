package io.github.rollylindenshnizzer.nexuscore.api.hunger;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.food.FoodProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class NexusFoodEffects {
    private NexusFoodEffects() {
    }

    public static Optional<MobEffectInstance> create(ResourceLocation effectId, int duration, int amplifier, boolean ambient, boolean particles, boolean icon) {
        Optional<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.getOptional(effectId);
        return effect.map(holder -> new MobEffectInstance(holder, duration, amplifier, ambient, particles, icon));
    }

    public static com.mojang.datafixers.util.Pair<MobEffectInstance, Float> possible(MobEffectInstance effect, float chance) {
        FoodProperties properties = new FoodProperties.Builder().nutrition(1).saturationMod(0.0F).effect(effect, chance).build();
        return properties.getEffects().get(0);
    }

    public static <T> void sampleDistinct(List<T> candidates, int minimum, int maximum, RandomSource random, Consumer<T> action) {
        int count = minimum + (maximum > minimum ? random.nextInt(maximum - minimum + 1) : 0);
        List<T> available = new ArrayList<>(candidates);
        for (int i = 0; i < count && !available.isEmpty(); i++) {
            action.accept(available.remove(random.nextInt(available.size())));
        }
    }

    public static void appendEffectTooltip(List<Component> lines, Iterable<MobEffectInstance> effects) {
        for (MobEffectInstance effect : effects) {
            Component name = Component.translatable("potion.withAmplifier", Component.translatable(effect.getDescriptionId()), Component.translatable("potion.potency." + effect.getAmplifier()));
            Component line = Component.translatable("potion.withDuration", name, MobEffectUtil.formatDuration(effect, 1.0F));
            lines.add(line.copy().withStyle(effect.getEffect().getCategory().getTooltipFormatting()));
        }
    }
}
