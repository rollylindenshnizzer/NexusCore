package io.github.rollylindenshnizzer.nexuscore.api.hunger;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class NexusHungerEffects {
    private NexusHungerEffects() {
    }

    public static void maintainTemporaryEffect(Player player, Holder<MobEffect> effect, int duration) {
        maintainTemporaryEffect(player, effect.value(), duration);
    }

    public static void maintainTemporaryEffect(Player player, MobEffect effect, int duration) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.getAmplifier() == 0 && current.getDuration() <= duration / 2) {
            player.addEffect(new MobEffectInstance(effect, duration, 0, false, false, true));
        }
    }

    public static void maintainTemporaryModifier(AttributeInstance attribute, ResourceLocation id, double amount) {
        if (attribute != null) {
            UUID uuid = modifierId(id);
            AttributeModifier existing = attribute.getModifier(uuid);
            if (existing != null && Double.compare(existing.getAmount(), amount) == 0 && existing.getOperation() == AttributeModifier.Operation.ADDITION) return;
            if (existing != null) attribute.removeModifier(uuid);
            attribute.addTransientModifier(new AttributeModifier(uuid, id.toString(), amount, AttributeModifier.Operation.ADDITION));
        }
    }

    public static void removeTemporaryModifier(AttributeInstance attribute, ResourceLocation id) {
        if (attribute != null) {
            attribute.removeModifier(modifierId(id));
        }
    }

    private static UUID modifierId(ResourceLocation id) {
        return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static void applyFoodCooldown(Player player, int ticks) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (item.getFoodProperties() != null) {
                player.getCooldowns().addCooldown(item, ticks);
            }
        }
    }
}
