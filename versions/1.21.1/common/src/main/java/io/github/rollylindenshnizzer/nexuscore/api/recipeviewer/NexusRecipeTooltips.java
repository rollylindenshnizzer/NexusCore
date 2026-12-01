package io.github.rollylindenshnizzer.nexuscore.api.recipeviewer;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemDisplayContext;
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

    public static void render(GuiGraphics graphics, int x, int y, List<ItemStack> items) {
        render(graphics, x, y, Component.empty(), items.stream().map(item -> new PreviewEntry(Component.empty(), item)).toList());
    }

    public static void render(GuiGraphics graphics, int x, int y, Component title, List<PreviewEntry> entries) {
        List<PreviewEntry> shown = entries.stream().filter(entry -> !entry.stack().isEmpty()).toList();
        if (shown.isEmpty()) {
            return;
        }
        Component heading = title.getString().isEmpty() ? shown.getFirst().stack().getHoverName() : title;
        graphics.renderTooltip(Minecraft.getInstance().font, List.of(heading.copy().withStyle(Style.EMPTY.withColor(0xD8C7DC))), Optional.of(new ModelPreview(shown)), x, y);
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
        public int getHeight() {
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
        public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
            Minecraft minecraft = Minecraft.getInstance();
            graphics.flush();
            Lighting.setupFor3DItems();
            PoseStack pose = graphics.pose();
            for (int index = 0; index < entries.size(); index++) {
                PreviewEntry entry = entries.get(index);
                int top = y + index * 30 + 2;
                if (index > 0) {
                    graphics.fill(x + 2, top - 2, x + getWidth(font) - 2, top - 1, 0x555D5362);
                }
                pose.pushPose();
                pose.translate(x + 15, top + 14, 400);
                pose.scale(21, -21, 21);
                pose.mulPose(Axis.XP.rotationDegrees(12));
                pose.mulPose(Axis.YP.rotationDegrees(24));
                minecraft.getItemRenderer().renderStatic(entry.stack(), ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, graphics.bufferSource(), minecraft.level, 0);
                graphics.flush();
                pose.popPose();
                graphics.drawString(font, entry.stack().getHoverName(), x + 33, top + 1, 0xFFF3EEF6, false);
                if (!entry.label().getString().isEmpty()) {
                    graphics.drawString(font, entry.label(), x + 33, top + 13, 0xFFA49BAA, false);
                }
            }
            Lighting.setupForFlatItems();
        }
    }
}
