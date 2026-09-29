package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.lock.PickControl;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PickControlPayload(int syncId, PickControl control) implements CustomPayload {

  public static final CustomPayload.Id<PickControlPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "pick_control"));

  public static final PacketCodec<PacketByteBuf, PickControl> CONTROL_CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          PickControl::pin,
          PacketCodecs.VAR_INT,
          PickControl::tension,
          PacketCodecs.VAR_INT,
          PickControl::lift,
          PickControl::new);

  public static final PacketCodec<PacketByteBuf, PickControlPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          PickControlPayload::syncId,
          CONTROL_CODEC,
          PickControlPayload::control,
          PickControlPayload::new);

  public PickControlPayload {
    control = control == null ? PickControl.RESTING : control;
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
