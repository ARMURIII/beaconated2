package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Block.class)
public class BlockMixin extends AbstractBlockMixin {
    @WrapMethod(method = "appendProperties")
    protected void beaconated$wrapAppendedProperties(StateManager.Builder<Block, BlockState> builder, Operation<Void> original) {
        original.call(builder);
    }
    @WrapMethod(method = "getPlacementState")
    protected BlockState beaconated$wrapPlacementState(ItemPlacementContext ctx, Operation<BlockState> original) {
        return original.call(ctx);
    }
}
