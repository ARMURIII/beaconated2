package com.thatoneaiguy.beaconated.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.emi.trinkets.TrinketEntityRenderState;
import dev.emi.trinkets.TrinketFeatureRenderer;
import dev.emi.trinkets.api.SlotReference;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Optional;

@Mixin(value = TrinketFeatureRenderer.class,remap = false)
public class TrinketFeatureRendererMixin {
    @WrapOperation(method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/LivingEntityRenderState;FF)V",at = @At(value = "INVOKE", target = "Ldev/emi/trinkets/TrinketEntityRenderState;trinkets$getState()Ljava/util/List;"))
    private List<Pair<ItemStack, SlotReference>> beaconated$doNotCrashYouMoron(TrinketEntityRenderState instance, Operation<List<Pair<ItemStack, SlotReference>>> original) {
        return Optional.ofNullable(original.call(instance)).orElse(List.of());
    }
}
