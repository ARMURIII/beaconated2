package com.thatoneaiguy.beaconated.mixin.accessor;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Optional;

@Mixin(ServerWorld.class)
public interface ServerWorldAccessor {
    @Invoker("getLightningRodPos")
    Optional<BlockPos> beaconated$getLightningRodPos(BlockPos pos);
}
