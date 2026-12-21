package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @WrapMethod(method = "getAttributeValue")
    protected double beaconated$wrapAttributeValue(RegistryEntry<EntityAttribute> attribute, Operation<Double> original) {
        return original.call(attribute);
    }
    @WrapMethod(method = "getAttributeInstance")
    protected EntityAttributeInstance beaconated$wrapAttributeInstance(RegistryEntry<EntityAttribute> attribute, Operation<EntityAttributeInstance> original) {
        return original.call(attribute);
    }

    /*@WrapOperation(method = {"getStatusEffects","getActiveStatusEffects","getStatusEffect","hasStatusEffect"},at = @At(value = "FIELD", target = "Lnet/minecraft/entity/LivingEntity;activeStatusEffects:Ljava/util/Map;", opcode = Opcodes.GETFIELD))
    private Map<RegistryEntry<StatusEffect>, StatusEffectInstance> beaconated$addSolidifiedHeart(LivingEntity instance, Operation<Map<RegistryEntry<StatusEffect>, StatusEffectInstance>> original) {
        if (TrinketsApi.TRINKET_COMPONENT.maybeGet(this).isEmpty())
            return original.call(instance);

        if (TrinketsApi.TRINKET_COMPONENT.maybeGet(this).get().getEquipped(BeaconatedItems.VIBRANIUM_PENDANT).isEmpty()) {
            original.call(instance).remove(BeaconatedEffects.SOLIDIFIED_HEART);
            return original.call(instance);
        }

        var map = new HashMap<>(original.call(instance));
        map.put(BeaconatedEffects.SOLIDIFIED_HEART,VibraniumPendant.SOLIDIFIED_HEART);// safer than adding the effect when equipped and clearing it when unequipped
        return map;
    }*/
}
