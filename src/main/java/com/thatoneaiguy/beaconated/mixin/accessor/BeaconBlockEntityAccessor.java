package com.thatoneaiguy.beaconated.mixin.accessor;

import net.minecraft.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BeaconBlockEntity.class)
public interface BeaconBlockEntityAccessor {

    @Accessor(value = "minY")
    void beaconated$setMinY(int i);

    @Mixin(BeaconBlockEntity.BeamSegment.class)
    interface BeaconBlockEntityBeamSegmentAccessor {
        @Invoker(value = "increaseHeight")
        void beaconated$increaseHeight();
    }
}
