package com.grahambartley.heistcraft.alarm;

import com.grahambartley.heistcraft.knock.TickCooldowns;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;

public final class AlarmCooldowns {

  private static final TickCooldowns<GlobalPos> RINGING = new TickCooldowns<>();

  private AlarmCooldowns() {}

  public static boolean tryRing(final ServerWorld world, final BlockPos anchor, final int ticks) {
    return RINGING.tryStart(
        GlobalPos.create(world.getRegistryKey(), anchor), world.getTime(), ticks);
  }
}
