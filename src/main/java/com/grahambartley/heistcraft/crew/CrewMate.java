package com.grahambartley.heistcraft.crew;

import java.util.UUID;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Uuids;

public record CrewMate(UUID id, String name, CrewState state) {

  public static final PacketCodec<PacketByteBuf, CrewMate> PACKET_CODEC =
      PacketCodec.tuple(
          Uuids.PACKET_CODEC,
          CrewMate::id,
          PacketCodecs.STRING,
          CrewMate::name,
          PacketCodecs.indexed(index -> CrewState.values()[index], CrewState::ordinal),
          CrewMate::state,
          CrewMate::new);
}
