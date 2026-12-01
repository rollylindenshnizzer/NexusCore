package io.github.rollylindenshnizzer.nexuscore.internal.recipeviewer.rei;

import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeDisplay;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeSlot;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

public final class NexusReiDisplay implements Display {
    private final NexusRecipeDisplay recipe;
    private final CategoryIdentifier<NexusReiDisplay> category;
    private final List<EntryIngredient> inputs;
    private final List<EntryIngredient> outputs;
    private final List<EntryIngredient> required;

    public NexusReiDisplay(NexusRecipeDisplay recipe) {
        this.recipe = recipe;
        this.category = CategoryIdentifier.of(recipe.categoryId());
        this.inputs = recipe.slots().stream().filter(slot -> slot.role() != io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeSlotRole.OUTPUT).map(NexusReiDisplay::entry).toList();
        this.outputs = recipe.outputs().stream().map(NexusReiDisplay::entry).toList();
        this.required = recipe.inputs().stream().map(NexusReiDisplay::entry).toList();
    }

    public NexusRecipeDisplay recipe() {
        return recipe;
    }

    @Override
    public List<EntryIngredient> getInputEntries() {
        return inputs;
    }

    @Override
    public List<EntryIngredient> getOutputEntries() {
        return outputs;
    }

    @Override
    public List<EntryIngredient> getRequiredEntries() {
        return required;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return category;
    }

    @Override
    public Optional<Identifier> getDisplayLocation() {
        return Optional.of(recipe.id());
    }

    @Override
    public me.shedaniel.rei.api.common.display.DisplaySerializer<? extends Display> getSerializer() {
        return null;
    }

    public static EntryIngredient entry(NexusRecipeSlot slot) {
        return EntryIngredients.ofItemStacks(slot.ingredient().stacks());
    }
}
