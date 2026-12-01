package io.github.rollylindenshnizzer.nexuscore.api.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class NexusTemporaryPlatformBlock extends Block {
    public static final MapCodec<NexusTemporaryPlatformBlock> CODEC = simpleCodec(NexusTemporaryPlatformBlock::new);

    public NexusTemporaryPlatformBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<NexusTemporaryPlatformBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    private static final VoxelShape PLATFORM_SHAPE = Block.box(0, 14, 0, 16, 16, 16);

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return PLATFORM_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return PLATFORM_SHAPE;
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }

    public static Properties platformProperties() {
        return Properties.of().strength(-1.0f, 3600000.0f).noLootTable().noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    public boolean place(ServerLevel level, BlockPos pos, int ticks) {
        if (!NexusSpatialPlacement.canPlaceInAir(level, pos)) return false;
        if (!level.setBlock(pos, defaultBlockState(), Block.UPDATE_ALL)) return false;
        level.scheduleTick(pos, this, Math.max(1, ticks));
        return true;
    }
}
