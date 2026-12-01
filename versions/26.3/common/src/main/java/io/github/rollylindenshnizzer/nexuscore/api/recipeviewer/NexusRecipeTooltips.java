package io.github.rollylindenshnizzer.nexuscore.api.recipeviewer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public final class NexusRecipeTooltips {
    private NexusRecipeTooltips() {
    }

    public record PreviewEntry(Component label, ItemStack stack) {
        public PreviewEntry {
            stack = stack.copy();
        }
    }

    public static void render(GuiGraphicsExtractor graphics, int x, int y, List<ItemStack> items) {
        render(graphics, x, y, Component.empty(), items.stream().map(item -> new PreviewEntry(Component.empty(), item)).toList());
    }

    public static void render(GuiGraphicsExtractor graphics, int x, int y, Component title, List<PreviewEntry> entries) {
        List<PreviewEntry> shown = entries.stream().filter(entry -> !entry.stack().isEmpty()).toList();
        if (shown.isEmpty()) {
            return;
        }
        Component heading = title.getString().isEmpty() ? shown.getFirst().stack().getHoverName() : title;
        graphics.setTooltipForNextFrame(Minecraft.getInstance().font, List.of(heading.copy().withStyle(Style.EMPTY.withColor(0xD8C7DC))), Optional.of(new ModelPreview(shown)), x, y);
    }

    public record ModelPreview(List<PreviewEntry> entries) implements TooltipComponent {
        public ModelPreview {
            entries = List.copyOf(entries);
        }
    }

    public static final class ClientModelPreview implements ClientTooltipComponent {
        private final List<PreviewEntry> entries;

        public ClientModelPreview(ModelPreview preview) {
            entries = preview.entries();
        }

        @Override
        public int getHeight(Font font) {
            return entries.size() * 30 + 2;
        }

        @Override
        public int getWidth(Font font) {
            int longest = 0;
            for (PreviewEntry entry : entries) {
                longest = Math.max(longest, Math.max(font.width(entry.label()), font.width(entry.stack().getHoverName())));
            }
            return Math.max(116, longest + 35);
        }

        @Override
        public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
            for (int index = 0; index < entries.size(); index++) {
                PreviewEntry entry = entries.get(index);
                int top = y + index * 30 + 2;
                if (index > 0) {
                    graphics.fill(x + 2, top - 2, x + getWidth(font) - 2, top - 1, 0x555D5362);
                }
                io.github.rollylindenshnizzer.nexuscore.api.client.render.NexusGuiScene.renderItemPreview(graphics, entry.stack(), x + 15, top + 14, 21);
                graphics.text(font, entry.stack().getHoverName(), x + 33, top + 1, 0xFFF3EEF6, false);
                if (!entry.label().getString().isEmpty()) {
                    graphics.text(font, entry.label(), x + 33, top + 13, 0xFFA49BAA, false);
                }
            }
        }
    }
}
