package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.thatoneaiguy.beaconated.blocks.BeaconMachinery;
import com.thatoneaiguy.beaconated.mixin.accessor.BeaconBlockEntityAccessor;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconBlockEntity.class)
public class BeaconBlockEntityMixin {

    @Shadow
    int level;
    @Unique
    private BlockPos beaconated$machinery = null;

    @WrapOperation(method = "tick",at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;getOpacity()I"))
    private static int beaconated$beam(
            BlockState instance, Operation<Integer> original, @Local(ordinal = 3) LocalIntRef l, @Local BeaconBlockEntity.BeamSegment segment,
            @Local(argsOnly = true) BeaconBlockEntity entity, @Local(name = "blockPos") BlockPos pos
            ) {
        if (instance.getBlock() instanceof BeaconMachinery) {
            l.set(entity.getPos().getY());
            ((BeaconBlockEntityAccessor)entity).beaconated$setMinY(pos.getY());
            ((BeaconBlockEntityMixin)(Object)entity).beaconated$machinery = pos;
            return 0;
        }
        ((BeaconBlockEntityMixin)(Object)entity).beaconated$machinery = null;
        if (instance.isAir() && pos.getY() >= l.get()) {
            var maxHeight = entity.getWorld() instanceof World world ? world.getHeight() : 320;
            for (int i = 0; i < maxHeight-pos.getY(); i++)
                ((BeaconBlockEntityAccessor.BeaconBlockEntityBeamSegmentAccessor)segment).beaconated$increaseHeight();
        }
        return original.call(instance);
    }

    @Inject(method = "tick",at = @At("TAIL"))
    private static void beaconated$tickMachinery(World world, BlockPos pos, BlockState state, BeaconBlockEntity entity, CallbackInfo ci) {
        var machineryPos = ((BeaconBlockEntityMixin)(Object)entity).beaconated$machinery;
        if (machineryPos != null && entity.getBeamSegments() != null && !entity.getBeamSegments().isEmpty())
            if (world.getBlockState(machineryPos).getBlock() instanceof BeaconMachinery machinery)
                //noinspection DataFlowIssue
                machinery.tick(world, machineryPos, world.getBlockState(machineryPos), ((BeaconBlockEntityMixin)(Object)entity).level+1);

    }
}
