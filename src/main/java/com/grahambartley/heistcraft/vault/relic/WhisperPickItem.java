package com.grahambartley.heistcraft.vault.relic;

import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.lock.pick.LockpickItem;

public final class WhisperPickItem extends LockpickItem {

  public WhisperPickItem(final Settings settings) {
    super(settings, PickTier.DIAMOND, PICKS_BEFORE_IT_SNAPS);
  }

  @Override
  public boolean scrapes() {
    return false;
  }
}
