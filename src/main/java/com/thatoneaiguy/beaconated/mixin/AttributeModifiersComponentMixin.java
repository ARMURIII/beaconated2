package com.thatoneaiguy.beaconated.mixin;

import com.mojang.serialization.MapCodec;
import com.thatoneaiguy.beaconated.items.VibraniumScythe;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.MixinIntrinsics;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(AttributeModifiersComponent.Display.Type.class)
public enum AttributeModifiersComponentMixin {
    BEACONATED_PENDANT("pendant", MixinIntrinsics.currentEnumOrdinal(), VibraniumScythe.Pendant.CODEC, VibraniumScythe.Pendant.PACKET_CODEC);

    @Shadow
    AttributeModifiersComponentMixin(String id, int index, MapCodec<? extends AttributeModifiersComponent.Display> codec, PacketCodec<RegistryByteBuf, ? extends AttributeModifiersComponent.Display> packetCodec) {
    }
}
