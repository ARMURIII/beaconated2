package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thatoneaiguy.beaconated.init.BeaconatedEffects;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(StatusEffectUtil.class)
public class StatusEffectUtilMixin {
    @WrapMethod(method = "getDurationText")
    private static Text ARRLib$changeTime(StatusEffectInstance effect, float multiplier, float tickRate, Operation<Text> original) {
        if (effect.getEffectType() == BeaconatedEffects.SOLIDIFIED_HEART)
            return original.call(effect,multiplier,tickRate).copy().formatted(Formatting.YELLOW);
        return original.call(effect,multiplier,tickRate);
    }
}