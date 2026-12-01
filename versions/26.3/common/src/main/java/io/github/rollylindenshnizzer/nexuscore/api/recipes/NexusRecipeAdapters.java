package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

public final class NexusRecipeAdapters {
    private static final Map<Class<?>, NexusRecipeAdapter<?>> ADAPTERS = new LinkedHashMap<>();

    static {
        registerVanilla(ShapedRecipe.class);
        registerVanilla(ShapelessRecipe.class);
        registerVanilla(SmeltingRecipe.class);
        registerVanilla(BlastingRecipe.class);
        registerVanilla(SmokingRecipe.class);
        registerVanilla(CampfireCookingRecipe.class);
        registerVanilla(StonecutterRecipe.class);
        registerVanilla(SmithingTransformRecipe.class);
        registerVanilla(SmithingTrimRecipe.class);
    }

    private NexusRecipeAdapters() {
    }

    private static <T extends Recipe<?>> void registerVanilla(Class<T> type) {
        register(type, (recipe, registries, inputs, outputs) -> {
            Recipe<?> result = rewriteVanilla(recipe, registries, inputs, outputs);
            if (result.getClass() != type) {
                throw new IllegalStateException("Recipe serializer changed recipe type");
            }
            return sameType(result);
        });
    }

    public static <T extends Recipe<?>> void register(Class<T> type, NexusRecipeAdapter<T> adapter) {
        ADAPTERS.put(type, adapter);
    }

    public static List<Ingredient> inputs(Recipe<?> recipe) {
        NexusRecipeAdapter<?> adapter = ADAPTERS.get(recipe.getClass());
        return adapter == null ? List.copyOf(recipe.placementInfo().ingredients()) : adapterInputs(adapter, recipe);
    }

    public static List<ItemStack> outputs(Recipe<?> recipe, HolderLookup.Provider registries) {
        NexusRecipeAdapter<?> adapter = ADAPTERS.get(recipe.getClass());
        return adapter == null ? displayOutputs(recipe, registries) : adapterOutputs(adapter, recipe, registries);
    }

    public static Recipe<?> rewrite(Recipe<?> recipe, HolderLookup.Provider registries, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs) {
        NexusRecipeAdapter<?> adapter = ADAPTERS.get(recipe.getClass());
        return adapter == null ? recipe : adapterRewrite(adapter, recipe, registries, inputs, outputs);
    }

    static List<ItemStack> displayOutputs(Recipe<?> recipe, HolderLookup.Provider registries) {
        DynamicOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        var encoded = Recipe.DIRECT_CODEC.encodeStart(ops, recipe).result();
        if (encoded.isPresent() && encoded.get().isJsonObject()) {
            JsonElement result = encoded.get().getAsJsonObject().get("result");
            if (result != null) {
                var template = ItemStackTemplate.CODEC.parse(ops, result).result();
                if (template.isPresent()) return List.of(template.get().create());
            }
        }
        List<ItemStack> results = new ArrayList<>();
        for (var display : recipe.display()) {
            SlotDisplay result = display.result();
            ItemStack stack = switch (result) {
                case SlotDisplay.ItemStackSlotDisplay itemStack -> itemStack.stack().create();
                case SlotDisplay.ItemSlotDisplay item -> new ItemStack(item.item().value());
                default -> ItemStack.EMPTY;
            };
            if (!stack.isEmpty() && results.stream().noneMatch(existing -> ItemStack.matches(existing, stack))) {
                results.add(stack);
            }
        }
        return List.copyOf(results);
    }

    private static Recipe<?> rewriteVanilla(Recipe<?> recipe, HolderLookup.Provider registries, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs) {
        DynamicOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        JsonObject original = Recipe.DIRECT_CODEC.encodeStart(ops, recipe).getOrThrow().getAsJsonObject();
        JsonObject rewritten = original.deepCopy();
        if (recipe instanceof ShapedRecipe) {
            JsonObject key = rewritten.getAsJsonObject("key");
            for (String symbol : List.copyOf(key.keySet())) {
                rewriteIngredient(key, symbol, ops, inputs);
            }
        } else if (recipe instanceof ShapelessRecipe) {
            JsonArray ingredients = rewritten.getAsJsonArray("ingredients");
            for (int i = 0; i < ingredients.size(); i++) {
                ingredients.set(i, rewriteIngredient(ingredients.get(i), ops, inputs));
            }
        } else if (recipe instanceof SmithingTransformRecipe || recipe instanceof SmithingTrimRecipe) {
            for (String key : List.of("template", "base", "addition")) {
                rewriteIngredient(rewritten, key, ops, inputs);
            }
        } else {
            rewriteIngredient(rewritten, "ingredient", ops, inputs);
        }
        if (!(recipe instanceof SmithingTrimRecipe) && rewritten.has("result")) {
            JsonElement previous = rewritten.get("result");
            ItemStack oldStack = ItemStackTemplate.CODEC.parse(ops, previous).getOrThrow().create();
            ItemStack replacement = outputs.apply(oldStack.copy());
            if (replacement == null || replacement.isEmpty()) {
                throw new IllegalArgumentException("Recipe output must not be empty");
            }
            if (!ItemStack.matches(oldStack, replacement)) {
                rewritten.add("result", ItemStackTemplate.CODEC.encodeStart(ops, ItemStackTemplate.fromNonEmptyStack(replacement)).getOrThrow());
            }
        }
        return original.equals(rewritten) ? recipe : Recipe.DIRECT_CODEC.parse(ops, rewritten).getOrThrow();
    }

    private static void rewriteIngredient(JsonObject parent, String key, DynamicOps<JsonElement> ops, UnaryOperator<Ingredient> inputs) {
        if (parent.has(key)) parent.add(key, rewriteIngredient(parent.get(key), ops, inputs));
    }

    private static JsonElement rewriteIngredient(JsonElement previous, DynamicOps<JsonElement> ops, UnaryOperator<Ingredient> inputs) {
        Ingredient original = Ingredient.CODEC.parse(ops, previous).getOrThrow();
        Ingredient replacement = inputs.apply(original);
        if (replacement == null || replacement.isEmpty()) {
            throw new IllegalArgumentException("Recipe ingredient must not be empty");
        }
        return original.equals(replacement) ? previous : Ingredient.CODEC.encodeStart(ops, replacement).getOrThrow();
    }

    @SuppressWarnings("unchecked")
    private static <T extends Recipe<?>> T sameType(Recipe<?> recipe) {
        return (T) recipe;
    }

    private static <T extends Recipe<?>> List<Ingredient> adapterInputs(NexusRecipeAdapter<T> adapter, Recipe<?> recipe) {
        return adapter.inputs(sameType(recipe));
    }

    private static <T extends Recipe<?>> List<ItemStack> adapterOutputs(NexusRecipeAdapter<T> adapter, Recipe<?> recipe, HolderLookup.Provider registries) {
        return adapter.outputs(sameType(recipe), registries);
    }

    private static <T extends Recipe<?>> Recipe<?> adapterRewrite(NexusRecipeAdapter<T> adapter, Recipe<?> recipe, HolderLookup.Provider registries, UnaryOperator<Ingredient> inputs, UnaryOperator<ItemStack> outputs) {
        return adapter.rewrite(sameType(recipe), registries, inputs, outputs);
    }
}
