package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public final class NexusRecipeCollection {
    private final Map<ResourceLocation, RecipeHolder<?>> recipes = new LinkedHashMap<>();
    private final HolderLookup.Provider registries;
    private boolean changed;

    public NexusRecipeCollection(Collection<RecipeHolder<?>> recipes, HolderLookup.Provider registries) {
        for (RecipeHolder<?> recipe : recipes) {
            this.recipes.put(recipe.id(), recipe);
        }
        this.registries = registries;
    }

    public Collection<RecipeHolder<?>> all() {
        return java.util.List.copyOf(recipes.values());
    }

    public RecipeHolder<?> get(ResourceLocation id) {
        return recipes.get(id);
    }

    public HolderLookup.Provider registries() {
        return registries;
    }

    public boolean changed() {
        return changed;
    }

    public void replace(ResourceLocation id, Recipe<?> recipe) {
        RecipeHolder<?> current = recipes.get(id);
        if (current != null && current.value() != recipe) {
            recipes.put(id, new RecipeHolder<>(id, recipe));
            changed = true;
        }
    }
}
