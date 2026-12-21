package com.thatoneaiguy.beaconated.blocks;

import com.thatoneaiguy.beaconated.init.BeaconatedBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ConnectingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.jetbrains.annotations.Nullable;

public abstract class VibraniumMachineryBlock extends Block {

    public static final BooleanProperty DOWN = ConnectingBlock.DOWN;

    public VibraniumMachineryBlock(Settings settings) {
        super(settings);
        this.setDefaultState(
                this.stateManager.getDefaultState()
                        .with(DOWN, false)
        );
    }


    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return Block.createCuboidShape(1, 0, 1, 15, 16, 15);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.fullCube();
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(DOWN);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView tickView, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, Random random) {
        return state
                .with(DOWN, this.shouldConnectTo(world.getBlockState(pos.down()), Direction.DOWN));
    }

    @Override
    public @Nullable BlockState getPlacementState(ItemPlacementContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        return this.getDefaultState()
                .with(DOWN, this.shouldConnectTo(world.getBlockState(pos.down()), Direction.DOWN));
    }

    public boolean shouldConnectTo(final BlockState blockState, final Direction direction) {
        return direction == Direction.UP ? blockState.getBlock() instanceof BeaconMachinery : blockState.isOf(BeaconatedBlocks.VIBRANIUM_BLOCK);
    }
}
