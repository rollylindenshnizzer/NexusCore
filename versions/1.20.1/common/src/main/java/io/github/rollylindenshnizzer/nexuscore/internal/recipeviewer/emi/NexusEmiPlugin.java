package io.github.rollylindenshnizzer.nexuscore.internal.recipeviewer.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeCategory;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeViewer;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeViewers;

import java.util.LinkedHashMap;
import java.util.Map;

@EmiEntrypoint
public final class NexusEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        Map<net.minecraft.resources.ResourceLocation, EmiRecipeCategory> categories = new LinkedHashMap<>();
        for (NexusRecipeCategory category : NexusRecipeViewers.categories(NexusRecipeViewer.EMI)) {
            EmiRecipeCategory emiCategory = new NexusEmiRecipeCategory(category);
            categories.put(category.id(), emiCategory);
            registry.addCategory(emiCategory);
            for (var catalyst : category.catalysts()) {
                registry.addWorkstation(emiCategory, EmiStack.of(catalyst));
            }
        }
        for (Map.Entry<net.minecraft.resources.ResourceLocation, EmiRecipeCategory> entry : categories.entrySet()) {
            for (var recipe : NexusRecipeViewers.recipes(entry.getKey())) {
                registry.addRecipe(new NexusEmiRecipe(entry.getValue(), recipe, NexusRecipeViewers.category(entry.getKey())));
            }
        }
    }
}
