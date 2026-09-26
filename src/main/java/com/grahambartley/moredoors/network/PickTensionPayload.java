package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PickTensionPayload(int syncId, int position, boolean held) implements CustomPayload {

  public static final CustomPayload.Id<PickTensionPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "pick_tension"));

  public static final PacketCodec<PacketByteBuf, PickTensionPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          PickTensionPayload::syncId,
          PacketCodecs.VAR_INT,
          PickTensionPayload::position,
          PacketCodecs.BOOL,
          PickTensionPayload::held,
          PickTensionPayload::new);

  public PickTensionPayload {
    position = Math.clamp((long) position, 0, PuzzleDifficulty.TRACK_LENGTH);
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
