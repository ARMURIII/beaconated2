package com.thatoneaiguy.beaconated.blocks;

import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.block.*;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class VibraniumPhilter extends VibraniumMachineryBlock implements BeaconMachinery {
    public VibraniumPhilter(Settings settings) {
        super(settings);
    }

    public void setEffect(RegistryEntry<StatusEffect> instance, PlayerEntity player) {
        StatusEffectInstance effect = new StatusEffectInstance(instance,instance.value().isInstant() ? 1 : 200, 0, false, true);
        player.addStatusEffect(effect);
    }

    public void tick(World world, BlockPos blockPos, BlockState blockState, int intensity) {
        if (intensity <= 0)
            return;
        if ((world.getTime()+blockPos.hashCode()) % 200 == 0)
            world.getPlayers().forEach(player -> {
                if (BeaconatedItems.VIBRANIUM_PENDANT.equipped(player) && player.getBlockPos().isWithinDistance(blockPos, 32*intensity))
                    if (!world.isClient()) setEffect(randomEffect(false,world),player);
            });
    }

    public RegistryEntry<StatusEffect> randomEffect(boolean beneficial, World world) {
        var effects = Registries.STATUS_EFFECT.streamEntries().filter(s->s.value().isBeneficial() == beneficial).toList();
        return effects.get(world.getRandom().nextInt(effects.size()));
    }
}

