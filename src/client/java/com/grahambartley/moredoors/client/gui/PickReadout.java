package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.pick.PickFinish;
import java.util.Optional;

public final class PickReadout {

  public static final String HINT_KEY = "more-doors.screen.lockpicking.hint";
  public static final String AIM_KEY = "more-doors.screen.lockpicking.aim";
  public static final String STUCK_KEY = "more-doors.screen.lockpicking.stuck";
  public static final String UNLOCKED_KEY = "more-doors.screen.lockpicking.unlocked";
  public static final String SNAPPED_KEY = "more-doors.screen.lockpicking.snapped";
  public static final String RELOADING_KEY = "more-doors.screen.lockpicking.reloading";
  public static final String PICKS_KEY = "more-doors.screen.lockpicking.picks";
  public static final String LAST_PICK_KEY = "more-doors.screen.lockpicking.last_pick";
  public static final int PICKS_COLOUR = 0x404040;
  public static final int LAST_PICK_COLOUR = 0xA02010;

  private PickReadout() {}

  public static String labelKey(final PickFinish finish, final boolean stuck) {
    return switch (finish) {
      case UNLOCKED -> UNLOCKED_KEY;
      case SNAPPED -> SNAPPED_KEY;
      case RELOADING -> RELOADING_KEY;
      case NONE -> stuck ? STUCK_KEY : AIM_KEY;
    };
  }

  public static String picksKey(final int picks) {
    return picks == 1 ? LAST_PICK_KEY : PICKS_KEY;
  }

  public static int picksColour(final int picks) {
    return picks == 1 ? LAST_PICK_COLOUR : PICKS_COLOUR;
  }

  public static Optional<LockpickingSheet> finishBadge(final PickFinish finish) {
    return switch (finish) {
      case UNLOCKED -> Optional.of(LockpickingSheet.OPENED);
      case SNAPPED, RELOADING -> Optional.of(LockpickingSheet.FAILED);
      case NONE -> Optional.empty();
    };
  }
}
