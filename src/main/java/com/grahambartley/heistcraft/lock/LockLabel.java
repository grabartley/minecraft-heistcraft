package com.grahambartley.heistcraft.lock;

import java.util.Locale;
import java.util.UUID;

public final class LockLabel {

  public static final int LENGTH = 6;
  public static final String PREFIX = "#";

  private LockLabel() {}

  public static String shortIdOf(final UUID id) {
    if (id == null) {
      throw new IllegalArgumentException("A lock label needs an id to shorten");
    }
    final String digits = id.toString().replace("-", "");
    return PREFIX + digits.substring(0, LENGTH).toUpperCase(Locale.ROOT);
  }
}
