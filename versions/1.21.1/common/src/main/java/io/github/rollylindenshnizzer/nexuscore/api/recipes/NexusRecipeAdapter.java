package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;
import java.util.function.UnaryOperator;

public interface NexusRecipeAdapter<T extends Recipe<?>> {
    T rewrite(T recipe, HolderLookup.Provider registries, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs);

    default List<Ingredient> inputs(T recipe) {
        return List.copyOf(recipe.getIngredients());
    }

    default List<ItemStack> outputs(T recipe, HolderLookup.Provider registries) {
        ItemStack result = recipe.getResultItem(registries);
        return result.isEmpty() ? List.of() : List.of(result);
    }
}
