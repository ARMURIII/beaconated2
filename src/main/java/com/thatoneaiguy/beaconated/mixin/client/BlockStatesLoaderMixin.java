package com.thatoneaiguy.beaconated.mixin.client;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.model.BlockStatesLoader;
import net.minecraft.client.render.model.json.BlockModelDefinition;
import net.minecraft.state.StateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@Mixin(BlockStatesLoader.class)
public class BlockStatesLoaderMixin {
    @WrapOperation(method = "method_65720",at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/DataResult;getOrThrow(Ljava/util/function/Function;)Ljava/lang/Object;"))
    private static Object beaconated$addState(DataResult<BlockModelDefinition> instance, Function<String, Throwable> throwable, Operation<BlockModelDefinition> original, @Local StateManager<Block, BlockState> stateManager) {
        if (stateManager.getOwner() == Blocks.ENCHANTING_TABLE) {
            var result = original.call(instance, throwable);
            if (result.simpleModels().isEmpty())
                return result;
            var map = new HashMap<String, BlockStateModel.Unbaked>();
            for (Map.Entry<String, BlockStateModel.Unbaked> entry : result.simpleModels().get().models().entrySet()) {
                if (!entry.getKey().contains("down")) {
                    map.put((entry.getKey().isEmpty() ? "" : entry.getKey()+",")+"down=false", entry.getValue());

                    var obj = new JsonObject();
                    obj.addProperty("model","beaconated:block/enchanting_table");
                    map.put((entry.getKey().isEmpty() ? "" : entry.getKey()+",")+"down=true", BlockStateModel.Unbaked.CODEC.parse(JsonOps.INSTANCE,obj).getOrThrow());
                }
            }
            return new BlockModelDefinition(Optional.of(new BlockModelDefinition.Variants(map)),result.multipartModel());
        }
        return original.call(instance,throwable);
    }
}
