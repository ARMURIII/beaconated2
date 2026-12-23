package com.thatoneaiguy.beaconated.blocks;

import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.block.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class VibraniumPhilter extends VibraniumMachineryBlock implements BeaconMachinery {
    public VibraniumPhilter(Settings settings) {
        super(settings);
    }

    public void setEffect(List<StatusEffectInstance> instances, PlayerEntity player) {
        for (StatusEffectInstance instance : instances)
            player.addStatusEffect(instance.withScaledDuration(0.05f));
    }

    public void tick(World world, BlockPos blockPos, BlockState blockState, int intensity) {
        if (intensity <= 0)
            return;
        if ((world.getTime()+blockPos.hashCode()) % 200 == 0)
            world.getPlayers().forEach(player -> {
                if (BeaconatedItems.VIBRANIUM_PENDANT.equipped(player) && player.getBlockPos().isWithinDistance(blockPos, 8*intensity))
                    if (!world.isClient()) setEffect(randomEffect(false,world).value().getEffects(),player);
            });
    }

    public RegistryEntry<Potion> randomEffect(boolean beneficial, World world) {
        var effects = Registries.POTION.streamEntries().filter(s->s.value().getEffects().stream().allMatch(effect->effect.getEffectType().value().isBeneficial()==beneficial)).toList();
        return effects.get(world.getRandom().nextInt(effects.size()));
    }
}

