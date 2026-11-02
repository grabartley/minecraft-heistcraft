package com.grahambartley.moredoors.vault.relic;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.lock.pick.LockpickItem;

public final class WhisperPickItem extends LockpickItem {

  public WhisperPickItem(final Settings settings) {
    super(settings, PickTier.DIAMOND, PICKS_BEFORE_IT_SNAPS);
  }

  @Override
  public boolean scrapes() {
    return false;
  }
}
