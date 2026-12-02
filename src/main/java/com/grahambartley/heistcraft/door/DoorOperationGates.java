package com.grahambartley.heistcraft.door;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorOperationGates {

  private static final DoorOperationGates SHARED = new DoorOperationGates();

  private final List<DoorOperationGate> gates = new CopyOnWriteArrayList<>();
  private boolean ungated;

  public static DoorOperationGates shared() {
    return SHARED;
  }

  public void register(final DoorOperationGate gate) {
    gates.add(Objects.requireNonNull(gate, "gate"));
  }

  public void ungated(final Runnable operation) {
    ungated = true;
    try {
      operation.run();
    } finally {
      ungated = false;
    }
  }

  public boolean allowsOpening(final ServerWorld world, final BlockPos pos) {
    if (ungated) {
      return true;
    }
    for (final DoorOperationGate gate : gates) {
      if (!gate.allowsOpening(world, pos)) {
        return false;
      }
    }
    return true;
  }
}
