package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PickFinish;
import java.util.Optional;

public final class PickReadout {

  public static final String HINT_KEY = "more-doors.screen.lockpicking.hint";
  public static final String AIM_KEY = "more-doors.screen.lockpicking.aim";
  public static final String STUCK_KEY = "more-doors.screen.lockpicking.stuck";
  public static final String UNLOCKED_KEY = "more-doors.screen.lockpicking.unlocked";
  public static final String SNAPPED_KEY = "more-doors.screen.lockpicking.snapped";

  private PickReadout() {}

  public static String labelKey(final PickFinish finish, final boolean stuck) {
    return switch (finish) {
      case UNLOCKED -> UNLOCKED_KEY;
      case SNAPPED -> SNAPPED_KEY;
      case NONE -> stuck ? STUCK_KEY : AIM_KEY;
    };
  }

  public static Optional<LockpickingSheet> finishBadge(final PickFinish finish) {
    return switch (finish) {
      case UNLOCKED -> Optional.of(LockpickingSheet.OPENED);
      case SNAPPED -> Optional.of(LockpickingSheet.FAILED);
      case NONE -> Optional.empty();
    };
  }
}
