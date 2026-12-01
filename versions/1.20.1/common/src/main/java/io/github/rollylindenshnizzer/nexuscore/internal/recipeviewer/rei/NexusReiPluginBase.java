package io.github.rollylindenshnizzer.nexuscore.internal.recipeviewer.rei;

import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeCategory;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeViewer;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeViewers;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryIngredients;

public class NexusReiPluginBase implements REIClientPlugin {
    @Override
    public void registerCategories(CategoryRegistry registry) {
        for (NexusRecipeCategory category : NexusRecipeViewers.categories(NexusRecipeViewer.REI)) {
            NexusReiCategory reiCategory = new NexusReiCategory(category);
            registry.add(reiCategory);
            CategoryIdentifier<NexusReiDisplay> id = CategoryIdentifier.of(category.id());
            for (var catalyst : category.catalysts()) {
                registry.addWorkstations(id, EntryIngredients.of(catalyst));
            }
        }
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        for (NexusRecipeCategory category : NexusRecipeViewers.categories(NexusRecipeViewer.REI)) {
            for (var recipe : NexusRecipeViewers.recipes(category.id())) {
                registry.add(new NexusReiDisplay(recipe));
            }
        }
    }
}
