package com.grahambartley.heistcraft.time;

import java.util.Optional;
import net.minecraft.server.world.ServerWorld;

public final class WorldStopwatch {

  private Optional<Sample> last = Optional.empty();

  public long lap(final ServerWorld world) {
    return lap(world.getTime(), world.getTimeOfDay());
  }

  long lap(final long time, final long timeOfDay) {
    final Sample now = new Sample(time, timeOfDay);
    final long passed = last.map(now::since).orElse(0L);
    last = Optional.of(now);
    return passed;
  }

  public void reset() {
    last = Optional.empty();
  }

  private record Sample(long time, long timeOfDay) {

    private long since(final Sample before) {
      return Math.max(0L, Math.max(time - before.time, timeOfDay - before.timeOfDay));
    }
  }
}
