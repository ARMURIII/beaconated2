package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @WrapOperation(method = {"enchant(Lnet/minecraft/util/math/random/Random;Lnet/minecraft/item/ItemStack;ILjava/util/stream/Stream;)Lnet/minecraft/item/ItemStack;","getPossibleEntries"},at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"))
    private static boolean beaconated$gildedDiary(ItemStack instance, Item item, Operation<Boolean> original) {
        return original.call(instance,item) || instance.isOf(BeaconatedItems.GILDED_DIARY);
    }

    @ModifyConstant(method = "generateEnchantments",constant = @Constant(intValue = 50))
    private static int beaconated$GildedDiaryMoreEnchants(int constant, @Local(argsOnly = true) ItemStack stack) {
        if (stack.isOf(BeaconatedItems.GILDED_DIARY))
            return constant/4;
        return constant;
    }
}
