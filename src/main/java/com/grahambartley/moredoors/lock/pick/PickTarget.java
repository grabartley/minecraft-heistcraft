package com.grahambartley.moredoors.lock.pick;

import com.grahambartley.moredoors.lock.DoorLock;
import java.util.Optional;

public interface PickTarget {

  Optional<DoorLock> asLock();

  boolean isPickable();

  void spring();
}
