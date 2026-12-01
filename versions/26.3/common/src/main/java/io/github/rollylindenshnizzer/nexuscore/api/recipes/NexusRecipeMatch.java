package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public record NexusRecipeMatch(Identifier recipeId, Recipe<?> recipe, Role role, int index, Ingredient ingredient,
                               ItemStack stack) {
    public enum Role {
        INPUT, OUTPUT
    }
}
