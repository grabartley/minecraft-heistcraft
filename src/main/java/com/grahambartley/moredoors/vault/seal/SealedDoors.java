package com.grahambartley.moredoors.vault.seal;

import com.grahambartley.moredoors.frame.DoorOrientation;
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
import net.minecraft.util.math.Direction;

public final class SealedDoors {

  private SealedDoors() {}

  public static Optional<DoorStructure> grow(
      final ServerWorld world, final BlockPos pos, final BlockState seed) {
    world.setBlockState(pos, Blocks.AIR.getDefaultState());
    final int width = seed.get(SealedDoorSeedBlock.WIDTH);
    final Direction facing = seed.get(SealedDoorSeedBlock.FACING);
    return place(
        world,
        new DoorStructure(
            originOf(pos, facing, width),
            facing,
            width,
            seed.get(SealedDoorSeedBlock.HEIGHT),
            DoorLeafSplit.leftLeafWidth(width, false)),
        seed.get(SealedDoorSeedBlock.METAL));
  }

  static BlockPos originOf(final BlockPos seed, final Direction facing, final int width) {
    final Direction span = facing.rotateYClockwise();
    return span == DoorOrientation.widthDirection(facing) ? seed : seed.offset(span, width - 1);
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
