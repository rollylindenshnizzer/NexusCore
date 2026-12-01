package io.github.rollylindenshnizzer.nexuscore.mixin.recipes;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Collection;

@Mixin(RecipeManager.class)
public interface RecipeManagerLookupAccessor {
    @Mutable
    @Accessor("recipes")
    void nexuscore$setRecipes(RecipeMap recipes);

    @Mutable
    @Accessor("learnableRecipes")
    void nexuscore$setLearnableRecipes(Collection<RecipeHolder<?>> recipes);
}
