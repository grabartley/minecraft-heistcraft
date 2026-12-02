package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public record PickingSyncPayload(List<UUID> pickers) implements CustomPayload {

  public static final int MOST_PICKERS_IN_ONE_PACKET = 256;

  public static final CustomPayload.Id<PickingSyncPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "sync_picking"));

  public static final PacketCodec<PacketByteBuf, PickingSyncPayload> CODEC =
      PacketCodec.tuple(
          Uuids.PACKET_CODEC.collect(PacketCodecs.toList(MOST_PICKERS_IN_ONE_PACKET)),
          PickingSyncPayload::pickers,
          PickingSyncPayload::new);

  public PickingSyncPayload {
    if (pickers == null) {
      throw new IllegalArgumentException("A picking sync needs a list, even an empty one");
    }
    pickers = List.copyOf(pickers);
  }

  public static PickingSyncPayload of(final Set<UUID> pickers) {
    return new PickingSyncPayload(pickers.stream().limit(MOST_PICKERS_IN_ONE_PACKET).toList());
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
