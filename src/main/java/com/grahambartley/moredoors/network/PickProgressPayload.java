package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.lock.PinOutcome;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PickProgressPayload(int pinsSet, PinOutcome outcome) implements CustomPayload {

  public static final CustomPayload.Id<PickProgressPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "pick_progress"));

  public static final PacketCodec<PacketByteBuf, PickProgressPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          PickProgressPayload::pinsSet,
          PacketCodecs.VAR_INT.xmap(PickProgressPayload::outcomeOf, PinOutcome::ordinal),
          PickProgressPayload::outcome,
          PickProgressPayload::new);

  public PickProgressPayload {
    if (outcome == null) {
      throw new IllegalArgumentException("Progress always reports what the pin did");
    }
    pinsSet = Math.max(pinsSet, 0);
  }

  static PinOutcome outcomeOf(final int ordinal) {
    final PinOutcome[] outcomes = PinOutcome.values();
    if (ordinal < 0 || ordinal >= outcomes.length) {
      throw new IllegalArgumentException("Unknown pin outcome: " + ordinal);
    }
    return outcomes[ordinal];
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
