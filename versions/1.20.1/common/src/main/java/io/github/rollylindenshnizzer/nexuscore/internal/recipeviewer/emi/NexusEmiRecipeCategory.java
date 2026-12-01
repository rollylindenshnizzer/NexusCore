package io.github.rollylindenshnizzer.nexuscore.internal.recipeviewer.emi;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeCategory;
import net.minecraft.network.chat.Component;

public final class NexusEmiRecipeCategory extends EmiRecipeCategory {
    private final Component title;

    public NexusEmiRecipeCategory(NexusRecipeCategory category) {
        super(category.id(), EmiStack.of(category.icon()));
        this.title = category.title();
    }

    @Override
    public Component getName() {
        return title;
    }
}
