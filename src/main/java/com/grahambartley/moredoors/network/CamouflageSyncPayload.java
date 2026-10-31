package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.camouflage.CamouflageBroadcaster;
import com.grahambartley.moredoors.camouflage.CamouflageEntry;
import java.util.List;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CamouflageSyncPayload(boolean replacesEverything, List<CamouflageEntry> entries)
    implements CustomPayload {

  public static final CustomPayload.Id<CamouflageSyncPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "sync_camouflage"));

  public static final PacketCodec<PacketByteBuf, CamouflageSyncPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          CamouflageSyncPayload::replacesEverything,
          CamouflageEntry.PACKET_CODEC.collect(
              PacketCodecs.toList(CamouflageBroadcaster.MOST_CELLS_IN_ONE_PACKET)),
          CamouflageSyncPayload::entries,
          CamouflageSyncPayload::new);

  public CamouflageSyncPayload {
    entries = List.copyOf(entries);
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
