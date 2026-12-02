package com.grahambartley.heistcraft.vault.deed;

public final class DeedRules {

  private static final float WHOLE = 100.0f;

  private DeedRules() {}

  public static boolean rolled(final boolean enabled, final int chancePercent, final float roll) {
    return enabled && roll * WHOLE < chancePercent;
  }

  public static Verdict judge(
      final boolean enabled,
      final boolean ownVault,
      final boolean quiet,
      final boolean confirming) {
    if (!enabled) {
      return Verdict.DISABLED;
    }
    if (!ownVault) {
      return Verdict.WRONG_VAULT;
    }
    if (!quiet) {
      return Verdict.NOT_QUIET;
    }
    return confirming ? Verdict.RETIRE : Verdict.ASK_TO_CONFIRM;
  }

  public enum Verdict {
    DISABLED("heistcraft.deed.disabled"),
    WRONG_VAULT("heistcraft.deed.wrong_vault"),
    NOT_QUIET("heistcraft.deed.not_quiet"),
    ASK_TO_CONFIRM("heistcraft.deed.confirm"),
    RETIRE("heistcraft.deed.retired");

    private final String messageKey;

    Verdict(final String messageKey) {
      this.messageKey = messageKey;
    }

    public String messageKey() {
      return messageKey;
    }
  }
}
