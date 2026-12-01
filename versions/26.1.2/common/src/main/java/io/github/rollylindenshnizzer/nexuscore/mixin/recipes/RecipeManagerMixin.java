package io.github.rollylindenshnizzer.nexuscore.mixin.recipes;

import io.github.rollylindenshnizzer.nexuscore.api.recipes.NexusRecipes;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Inject(method = "finalizeRecipeLoading", at = @At("HEAD"))
    private void nexuscore$transformRecipes(FeatureFlagSet enabledFlags, CallbackInfo ci) {
        RecipeManager manager = (RecipeManager) (Object) this;
        NexusRecipes.process(manager, ((RecipeManagerLookupAccessor) manager).nexuscore$registries());
    }
}
