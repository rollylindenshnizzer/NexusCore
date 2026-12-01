package io.github.rollylindenshnizzer.nexuscore.api.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class NexusRelativePositions {
    private NexusRelativePositions() {
    }

    public static BlockPos rotate(BlockPos offset, int quarterTurns) {
        int x = offset.getX(), y = offset.getY(), z = offset.getZ();
        return switch (Math.floorMod(quarterTurns, 4)) {
            case 1 -> new BlockPos(-z, y, x);
            case 2 -> new BlockPos(-x, y, -z);
            case 3 -> new BlockPos(z, y, -x);
            default -> new BlockPos(x, y, z);
        };
    }

    public static int quarterTurns(Direction facing) {
        return switch (facing) {
            case NORTH -> 0;
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> throw new IllegalArgumentException("Horizontal direction required");
        };
    }

    public static Direction rotate(Direction facing, int quarterTurns) {
        if (!facing.getAxis().isHorizontal()) return facing;
        Direction result = facing;
        for (int i = 0; i < Math.floorMod(quarterTurns, 4); i++) result = result.getClockWise();
        return result;
    }

    public static <T extends BlockEntity> T loadedEntity(Level level, BlockPos pos, Class<T> type) {
        if (level == null || !level.hasChunkAt(pos)) return null;
        BlockEntity entity = level.getBlockEntity(pos);
        return type.isInstance(entity) && !entity.isRemoved() ? type.cast(entity) : null;
    }
}
