package io.github.rollylindenshnizzer.nexuscore.internal.integration;

import io.github.rollylindenshnizzer.nexuscore.api.creative.NexusFancyTabSections;
import net.minecraft.resources.Identifier;

public interface NexusFancyTabSectionsImplementation {
    void addSection(String ownerModId, Identifier tabId, NexusFancyTabSections.Definition section);
}
