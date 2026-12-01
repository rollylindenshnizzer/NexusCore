package io.github.rollylindenshnizzer.nexuscore.forge;

import io.github.rollylindenshnizzer.nexuscore.NexusCore;
import io.github.rollylindenshnizzer.nexuscore.api.integration.NexusIntegrations;
import io.github.rollylindenshnizzer.nexuscore.forge.client.NexusCoreForgeClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(NexusCore.MOD_ID)
public final class NexusCoreForge {
    public NexusCoreForge() {
        NexusCore.init();
        io.github.rollylindenshnizzer.nexuscore.forge.integration.NexusForgeIntegrations.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NexusCoreForgeClient.register(FMLJavaModLoadingContext.get().getModEventBus());
        }
        NexusIntegrations.logDependentMods(ModList.get().getMods().stream().filter(mod -> mod.getDependencies().stream().anyMatch(dependency -> NexusCore.MOD_ID.equals(dependency.getModId()))).map(mod -> mod.getModId()).toList());
    }
}
