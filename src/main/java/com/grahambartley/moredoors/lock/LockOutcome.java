package com.grahambartley.moredoors.lock;

public enum LockOutcome {
  PASS(null),
  BUSY(null),
  FITTED("more-doors.lock.feedback.fitted"),
  ALREADY_FITTED("more-doors.lock.feedback.already_fitted"),
  BUILT_IN("more-doors.lock.feedback.built_in"),
  DISABLED("more-doors.lock.feedback.disabled"),
  NOT_LOCKABLE("more-doors.lock.feedback.not_lockable"),
  WORKED_BY_A_LEVER("more-doors.lock.feedback.worked_by_a_lever"),
  LOCKED("more-doors.lock.feedback.locked"),
  UNLOCKED("more-doors.lock.feedback.unlocked"),
  REFUSED("more-doors.lock.feedback.refused"),
  NO_KEY("more-doors.lock.feedback.no_key"),
  PICKING("more-doors.lock.feedback.picking"),
  PICK_UNPICKABLE("more-doors.lock.feedback.pick_unpickable"),
  PICKED("more-doors.lock.feedback.picked"),
  PICK_BROKEN("more-doors.lock.feedback.pick_broken"),
  PICK_GIVEN_UP("more-doors.lock.feedback.pick_given_up"),
  SEALED("more-doors.lock.feedback.sealed"),
  BOX_LOCKED("more-doors.lock.feedback.box_locked"),
  SEAL_UNPICKABLE("more-doors.lock.feedback.seal_unpickable");

  private final String translationKey;

  LockOutcome(final String translationKey) {
    this.translationKey = translationKey;
  }

  public LockOutcome onSealedDoor() {
    return switch (this) {
      case REFUSED, NO_KEY -> SEALED;
      case PICK_UNPICKABLE -> SEAL_UNPICKABLE;
      default -> this;
    };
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
