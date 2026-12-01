package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public record NexusRecipeMatch(ResourceLocation recipeId, Recipe<?> recipe, Role role, int index, Ingredient ingredient,
                               ItemStack stack) {
    public enum Role {
        INPUT, OUTPUT
    }
}
