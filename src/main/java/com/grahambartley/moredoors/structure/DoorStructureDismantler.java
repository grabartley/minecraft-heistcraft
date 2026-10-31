package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.attachment.DoorAttachmentStore;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.lock.BuiltInLocks;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorStructureDismantler {

  private static final DoorStructureDismantler SHARED = new DoorStructureDismantler();

  public static DoorStructureDismantler shared() {
    return SHARED;
  }

  public void dismantleFrom(
      final ServerWorld world, final BlockPos pos, final DoorStructureLink link) {
    if (DoorStructureEdits.inProgress()) {
      return;
    }
    final Optional<DoorStructure> structure =
        DoorStructures.resolve(DoorStructures.store(world), pos).or(() -> structureOf(world, link));
    structure.ifPresent(found -> dismantle(world, found, true));
  }

  public void dismantle(
      final ServerWorld world, final DoorStructure structure, final boolean dropItem) {
    DoorStructureEdits.run(
        () -> {
          final List<BlockPos> owned = ownedPositions(world, structure);
          final ItemStack drop = dropItem ? oneDoorItem(world, structure, owned) : ItemStack.EMPTY;
          DoorStructures.detach(world, structure);
          for (final BlockPos pos : owned) {
            world.setBlockState(pos, world.getFluidState(pos).getBlockState(), Block.NOTIFY_ALL);
          }
          if (!drop.isEmpty()) {
            Block.dropStack(world, structure.origin(), drop);
          }
        });
  }

  private static List<BlockPos> ownedPositions(
      final ServerWorld world, final DoorStructure structure) {
    final DoorAttachmentStore<DoorStructureLink> store = DoorStructures.store(world);
    final List<BlockPos> owned = new ArrayList<>();
    for (final BlockPos pos : structure.reservedPositions()) {
      if (world.getBlockState(pos).getBlock() instanceof BaseDoorBlock
          && namesStructure(store.get(pos), structure)) {
        owned.add(pos);
      }
    }
    return owned;
  }

  private static boolean namesStructure(
      final Optional<DoorStructureLink> link, final DoorStructure structure) {
    return link.map(
            found ->
                switch (found) {
                  case DoorStructureLink.Controller controller ->
                      controller.structure().equals(structure);
                  case DoorStructureLink.Member member ->
                      member.controller().equals(structure.origin());
                })
        .orElse(false);
  }

  private static Optional<DoorStructure> structureOf(
      final ServerWorld world, final DoorStructureLink link) {
    return switch (link) {
      case DoorStructureLink.Controller controller -> Optional.of(controller.structure());
      case DoorStructureLink.Member member ->
          DoorStructures.resolve(DoorStructures.store(world), member.controller());
    };
  }

  private static ItemStack oneDoorItem(
      final ServerWorld world, final DoorStructure structure, final List<BlockPos> owned) {
    for (final BlockPos pos : owned) {
      final BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof BaseDoorBlock door) {
        return BuiltInLocks.keptOnDrop(
            world, structure.origin(), door, door.droppedStack(world, pos, state));
      }
    }
    return ItemStack.EMPTY;
  }
}
