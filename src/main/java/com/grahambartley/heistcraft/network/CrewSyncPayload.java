package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.crew.CrewMate;
import java.util.List;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CrewSyncPayload(List<CrewMate> mates) implements CustomPayload {

  public static final CustomPayload.Id<CrewSyncPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "crew_sync"));

  public static final CrewSyncPayload NO_CREW = new CrewSyncPayload(List.of());

  public static final PacketCodec<PacketByteBuf, CrewSyncPayload> CODEC =
      PacketCodec.tuple(
          CrewMate.PACKET_CODEC.collect(PacketCodecs.toList()),
          CrewSyncPayload::mates,
          CrewSyncPayload::new);

  public CrewSyncPayload {
    mates = List.copyOf(mates);
  }

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
