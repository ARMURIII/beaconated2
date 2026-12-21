package com.thatoneaiguy.beaconated.network;

import com.thatoneaiguy.beaconated.Beaconated;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

public record ItemJugglingTargetPayload(UUID id, Vec3d pos, Vec3d velocity) implements CustomPayload {
    public static final Id<ItemJugglingTargetPayload> ID =
            new Id<>(Beaconated.id("item_juggling"));
    public static final PacketCodec<RegistryByteBuf, ItemJugglingTargetPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    ItemJugglingTargetPayload::id,
                    Vec3d.PACKET_CODEC,
                    ItemJugglingTargetPayload::pos,
                    Vec3d.PACKET_CODEC,
                    ItemJugglingTargetPayload::velocity,
                    ItemJugglingTargetPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
