package io.github.rollylindenshnizzer.nexuscore.internal.recipeviewer.jei;

import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeCategory;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeDisplay;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeSlot;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeScenes;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeSlotRole;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;

public final class NexusJeiRecipeCategory implements IRecipeCategory<NexusRecipeDisplay> {
    private final NexusRecipeCategory category;
    private final IRecipeType<NexusRecipeDisplay> type;
    private final IDrawable icon;

    public NexusJeiRecipeCategory(NexusRecipeCategory category, IRecipeType<NexusRecipeDisplay> type, IGuiHelper guiHelper) {
        this.category = category;
        this.type = type;
        this.icon = guiHelper.createDrawableItemStack(category.icon());
    }

    @Override
    public IRecipeType<NexusRecipeDisplay> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return category.title();
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return category.width();
    }

    @Override
    public int getHeight() {
        return category.height();
    }

    @Override
    public void draw(NexusRecipeDisplay recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        NexusRecipeScenes.render(category, recipe, graphics, 0, 0, mouseX, mouseY);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, NexusRecipeDisplay recipe, IFocusGroup focuses) {
        for (NexusRecipeSlot slot : recipe.slots()) {
            RecipeIngredientRole role = switch (slot.role()) {
                case INPUT -> RecipeIngredientRole.INPUT;
                case OUTPUT -> RecipeIngredientRole.OUTPUT;
                case CATALYST -> RecipeIngredientRole.CRAFTING_STATION;
            };
            if (category.sceneOnly()) {
                builder.addInvisibleIngredients(role).addItemStacks(slot.ingredient().stacks());
                continue;
            }
            int inset = slot.largeg() ? 5 : 1;
            IRecipeSlotBuilder jeiSlot = builder.addSlot(role, slot.x() + inset, slot.y() + inset).addItemStacks(slot.ingredient().stacks());
            if (slot.largeg()) {
                jeiSlot.setOutputSlotBackground();
            } else {
                jeiSlot.setStandardSlotBackground();
            }
        }
    }
}
