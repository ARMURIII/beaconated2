package com.thatoneaiguy.beaconated.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.thatoneaiguy.beaconated.Beaconated;
import com.thatoneaiguy.beaconated.init.BeaconatedEffects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Environment(EnvType.CLIENT)
@Mixin(InGameHud.class)
public class InGameHudMixin {


    @Unique
    private static final Identifier PENDANT_BACKGROUND_AMBIENT_TEXTURE = Beaconated.id("hud/effect_background_ambient");
    @Unique
    private static final Identifier PENDANT_BACKGROUND_TEXTURE = Beaconated.id("hud/effect_background");

    @ModifyArg(method = "renderStatusEffectOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"))
    protected Identifier beaconated$renderStatusEffectOverlay(Identifier texture, @Local StatusEffectInstance instance) {
        if (instance.getEffectType() == BeaconatedEffects.SOLIDIFIED_HEART)
            return instance.isAmbient() ? PENDANT_BACKGROUND_AMBIENT_TEXTURE : PENDANT_BACKGROUND_TEXTURE;
        return texture;
    }
}
