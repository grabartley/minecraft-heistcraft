package com.grahambartley.moredoors.vault.seal;

import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.structure.DoorLeafSplit;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class SealedDoors {

  private SealedDoors() {}

  public static Optional<DoorStructure> grow(
      final ServerWorld world, final BlockPos pos, final BlockState seed) {
    world.setBlockState(pos, Blocks.AIR.getDefaultState());
    final int width = seed.get(SealedDoorSeedBlock.WIDTH);
    return place(
        world,
        new DoorStructure(
            pos,
            seed.get(SealedDoorSeedBlock.FACING),
            width,
            seed.get(SealedDoorSeedBlock.HEIGHT),
            DoorLeafSplit.leftLeafWidth(width, false)),
        seed.get(SealedDoorSeedBlock.METAL));
  }

  public static Optional<DoorStructure> place(
      final ServerWorld world, final DoorStructure structure, final LockMetal metal) {
    final Optional<DoorStructure> placed =
        DoorStructurePlacer.place(world, VaultBlocks.sealedDoor(), structure);
    placed.ifPresent(
        door -> DoorLocks.put(world, door.origin(), new DoorLock(UUID.randomUUID(), metal, true)));
    return placed;
  }

  public static boolean isSealed(final BlockState state) {
    return state.getBlock() instanceof SealedVaultDoorBlock;
  }
}
