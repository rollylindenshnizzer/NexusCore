package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.tags.TagKey;

import java.util.ArrayList;
import java.util.List;

public final class NexusRecipeDiscovery {
    private NexusRecipeDiscovery() {
    }

    public static List<NexusRecipeMatch> inputs(NexusRecipeCollection collection) {
        List<NexusRecipeMatch> matches = new ArrayList<>();
        for (RecipeHolder<?> holder : collection.all()) {
            List<Ingredient> ingredients = NexusRecipeAdapters.inputs(holder.value());
            for (int index = 0; index < ingredients.size(); index++) {
                matches.add(new NexusRecipeMatch(holder.id(), holder.value(), NexusRecipeMatch.Role.INPUT, index, ingredients.get(index), null));
            }
        }
        return List.copyOf(matches);
    }

    public static List<NexusRecipeMatch> outputs(NexusRecipeCollection collection) {
        List<NexusRecipeMatch> matches = new ArrayList<>();
        for (RecipeHolder<?> holder : collection.all()) {
            List<ItemStack> results = NexusRecipeAdapters.outputs(holder.value(), collection.registries());
            for (int index = 0; index < results.size(); index++) {
                matches.add(new NexusRecipeMatch(holder.id(), holder.value(), NexusRecipeMatch.Role.OUTPUT, index, null, results.get(index)));
            }
        }
        return List.copyOf(matches);
    }

    public static List<NexusRecipeMatch> withInput(NexusRecipeCollection collection, Item item) {
        ItemStack stack = item.getDefaultInstance();
        return inputs(collection).stream().filter(match -> match.ingredient().test(stack)).toList();
    }

    public static List<NexusRecipeMatch> withInputTag(NexusRecipeCollection collection, TagKey<Item> tag) {
        return inputs(collection).stream().filter(match -> {
            for (ItemStack stack : match.ingredient().getItems()) {
                if (stack.is(tag)) {
                    return true;
                }
            }
            return false;
        }).toList();
    }

    public static List<NexusRecipeMatch> withOutput(NexusRecipeCollection collection, Item item) {
        return outputs(collection).stream().filter(match -> match.stack().is(item)).toList();
    }
}
