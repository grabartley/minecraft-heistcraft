package com.grahambartley.heistcraft.explosive;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Uuids;

public record DetonatorLink(UUID id, int linked) {

  public static final int MOST_BOMBS = 5;
  public static final double RANGE = 64.0;

  public static final Codec<DetonatorLink> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.CODEC.fieldOf("id").forGetter(DetonatorLink::id),
                      Codec.intRange(0, MOST_BOMBS)
                          .fieldOf("linked")
                          .forGetter(DetonatorLink::linked))
                  .apply(instance, DetonatorLink::new));

  public static final PacketCodec<ByteBuf, DetonatorLink> PACKET_CODEC =
      PacketCodec.tuple(
          Uuids.PACKET_CODEC,
          DetonatorLink::id,
          PacketCodecs.VAR_INT,
          DetonatorLink::linked,
          DetonatorLink::new);

  public DetonatorLink {
    linked = Math.clamp(linked, 0, MOST_BOMBS);
  }

  public static DetonatorLink fresh() {
    return new DetonatorLink(UUID.randomUUID(), 0);
  }

  public int room() {
    return MOST_BOMBS - linked;
  }

  public int taking(final int offered) {
    return Math.min(room(), Math.max(0, offered));
  }

  public DetonatorLink withLinked(final int more) {
    return new DetonatorLink(id, linked + taking(more));
  }

  public DetonatorLink fired(final int bombs) {
    return new DetonatorLink(id, linked - Math.max(0, bombs));
  }
}
