package io.github.rollylindenshnizzer.nexuscore.api.recipeviewer;

import dev.architectury.platform.Platform;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class NexusRecipeViewers {
    private static final Map<ResourceLocation, NexusRecipeCategory> CATEGORIES = new LinkedHashMap<>();
    private static final List<NexusRecipeDisplay> RECIPES = new ArrayList<>();
    private static final Map<ResourceLocation, Supplier<List<NexusRecipeDisplay>>> PROVIDERS = new LinkedHashMap<>();

    private NexusRecipeViewers() {
    }

    public static synchronized void registerCategory(NexusRecipeCategory category) {
        NexusRecipeCategory previous = CATEGORIES.putIfAbsent(category.id(), category);
        if (previous != null) {
            throw new IllegalStateException("Recipe viewer category already registered: " + category.id());
        }
    }

    public static synchronized void registerRecipe(NexusRecipeDisplay recipe) {
        if (!CATEGORIES.containsKey(recipe.categoryId())) {
            throw new IllegalStateException("Recipe viewer category is not registered: " + recipe.categoryId());
        }
        if (RECIPES.stream().anyMatch(existing -> existing.id().equals(recipe.id()))) {
            throw new IllegalStateException("Recipe viewer recipe already registered: " + recipe.id());
        }
        RECIPES.add(recipe);
    }

    public static synchronized void registerProvider(ResourceLocation categoryId, Supplier<List<NexusRecipeDisplay>> provider) {
        if (!CATEGORIES.containsKey(categoryId)) {
            throw new IllegalStateException("Recipe viewer category is not registered: " + categoryId);
        }
        if (PROVIDERS.putIfAbsent(categoryId, provider) != null) {
            throw new IllegalStateException("Recipe provider already registered: " + categoryId);
        }
    }

    public static synchronized Collection<NexusRecipeCategory> categories() {
        return List.copyOf(CATEGORIES.values());
    }

    public static synchronized List<NexusRecipeCategory> categories(NexusRecipeViewer viewer) {
        return CATEGORIES.values().stream().filter(category -> category.supports(viewer)).toList();
    }

    public static synchronized List<NexusRecipeDisplay> recipes(ResourceLocation categoryId) {
        List<NexusRecipeDisplay> recipes = new ArrayList<>(RECIPES.stream().filter(recipe -> recipe.categoryId().equals(categoryId)).toList());
        Supplier<List<NexusRecipeDisplay>> provider = PROVIDERS.get(categoryId);
        if (provider != null) {
            for (NexusRecipeDisplay recipe : provider.get()) {
                if (recipe.categoryId().equals(categoryId) && recipes.stream().noneMatch(existing -> existing.id().equals(recipe.id()))) {
                    recipes.add(recipe);
                }
            }
        }
        return List.copyOf(recipes);
    }

    public static synchronized NexusRecipeCategory category(ResourceLocation id) {
        return CATEGORIES.get(id);
    }

    public static boolean isInstalled(NexusRecipeViewer viewer) {
        return Platform.isModLoaded(switch (viewer) {
            case JEI -> "jei";
            case EMI -> "emi";
            case REI -> "roughlyenoughitems";
        });
    }
}
