package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.resources.Identifier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Optional;
import java.util.function.UnaryOperator;

public final class NexusRecipeReplacement {
    private NexusRecipeReplacement() {
    }

    public static boolean rewrite(NexusRecipeCollection collection, Identifier id, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs) {
        RecipeHolder<?> holder = collection.get(id);
        if (holder == null) {
            return false;
        }
        Recipe<?> updated = NexusRecipeAdapters.rewrite(holder.value(), collection.registries(), inputs, outputs);
        if (updated == holder.value()) {
            return false;
        }
        collection.replace(id, updated);
        return true;
    }

    public static Optional<Item> exactItem(Ingredient ingredient) {
        var items = ingredient.items().map(Holder::value).toList();
        if (items.size() != 1 || !ingredient.equals(Ingredient.of(items.getFirst()))) {
            return Optional.empty();
        }
        return Optional.of(items.getFirst());
    }

    public static boolean input(NexusRecipeCollection collection, Identifier id, Item expected, TagKey<Item> tag) {
        if (!expected.getDefaultInstance().is(tag)) {
            return false;
        }
        return rewrite(collection, id, ingredient -> {
            if (exactItem(ingredient).filter(item -> item == expected).isPresent()) {
                return Ingredient.of(collection.registries().lookupOrThrow(Registries.ITEM).getOrThrow(tag));
            }
            return ingredient;
        }, UnaryOperator.identity());
    }

    public static boolean output(NexusRecipeCollection collection, Identifier id, Item expected, Item replacement) {
        return rewrite(collection, id, UnaryOperator.identity(), stack -> {
            if (!stack.isEmpty() && stack.is(expected) && stack.getComponentsPatch().isEmpty() && expected != replacement) {
                return stack.transmuteCopy(replacement);
            }
            return stack;
        });
    }
}
