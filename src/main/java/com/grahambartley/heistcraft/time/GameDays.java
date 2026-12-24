package com.grahambartley.heistcraft.time;

import net.minecraft.world.World;

public final class GameDays {

  public static final long TICKS_PER_DAY = 24000L;

  private GameDays() {}

  public static long today(final World world) {
    return dayOf(world.getTimeOfDay());
  }

  static long dayOf(final long timeOfDay) {
    return timeOfDay / TICKS_PER_DAY;
  }
}
