package com.grahambartley.moredoors.lock;

import java.util.Optional;

public interface PickTarget {

  Optional<DoorLock> asLock();

  boolean isPickable();

  void spring();
}
