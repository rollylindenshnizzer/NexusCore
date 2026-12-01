package io.github.rollylindenshnizzer.nexuscore.api.hunger;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public final class NexusHungerValues {
    private static final Map<ResourceLocation, Values> VALUES = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, BiFunction<Item, FoodProperties, FoodProperties>> FOOD_TRANSFORMS = new LinkedHashMap<>();

    private NexusHungerValues() {
    }

    public static void set(ResourceLocation foodId, int nutrition, float saturation) {
        validateNutrition(nutrition);
        validateSaturation(saturation);
        VALUES.put(Objects.requireNonNull(foodId, "foodId"), new Values(nutrition, saturation));
    }

    public static void setNutrition(ResourceLocation foodId, int nutrition) {
        validateNutrition(nutrition);
        ResourceLocation id = Objects.requireNonNull(foodId, "foodId");
        VALUES.compute(id, (ignored, current) -> new Values(nutrition, current == null ? null : current.saturation()));
    }

    public static void setSaturation(ResourceLocation foodId, float saturation) {
        validateSaturation(saturation);
        ResourceLocation id = Objects.requireNonNull(foodId, "foodId");
        VALUES.compute(id, (ignored, current) -> new Values(current == null ? null : current.nutrition(), saturation));
    }

    public static void clear(ResourceLocation foodId) {
        VALUES.remove(Objects.requireNonNull(foodId, "foodId"));
    }

    public static synchronized void registerTransform(ResourceLocation owner, BiFunction<Item, FoodProperties, FoodProperties> transform) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(transform, "transform");
        if (FOOD_TRANSFORMS.putIfAbsent(owner, transform) != null) {
            throw new IllegalArgumentException("Food transform already registered: " + owner);
        }
    }

    public static FoodProperties apply(Item item, FoodProperties original) {
        FoodProperties result = apply(BuiltInRegistries.ITEM.getKey(item), original);
        if (result == null) {
            return null;
        }
        synchronized (NexusHungerValues.class) {
            for (BiFunction<Item, FoodProperties, FoodProperties> transform : FOOD_TRANSFORMS.values()) {
                result = Objects.requireNonNull(transform.apply(item, result), "Food transform returned null");
            }
        }
        return result;
    }

    public static FoodProperties apply(ResourceLocation foodId, FoodProperties original) {
        if (original == null) {
            return null;
        }
        Values values = VALUES.get(foodId);
        if (values == null) {
            return original;
        }
        int nutrition = values.nutrition() == null ? original.getNutrition() : values.nutrition();
        float originalSaturation = original.getNutrition() * original.getSaturationModifier() * 2.0F;
        float saturation = values.saturation() == null ? originalSaturation : values.saturation();
        if (nutrition == original.getNutrition() && Float.compare(saturation, originalSaturation) == 0) {
            return original;
        }
        FoodProperties.Builder builder = new FoodProperties.Builder().nutrition(nutrition).saturationMod(nutrition == 0 ? 0.0F : saturation / (2.0F * nutrition));
        if (original.isMeat()) builder.meat();
        if (original.canAlwaysEat()) builder.alwaysEat();
        if (original.isFastFood()) builder.fast();
        original.getEffects().forEach(effect -> builder.effect(effect.getFirst(), effect.getSecond()));
        return builder.build();
    }

    private static void validateNutrition(int nutrition) {
        if (nutrition < 0) {
            throw new IllegalArgumentException("nutrition must be at least 0");
        }
    }

    private static void validateSaturation(float saturation) {
        if (!Float.isFinite(saturation) || saturation < 0.0F) {
            throw new IllegalArgumentException("saturation must be a finite value of at least 0");
        }
    }

    private record Values(Integer nutrition, Float saturation) {
    }
}
