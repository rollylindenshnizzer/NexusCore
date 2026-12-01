package io.github.rollylindenshnizzer.nexuscore.forge.world;

import io.github.rollylindenshnizzer.nexuscore.NexusCore;
import io.github.rollylindenshnizzer.nexuscore.api.world.NexusTemporaryPlatformBlock;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.item.BlockItem;

@Mod.EventBusSubscriber(modid = NexusCore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NexusTemporaryPlatformEvents {
    @SubscribeEvent
    public static void preventPlacement(PlayerInteractEvent.RightClickBlock event) {
        if (event.getItemStack().getItem() instanceof BlockItem && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof NexusTemporaryPlatformBlock) {
            event.setCanceled(true);
        }
    }
}
