package com.grahambartley.heistcraft.vault.deed;

import com.grahambartley.heistcraft.block.StructureBlock;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.MatchingKey;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureDismantler;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

final class DoorRetirement {

  private static final String PLAIN_DOOR = "vault_door";

  private DoorRetirement() {}

  static void retire(
      final ServerWorld world,
      final BlockPos cell,
      final VaultSite site,
      final Optional<UUID> owner) {
    DoorStructures.at(world, cell)
        .ifPresent(
            door -> {
              final DoorLock lock =
                  DoorLocks.store(world)
                      .get(door.origin())
                      .orElseGet(
                          () ->
                              new DoorLock(
                                  UUID.randomUUID(),
                                  VaultTypes.of(world, site.type()).topMetal(),
                                  true));
              DoorStructureDismantler.shared().dismantle(world, door, false);
              place(world, door, plainDoor());
              DoorLocks.put(
                  world, door.origin(), owner.isEmpty() && lock.locked() ? lock.toggled() : lock);
              owner.ifPresent(
                  holder ->
                      handKey(
                          world, door.origin(), holder, MatchingKey.cut(lock.metal(), lock.id())));
            });
  }

  private static StructureBlock plainDoor() {
    return ModDoors.doors().stream()
        .filter(door -> door.definition().name().equals(PLAIN_DOOR))
        .findFirst()
        .map(RegisteredDoor::block)
        .map(StructureBlock.class::cast)
        .orElseThrow();
  }

  private static void place(
      final ServerWorld world, final DoorStructure door, final StructureBlock block) {
    for (int column = 0; column < door.width(); column++) {
      for (int row = 0; row < door.height(); row++) {
        world.setBlockState(
            door.posAt(column, row), block.closedCell(door, column, row), Block.NOTIFY_ALL);
      }
    }
    DoorStructures.attach(world, door);
    block.onStructurePlaced(world, door);
  }

  private static void handKey(
      final ServerWorld world, final BlockPos door, final UUID owner, final ItemStack key) {
    if (world.getServer().getPlayerManager().getPlayer(owner)
        instanceof ServerPlayerEntity holder) {
      holder.getInventory().offerOrDrop(key);
    } else {
      Block.dropStack(world, door, key);
    }
  }
}
