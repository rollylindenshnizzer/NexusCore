package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public final class NexusStackRecipeInput extends SimpleContainer {
    public NexusStackRecipeInput(List<ItemStack> stacks) {
        super(stacks.stream().map(ItemStack::copy).toArray(ItemStack[]::new));
    }

    public List<ItemStack> stacks() {
        return java.util.stream.IntStream.range(0, getContainerSize()).mapToObj(this::getItem).toList();
    }

    public int size() {
        return getContainerSize();
    }
}
