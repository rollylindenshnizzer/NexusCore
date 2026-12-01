package io.github.rollylindenshnizzer.nexuscore.neoforge.integration;

import io.github.rollylindenshnizzer.nexuscore.internal.integration.NexusIntegrationImplementations;
import io.github.rollylindenshnizzer.nexuscore.neoforge.integration.irons.NexusIronsCreativeNeoForge;

final class IronsCreativeInitializer {
    private IronsCreativeInitializer() {
    }

    static void register() {
        NexusIntegrationImplementations.setIronsCreative(NexusIronsCreativeNeoForge.INSTANCE);
    }
}
