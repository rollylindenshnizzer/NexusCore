package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import io.github.rollylindenshnizzer.nexuscore.NexusCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.RecipeManager;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import io.github.rollylindenshnizzer.nexuscore.mixin.recipes.RecipeMapInvoker;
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
            var byType = ImmutableMultimap.<RecipeType<?>, RecipeHolder<?>>builder();
            var byKey = ImmutableMap.<ResourceKey<Recipe<?>>, RecipeHolder<?>>builder();
            for (RecipeHolder<?> holder : collection.all()) {
                byType.put(holder.value().getType(), holder);
                byKey.put(holder.id(), holder);
            }
            RecipeManagerLookupAccessor accessor = (RecipeManagerLookupAccessor) manager;
            accessor.nexuscore$setRecipes(RecipeMapInvoker.nexuscore$create(byType.build(), byKey.build()));
            accessor.nexuscore$setLearnableRecipes(collection.all().stream().filter(holder -> !holder.value().isSpecial()).toList());
        }
    }
}
