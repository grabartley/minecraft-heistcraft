package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import java.util.Set;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record GuardMarksPayload(Set<Integer> entityIds) implements CustomPayload {

  public static final CustomPayload.Id<GuardMarksPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "guard_marks"));

  public static final GuardMarksPayload NONE = new GuardMarksPayload(Set.of());

  public static final PacketCodec<PacketByteBuf, GuardMarksPayload> CODEC =
      PacketCodecs.VAR_INT
          .collect(PacketCodecs.toList())
          .<PacketByteBuf>cast()
          .xmap(
              ids -> new GuardMarksPayload(Set.copyOf(ids)),
              payload -> List.copyOf(payload.entityIds()));

  public GuardMarksPayload {
    entityIds = Set.copyOf(entityIds);
  }

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
