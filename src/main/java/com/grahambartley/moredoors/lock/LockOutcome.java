package com.grahambartley.moredoors.lock;

public enum LockOutcome {
  PASS(null),
  FITTED("more-doors.lock.feedback.fitted"),
  ALREADY_FITTED("more-doors.lock.feedback.already_fitted"),
  DISABLED("more-doors.lock.feedback.disabled"),
  NOT_LOCKABLE("more-doors.lock.feedback.not_lockable"),
  LOCKED("more-doors.lock.feedback.locked"),
  UNLOCKED("more-doors.lock.feedback.unlocked"),
  REFUSED("more-doors.lock.feedback.refused"),
  NO_KEY("more-doors.lock.feedback.no_key");

  private final String translationKey;

  LockOutcome(final String translationKey) {
    this.translationKey = translationKey;
  }

  public boolean speaks() {
    return translationKey != null;
  }

  public String translationKey() {
    if (translationKey == null) {
      throw new IllegalStateException(this + " has nothing to say to the player");
    }
    return translationKey;
  }
}
