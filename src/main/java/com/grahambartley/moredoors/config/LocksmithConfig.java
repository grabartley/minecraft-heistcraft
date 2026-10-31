package com.grahambartley.moredoors.config;

public record LocksmithConfig(
    boolean locksmithEnabled, boolean keyCopyEnabled, int keyCopyEmeralds) {

  public static final boolean DEFAULT_LOCKSMITH_ENABLED = true;
  public static final boolean DEFAULT_KEY_COPY_ENABLED = true;
  public static final int DEFAULT_KEY_COPY_EMERALDS = 1;
  public static final int LOWEST_KEY_COPY_EMERALDS = 1;
  public static final int HIGHEST_KEY_COPY_EMERALDS = 16;

  public static final LocksmithConfig DEFAULT =
      new LocksmithConfig(
          DEFAULT_LOCKSMITH_ENABLED, DEFAULT_KEY_COPY_ENABLED, DEFAULT_KEY_COPY_EMERALDS);

  public LocksmithConfig {
    keyCopyEmeralds =
        Math.clamp(keyCopyEmeralds, LOWEST_KEY_COPY_EMERALDS, HIGHEST_KEY_COPY_EMERALDS);
  }

  public LocksmithConfig withLocksmithEnabled(final boolean updated) {
    return new LocksmithConfig(updated, keyCopyEnabled, keyCopyEmeralds);
  }

  public LocksmithConfig withKeyCopyEnabled(final boolean updated) {
    return new LocksmithConfig(locksmithEnabled, updated, keyCopyEmeralds);
  }

  public LocksmithConfig withKeyCopyEmeralds(final int updated) {
    return new LocksmithConfig(locksmithEnabled, keyCopyEnabled, updated);
  }
}
