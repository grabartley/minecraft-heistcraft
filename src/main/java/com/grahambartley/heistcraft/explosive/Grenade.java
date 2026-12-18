package com.grahambartley.heistcraft.explosive;

public enum Grenade {
  FRAG("frag_grenade", 60),
  FLASHBANG("flashbang", 40),
  SMOKE("smoke_grenade", 40),
  SLEEP_GAS("sleep_gas_grenade", 40);

  private final String id;
  private final int fuseTicks;

  Grenade(final String id, final int fuseTicks) {
    this.id = id;
    this.fuseTicks = fuseTicks;
  }

  public String id() {
    return id;
  }

  public int fuseTicks() {
    return fuseTicks;
  }

  public int fuseLeft(final int heldTicks) {
    return Math.max(0, fuseTicks - Math.max(0, heldTicks));
  }

  public boolean explodes() {
    return this == FRAG || this == FLASHBANG;
  }
}
