package com.grahambartley.moredoors.door;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

@FunctionalInterface
public interface DoorOperationGate {

  boolean allowsOpening(ServerWorld world, BlockPos pos);
}
