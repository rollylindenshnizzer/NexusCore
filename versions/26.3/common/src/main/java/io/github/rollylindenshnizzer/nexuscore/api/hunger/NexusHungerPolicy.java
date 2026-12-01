package io.github.rollylindenshnizzer.nexuscore.api.hunger;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface NexusHungerPolicy {
    default void addPlayerAttributes(AttributeSupplier.Builder builder) {
    }

    default boolean ignoreStarvationDamage(Player player, DamageSource source) {
        return false;
    }

    default boolean allowEatingAtFullHunger(Player player) {
        return false;
    }

    default void beforePlayerEats(Player player, Level level, ItemStack stack, FoodProperties properties) {
    }

    default void afterPlayerEats(Player player, Level level, ItemStack stack, FoodProperties properties) {
    }

    default void afterLivingEntityEats(LivingEntity entity, Level level, ItemStack stack, FoodProperties properties) {
    }

    default void tickPlayer(Player player) {
    }

    default void savePlayer(Player player, ValueOutput tag) {
    }

    default void loadPlayer(Player player, ValueInput tag) {
    }

    default void serverStarting(MinecraftServer server) {
    }

    default int maximumHunger() {
        return Integer.MAX_VALUE;
    }

    default boolean disableSaturationRegeneration() {
        return false;
    }

    default int passiveRegenerationHungerThreshold(int vanillaThreshold) {
        return vanillaThreshold;
    }

    default int passiveRegenerationInterval(Player player, int foodLevel, int vanillaInterval) {
        return vanillaInterval;
    }

    default float sprintHungerThreshold(float vanillaThreshold) {
        return vanillaThreshold;
    }

    default boolean suppressShortEffectFade(MobEffectInstance effect, int foodLevel, int thresholdTicks) {
        return false;
    }
}
