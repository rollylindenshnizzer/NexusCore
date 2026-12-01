package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import io.github.rollylindenshnizzer.nexuscore.NexusCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import io.github.rollylindenshnizzer.nexuscore.mixin.recipes.RecipeManagerLookupAccessor;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class NexusRecipes {
    private static final List<Consumer<NexusRecipeCollection>> RELOAD_HANDLERS = new CopyOnWriteArrayList<>();

    private NexusRecipes() {
    }

    public static void onReload(Consumer<NexusRecipeCollection> handler) {
        RELOAD_HANDLERS.add(handler);
    }

    public static void process(RecipeManager manager, HolderLookup.Provider registries) {
        NexusRecipeCollection collection = new NexusRecipeCollection(manager.getRecipes(), registries);
        for (Consumer<NexusRecipeCollection> handler : RELOAD_HANDLERS) {
            try {
                handler.accept(collection);
            } catch (Exception exception) {
                NexusCore.LOGGER.error("Recipe transformation handler failed", exception);
            }
        }
        if (collection.changed()) {
            ((RecipeManagerLookupAccessor) manager).nexuscore$setRecipes(RecipeMap.create(collection.all()));
        }
    }
}
