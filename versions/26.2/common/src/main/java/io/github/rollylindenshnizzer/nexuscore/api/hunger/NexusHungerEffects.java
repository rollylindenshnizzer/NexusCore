package io.github.rollylindenshnizzer.nexuscore.api.hunger;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;

public final class NexusHungerEffects {
    private NexusHungerEffects() {
    }

    public static void maintainTemporaryEffect(Player player, Holder<MobEffect> effect, int duration) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.getAmplifier() == 0 && current.getDuration() <= duration / 2) {
            player.addEffect(new MobEffectInstance(effect, duration, 0, false, false, true));
        }
    }

    public static void maintainTemporaryModifier(AttributeInstance attribute, Identifier id, double amount) {
        if (attribute != null) {
            attribute.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static void removeTemporaryModifier(AttributeInstance attribute, Identifier id) {
        if (attribute != null) {
            attribute.removeModifier(id);
        }
    }

    public static void applyFoodCooldown(Player player, int ticks) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (item.components().has(DataComponents.FOOD)) {
                player.getCooldowns().addCooldown(new net.minecraft.world.item.ItemStack(item), ticks);
            }
        }
    }
}
