package io.github.rollylindenshnizzer.nexuscore.internal.recipeviewer.rei;

import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeCategory;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeSlot;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeScenes;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Slot;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class NexusReiCategory implements DisplayCategory<NexusReiDisplay> {
    private final NexusRecipeCategory category;
    private final CategoryIdentifier<NexusReiDisplay> identifier;

    public NexusReiCategory(NexusRecipeCategory category) {
        this.category = category;
        this.identifier = CategoryIdentifier.of(category.id());
    }

    @Override
    public CategoryIdentifier<? extends NexusReiDisplay> getCategoryIdentifier() {
        return identifier;
    }

    @Override
    public Component getTitle() {
        return category.title();
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(category.icon());
    }

    @Override
    public int getDisplayWidth(NexusReiDisplay display) {
        return category.width();
    }

    @Override
    public int getDisplayHeight() {
        return category.height();
    }

    @Override
    public List<Widget> setupDisplay(NexusReiDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));
        if (category.sceneId() != null) {
            widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, delta) -> NexusRecipeScenes.render(category, display.recipe(), graphics, bounds.x, bounds.y, mouseX, mouseY)));
        }
        if (category.sceneOnly()) {
            return widgets;
        }
        for (NexusRecipeSlot slot : display.recipe().slots()) {
            int x = bounds.x + slot.x();
            int y = bounds.y + slot.y();
            Slot reiSlot;
            if (slot.largeg()) {
                widgets.add(Widgets.createResultSlotBackground(new Point(x + 5, y + 5)));
                reiSlot = Widgets.createSlot(new Point(x + 4, y + 4)).disableBackground().entries(NexusReiDisplay.entry(slot));
            } else {
                reiSlot = Widgets.createSlot(new Point(x, y)).entries(NexusReiDisplay.entry(slot));
            }
            switch (slot.role()) {
                case INPUT, CATALYST -> reiSlot.markInput();
                case OUTPUT -> reiSlot.markOutput();
            }
            widgets.add(reiSlot);
        }
        return widgets;
    }
}
