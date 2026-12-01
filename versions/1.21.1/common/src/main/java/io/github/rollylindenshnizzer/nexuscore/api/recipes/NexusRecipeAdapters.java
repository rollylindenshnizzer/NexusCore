package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import io.github.rollylindenshnizzer.nexuscore.mixin.recipes.SmithingTransformAccessor;
import io.github.rollylindenshnizzer.nexuscore.mixin.recipes.SmithingTrimAccessor;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

public final class NexusRecipeAdapters {
    private static final Map<Class<?>, NexusRecipeAdapter<?>> ADAPTERS = new LinkedHashMap<>();

    static {
        register(ShapedRecipe.class, (recipe, registries, inputs, outputs) -> {
            NonNullList<Ingredient> updated = update(recipe.getIngredients(), inputs);
            ItemStack result = outputs.apply(recipe.getResultItem(registries));
            if (same(recipe.getIngredients(), updated) && result == recipe.getResultItem(registries)) {
                return recipe;
            }
            Map<Character, Ingredient> key = new HashMap<>();
            List<String> rows = new ArrayList<>();
            int symbol = 0;
            for (int y = 0; y < recipe.getHeight(); y++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < recipe.getWidth(); x++) {
                    Ingredient ingredient = updated.get(y * recipe.getWidth() + x);
                    if (ingredient.isEmpty()) {
                        row.append(' ');
                    } else {
                        char letter = (char) ('A' + symbol++);
                        row.append(letter);
                        key.put(letter, ingredient);
                    }
                }
                rows.add(row.toString());
            }
            ShapedRecipePattern pattern = new ShapedRecipePattern(recipe.getWidth(), recipe.getHeight(), updated, Optional.of(new ShapedRecipePattern.Data(key, rows)));
            return new ShapedRecipe(recipe.getGroup(), recipe.category(), pattern, result, recipe.showNotification());
        });
        register(ShapelessRecipe.class, (recipe, registries, inputs, outputs) -> {
            NonNullList<Ingredient> updated = update(recipe.getIngredients(), inputs);
            ItemStack original = recipe.getResultItem(registries);
            ItemStack result = outputs.apply(original);
            return same(recipe.getIngredients(), updated) && result == original ? recipe : new ShapelessRecipe(recipe.getGroup(), recipe.category(), result, updated);
        });
        register(SmeltingRecipe.class, (recipe, registries, inputs, outputs) -> cooking(recipe, registries, inputs, outputs, (ingredient, result) -> new SmeltingRecipe(recipe.getGroup(), recipe.category(), ingredient, result, recipe.getExperience(), recipe.getCookingTime())));
        register(BlastingRecipe.class, (recipe, registries, inputs, outputs) -> cooking(recipe, registries, inputs, outputs, (ingredient, result) -> new BlastingRecipe(recipe.getGroup(), recipe.category(), ingredient, result, recipe.getExperience(), recipe.getCookingTime())));
        register(SmokingRecipe.class, (recipe, registries, inputs, outputs) -> cooking(recipe, registries, inputs, outputs, (ingredient, result) -> new SmokingRecipe(recipe.getGroup(), recipe.category(), ingredient, result, recipe.getExperience(), recipe.getCookingTime())));
        register(CampfireCookingRecipe.class, (recipe, registries, inputs, outputs) -> cooking(recipe, registries, inputs, outputs, (ingredient, result) -> new CampfireCookingRecipe(recipe.getGroup(), recipe.category(), ingredient, result, recipe.getExperience(), recipe.getCookingTime())));
        register(StonecutterRecipe.class, (recipe, registries, inputs, outputs) -> {
            Ingredient original = recipe.getIngredients().getFirst();
            Ingredient ingredient = inputs.apply(original);
            ItemStack previous = recipe.getResultItem(registries);
            ItemStack result = outputs.apply(previous);
            return ingredient == original && result == previous ? recipe : new StonecutterRecipe(recipe.getGroup(), ingredient, result);
        });
        register(SmithingTransformRecipe.class, new NexusRecipeAdapter<>() {
            @Override
            public SmithingTransformRecipe rewrite(SmithingTransformRecipe recipe, HolderLookup.Provider registries, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs) {
                SmithingTransformAccessor access = (SmithingTransformAccessor) recipe;
                Ingredient template = inputs.apply(access.nexuscore$template());
                Ingredient base = inputs.apply(access.nexuscore$base());
                Ingredient addition = inputs.apply(access.nexuscore$addition());
                ItemStack previous = recipe.getResultItem(registries);
                ItemStack result = outputs.apply(previous);
                if (template == access.nexuscore$template() && base == access.nexuscore$base() && addition == access.nexuscore$addition() && result == previous) {
                    return recipe;
                }
                return new SmithingTransformRecipe(template, base, addition, result);
            }

            @Override
            public List<Ingredient> inputs(SmithingTransformRecipe recipe) {
                SmithingTransformAccessor access = (SmithingTransformAccessor) recipe;
                return List.of(access.nexuscore$template(), access.nexuscore$base(), access.nexuscore$addition());
            }
        });
        register(SmithingTrimRecipe.class, new NexusRecipeAdapter<>() {
            @Override
            public SmithingTrimRecipe rewrite(SmithingTrimRecipe recipe, HolderLookup.Provider registries, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs) {
                SmithingTrimAccessor access = (SmithingTrimAccessor) recipe;
                Ingredient template = inputs.apply(access.nexuscore$template());
                Ingredient base = inputs.apply(access.nexuscore$base());
                Ingredient addition = inputs.apply(access.nexuscore$addition());
                if (template == access.nexuscore$template() && base == access.nexuscore$base() && addition == access.nexuscore$addition()) {
                    return recipe;
                }
                return new SmithingTrimRecipe(template, base, addition);
            }

            @Override
            public List<Ingredient> inputs(SmithingTrimRecipe recipe) {
                SmithingTrimAccessor access = (SmithingTrimAccessor) recipe;
                return List.of(access.nexuscore$template(), access.nexuscore$base(), access.nexuscore$addition());
            }
        });
    }

    private NexusRecipeAdapters() {
    }

    public static <T extends Recipe<?>> void register(Class<T> type, NexusRecipeAdapter<T> adapter) {
        ADAPTERS.put(type, adapter);
    }

    public static List<Ingredient> inputs(Recipe<?> recipe) {
        NexusRecipeAdapter<?> adapter = ADAPTERS.get(recipe.getClass());
        return adapter == null ? List.copyOf(recipe.getIngredients()) : adapterInputs(adapter, recipe);
    }

    public static List<ItemStack> outputs(Recipe<?> recipe, HolderLookup.Provider registries) {
        NexusRecipeAdapter<?> adapter = ADAPTERS.get(recipe.getClass());
        if (adapter == null) {
            ItemStack output = recipe.getResultItem(registries);
            return output.isEmpty() ? List.of() : List.of(output);
        }
        return adapterOutputs(adapter, recipe, registries);
    }

    public static Recipe<?> rewrite(Recipe<?> recipe, HolderLookup.Provider registries, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs) {
        NexusRecipeAdapter<?> adapter = ADAPTERS.get(recipe.getClass());
        return adapter == null ? recipe : adapterRewrite(adapter, recipe, registries, inputs, outputs);
    }

    private static <T extends Recipe<?>> List<Ingredient> adapterInputs(NexusRecipeAdapter<T> adapter, Recipe<?> recipe) {
        return adapter.inputs(cast(recipe));
    }

    private static <T extends Recipe<?>> List<ItemStack> adapterOutputs(NexusRecipeAdapter<T> adapter, Recipe<?> recipe, HolderLookup.Provider registries) {
        return adapter.outputs(cast(recipe), registries);
    }

    private static <T extends Recipe<?>> Recipe<?> adapterRewrite(NexusRecipeAdapter<T> adapter, Recipe<?> recipe, HolderLookup.Provider registries, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs) {
        return adapter.rewrite(cast(recipe), registries, inputs, outputs);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Recipe<?>> T cast(Recipe<?> recipe) {
        return (T) recipe;
    }

    private static NonNullList<Ingredient> update(List<Ingredient> original, UnaryOperator<Ingredient> inputs) {
        NonNullList<Ingredient> updated = NonNullList.create();
        for (Ingredient ingredient : original) {
            updated.add(inputs.apply(ingredient));
        }
        return updated;
    }

    private static boolean same(List<Ingredient> original, List<Ingredient> updated) {
        if (original.size() != updated.size()) {
            return false;
        }
        for (int index = 0; index < original.size(); index++) {
            if (original.get(index) != updated.get(index)) {
                return false;
            }
        }
        return true;
    }

    private static <T extends net.minecraft.world.item.crafting.AbstractCookingRecipe> T cooking(T recipe, HolderLookup.Provider registries, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs, BiFunction<Ingredient, ItemStack, T> factory) {
        Ingredient original = recipe.getIngredients().getFirst();
        Ingredient ingredient = inputs.apply(original);
        ItemStack previous = recipe.getResultItem(registries);
        ItemStack result = outputs.apply(previous);
        return ingredient == original && result == previous ? recipe : factory.apply(ingredient, result);
    }
}
