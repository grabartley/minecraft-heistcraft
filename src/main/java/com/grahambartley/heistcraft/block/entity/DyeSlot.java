package com.grahambartley.heistcraft.block.entity;

import com.grahambartley.heistcraft.dye.DoorDye;
import net.minecraft.nbt.NbtCompound;

public final class DyeSlot {

  public static final String DYE_KEY = "dye";

  private DoorDye dye = DoorDye.UNDYED;

  public DoorDye dye() {
    return dye;
  }

  public boolean set(final DoorDye newDye) {
    final boolean changed = dye != newDye;
    dye = newDye;
    return changed;
  }

  public void write(final NbtCompound nbt) {
    nbt.putString(DYE_KEY, dye.asString());
  }

  public boolean read(final NbtCompound nbt) {
    return set(DoorDye.named(nbt.getString(DYE_KEY)));
  }
}
