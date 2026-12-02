package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.pick.PickFinish;
import com.grahambartley.heistcraft.lock.pick.PickPuzzle;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PickFeelPayload(int turn, float strain, boolean stuck, PickFinish finish)
    implements CustomPayload {

  public static final CustomPayload.Id<PickFeelPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "pick_feel"));

  public static final PacketCodec<PacketByteBuf, PickFeelPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          PickFeelPayload::turn,
          PacketCodecs.FLOAT,
          PickFeelPayload::strain,
          PacketCodecs.BOOL,
          PickFeelPayload::stuck,
          PacketCodecs.STRING.xmap(PickFeelPayload::finishOf, PickFinish::name),
          PickFeelPayload::finish,
          PickFeelPayload::new);

  public PickFeelPayload {
    if (finish == null) {
      throw new IllegalArgumentException("An attempt is always finished one way or still going");
    }
    turn = Math.clamp((long) turn, 0, PickPuzzle.OPEN_TURN);
    strain = Math.clamp(strain, 0.0f, 1.0f);
  }

  static PickFinish finishOf(final String name) {
    for (final PickFinish finish : PickFinish.values()) {
      if (finish.name().equals(name)) {
        return finish;
      }
    }
    throw new IllegalArgumentException("Unknown pick finish: " + name);
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
