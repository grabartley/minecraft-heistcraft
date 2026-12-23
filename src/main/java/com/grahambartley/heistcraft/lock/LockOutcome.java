package com.grahambartley.heistcraft.lock;

public enum LockOutcome {
  PASS(null),
  BUSY(null),
  FITTED("heistcraft.lock.feedback.fitted"),
  ALREADY_FITTED("heistcraft.lock.feedback.already_fitted"),
  BUILT_IN("heistcraft.lock.feedback.built_in"),
  DISABLED("heistcraft.lock.feedback.disabled"),
  NOT_LOCKABLE("heistcraft.lock.feedback.not_lockable"),
  WORKED_BY_A_LEVER("heistcraft.lock.feedback.worked_by_a_lever"),
  LOCKED("heistcraft.lock.feedback.locked"),
  UNLOCKED("heistcraft.lock.feedback.unlocked"),
  REFUSED("heistcraft.lock.feedback.refused"),
  NO_KEY("heistcraft.lock.feedback.no_key"),
  PICKING("heistcraft.lock.feedback.picking"),
  PICK_UNPICKABLE("heistcraft.lock.feedback.pick_unpickable"),
  PICKED("heistcraft.lock.feedback.picked"),
  PICK_BROKEN("heistcraft.lock.feedback.pick_broken"),
  PICK_GIVEN_UP("heistcraft.lock.feedback.pick_given_up"),
  SEALED("heistcraft.lock.feedback.sealed"),
  TWIN_LOCKED("heistcraft.lock.feedback.twin_locked"),
  BOX_LOCKED("heistcraft.lock.feedback.box_locked"),
  SEAL_UNPICKABLE("heistcraft.lock.feedback.seal_unpickable");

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
