package com.thatoneaiguy.beaconated.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thatoneaiguy.beaconated.blocks.BeaconMachinery;
import com.thatoneaiguy.beaconated.mixin.accessor.BlockAccessor;
import net.minecraft.block.*;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantingTableBlock.class)
public class EnchantingTableBlockMixin extends BlockMixin {
    @Unique
    private static final BooleanProperty BEACONATED$DOWN = ConnectingBlock.DOWN;

    @Inject(method = "<init>",at = @At("TAIL"))
    private void beaconated$addDefaultProperty(AbstractBlock.Settings settings, CallbackInfo ci) {
        EnchantingTableBlock instance = ((EnchantingTableBlock)(Object)this);
        ((BlockAccessor)instance).beaconated$setDefaultState(
                (instance.getDefaultState() != null ?
                        instance.getDefaultState() :
                        instance.getStateManager().getDefaultState()
                ).with(BEACONATED$DOWN, false)
        );
    }

    @Override
    protected void beaconated$wrapAppendedProperties(StateManager.Builder<Block, BlockState> builder, Operation<Void> original) {
        builder.add(BEACONATED$DOWN);
        super.beaconated$wrapAppendedProperties(builder, original);
    }

    @Override
    protected BlockState beaconated$wrapPlacementState(ItemPlacementContext ctx, Operation<BlockState> original) {
        return super.beaconated$wrapPlacementState(ctx, original)
                .with(BEACONATED$DOWN,beaconated$shouldConnectTo(ctx.getWorld().getBlockState(ctx.getBlockPos().down())));
    }

    @Override
    protected BlockState beaconated$wrapStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView tickView, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, Random random, Operation<BlockState> original) {
        return super.beaconated$wrapStateForNeighborUpdate(state, world, tickView, pos, direction, neighborPos, neighborState, random, original)
                .with(BEACONATED$DOWN,beaconated$shouldConnectTo(world.getBlockState(pos.down())));
    }

    @Unique
    public boolean beaconated$shouldConnectTo(final BlockState blockState) {
        return blockState.getBlock() instanceof BeaconMachinery;
    }
}
