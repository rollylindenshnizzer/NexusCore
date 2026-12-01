package io.github.rollylindenshnizzer.nexuscore.mixin.recipes;

import io.github.rollylindenshnizzer.nexuscore.api.recipes.NexusRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void nexuscore$transformRecipes(HolderLookup.Provider registries, CallbackInfo ci) {
        NexusRecipes.process((RecipeManager) (Object) this, registries);
    }
}
