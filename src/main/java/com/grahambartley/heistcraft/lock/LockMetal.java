package com.grahambartley.heistcraft.lock;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

public enum LockMetal implements StringIdentifiable {
  GOLD("gold"),
  COPPER("copper"),
  IRON("iron"),
  DIAMOND("diamond"),
  NETHERITE("netherite");

  public static final Codec<LockMetal> CODEC =
      Codec.STRING.comapFlatMap(
          name ->
              byMetal(name)
                  .map(DataResult::success)
                  .orElseGet(() -> DataResult.error(() -> "Unknown lock metal: " + name)),
          LockMetal::metal);

  public static final PacketCodec<ByteBuf, LockMetal> PACKET_CODEC =
      PacketCodecs.STRING.xmap(LockMetal::named, LockMetal::metal);

  private static final String LABEL_PREFIX = "heistcraft.lock.metal.";
  private static final String LOCK_SUFFIX = "_lock";
  private static final String KEY_SUFFIX = "_key";

  private final String metal;

  LockMetal(final String metal) {
    this.metal = metal;
  }

  public String metal() {
    return metal;
  }

  @Override
  public String asString() {
    return metal;
  }

  public Text label() {
    return Text.translatable(LABEL_PREFIX + metal);
  }

  public String lockName() {
    return metal + LOCK_SUFFIX;
  }

  public String keyName() {
    return metal + KEY_SUFFIX;
  }

  public static List<LockMetal> softestFirst() {
    return List.of(values());
  }

  public static LockMetal named(final String name) {
    return byMetal(name)
        .orElseThrow(() -> new IllegalArgumentException("Unknown lock metal: " + name));
  }

  public static Optional<LockMetal> byMetal(final String name) {
    for (final LockMetal candidate : values()) {
      if (candidate.metal.equals(name)) {
        return Optional.of(candidate);
      }
    }
    return Optional.empty();
  }
}
