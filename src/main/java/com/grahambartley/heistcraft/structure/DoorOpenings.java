package com.grahambartley.heistcraft.structure;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;

public final class DoorOpenings {

  private static final DoorOpenings SHARED = new DoorOpenings();

  private final List<DoorOpeningListener> listeners = new CopyOnWriteArrayList<>();

  public static DoorOpenings shared() {
    return SHARED;
  }

  public void register(final DoorOpeningListener listener) {
    listeners.add(Objects.requireNonNull(listener, "listener"));
  }

  public void opened(final ServerWorld world, final DoorStructure structure, final Entity opener) {
    listeners.forEach(listener -> listener.opened(world, structure, opener));
  }
}
