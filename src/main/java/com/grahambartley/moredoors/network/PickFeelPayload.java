package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.lock.PinFeel;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PickFeelPayload(PinFeel feel, float settle, int pinsSet) implements CustomPayload {

  public static final CustomPayload.Id<PickFeelPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "pick_feel"));

  public static final PacketCodec<PacketByteBuf, PickFeelPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.STRING.xmap(PickFeelPayload::feelOf, PinFeel::name),
          PickFeelPayload::feel,
          PacketCodecs.FLOAT,
          PickFeelPayload::settle,
          PacketCodecs.VAR_INT,
          PickFeelPayload::pinsSet,
          PickFeelPayload::new);

  public PickFeelPayload {
    if (feel == null) {
      throw new IllegalArgumentException("The pick always feels like something");
    }
    settle = Math.clamp(settle, 0.0f, 1.0f);
    pinsSet = Math.max(pinsSet, 0);
  }

  static PinFeel feelOf(final String name) {
    for (final PinFeel feel : PinFeel.values()) {
      if (feel.name().equals(name)) {
        return feel;
      }
    }
    throw new IllegalArgumentException("Unknown pick feel: " + name);
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
