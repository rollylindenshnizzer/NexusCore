package io.github.rollylindenshnizzer.nexuscore.api.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.BiPredicate;

public final class NexusMultiblockLayout {
    public record Part(int x, int y, int z, BiPredicate<BlockState, Direction> matches) {
    }

    private final List<Part> parts;

    public NexusMultiblockLayout(List<Part> parts) {
        this.parts = List.copyOf(parts);
    }

    public static BlockPos rotate(BlockPos origin, Direction front, int x, int y, int z) {
        if (!front.getAxis().isHorizontal()) throw new IllegalArgumentException("Horizontal facing required");
        return origin.offset(x * front.getStepZ() + z * front.getStepX(), y, z * front.getStepZ() - x * front.getStepX());
    }

    public static Direction rotate(Direction front, int x, int z) {
        return Direction.getNearest(x * front.getStepZ() + z * front.getStepX(), 0, z * front.getStepZ() - x * front.getStepX(), Direction.NORTH);
    }

    public boolean allLoaded(Level level, BlockPos center, Direction front) {
        return parts.stream().allMatch(part -> level.hasChunkAt(rotate(center, front, part.x(), part.y(), part.z())));
    }

    public boolean matches(Level level, BlockPos center, Direction front) {
        for (Part part : parts) {
            BlockPos pos = rotate(center, front, part.x(), part.y(), part.z());
            if (!level.hasChunkAt(pos) || !part.matches().test(level.getBlockState(pos), front)) return false;
        }
        return true;
    }

    public List<Part> parts() {
        return parts;
    }
}
