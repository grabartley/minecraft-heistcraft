package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.util.StringIdentifiable;

public enum BoxLock implements StringIdentifiable {
  NONE(null),
  GOLD(LockMetal.GOLD),
  COPPER(LockMetal.COPPER),
  IRON(LockMetal.IRON),
  DIAMOND(LockMetal.DIAMOND),
  TWIN(null);

  private final LockMetal metal;

  BoxLock(final LockMetal metal) {
    this.metal = metal;
  }

  public static BoxLock of(final LockMetal metal) {
    return switch (metal) {
      case GOLD -> GOLD;
      case COPPER -> COPPER;
      case IRON -> IRON;
      case DIAMOND, NETHERITE -> DIAMOND;
    };
  }

  public Optional<LockMetal> metal() {
    return Optional.ofNullable(metal);
  }

  @Override
  public String asString() {
    return name().toLowerCase(Locale.ROOT);
  }
}
