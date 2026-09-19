package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PickPinPayload(int syncId, int pin, int position) implements CustomPayload {

  public PickPinPayload {
    position = Math.clamp((long) position, 0, PuzzleDifficulty.TRACK_LENGTH);
  }

  public static final CustomPayload.Id<PickPinPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "pick_pin"));

  public static final PacketCodec<PacketByteBuf, PickPinPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          PickPinPayload::syncId,
          PacketCodecs.VAR_INT,
          PickPinPayload::pin,
          PacketCodecs.VAR_INT,
          PickPinPayload::position,
          PickPinPayload::new);

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
