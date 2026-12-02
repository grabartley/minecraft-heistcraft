package com.grahambartley.heistcraft.structure;

import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;

@FunctionalInterface
public interface DoorOpeningListener {

  void opened(ServerWorld world, DoorStructure structure, Entity opener);
}
