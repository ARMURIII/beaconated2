package com.thatoneaiguy.beaconated.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public class BipedEntityModelMixin<T extends BipedEntityRenderState> {

    @Shadow
    @Final
    public ModelPart leftArm;

    @Shadow
    @Final
    public ModelPart rightArm;

    @WrapOperation(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V",at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;cos(D)F",ordinal = 0))
    private float beaconated$rightArmStill(double value, Operation<Float> original, @Local(argsOnly = true) T biped) {
        if (biped.getItemStackForArm(Arm.RIGHT).isOf(BeaconatedItems.VIBRANIUM_SCYTHE))
            return this.rightArm.pitch;
        return original.call(value);
    }
    @WrapOperation(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V",at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;cos(D)F",ordinal = 1))
    private float beaconated$leftArmStill(double value, Operation<Float> original, @Local(argsOnly = true) T biped) {
        if (biped.getItemStackForArm(Arm.LEFT).isOf(BeaconatedItems.VIBRANIUM_SCYTHE))
            return this.leftArm.pitch;
        return original.call(value);
    }
    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V",at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/BipedEntityModel;animateArms(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V"))
    private void beaconated$moveArms(T biped, CallbackInfo ci) {
        if (biped.getItemStackForArm(Arm.RIGHT).isOf(BeaconatedItems.VIBRANIUM_SCYTHE))
            this.rightArm.pitch-=0f;
        if (biped.getItemStackForArm(Arm.LEFT).isOf(BeaconatedItems.VIBRANIUM_SCYTHE))
            this.leftArm.pitch-=0f;
    }
    @ModifyConstant(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V",constant = @Constant(floatValue = 0.4F,ordinal = 0))
    private float beaconated$sneakingRightArmNoClip(float constant, @Local(argsOnly = true) T biped) {
        if (biped.getItemStackForArm(Arm.RIGHT).isOf(BeaconatedItems.VIBRANIUM_SCYTHE))
            return constant-.8f;
        return constant;
    }
    @ModifyConstant(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V",constant = @Constant(floatValue = 0.4F,ordinal = 1))
    private float beaconated$sneakingLeftArmNoClip(float constant, @Local(argsOnly = true) T biped) {
        if (biped.getItemStackForArm(Arm.LEFT).isOf(BeaconatedItems.VIBRANIUM_SCYTHE))
            return constant-.8f;
        return constant;
    }
}
