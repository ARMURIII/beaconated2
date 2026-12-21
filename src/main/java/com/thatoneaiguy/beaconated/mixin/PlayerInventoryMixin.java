package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thatoneaiguy.beaconated.init.BeaconatedEnchantments;
import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryMixin {
    @Shadow
    public abstract ItemStack getSelectedStack();

    @Shadow
    @Final
    public PlayerEntity player;

    @Shadow
    public abstract ItemStack removeStack(int slot, int amount);

    @Shadow
    @Final
    public static int OFF_HAND_SLOT;

    @Shadow
    public abstract ItemStack getStack(int slot);

    @WrapMethod(method = "dropSelectedItem")
    private ItemStack beaconated$dropOffhandWhenJuggling(boolean entireStack, Operation<ItemStack> original) {
        if (this.getSelectedStack().isOf(BeaconatedItems.VIBRANIUM_SCYTHE)) { // sadge, but else it would be checked for every drop and I want to optimize.
            var juggling = EnchantmentHelper.getLevel(
                    this.player.getEntityWorld().getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).streamEntries()// im too lazy to learn the new enchantment system
                            .filter(ref->ref.matchesKey(BeaconatedEnchantments.JUGGLING)).findAny().orElse(null),
                    this.getSelectedStack());
            if (juggling > 0 && !this.getStack(OFF_HAND_SLOT).isEmpty())
                    return this.removeStack(OFF_HAND_SLOT, entireStack ? this.getStack(OFF_HAND_SLOT).getCount() : 1);
        }
        return original.call(entireStack);
    }
}
