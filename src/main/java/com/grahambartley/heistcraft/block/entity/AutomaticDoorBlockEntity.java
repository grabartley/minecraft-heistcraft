package com.grahambartley.heistcraft.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class AutomaticDoorBlockEntity extends SlidingDoorBlockEntity {

  private long lastPlayerSeen = Long.MIN_VALUE;

  public AutomaticDoorBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.automaticDoor(), pos, state);
  }

  public void sawPlayerAt(final long tick) {
    lastPlayerSeen = tick;
  }

  public boolean noPlayerSince(final long tick, final long ticks) {
    return lastPlayerSeen == Long.MIN_VALUE || tick - lastPlayerSeen >= ticks;
  }
}
