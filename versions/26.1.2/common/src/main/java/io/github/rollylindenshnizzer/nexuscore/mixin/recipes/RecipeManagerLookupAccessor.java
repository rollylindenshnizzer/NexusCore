package io.github.rollylindenshnizzer.nexuscore.mixin.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeManager.class)
public interface RecipeManagerLookupAccessor {
    @Accessor("registries")
    HolderLookup.Provider nexuscore$registries();

    @Accessor("recipes")
    void nexuscore$setRecipes(RecipeMap recipes);
}
