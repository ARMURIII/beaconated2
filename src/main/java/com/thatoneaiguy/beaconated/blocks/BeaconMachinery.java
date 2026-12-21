package com.thatoneaiguy.beaconated.blocks;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface BeaconMachinery {
    void tick(World world, BlockPos pos, BlockState state, int intensity);
}
