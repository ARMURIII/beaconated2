package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.thatoneaiguy.beaconated.Beaconated;
import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntityMixin {

    @Unique
    private boolean beaconated$crit = false;

    @ModifyVariable(method = "attack", at = @At("STORE"),ordinal = 3) // bl42
    private boolean beaconated$allowSweepAttack(boolean doSweepAttack) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        return player.getMainHandStack().isOf(BeaconatedItems.VIBRANIUM_SCYTHE) || doSweepAttack;
    }

    @ModifyVariable(method = "attack", at = @At("STORE"),ordinal = 2,index = 1) // last change of bl3
    private boolean beaconated$storeCrit(boolean isCrit, @Share("crit")LocalBooleanRef ref) {
        ref.set(isCrit);
        return isCrit;
    }

    @ModifyExpressionValue(method = "doSweepingAttack",at = @At(value = "FIELD", target = "Lnet/minecraft/sound/SoundEvents;ENTITY_PLAYER_ATTACK_SWEEP:Lnet/minecraft/sound/SoundEvent;", opcode = Opcodes.GETSTATIC))
    private SoundEvent beaconated$modifySound(SoundEvent original) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getMainHandStack().isOf(BeaconatedItems.VIBRANIUM_SCYTHE))
            return Beaconated.ITEM_FAST_SLASH;
        return original;
    }

    @Inject(method = "attack",at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;onAttacking(Lnet/minecraft/entity/Entity;)V"))
    private void beaconated$applyKnockbackOnAttacking(Entity target, CallbackInfo ci, @Share("crit")LocalBooleanRef ref) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getMainHandStack().isOf(BeaconatedItems.VIBRANIUM_SCYTHE) && ref.get())
            BeaconatedItems.VIBRANIUM_SCYTHE.applyReversedKnockBack(target,player);
    }

    @WrapOperation(method = "doSweepingAttack",at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;damage(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/damage/DamageSource;F)Z"))
    private boolean beaconated$applyKnockbackOnSweeping(LivingEntity instance, ServerWorld world, DamageSource source, float amount, Operation<Boolean> original) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        var result = original.call(instance, world, source, amount);
        if (player.getMainHandStack().isOf(BeaconatedItems.VIBRANIUM_SCYTHE) && beaconated$crit)
            BeaconatedItems.VIBRANIUM_SCYTHE.applyReversedKnockBack(instance, player);
        return result;
    }

    @WrapWithCondition(method = "attack",at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;knockbackTarget(Lnet/minecraft/entity/Entity;FLnet/minecraft/util/math/Vec3d;)V"))
    private boolean beaconated$cancelKnockback(PlayerEntity instance, Entity target, float strength, Vec3d playerTargetVelocity, @Share("crit")LocalBooleanRef ref) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        beaconated$crit = ref.get();
        return !(player.getMainHandStack().isOf(BeaconatedItems.VIBRANIUM_SCYTHE) && ref.get());
    }

    @WrapWithCondition(method = "doSweepingAttack",at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;takeKnockback(DDD)V"))
    private boolean beaconated$changeKnockback(LivingEntity instance, double strength, double x, double z) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        return !(player.getMainHandStack().isOf(BeaconatedItems.VIBRANIUM_SCYTHE) && beaconated$crit);
    }

    @Override
    protected double beaconated$wrapAttributeValue(RegistryEntry<EntityAttribute> attribute, Operation<Double> original) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getInventory() != null && player.getMainHandStack().isOf(BeaconatedItems.VIBRANIUM_SCYTHE)) {
            var addition = BeaconatedItems.VIBRANIUM_SCYTHE.getAttributeAddition(attribute,player);
            return original.call(attribute)+addition;
        }
        return original.call(attribute);
    }

    @Override
    protected EntityAttributeInstance beaconated$wrapAttributeInstance(RegistryEntry<EntityAttribute> attribute, Operation<EntityAttributeInstance> original) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getInventory() != null && player.getMainHandStack().isOf(BeaconatedItems.VIBRANIUM_SCYTHE)) {
            var addition = BeaconatedItems.VIBRANIUM_SCYTHE.getAttributeAddition(attribute,player);
            if (addition != 0) {
                var instance = new EntityAttributeInstance(attribute, ignored -> {
                });
                instance.setFrom(original.call(attribute));
                instance.addTemporaryModifier(new EntityAttributeModifier(Beaconated.id("pendant_modifier"), addition, EntityAttributeModifier.Operation.ADD_VALUE));
                return instance;
            }
        }
        return original.call(attribute);
    }
}
