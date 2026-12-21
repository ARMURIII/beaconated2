package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.screen.EnchantmentScreenHandler;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Debug(export = true)
@Mixin(EnchantmentScreenHandler.class)
public class EnchantmentScreenHandlerMixin {
    @WrapOperation(method = "method_17410",at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"))
    private boolean beaconated$gildedDiary(ItemStack instance, Item item, Operation<Boolean> original) {
        return original.call(instance,item) || instance.isOf(BeaconatedItems.GILDED_DIARY);
    }

    @WrapOperation(method = "generateEnchantments",at = @At(value = "INVOKE", target = "Lnet/minecraft/registry/entry/RegistryEntryList$Named;stream()Ljava/util/stream/Stream;"))
    private Stream<? extends RegistryEntry<?>> beaconated$allowAllEnchantments(RegistryEntryList.Named<Enchantment> instance, Operation<Stream<RegistryEntry<Enchantment>>> original, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) DynamicRegistryManager registryManager) {
        if (stack.isOf(BeaconatedItems.GILDED_DIARY))
            return registryManager.getOrThrow(RegistryKeys.ENCHANTMENT).streamEntries().filter(ref->ref.isIn(EnchantmentTags.CURSE) || ref.isIn(EnchantmentTags.TREASURE));
        return original.call(instance);
    }
}
