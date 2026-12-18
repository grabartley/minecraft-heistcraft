package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.disguise.CoverState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CoverPayload(CoverState state, int suspicion) implements CustomPayload {

  public static final CustomPayload.Id<CoverPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "cover"));

  public static final CoverPayload NONE = new CoverPayload(CoverState.NONE, 0);

  public static final PacketCodec<PacketByteBuf, CoverPayload> CODEC =
      PacketCodec.of(CoverPayload::write, CoverPayload::read);

  private void write(final PacketByteBuf buf) {
    buf.writeEnumConstant(state);
    buf.writeVarInt(suspicion);
  }

  private static CoverPayload read(final PacketByteBuf buf) {
    return new CoverPayload(buf.readEnumConstant(CoverState.class), buf.readVarInt());
  }

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
