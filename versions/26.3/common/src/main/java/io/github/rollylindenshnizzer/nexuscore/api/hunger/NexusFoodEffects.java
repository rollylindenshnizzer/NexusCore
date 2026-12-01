package io.github.rollylindenshnizzer.nexuscore.api.hunger;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class NexusFoodEffects {
    private NexusFoodEffects() {
    }

    public static Optional<MobEffectInstance> create(Identifier effectId, int duration, int amplifier, boolean ambient, boolean particles, boolean icon) {
        Optional<Holder.Reference<MobEffect>> effect = BuiltInRegistries.MOB_EFFECT.get(effectId);
        return effect.map(holder -> new MobEffectInstance(holder, duration, amplifier, ambient, particles, icon));
    }

    public static ApplyStatusEffectsConsumeEffect possible(MobEffectInstance effect, float chance) {
        return new ApplyStatusEffectsConsumeEffect(List.of(effect), chance);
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
            Component line = Component.translatable("potion.withDuration", name, MobEffectUtil.formatDuration(effect, 1.0F, 20.0F));
            lines.add(line.copy().withStyle(effect.getEffect().value().getCategory().getTooltipFormatting()));
        }
    }
}
