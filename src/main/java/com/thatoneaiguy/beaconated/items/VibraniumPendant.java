package com.thatoneaiguy.beaconated.items;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketEnums;
import dev.emi.trinkets.api.TrinketItem;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.List;

public class VibraniumPendant extends TrinketItem {
    public VibraniumPendant(Settings settings) {
        super(settings);
        DispenserBlock.registerBehavior(this,this::dispense);
    }

    @Override
    public TrinketEnums.DropRule getDropRule(ItemStack stack, SlotReference slot, LivingEntity entity) {
        return TrinketEnums.DropRule.DROP;
    }

    protected ItemStack dispense(BlockPointer pointer, ItemStack stack) {
        BlockPos blockPos = pointer.pos().offset(pointer.state().get(DispenserBlock.FACING));
        //noinspection resource
        List<LivingEntity> list = pointer.world().getEntitiesByClass(LivingEntity.class, new Box(blockPos), _ -> true);

        for (LivingEntity living : list) {
            if (equipItem(living,stack)) {
                living.getEntityWorld()
                        .playSound(
                                null,
                                living.getX(),
                                living.getY(),
                                living.getZ(),
                                SoundEvents.ITEM_ARMOR_EQUIP_GENERIC,
                                living.getSoundCategory(),
                                1,
                                1.5F,
                                living.getRandom().nextLong()
                        );
                return stack;
            }
        }

        return DispenserBehavior.NOOP.dispense(pointer,stack);
    }

    public boolean equipped(LivingEntity living) {
        var equipped = TrinketsApi.TRINKET_COMPONENT.maybeGet(living).map(c->c.getEquipped(this));
        return equipped.isPresent() && !equipped.get().isEmpty();
    }
}
