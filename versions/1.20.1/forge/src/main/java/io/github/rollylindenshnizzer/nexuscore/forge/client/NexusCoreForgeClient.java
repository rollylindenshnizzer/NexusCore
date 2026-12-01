package io.github.rollylindenshnizzer.nexuscore.forge.client;

import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextClientTooltip;
import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextTooltip;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeTooltips;
import io.github.rollylindenshnizzer.nexuscore.client.NexusClient;
import io.github.rollylindenshnizzer.nexuscore.client.NexusClientResources;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;

public final class NexusCoreForgeClient {
    private NexusCoreForgeClient() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(NexusCoreForgeClient::onClientSetup);
        modEventBus.addListener(NexusCoreForgeClient::onRegisterReloadListeners);
        modEventBus.addListener(NexusCoreForgeClient::onRegisterTooltipFactories);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(NexusClient::init);
    }

    private static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) NexusClientResources::reload);
    }

    private static void onRegisterTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(NexusTextTooltip.class, NexusTextClientTooltip::new);
        event.register(NexusRecipeTooltips.ModelPreview.class, NexusRecipeTooltips.ClientModelPreview::new);
    }
}
