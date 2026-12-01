package io.github.rollylindenshnizzer.nexuscore.client.config;

import net.minecraft.client.input.MouseButtonEvent;
import io.github.rollylindenshnizzer.nexuscore.api.config.NexusConfigText;
import io.github.rollylindenshnizzer.nexuscore.api.config.NexusConfigValue;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import java.util.List;

final class NexusDropdownWidget extends AbstractWidget {
    private static final int OPTION_HEIGHT = 20;
    private static final int MAX_VISIBLE_OPTIONS = 8;
    private final Font font;
    private final NexusConfigValue<?> value;
    private boolean open;
    private int firstVisible;
    private int availableTop;
    private int availableBottom = Integer.MAX_VALUE;
    private boolean upward;

    NexusDropdownWidget(Font font, int x, int y, int width, NexusConfigValue<?> value) {
        super(x, y, width, OPTION_HEIGHT, value.label());
        this.font = font;
        this.value = value;
    }

    boolean isOpen() {
        return open;
    }

    void close() {
        open = false;
    }

    boolean handleOpenClick(double mouseX, double mouseY) {
        if (!open || !isMouseOver(mouseX, mouseY)) {
            return false;
        }
        handleClick(mouseX, mouseY);
        return true;
    }

    void setViewport(int top, int bottom) {
        availableTop = top;
        availableBottom = bottom;
        if (open) {
            updateDirection();
        }
    }

    private void updateDirection() {
        int spaceBelow = Math.max(0, availableBottom - getY() - OPTION_HEIGHT);
        int spaceAbove = Math.max(0, getY() - availableTop);
        upward = spaceBelow < visibleOptionCount() * OPTION_HEIGHT && spaceAbove > spaceBelow;
    }

    private int optionTop() {
        return upward ? getY() - visibleOptionCount() * OPTION_HEIGHT : getY() + OPTION_HEIGHT;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        if (!visible) {
            return false;
        }
        if (mouseX < getX() || mouseX >= getX() + getWidth()) {
            return false;
        }
        if (mouseY >= getY() && mouseY < getY() + OPTION_HEIGHT) {
            return true;
        }
        return open && mouseY >= optionTop() && mouseY < optionTop() + visibleOptionCount() * OPTION_HEIGHT;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        handleClick(event.x(), event.y());
    }

    private void handleClick(double mouseX, double mouseY) {
        int relativeY = (int) mouseY - getY();
        if (relativeY >= 0 && relativeY < OPTION_HEIGHT) {
            open = !open;
            if (open) {
                revealCurrentValue();
                updateDirection();
            }
            return;
        }
        if (open && mouseY >= optionTop() && mouseY < optionTop() + visibleOptionCount() * OPTION_HEIGHT) {
            List<String> options = value.dropdownValues();
            int index = firstVisible + ((int) mouseY - optionTop()) / OPTION_HEIGHT;
            if (index >= 0 && index < options.size() && value.setFromString(options.get(index))) {
                open = false;
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!open || !isMouseOver(mouseX, mouseY)) {
            return false;
        }
        List<String> options = value.dropdownValues();
        int maximum = Math.max(0, options.size() - optionCapacity());
        firstVisible = Math.max(0, Math.min(maximum, firstVisible - (int) Math.signum(verticalAmount)));
        return true;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int background = isHoveredOrFocused() ? 0xFF6A6A6A : 0xFF4A4A4A;
        graphics.fill(getX(), getY(), getX() + getWidth(), getY() + OPTION_HEIGHT, background);
        graphics.fill(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + OPTION_HEIGHT - 1, 0xFF202020);
        NexusConfigText selected = value.currentValueText();
        NexusConfigTextRenderer.draw(graphics, font, selected, getX() + 5, getY() + 6, 0xE0E0E0, false);
        graphics.text(font, Component.literal(open ? "▲" : "▼"), getX() + getWidth() - 13, getY() + 6, 0xFFA0A0A0, false);
        if (!open) {
            return;
        }
        List<String> options = value.dropdownValues();
        int visible = visibleOptionCount();
        graphics.nextStratum();
        for (int i = 0; i < visible; i++) {
            int optionIndex = firstVisible + i;
            int optionY = optionTop() + OPTION_HEIGHT * i;
            boolean hovered = mouseX >= getX() && mouseX < getX() + getWidth() && mouseY >= optionY && mouseY < optionY + OPTION_HEIGHT;
            graphics.fill(getX(), optionY, getX() + getWidth(), optionY + OPTION_HEIGHT, hovered ? 0xFF5A5A5A : 0xFF303030);
            NexusConfigText option = value.optionLabelText(options.get(optionIndex));
            NexusConfigTextRenderer.draw(graphics, font, option, getX() + 5, optionY + 6, 0xE0E0E0, false);
        }
        if (options.size() > MAX_VISIBLE_OPTIONS) {
            int trackX = getX() + getWidth() - 3;
            int trackTop = optionTop();
            int trackHeight = OPTION_HEIGHT * visible;
            graphics.fill(trackX, trackTop, trackX + 2, trackTop + trackHeight, 0xFF202020);
            int thumbHeight = Math.max(8, trackHeight * optionCapacity() / options.size());
            int maximum = Math.max(1, options.size() - optionCapacity());
            int thumbY = trackTop + (trackHeight - thumbHeight) * firstVisible / maximum;
            graphics.fill(trackX, thumbY, trackX + 2, thumbY + thumbHeight, 0xFF9A9A9A);
        }
        graphics.nextStratum();
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
        output.add(NarratedElementType.USAGE, value.currentValueText().component());
    }

    private int optionCapacity() {
        int above = Math.max(0, (getY() - availableTop) / OPTION_HEIGHT);
        int below = availableBottom == Integer.MAX_VALUE ? MAX_VISIBLE_OPTIONS : Math.max(0, (availableBottom - getY() - OPTION_HEIGHT) / OPTION_HEIGHT);
        return Math.max(1, Math.min(MAX_VISIBLE_OPTIONS, Math.max(above, below)));
    }

    private int visibleOptionCount() {
        return Math.min(optionCapacity(), Math.max(0, value.dropdownValues().size() - firstVisible));
    }

    private void revealCurrentValue() {
        List<String> options = value.dropdownValues();
        int selected = options.indexOf(value.displayValue());
        if (selected < 0) {
            firstVisible = 0;
            return;
        }
        if (selected < firstVisible) {
            firstVisible = selected;
        } else if (selected >= firstVisible + optionCapacity()) {
            firstVisible = selected - optionCapacity() + 1;
        }
    }
}
