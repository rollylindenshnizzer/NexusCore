package io.github.rollylindenshnizzer.nexuscore.forge.integration;

import io.github.rollylindenshnizzer.nexuscore.internal.integration.NexusIntegrationImplementations;
import io.github.rollylindenshnizzer.nexuscore.forge.integration.fancytabsections.NexusFancyTabSectionsForge;

final class FancyTabSectionsInitializer {
    private FancyTabSectionsInitializer() {
    }

    static void register() {
        NexusIntegrationImplementations.setFancyTabSections(NexusFancyTabSectionsForge.INSTANCE);
    }
}
