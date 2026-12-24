package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record GlassCutPayload(
    int cutter, BlockPos pos, Direction side, float depth, int needed, int ticks)
    implements CustomPayload {

  public static final CustomPayload.Id<GlassCutPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "glass_cut"));

  public static final PacketCodec<PacketByteBuf, GlassCutPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          GlassCutPayload::cutter,
          BlockPos.PACKET_CODEC,
          GlassCutPayload::pos,
          Direction.PACKET_CODEC,
          GlassCutPayload::side,
          PacketCodecs.FLOAT,
          GlassCutPayload::depth,
          PacketCodecs.VAR_INT,
          GlassCutPayload::needed,
          PacketCodecs.VAR_INT,
          GlassCutPayload::ticks,
          GlassCutPayload::new);

  public static GlassCutPayload ended(final int cutter) {
    return new GlassCutPayload(cutter, BlockPos.ORIGIN, Direction.UP, 0.0f, 0, 0);
  }

  public boolean over() {
    return needed <= 0;
  }

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
