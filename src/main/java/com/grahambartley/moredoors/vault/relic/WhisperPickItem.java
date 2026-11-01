package com.grahambartley.moredoors.vault.relic;

import com.grahambartley.moredoors.lock.LockpickItem;

public final class WhisperPickItem extends LockpickItem {

  public WhisperPickItem(final Settings settings) {
    super(settings);
  }

  @Override
  public boolean scrapes() {
    return false;
  }
}
