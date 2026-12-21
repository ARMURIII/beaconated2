package com.thatoneaiguy.beaconated.blocks;

import com.thatoneaiguy.beaconated.init.BeaconatedEffects;
import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.block.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class VibraniumIlluminator extends VibraniumMachineryBlock implements BeaconMachinery {
    public VibraniumIlluminator(Settings settings) {
        super(settings);
    }

    public void tick(World world, BlockPos blockPos, BlockState blockState, int intensity) {
        if (intensity <= 0)
            return;
        if (!world.isClient())
            world.getPlayers().forEach(player -> {
                if (player.getBlockPos().isWithinDistance(blockPos, 32*intensity)) {
                    if (BeaconatedItems.VIBRANIUM_PENDANT.equipped(player)) {
                        player.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 5, 0, true, true));
                        player.addStatusEffect(new StatusEffectInstance(BeaconatedEffects.SOLIDIFIED_HEART, 10, 0, true, true));
                    }
                }
            });
    }
}

