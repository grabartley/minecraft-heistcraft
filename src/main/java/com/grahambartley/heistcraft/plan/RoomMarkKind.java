package com.grahambartley.heistcraft.plan;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.util.StringIdentifiable;

public enum RoomMarkKind implements StringIdentifiable {
  DOOR,
  BOX,
  GUARD_POST,
  BELL_PULL,
  TRIPWIRE;

  public static final Codec<RoomMarkKind> CODEC =
      StringIdentifiable.createCodec(RoomMarkKind::values);

  @Override
  public String asString() {
    return name().toLowerCase(Locale.ROOT);
  }
}
