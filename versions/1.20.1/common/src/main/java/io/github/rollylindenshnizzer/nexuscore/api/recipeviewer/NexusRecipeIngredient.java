package io.github.rollylindenshnizzer.nexuscore.api.recipeviewer;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.List;

public record NexusRecipeIngredient(List<ItemStack> stacks) {
    public NexusRecipeIngredient {
        stacks = stacks.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
    }

    public static NexusRecipeIngredient of(ItemStack stack) {
        return new NexusRecipeIngredient(List.of(stack));
    }

    public static NexusRecipeIngredient of(ItemLike item) {
        return of(item.asItem().getDefaultInstance());
    }

    public static NexusRecipeIngredient of(Ingredient ingredient) {
        return new NexusRecipeIngredient(Arrays.asList(ingredient.getItems()));
    }

    public NexusRecipeIngredient withCount(int count) {
        return new NexusRecipeIngredient(stacks.stream().map(stack -> {
            ItemStack copy = stack.copy();
            copy.setCount(count);
            return copy;
        }).toList());
    }
}
