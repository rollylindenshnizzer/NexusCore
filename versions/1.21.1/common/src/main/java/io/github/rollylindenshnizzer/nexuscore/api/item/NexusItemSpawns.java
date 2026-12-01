package io.github.rollylindenshnizzer.nexuscore.api.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class NexusItemSpawns {
    private NexusItemSpawns() {
    }

    public static ItemEntity suspended(ServerLevel level, Vec3 position, ItemStack stack, int pickupDelay) {
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Cannot spawn an empty item stack");
        }
        ItemEntity item = new ItemEntity(level, position.x, position.y, position.z, stack.copy());
        item.setNoGravity(true);
        item.setDeltaMovement(Vec3.ZERO);
        item.setPickUpDelay(Math.max(0, pickupDelay));
        item.setUnlimitedLifetime();
        level.addFreshEntity(item);
        return item;
    }
}
