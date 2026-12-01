package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Optional;
import java.util.function.UnaryOperator;

public final class NexusRecipeReplacement {
    private NexusRecipeReplacement() {
    }

    public static boolean rewrite(NexusRecipeCollection collection, ResourceLocation id, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs) {
        Recipe<?> holder = collection.get(id);
        if (holder == null) {
            return false;
        }
        Recipe<?> updated = NexusRecipeAdapters.rewrite(holder, collection.registries(), inputs, outputs);
        if (updated == holder) {
            return false;
        }
        collection.replace(id, updated);
        return true;
    }

    public static Optional<Item> exactItem(Ingredient ingredient) {
        ItemStack[] items = ingredient.getItems();
        if (items.length != 1) {
            return Optional.empty();
        }
        ItemStack stack = items[0];
        if (stack.isEmpty() || stack.getCount() != 1 || stack.hasTag()) {
            return Optional.empty();
        }
        return Optional.of(stack.getItem());
    }

    public static boolean input(NexusRecipeCollection collection, ResourceLocation id, Item expected, TagKey<Item> tag) {
        if (!expected.getDefaultInstance().is(tag)) {
            return false;
        }
        return rewrite(collection, id, ingredient -> {
            if (exactItem(ingredient).filter(item -> item == expected).isPresent()) {
                return Ingredient.of(tag);
            }
            return ingredient;
        }, UnaryOperator.identity());
    }

    public static boolean output(NexusRecipeCollection collection, ResourceLocation id, Item expected, Item replacement) {
        return rewrite(collection, id, UnaryOperator.identity(), stack -> {
            if (!stack.isEmpty() && stack.is(expected) && !stack.hasTag() && expected != replacement) {
                return new ItemStack(replacement, stack.getCount());
            }
            return stack;
        });
    }
}
