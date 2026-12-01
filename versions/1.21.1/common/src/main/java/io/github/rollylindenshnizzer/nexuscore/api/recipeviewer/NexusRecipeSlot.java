package io.github.rollylindenshnizzer.nexuscore.api.recipeviewer;

public record NexusRecipeSlot(NexusRecipeSlotRole role, int x, int y, NexusRecipeIngredient ingredient, boolean largeg) {
    public static NexusRecipeSlot input(int x, int y, NexusRecipeIngredient ingredient) {
        return new NexusRecipeSlot(NexusRecipeSlotRole.INPUT, x, y, ingredient, false);
    }

    public static NexusRecipeSlot output(int x, int y, NexusRecipeIngredient ingredient) {
        return new NexusRecipeSlot(NexusRecipeSlotRole.OUTPUT, x, y, ingredient, true);
    }

    public static NexusRecipeSlot catalyst(int x, int y, NexusRecipeIngredient ingredient) {
        return new NexusRecipeSlot(NexusRecipeSlotRole.CATALYST, x, y, ingredient, false);
    }

    public NexusRecipeSlot small() {
        return new NexusRecipeSlot(role, x, y, ingredient, false);
    }

    public NexusRecipeSlot large() {
        return new NexusRecipeSlot(role, x, y, ingredient, true);
    }
}
