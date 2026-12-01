package io.github.rollylindenshnizzer.nexuscore.neoforge.integration;

import net.neoforged.fml.ModList;

public final class NexusNeoForgeIntegrations {
    private NexusNeoForgeIntegrations() {
    }

    public static void register() {
        if (ModList.get().isLoaded("fancytabsections")) {
            FancyTabSectionsInitializer.register();
        }
        if (ModList.get().isLoaded("irons_spellbooks")) {
            IronsCreativeInitializer.register();
        }
    }
}
