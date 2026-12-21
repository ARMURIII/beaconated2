package com.thatoneaiguy.beaconated.network;

import com.eightsidedsquare.zine.common.util.network.PacketCodecUtil;
import com.thatoneaiguy.beaconated.Beaconated;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Hand;
import net.minecraft.util.Uuids;

import java.util.List;
import java.util.UUID;

public record ReapingTargetPayload(List<UUID> entities, Hand hand) implements CustomPayload {
    public static final Id<ReapingTargetPayload> ID =
            new Id<>(Beaconated.id("reaping"));
    public static final PacketCodec<RegistryByteBuf, ReapingTargetPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC.collect(PacketCodecs.toList()),
                    ReapingTargetPayload::entities,
                    PacketCodecUtil.enumPacketCodec(Hand.values()),
                    ReapingTargetPayload::hand,
                    ReapingTargetPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
