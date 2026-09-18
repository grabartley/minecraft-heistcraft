package com.grahambartley.moredoors.lock;

import java.util.List;
import java.util.Optional;

public enum LockMetal {
  GOLD("gold"),
  COPPER("copper"),
  IRON("iron"),
  DIAMOND("diamond"),
  NETHERITE("netherite");

  private static final String LOCK_SUFFIX = "_lock";
  private static final String KEY_SUFFIX = "_key";

  private final String metal;

  LockMetal(final String metal) {
    this.metal = metal;
  }

  public String metal() {
    return metal;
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

  public static Optional<LockMetal> named(final String name) {
    return softestFirst().stream().filter(metal -> metal.metal().equals(name)).findFirst();
  }
}
