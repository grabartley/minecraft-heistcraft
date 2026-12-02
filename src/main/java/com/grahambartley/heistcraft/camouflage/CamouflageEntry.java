package com.grahambartley.heistcraft.camouflage;

import java.util.List;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.BlockPos;

public record CamouflageEntry(BlockPos origin, List<CamouflageCell> cells) {

  public static final int MOST_CELLS = 4096;

  public static final PacketCodec<PacketByteBuf, CamouflageEntry> PACKET_CODEC =
      PacketCodec.tuple(
          BlockPos.PACKET_CODEC,
          CamouflageEntry::origin,
          CamouflageCell.PACKET_CODEC.collect(PacketCodecs.toList(MOST_CELLS)),
          CamouflageEntry::cells,
          CamouflageEntry::new);

  public CamouflageEntry {
    if (origin == null) {
      throw new IllegalArgumentException("A camouflage entry needs its door's origin");
    }
    cells = List.copyOf(cells);
  }

  public static CamouflageEntry removed(final BlockPos origin) {
    return new CamouflageEntry(origin, List.of());
  }

  public boolean isRemoval() {
    return cells.isEmpty();
  }
}
