package io.github.rollylindenshnizzer.nexuscore.neoforge.integration;

import io.github.rollylindenshnizzer.nexuscore.internal.integration.NexusIntegrationImplementations;
import io.github.rollylindenshnizzer.nexuscore.neoforge.integration.fancytabsections.NexusFancyTabSectionsNeoForge;

final class FancyTabSectionsInitializer {
    private FancyTabSectionsInitializer() {
    }

    static void register() {
        NexusIntegrationImplementations.setFancyTabSections(NexusFancyTabSectionsNeoForge.INSTANCE);
    }
}
