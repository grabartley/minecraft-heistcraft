package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PutBodyDownPayload() implements CustomPayload {

  public static final PutBodyDownPayload INSTANCE = new PutBodyDownPayload();

  public static final CustomPayload.Id<PutBodyDownPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "put_body_down"));

  public static final PacketCodec<PacketByteBuf, PutBodyDownPayload> CODEC =
      PacketCodec.unit(INSTANCE);

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
