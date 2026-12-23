package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.lock.DoorLock;
import java.util.Optional;
import net.minecraft.server.network.ServerPlayerEntity;

public interface PickTarget {

  Optional<DoorLock> asLock();

  boolean isPickable();

  void spring(ServerPlayerEntity picker);

  default int picksNeeded() {
    return 1;
  }
}
