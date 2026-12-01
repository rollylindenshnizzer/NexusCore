package io.github.rollylindenshnizzer.nexuscore.mixin.recipes;

import io.github.rollylindenshnizzer.nexuscore.api.recipes.NexusRecipes;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReloadableServerResources.class)
public abstract class RecipeManagerMixin {
    @Shadow
    @Final
    private RecipeManager recipes;

    @Inject(method = "updateRegistryTags", at = @At("TAIL"))
    private void nexuscore$transformRecipes(RegistryAccess registries, CallbackInfo ci) {
        NexusRecipes.process(recipes, registries);
    }
}
