package io.github.rollylindenshnizzer.nexuscore.api.recipeviewer;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public record NexusRecipeDisplay(ResourceLocation id, ResourceLocation categoryId, List<NexusRecipeSlot> slots) {
    public NexusRecipeDisplay {
        slots = List.copyOf(slots);
    }

    public static Builder builder(ResourceLocation id, ResourceLocation categoryId) {
        return new Builder(id, categoryId);
    }

    public List<NexusRecipeSlot> inputs() {
        return slots.stream().filter(slot -> slot.role() == NexusRecipeSlotRole.INPUT).toList();
    }

    public List<NexusRecipeSlot> outputs() {
        return slots.stream().filter(slot -> slot.role() == NexusRecipeSlotRole.OUTPUT).toList();
    }

    public List<NexusRecipeSlot> catalysts() {
        return slots.stream().filter(slot -> slot.role() == NexusRecipeSlotRole.CATALYST).toList();
    }

    public static final class Builder {
        private final ResourceLocation id;
        private final ResourceLocation categoryId;
        private final List<NexusRecipeSlot> slots = new ArrayList<>();

        private Builder(ResourceLocation id, ResourceLocation categoryId) {
            this.id = id;
            this.categoryId = categoryId;
        }

        public Builder slot(NexusRecipeSlot slot) {
            slots.add(slot);
            return this;
        }

        public Builder input(int x, int y, NexusRecipeIngredient ingredient) {
            return slot(NexusRecipeSlot.input(x, y, ingredient));
        }

        public Builder output(int x, int y, NexusRecipeIngredient ingredient) {
            return slot(NexusRecipeSlot.output(x, y, ingredient));
        }

        public Builder catalyst(int x, int y, NexusRecipeIngredient ingredient) {
            return slot(NexusRecipeSlot.catalyst(x, y, ingredient));
        }

        public NexusRecipeDisplay build() {
            return new NexusRecipeDisplay(id, categoryId, slots);
        }
    }
}
