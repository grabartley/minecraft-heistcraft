package com.grahambartley.heistcraft.camouflage;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.BlockPos;

public record CamouflageCell(BlockPos closed, BlockPos open, BlockState look) {

  public static final PacketCodec<PacketByteBuf, CamouflageCell> PACKET_CODEC =
      PacketCodec.tuple(
          BlockPos.PACKET_CODEC,
          CamouflageCell::closed,
          BlockPos.PACKET_CODEC,
          CamouflageCell::open,
          PacketCodecs.entryOf(Block.STATE_IDS).cast(),
          CamouflageCell::look,
          CamouflageCell::new);
}
