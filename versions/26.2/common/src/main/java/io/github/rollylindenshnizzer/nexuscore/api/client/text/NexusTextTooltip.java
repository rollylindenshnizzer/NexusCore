package io.github.rollylindenshnizzer.nexuscore.api.client.text;

import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record NexusTextTooltip(String text, Identifier effectId, int padding) implements TooltipComponent {
    public NexusTextTooltip(String text, Identifier effectId) {
        this(text, effectId, 3);
    }
}
