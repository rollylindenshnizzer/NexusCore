package io.github.rollylindenshnizzer.nexuscore.fabric.client;

import io.github.rollylindenshnizzer.nexuscore.NexusCore;
import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextClientTooltip;
import io.github.rollylindenshnizzer.nexuscore.api.client.text.NexusTextTooltip;
import io.github.rollylindenshnizzer.nexuscore.api.recipeviewer.NexusRecipeTooltips;
import io.github.rollylindenshnizzer.nexuscore.client.NexusClient;
import io.github.rollylindenshnizzer.nexuscore.client.NexusClientResources;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public final class NexusCoreFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        NexusClient.init();
        ClientTooltipComponentCallback.EVENT.register(data -> data instanceof NexusTextTooltip tooltip ? new NexusTextClientTooltip(tooltip) : data instanceof NexusRecipeTooltips.ModelPreview preview ? new NexusRecipeTooltips.ClientModelPreview(preview) : null);
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(Identifier.fromNamespaceAndPath(NexusCore.MOD_ID, "client_resources"), (ResourceManagerReloadListener) NexusClientResources::reload);
    }
}
