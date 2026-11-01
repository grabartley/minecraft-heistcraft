package com.grahambartley.moredoors.vault.loot;

public enum BoxAccess {
  OPEN(null),
  EMPTY_SHELL("more-doors.deposit_box.no_vault"),
  SHARE_SPENT("more-doors.deposit_box.share_spent"),
  NEEDS_CLEAN_RUN("more-doors.deposit_box.needs_clean_run");

  private final String refusalKey;

  BoxAccess(final String refusalKey) {
    this.refusalKey = refusalKey;
  }

  public String refusalKey() {
    return refusalKey;
  }

  public static BoxAccess judge(final Viewer viewer, final DepositBoxKind kind) {
    if (viewer.ownRoll() || viewer.exempt()) {
      return OPEN;
    }
    if (viewer.retired()) {
      return EMPTY_SHELL;
    }
    if (viewer.shareTaken() && !viewer.inThisRun()) {
      return SHARE_SPENT;
    }
    return kind == DepositBoxKind.BONUS && !viewer.cleanRun() ? NEEDS_CLEAN_RUN : OPEN;
  }

  public record Viewer(
      boolean ownRoll,
      boolean exempt,
      boolean retired,
      boolean shareTaken,
      boolean inThisRun,
      boolean cleanRun) {}
}
