package io.github.rollylindenshnizzer.nexuscore.mixin.recipes;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SmithingTransformRecipe.class)
public interface SmithingTransformAccessor {
    @Accessor("template")
    Ingredient nexuscore$template();

    @Accessor("base")
    Ingredient nexuscore$base();

    @Accessor("addition")
    Ingredient nexuscore$addition();
}
