package com.grahambartley.moredoors.vault.seal;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.block.StructureBlock;
import com.grahambartley.moredoors.frame.DoorOrientation;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.structure.DoorLeafSplit;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class SealedDoors {

  private static final Identifier SIDE_DOOR = Identifier.of(MoreDoors.MOD_ID, "sculk_door");

  private SealedDoors() {}

  public static DoorStructure grow(
      final ServerWorld world, final BlockPos pos, final BlockState seed) {
    clearSeed(world, pos);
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

  public static void growSideDoor(
      final ServerWorld world, final BlockPos pos, final BlockState seed) {
    clearSeed(world, pos);
    Registries.BLOCK
        .getOrEmpty(SIDE_DOOR)
        .filter(StructureBlock.class::isInstance)
        .map(StructureBlock.class::cast)
        .ifPresent(
            door ->
                DoorStructurePlacer.placeRegardless(
                    world,
                    door,
                    new DoorStructure(pos, seed.get(SideDoorSeedBlock.FACING), 1, 2, 1)));
  }

  private static void clearSeed(final ServerWorld world, final BlockPos pos) {
    world.setBlockState(
        pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
  }

  static BlockPos originOf(final BlockPos seed, final Direction facing, final int width) {
    final Direction span = facing.rotateYClockwise();
    return span == DoorOrientation.widthDirection(facing) ? seed : seed.offset(span, width - 1);
  }

  public static DoorStructure place(
      final ServerWorld world, final DoorStructure structure, final LockMetal metal) {
    DoorStructurePlacer.placeRegardless(world, VaultBlocks.sealedDoor(), structure);
    DoorLocks.put(world, structure.origin(), new DoorLock(UUID.randomUUID(), metal, true));
    return structure;
  }

  public static boolean isSealed(final BlockState state) {
    return state.getBlock() instanceof SealedVaultDoorBlock;
  }
}
