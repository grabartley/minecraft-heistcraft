package com.grahambartley.heistcraft.vault.loot;

public enum BoxAccess {
  OPEN(null),
  EMPTY_SHELL("heistcraft.deposit_box.no_vault"),
  NEEDS_QUIET_RUN("heistcraft.deposit_box.needs_quiet_run"),
  LOCKER_SHUT("heistcraft.deposit_box.locker_shut");

  private final String refusalKey;

  BoxAccess(final String refusalKey) {
    this.refusalKey = refusalKey;
  }

  public String refusalKey() {
    return refusalKey;
  }

  public static BoxAccess judge(final Viewer viewer, final DepositBoxKind kind) {
    if (viewer.exempt()) {
      return OPEN;
    }
    if (kind == DepositBoxKind.LOCKER && !viewer.alarmed()) {
      return LOCKER_SHUT;
    }
    if (viewer.ownRoll()) {
      return OPEN;
    }
    if (viewer.retired()) {
      return EMPTY_SHELL;
    }
    return kind == DepositBoxKind.BONUS && !viewer.quietRun() ? NEEDS_QUIET_RUN : OPEN;
  }

  public record Viewer(
      boolean ownRoll, boolean exempt, boolean retired, boolean quietRun, boolean alarmed) {}
}
