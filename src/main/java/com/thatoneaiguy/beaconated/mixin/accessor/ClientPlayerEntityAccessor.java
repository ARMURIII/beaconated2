package com.thatoneaiguy.beaconated.mixin.accessor;

import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientPlayerEntity.class)
public interface ClientPlayerEntityAccessor {
    @Invoker("checkCrosshairTargetRange")
    static net.minecraft.util.hit.HitResult beaconated$checkCrosshairTargetRange(
            net.minecraft.util.hit.HitResult hitResult,
            net.minecraft.util.math.Vec3d cameraPos,
            double range
    ) {
        throw new RuntimeException();
    }
}
