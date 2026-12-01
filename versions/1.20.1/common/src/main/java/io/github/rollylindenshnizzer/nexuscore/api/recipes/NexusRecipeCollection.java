package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public final class NexusRecipeCollection {
    private final Map<ResourceLocation, Recipe<?>> recipes = new LinkedHashMap<>();
    private final RegistryAccess registries;
    private boolean changed;

    public NexusRecipeCollection(Collection<Recipe<?>> recipes, RegistryAccess registries) {
        for (Recipe<?> recipe : recipes) {
            this.recipes.put(recipe.getId(), recipe);
        }
        this.registries = registries;
    }

    public Collection<Recipe<?>> all() {
        return java.util.List.copyOf(recipes.values());
    }

    public Recipe<?> get(ResourceLocation id) {
        return recipes.get(id);
    }

    public RegistryAccess registries() {
        return registries;
    }

    public boolean changed() {
        return changed;
    }

    public void replace(ResourceLocation id, Recipe<?> recipe) {
        if (!id.equals(recipe.getId())) {
            throw new IllegalArgumentException("Replacement recipe ID must match the original");
        }
        Recipe<?> current = recipes.get(id);
        if (current != null && current != recipe) {
            recipes.put(id, recipe);
            changed = true;
        }
    }
}
