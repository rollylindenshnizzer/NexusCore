package io.github.rollylindenshnizzer.nexuscore.internal.recipeviewer.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeCategory;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeDisplay;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeSlot;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeScenes;

public final class NexusEmiRecipe extends BasicEmiRecipe {
    private final NexusRecipeDisplay recipe;
    private final NexusRecipeCategory definition;

    public NexusEmiRecipe(EmiRecipeCategory category, NexusRecipeDisplay recipe, NexusRecipeCategory definition) {
        super(category, recipe.id(), definition.width(), definition.height());
        this.recipe = recipe;
        this.definition = definition;
        for (NexusRecipeSlot slot : recipe.inputs()) {
            inputs.add(toIngredient(slot));
        }
        for (NexusRecipeSlot slot : recipe.catalysts()) {
            catalysts.add(toIngredient(slot));
        }
        for (NexusRecipeSlot slot : recipe.outputs()) {
            EmiIngredient ingredient = toIngredient(slot);
            for (EmiStack stack : ingredient.getEmiStacks()) {
                outputs.add(stack);
            }
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        if (definition.sceneId() != null) {
            widgets.addDrawable(0, 0, definition.width(), definition.height(), (graphics, mouseX, mouseY, delta) -> NexusRecipeScenes.render(definition, recipe, graphics, 0, 0, mouseX, mouseY));
        }
        if (definition.sceneOnly()) {
            return;
        }
        for (NexusRecipeSlot slot : recipe.slots()) {
            SlotWidget widget = widgets.addSlot(toIngredient(slot), slot.x(), slot.y()).large(slot.largeg());
            switch (slot.role()) {
                case OUTPUT -> widget.recipeContext(this);
                case CATALYST -> widget.catalyst(true);
                case INPUT -> {
                }
            }
        }
    }

    private static EmiIngredient toIngredient(NexusRecipeSlot slot) {
        return EmiIngredient.of(slot.ingredient().stacks().stream().map(EmiStack::of).toList());
    }
}
