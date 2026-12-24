package com.grahambartley.heistcraft.vault.kit.hook;

import com.grahambartley.heistcraft.vault.bag.Burden;
import com.grahambartley.shared.grapple.api.GrappleEnding;

public final class GrapplingHookRules {

  public static final double RANGE = 24.0;
  public static final int USES = 64;
  public static final int COOLDOWN_TICKS = 40;
  static final int TICKS_BETWEEN_CLANKS = 10;
  private static final int ROOM_TO_THE_EAR = 2;
  private static final double TOP_SPEED = 2.0;
  private static final double ACCELERATION = 0.5;

  private GrapplingHookRules() {}

  static double topSpeed(final Burden burden) {
    return TOP_SPEED * share(burden);
  }

  static double acceleration(final Burden burden) {
    return ACCELERATION * share(burden);
  }

  static boolean costsAUse(final GrappleEnding ending) {
    return ending != GrappleEnding.BLOCKED && ending != GrappleEnding.OUT_OF_TIME;
  }

  static boolean isSpent(final int damage, final int uses) {
    return damage >= uses;
  }

  static int heardWithin(final double range) {
    return (int) Math.ceil(range) + ROOM_TO_THE_EAR;
  }

  static boolean clanksAgain(final int lastTick, final int tick) {
    return tick - lastTick >= TICKS_BETWEEN_CLANKS;
  }

  private static double share(final Burden burden) {
    return 1.0 + burden.speedLost();
  }
}
