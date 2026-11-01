package com.grahambartley.moredoors.lock;

import net.minecraft.item.Item;

public class LockpickItem extends Item {

  public static final int PICKS_BEFORE_IT_SNAPS = 24;

  public LockpickItem(final Settings settings) {
    super(settings.maxDamage(PICKS_BEFORE_IT_SNAPS));
  }

  public boolean scrapes() {
    return true;
  }
}
