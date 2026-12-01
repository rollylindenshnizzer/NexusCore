package io.github.rollylindenshnizzer.nexuscore.forge.integration;

import net.minecraftforge.fml.ModList;

public final class NexusForgeIntegrations {
    private NexusForgeIntegrations() {
    }

    public static void register() {
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT && ModList.get().isLoaded("fancytabsections")) {
            FancyTabSectionsInitializer.register();
        }
        if (ModList.get().isLoaded("irons_spellbooks")) {
            IronsCreativeInitializer.register();
        }
    }
}
