package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

public record NexusStackRecipeInput(List<ItemStack> stacks) implements RecipeInput {
    public NexusStackRecipeInput {
        stacks = List.copyOf(stacks);
    }

    @Override
    public ItemStack getItem(int index) {
        return stacks.get(index);
    }

    @Override
    public int size() {
        return stacks.size();
    }
}
