package com.grahambartley.moredoors.door;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorOperationGates {

  private static final DoorOperationGates SHARED = new DoorOperationGates();

  private final List<DoorOperationGate> gates = new ArrayList<>();

  public static DoorOperationGates shared() {
    return SHARED;
  }

  public void register(final DoorOperationGate gate) {
    gates.add(Objects.requireNonNull(gate, "gate"));
  }

  public void clear() {
    gates.clear();
  }

  public boolean allowsOpening(final ServerWorld world, final BlockPos pos) {
    for (final DoorOperationGate gate : gates) {
      if (!gate.allowsOpening(world, pos)) {
        return false;
      }
    }
    return true;
  }
}
