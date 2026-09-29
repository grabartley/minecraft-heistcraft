package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.lock.PinFeel;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PickFeelPayload(PinFeel feel, int lift, float closeness, float strain, int setMask)
    implements CustomPayload {

  public static final CustomPayload.Id<PickFeelPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "pick_feel"));

  public static final PacketCodec<PacketByteBuf, PickFeelPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.STRING.xmap(PickFeelPayload::feelOf, PinFeel::name),
          PickFeelPayload::feel,
          PacketCodecs.VAR_INT,
          PickFeelPayload::lift,
          PacketCodecs.FLOAT,
          PickFeelPayload::closeness,
          PacketCodecs.FLOAT,
          PickFeelPayload::strain,
          PacketCodecs.VAR_INT,
          PickFeelPayload::setMask,
          PickFeelPayload::new);

  public PickFeelPayload {
    if (feel == null) {
      throw new IllegalArgumentException("The pick always feels like something");
    }
    lift = Math.clamp((long) lift, 0, PuzzleDifficulty.LIFT_TOP);
    closeness = Math.clamp(closeness, 0.0f, 1.0f);
    strain = Math.clamp(strain, 0.0f, 1.0f);
    setMask &= (1 << PuzzleDifficulty.MOST_PINS) - 1;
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
