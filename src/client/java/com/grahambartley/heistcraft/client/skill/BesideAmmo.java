package com.grahambartley.heistcraft.client.skill;

import com.grahambartley.shared.skills.client.api.PowerBarLook;
import com.grahambartley.shared.skills.client.api.PowerBarPlace;
import com.grahambartley.shared.skills.client.api.PowerBarSpace;
import com.grahambartley.shared.skills.client.api.PowerBarSpot;

final class BesideAmmo implements PowerBarPlace {

  private static final int HOTBAR_HALF = 91;
  private static final int GAP = 6;
  private static final int OFF_HAND_SLOT = 29;
  private static final int ATTACK_INDICATOR = 24;
  private static final int COUNTER_WIDTH = 56;
  private static final int COUNTER_HEIGHT = 37;
  private static final int ABOVE_COUNTER = 4;

  @Override
  public PowerBarSpot in(final PowerBarSpace space) {
    final int size = PowerBarLook.SLOT_SIZE;
    final int across = space.slots() * size;
    final int hotbarEnd = space.width() / 2 + HOTBAR_HALF + GAP;
    final int counterEnd = hotbarEnd + taken(space) + COUNTER_WIDTH + GAP;
    if (fits(space, counterEnd + across)) {
      return new PowerBarSpot(counterEnd, space.height() - size, true);
    }
    final int bottom = space.height() - COUNTER_HEIGHT - ABOVE_COUNTER;
    if (fits(space, hotbarEnd + across)) {
      return new PowerBarSpot(hotbarEnd, bottom - size, true);
    }
    return new PowerBarSpot(space.width() - size - EDGE, bottom - across, false);
  }

  private static boolean fits(final PowerBarSpace space, final int end) {
    return end <= space.width() - EDGE;
  }

  private static int taken(final PowerBarSpace space) {
    if (space.offHandOnRight()) {
      return OFF_HAND_SLOT;
    }
    return space.indicatorOnRight() ? ATTACK_INDICATOR : 0;
  }
}
