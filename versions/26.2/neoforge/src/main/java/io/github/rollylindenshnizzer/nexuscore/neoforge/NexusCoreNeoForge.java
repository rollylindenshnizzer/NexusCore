package io.github.rollylindenshnizzer.nexuscore.neoforge;

import io.github.rollylindenshnizzer.nexuscore.NexusCore;
import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerValues;
import io.github.rollylindenshnizzer.nexuscore.api.integration.NexusIntegrations;
import io.github.rollylindenshnizzer.nexuscore.neoforge.client.NexusCoreNeoForgeClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

@Mod(NexusCore.MOD_ID)
public final class NexusCoreNeoForge {
    public NexusCoreNeoForge(IEventBus modEventBus) {
        // Run our common setup.
        NexusCore.init();
        modEventBus.addListener(EventPriority.LOWEST, NexusCoreNeoForge::modifyDefaultComponents);
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            io.github.rollylindenshnizzer.nexuscore.neoforge.integration.NexusNeoForgeIntegrations.register();
            NexusCoreNeoForgeClient.register(modEventBus);
        }
        NexusIntegrations.logDependentMods(ModList.get().getMods().stream().filter(mod -> mod.getDependencies().stream().anyMatch(dependency -> NexusCore.MOD_ID.equals(dependency.getModId()))).map(mod -> mod.getModId()).toList());
    }

    private static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        event.modifyMatching((item, components) -> components.has(DataComponents.FOOD), (builder, registries, item) -> {
            FoodProperties original = builder.get(DataComponents.FOOD);
            if (original != null) {
                FoodProperties modified = NexusHungerValues.apply(item, original);
                if (!modified.equals(original)) {
                    builder.set(DataComponents.FOOD, modified);
                }
            }
        });
    }

}
