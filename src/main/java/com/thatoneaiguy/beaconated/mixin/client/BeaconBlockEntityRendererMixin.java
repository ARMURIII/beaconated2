package com.thatoneaiguy.beaconated.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.render.block.entity.state.BeaconBlockEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(BeaconBlockEntityRenderer.class)
public class BeaconBlockEntityRendererMixin {
    @ModifyConstant(method = "render(Lnet/minecraft/client/render/block/entity/state/BeaconBlockEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",constant = @Constant(intValue = 2048))
    private int beaconated$stopBeam(int constant, @Local(argsOnly = true) BeaconBlockEntityRenderState beaconBlockEntityRenderState, @Local BeaconBlockEntityRenderState.BeamSegment beamSegment) {
        if (beaconBlockEntityRenderState.pos.getY()+beaconBlockEntityRenderState.beamSegments.stream()
                .mapToInt(BeaconBlockEntityRenderState.BeamSegment::height).sum() <= 320)
            return beamSegment.height()-1;
        return constant;
    }
}
