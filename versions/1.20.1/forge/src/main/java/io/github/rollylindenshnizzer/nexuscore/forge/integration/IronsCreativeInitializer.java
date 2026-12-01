package io.github.rollylindenshnizzer.nexuscore.forge.integration;

import io.github.rollylindenshnizzer.nexuscore.internal.integration.NexusIntegrationImplementations;
import io.github.rollylindenshnizzer.nexuscore.forge.integration.irons.NexusIronsCreativeForge;

final class IronsCreativeInitializer {
    private IronsCreativeInitializer() {
    }

    static void register() {
        NexusIntegrationImplementations.setIronsCreative(NexusIronsCreativeForge.INSTANCE);
    }
}
