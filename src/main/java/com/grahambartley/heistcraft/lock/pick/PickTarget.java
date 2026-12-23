package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.lock.DoorLock;
import java.util.Optional;

public interface PickTarget {

  Optional<DoorLock> asLock();

  boolean isPickable();

  void spring();

  default int picksNeeded() {
    return 1;
  }
}
