package com.grahambartley.heistcraft.crew;

import java.util.Locale;

public enum CrewOutcome {
  CREATED(true),
  INVITED(true),
  JOINED(true),
  LEFT(true),
  DISBANDED(true),
  KICKED(true),
  COMMITTED(true),
  ALREADY_IN_CREW(false),
  NOT_IN_CREW(false),
  NOT_LEADER(false),
  TARGET_IS_SELF(false),
  TARGET_IN_CREW(false),
  TARGET_NOT_IN_CREW(false),
  CREW_FULL(false),
  NO_SUCH_CREW(false),
  NOT_INVITED(false),
  ROLE_FOR_STRANGER(false);

  private final boolean succeeded;

  CrewOutcome(final boolean succeeded) {
    this.succeeded = succeeded;
  }

  public boolean succeeded() {
    return succeeded;
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT);
  }
}
