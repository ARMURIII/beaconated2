package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.thatoneaiguy.beaconated.blocks.VibraniumBlock;
import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Debug(export = true)
@Mixin(EnchantmentScreenHandler.class)
public class EnchantmentScreenHandlerMixin {
    @Shadow
    @Final
    private Property seed;

    @Shadow
    @Final
    private Random random;

    @WrapOperation(method = "method_17410",at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"))
    private boolean beaconated$gildedDiary(ItemStack instance, Item item, Operation<Boolean> original) {
        return original.call(instance,item) || instance.isOf(BeaconatedItems.GILDED_DIARY);
    }

    @WrapOperation(method = "method_17410",at = @At(value = "INVOKE", target = "Lnet/minecraft/screen/EnchantmentScreenHandler;generateEnchantments(Lnet/minecraft/registry/DynamicRegistryManager;Lnet/minecraft/item/ItemStack;II)Ljava/util/List;"))
    private List<EnchantmentLevelEntry> beaconated$poweredBeaconAllowsTreasure(EnchantmentScreenHandler instance, DynamicRegistryManager registryManager, ItemStack stack, int slot, int level, Operation<List<EnchantmentLevelEntry>> original, @Local(argsOnly = true) BlockPos pos) {
        if (VibraniumBlock.BLOCK2TABLES.values().stream().flatMap(Collection::stream).anyMatch(pos::equals)) {
            var power = 1;
            for (Map.Entry<BlockPos, List<BlockPos>> entry : VibraniumBlock.BLOCK2TABLES.entrySet()) {
                if (entry.getValue().stream().anyMatch(pos::equals)) {
                    power = VibraniumBlock.BLOCK2LEVEL.getOrDefault(entry.getKey(),1);
                    break;
                }
            }
            return this.beaconated$generateLuckyEnchantments(registryManager, stack, slot, 12*power);
        }
        return original.call(instance, registryManager, stack, slot, level);
    }

    @Unique
    private List<EnchantmentLevelEntry> beaconated$generateLuckyEnchantments(DynamicRegistryManager registryManager, ItemStack stack, int slot, int level) {
        this.random.setSeed(this.seed.get() + slot);
        //noinspection RedundantCast
        return EnchantmentHelper.generateEnchantments(this.random, stack, level,
                registryManager.getOrThrow(RegistryKeys.ENCHANTMENT).streamEntries()
                        .filter(ref->!ref.isIn(EnchantmentTags.CURSE)).map(ref->(RegistryEntry<Enchantment>) ref)
        );
    }

    @WrapOperation(method = "generateEnchantments",at = @At(value = "INVOKE", target = "Lnet/minecraft/registry/entry/RegistryEntryList$Named;stream()Ljava/util/stream/Stream;"))
    private Stream<? extends RegistryEntry<?>> beaconated$allowAllEnchantments(RegistryEntryList.Named<Enchantment> instance, Operation<Stream<RegistryEntry<Enchantment>>> original, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) DynamicRegistryManager registryManager) {
        if (stack.isOf(BeaconatedItems.GILDED_DIARY))
            return registryManager.getOrThrow(RegistryKeys.ENCHANTMENT).streamEntries().filter(ref->ref.isIn(EnchantmentTags.CURSE) || ref.isIn(EnchantmentTags.TREASURE));
        return original.call(instance);
    }
}
