package com.thatoneaiguy.beaconated.blocks;

import com.thatoneaiguy.beaconated.mixin.accessor.ServerWorldAccessor;
import net.minecraft.block.*;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class VibraniumBlock extends Block implements BeaconMachinery {

    public VibraniumBlock(Settings settings) {
        super(settings);
    }

    public void tick(World world, BlockPos blockPos, BlockState blockState, int intensity) {
        tickVibraniumBlocks(world,blockPos,blockState,intensity);
        propagate(world,blockPos,blockState,intensity);
    }

    public void propagate(World world, BlockPos pos, @SuppressWarnings("unused") BlockState state, int intensity) {
        if (world.getBlockState(pos.up()).getBlock() instanceof BeaconMachinery machinery) {
            machinery.tick(world, pos.up(), world.getBlockState(pos.up()),intensity-1);
        } else {
            if (intensity < 4)
                return;
            Vec3d centerPos = pos.toCenterPos();
            if (world.getTime() % Math.floor((40/MathHelper.sqrt(intensity))) == 0 && world.random.nextInt(4) == 0) {
                LightningEntity lightning = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
                if (world instanceof ServerWorld serverWorld)
                    centerPos = ((ServerWorldAccessor)serverWorld).beaconated$getLightningRodPos(pos).map(BlockPos::toCenterPos).orElse(centerPos);
                lightning.setPosition(centerPos);
                world.spawnEntity(lightning);
            }
        }
    }

    protected void tickVibraniumBlocks(World world, BlockPos blockPos, BlockState blockState, int intensity) {
        propagateBlock(world, blockPos.north(), blockState, intensity);
        propagateBlock(world, blockPos.north().east(), blockState, intensity);
        propagateBlock(world, blockPos.east(), blockState, intensity);
        propagateBlock(world, blockPos.south().east(), blockState, intensity);
        propagateBlock(world, blockPos.south(), blockState, intensity);
        propagateBlock(world, blockPos.south().west(), blockState, intensity);
        propagateBlock(world, blockPos.west(), blockState, intensity);
        propagateBlock(world, blockPos.north().west(), blockState, intensity);
    }

    protected static void propagateBlock(World world, BlockPos blockPos, BlockState blockState, int intensity) {
        if (world.getBlockState(blockPos).getBlock() instanceof VibraniumBlock machinery && !(world.getBlockState(blockPos.down()).getBlock() instanceof VibraniumBlock))
            machinery.propagate(world, blockPos, blockState, intensity);
    }
}

