package com.thatoneaiguy.beaconated.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.thatoneaiguy.beaconated.Beaconated;
import com.thatoneaiguy.beaconated.init.BeaconatedEffects;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.StatusEffectsDisplay;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(StatusEffectsDisplay.class)
public abstract class StatusEffectsDisplayMixin {
    @Unique
    private static final Identifier PENDANT_BACKGROUND_TEXTURE = Beaconated.id("container/inventory/effect_background");
    @Unique
    private static final Identifier PENDANT_AMBIENT_BACKGROUND_TEXTURE = Beaconated.id("container/inventory/effect_background_ambient");

    @Unique
    private StatusEffectInstance beaconated$currentInstance = null;

    @WrapOperation(method = "drawStatusEffects",at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/ingame/StatusEffectsDisplay;drawStatusEffectBackgrounds(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;Lnet/minecraft/text/Text;IIZI)I"))
    private int beaconated$saveCurrentInstance(StatusEffectsDisplay instance, DrawContext context, TextRenderer textRenderer, Text description, Text duration, int x, int y, boolean ambient, int width, Operation<Integer> original, @Local StatusEffectInstance statusEffectInstance) {
        beaconated$currentInstance = statusEffectInstance;
        return original.call(instance, context, textRenderer, description, duration, x, y, ambient, width);
    }

    @ModifyArg(method = "drawStatusEffectBackgrounds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"),index = 1)
    protected Identifier beaconated$renderStatusEffectOverlay(Identifier texture, @Local(argsOnly = true) boolean ambient) {
        if (beaconated$currentInstance != null && beaconated$currentInstance.equals(BeaconatedEffects.SOLIDIFIED_HEART))
            return ambient ? PENDANT_AMBIENT_BACKGROUND_TEXTURE : PENDANT_BACKGROUND_TEXTURE;
        return texture;
    }
}