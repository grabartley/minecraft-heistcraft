package com.grahambartley.heistcraft.gunsmith.menu;

import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;

public final class ModSlot extends TabSlot {

  private final GunModInventory mods;

  public ModSlot(
      final GunModInventory mods,
      final int index,
      final GunsmithLayout.Point at,
      final Supplier<GunsmithTab> showing) {
    super(mods, index, at, GunsmithTab.MODIFY, showing, stack -> mods.fits(index, stack));
    this.mods = mods;
  }

  public boolean available() {
    return mods.has(getIndex());
  }

  public String slotName() {
    return GunModInventory.slotName(getIndex());
  }

  @Override
  public int getMaxItemCount() {
    return 1;
  }

  @Override
  public boolean canTakeItems(final PlayerEntity player) {
    return hasStack();
  }
}
