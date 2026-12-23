package com.thatoneaiguy.beaconated.mixin.client;

import com.eightsidedsquare.zine.client.block.ConnectedBlockStateModel;
import com.eightsidedsquare.zine.client.block.ConnectedPatternCalculator;
import com.eightsidedsquare.zine.client.util.ConnectedPattern;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.thatoneaiguy.beaconated.blocks.BeaconMachinery;
import com.thatoneaiguy.beaconated.init.BeaconatedBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.EnchantingTableBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ConnectedBlockStateModel.class,remap = false)
public class ConnectedBlockStateModelMixin {
    @WrapOperation(method = "emitQuads",at = @At(value = "INVOKE", target = "Lcom/eightsidedsquare/zine/client/block/ConnectedPatternCalculator;calculate(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;)Lcom/eightsidedsquare/zine/client/util/ConnectedPattern;"))
    private static ConnectedPattern beaconated$vibraniumBlockConnectsToMachinery(ConnectedPatternCalculator instance, BlockRenderView world, BlockPos pos, BlockState state, Operation<ConnectedPattern> original) {
        if (state.isOf(BeaconatedBlocks.VIBRANIUM_BLOCK))
            return instance.calculate(world,pos,state,(origin, _, mutable, appearanceState, _) ->
                    origin.toImmutable().subtract(mutable).getY() == -1 ?
                            appearanceState.getBlock() instanceof BeaconMachinery || appearanceState.getBlock() instanceof EnchantingTableBlock :
                            appearanceState.isOf(BeaconatedBlocks.VIBRANIUM_BLOCK)
            );
        return original.call(instance, world, pos, state);
    }
}
