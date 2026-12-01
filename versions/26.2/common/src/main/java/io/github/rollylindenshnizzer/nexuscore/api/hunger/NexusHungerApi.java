package io.github.rollylindenshnizzer.nexuscore.api.hunger;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class NexusHungerApi {
    private static final Map<Identifier, NexusHungerPolicy> REGISTERED = new LinkedHashMap<>();
    private static volatile List<NexusHungerPolicy> policies = List.of();

    private NexusHungerApi() {
    }

    public static synchronized void register(Identifier id, NexusHungerPolicy policy) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(policy, "policy");
        if (REGISTERED.putIfAbsent(id, policy) != null) {
            throw new IllegalArgumentException("Hunger policy already registered: " + id);
        }
        policies = List.copyOf(REGISTERED.values());
    }

    public static List<NexusHungerPolicy> policies() {
        return policies;
    }

    public static void addPlayerAttributes(AttributeSupplier.Builder builder) {
        for (NexusHungerPolicy policy : policies) {
            policy.addPlayerAttributes(builder);
        }
    }

    public static boolean ignoreStarvationDamage(Player player, DamageSource damageSource) {
        for (NexusHungerPolicy policy : policies) {
            if (policy.ignoreStarvationDamage(player, damageSource)) {
                return true;
            }
        }
        return false;
    }

    public static boolean allowEatingAtFullHunger(Player player) {
        for (NexusHungerPolicy policy : policies) {
            if (policy.allowEatingAtFullHunger(player)) {
                return true;
            }
        }
        return false;
    }

    public static void beforePlayerEats(Player player, Level level, ItemStack stack, FoodProperties properties) {
        for (NexusHungerPolicy policy : policies) {
            policy.beforePlayerEats(player, level, stack, properties);
        }
    }

    public static void afterPlayerEats(Player player, Level level, ItemStack stack, FoodProperties properties) {
        for (NexusHungerPolicy policy : policies) {
            policy.afterPlayerEats(player, level, stack, properties);
        }
    }

    public static void afterLivingEntityEats(LivingEntity entity, Level level, ItemStack stack, FoodProperties properties) {
        for (NexusHungerPolicy policy : policies) {
            policy.afterLivingEntityEats(entity, level, stack, properties);
        }
    }

    public static void tickPlayer(Player player) {
        for (NexusHungerPolicy policy : policies) {
            policy.tickPlayer(player);
        }
    }

    public static void savePlayer(Player player, ValueOutput tag) {
        for (NexusHungerPolicy policy : policies) {
            policy.savePlayer(player, tag);
        }
    }

    public static void loadPlayer(Player player, ValueInput tag) {
        for (NexusHungerPolicy policy : policies) {
            policy.loadPlayer(player, tag);
        }
    }

    public static void serverStarting(MinecraftServer server) {
        for (NexusHungerPolicy policy : policies) {
            policy.serverStarting(server);
        }
    }

    public static int maximumHunger() {
        int maximum = Integer.MAX_VALUE;
        for (NexusHungerPolicy policy : policies) {
            maximum = Math.min(maximum, policy.maximumHunger());
        }
        return maximum;
    }

    public static boolean disableSaturationRegeneration() {
        for (NexusHungerPolicy policy : policies) {
            if (policy.disableSaturationRegeneration()) {
                return true;
            }
        }
        return false;
    }

    public static int passiveRegenerationHungerThreshold(int vanillaThreshold) {
        int threshold = vanillaThreshold;
        for (NexusHungerPolicy policy : policies) {
            threshold = policy.passiveRegenerationHungerThreshold(threshold);
        }
        return threshold;
    }

    public static int passiveRegenerationInterval(Player player, int foodLevel, int original) {
        int interval = original;
        for (NexusHungerPolicy policy : policies) {
            interval = policy.passiveRegenerationInterval(player, foodLevel, interval);
        }
        return Math.max(1, interval);
    }

    public static float sprintHungerThreshold(float original) {
        float threshold = original;
        for (NexusHungerPolicy policy : policies) {
            threshold = policy.sprintHungerThreshold(threshold);
        }
        return threshold;
    }

    public static boolean suppressShortEffectFade(MobEffectInstance effect, int foodLevel, int ticks) {
        for (NexusHungerPolicy policy : policies) {
            if (policy.suppressShortEffectFade(effect, foodLevel, ticks)) {
                return true;
            }
        }
        return false;
    }
}
