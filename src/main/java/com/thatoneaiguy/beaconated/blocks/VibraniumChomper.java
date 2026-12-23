package com.thatoneaiguy.beaconated.blocks;

import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.block.*;
import net.minecraft.entity.mob.EvokerFangsEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class VibraniumChomper extends VibraniumMachineryBlock implements BeaconMachinery {
    public VibraniumChomper(Settings settings) {
        super(settings);
    }

    public void tick(World world, BlockPos blockPos, BlockState blockState, int intensity) {
        if (intensity <= 0)
            return;
        if (Math.round(world.getTime()+blockPos.hashCode()*60/9f) % Math.floor(60/MathHelper.sqrt(intensity)) == 0)
            world.getPlayers().forEach(player -> {
                if (player.getBlockPos().isWithinDistance(blockPos, 8*intensity)) {
                    if (BeaconatedItems.VIBRANIUM_PENDANT.equipped(player)) {
                        var chomper = new EvokerFangsEntity(world, player.getX(), player.getY(), player.getZ(), world.getRandom().nextBetween(-180,180),0,null);
                        var y = player.getY();
                        if (!player.isOnGround()) {
                            var pos = player.getBlockPos();
                            while (!world.isOutOfHeightLimit(pos) && world.isAir(pos))
                                pos = pos.down();
                            y = pos.up().getY();
                        }
                        chomper.setPosition(player.getX(), y, player.getZ());
                        world.spawnEntity(chomper);
                    }
                }
            });
    }
}
