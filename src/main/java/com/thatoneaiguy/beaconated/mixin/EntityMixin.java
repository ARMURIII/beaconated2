package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Entity.class)
public class EntityMixin {
    @WrapMethod(method = "getTargetingMargin")
    protected float beaconated$wrapTargetingMargin(Operation<Float> original) {
        return original.call();
    }
}
