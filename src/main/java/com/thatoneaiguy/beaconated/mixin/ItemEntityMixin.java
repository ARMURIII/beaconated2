package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ItemEntity.class,priority = 2000)
public class ItemEntityMixin extends EntityMixin {
    @Override
    protected float beaconated$wrapTargetingMargin(Operation<Float> original) {
        var result = original.call();
        return result == 0 ? 4/16f : result;
    }
}
