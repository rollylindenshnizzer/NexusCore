package io.github.rollylindenshnizzer.nexuscore.internal.recipeviewer.jei;

import io.github.rollylindenshnizzer.nexuscore.NexusCore;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeCategory;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeDisplay;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeViewer;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeViewers;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

@JeiPlugin
public final class NexusJeiPlugin implements IModPlugin {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(NexusCore.MOD_ID, "recipe_viewers");
    private static final Map<ResourceLocation, RecipeType<NexusRecipeDisplay>> TYPES = new LinkedHashMap<>();

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        TYPES.clear();
        for (NexusRecipeCategory category : NexusRecipeViewers.categories(NexusRecipeViewer.JEI)) {
            RecipeType<NexusRecipeDisplay> type = RecipeType.create(category.id().getNamespace(), category.id().getPath(), NexusRecipeDisplay.class);
            TYPES.put(category.id(), type);
            registration.addRecipeCategories(new NexusJeiRecipeCategory(category, type, registration.getJeiHelpers().getGuiHelper()));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (Map.Entry<ResourceLocation, RecipeType<NexusRecipeDisplay>> entry : TYPES.entrySet()) {
            registration.addRecipes(entry.getValue(), NexusRecipeViewers.recipes(entry.getKey()));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (NexusRecipeCategory category : NexusRecipeViewers.categories(NexusRecipeViewer.JEI)) {
            RecipeType<NexusRecipeDisplay> type = TYPES.get(category.id());
            if (type != null && !category.catalysts().isEmpty()) {
                registration.addRecipeCatalysts(type, category.catalysts().toArray(net.minecraft.world.item.ItemStack[]::new));
            }
        }
    }
}
