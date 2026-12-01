package io.github.rollylindenshnizzer.nexuscore.neoforge.world;

import io.github.rollylindenshnizzer.nexuscore.NexusCore;
import io.github.rollylindenshnizzer.nexuscore.api.world.NexusTemporaryPlatformBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.item.BlockItem;

@EventBusSubscriber(modid = NexusCore.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class NexusTemporaryPlatformEvents {
    @SubscribeEvent
    public static void preventPlacement(PlayerInteractEvent.RightClickBlock event) {
        if (event.getItemStack().getItem() instanceof BlockItem && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof NexusTemporaryPlatformBlock) {
            event.setCanceled(true);
        }
    }
}
