package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.lock.LockOutcome;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.util.StringIdentifiable;

public enum LockAction implements StringIdentifiable {
  FITTED("fitted"),
  LOCKED("locked"),
  UNLOCKED("unlocked");

  public static final Codec<LockAction> CODEC = StringIdentifiable.createCodec(LockAction::values);

  private final String name;

  LockAction(final String name) {
    this.name = name;
  }

  public static Optional<LockAction> of(final LockOutcome outcome) {
    return switch (outcome) {
      case FITTED -> Optional.of(FITTED);
      case LOCKED -> Optional.of(LOCKED);
      case UNLOCKED -> Optional.of(UNLOCKED);
      default -> Optional.empty();
    };
  }

  @Override
  public String asString() {
    return name;
  }
}
