package com.grahambartley.moredoors.tools.structures.vaults;

import com.grahambartley.moredoors.tools.structures.world.Pools;

@FunctionalInterface
public interface Vault {

  Pools build();
}
