package io.github.rollylindenshnizzer.nexuscore.api.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class NexusSpatialPlacement {
    private NexusSpatialPlacement() {
    }

    public static boolean canOccupy(ServerLevel level, LivingEntity entity, Vec3 destination) {
        AABB box = entity.getBoundingBox().move(destination.subtract(entity.position()));
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);
        return !level.isOutsideBuildHeight(min) && !level.isOutsideBuildHeight(max) && level.hasChunksAt(min, max) && level.getWorldBorder().isWithinBounds(box) && level.noCollision(entity, box);
    }

    public static boolean canPlaceInAir(ServerLevel level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos) && level.getBlockState(pos).isAir() && level.getEntities(null, new AABB(pos).deflate(0.001)).stream().noneMatch(e -> !e.isSpectator() && e.isPickable());
    }
}
