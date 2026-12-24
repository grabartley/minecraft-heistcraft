package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.mixin.DoubleInventoryAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public final class ChestHandling {

  private ChestHandling() {}

  public static void click(
      final ScreenHandler screen, final PlayerEntity player, final Runnable click) {
    if (!(player instanceof ServerPlayerEntity thief)) {
      click.run();
      return;
    }
    final List<OpenChest> open = villageChestsIn(screen);
    click.run();
    for (final OpenChest seen : open) {
      if (seen.before().lostAnythingBy(Contents.of(seen.chest()))) {
        VillageThefts.stolen(thief, seen.chest().getPos(), seen.village());
      }
    }
  }

  public static <T> T handle(
      final ServerPlayerEntity player, final BlockPos pos, final Supplier<T> action) {
    final World world = player.getWorld();
    if (!(world.getBlockEntity(pos) instanceof LootableContainerBlockEntity chest)) {
      return action.get();
    }
    final BlockPos at = pos.toImmutable();
    final Optional<Village> village = VillageChests.ownerOf(chest);
    final T result = action.get();
    if (chest.isRemoved() || world.getBlockEntity(at) != chest) {
      village.ifPresent(owner -> VillageThefts.stolen(player, at, owner));
    }
    return result;
  }

  public static void blast(final World world, final Explosion explosion) {
    if (!explosion.shouldDestroy()
        || !(explosion.getCausingEntity() instanceof ServerPlayerEntity player)) {
      return;
    }
    for (final BlockPos pos : explosion.getAffectedBlocks()) {
      if (world.getBlockState(pos).hasBlockEntity()
          && world.getBlockEntity(pos) instanceof LootableContainerBlockEntity chest) {
        VillageChests.ownerOf(chest)
            .ifPresent(owner -> VillageThefts.stolen(player, chest.getPos(), owner));
      }
    }
  }

  private static List<OpenChest> villageChestsIn(final ScreenHandler screen) {
    final Set<Inventory> behind = Collections.newSetFromMap(new IdentityHashMap<>());
    for (final Slot slot : screen.slots) {
      behind.add(slot.inventory);
    }
    final List<OpenChest> found = new ArrayList<>();
    for (final Inventory inventory : behind) {
      if (inventory instanceof DoubleInventory) {
        final DoubleInventoryAccessor halves = (DoubleInventoryAccessor) inventory;
        note(halves.heistCraft$first(), found);
        note(halves.heistCraft$second(), found);
      } else {
        note(inventory, found);
      }
    }
    return found;
  }

  private static void note(final Inventory inventory, final List<OpenChest> found) {
    if (inventory instanceof LootableContainerBlockEntity chest) {
      VillageChests.ownerOf(chest)
          .ifPresent(village -> found.add(new OpenChest(chest, village, Contents.of(chest))));
    }
  }

  private record OpenChest(
      LootableContainerBlockEntity chest, Village village, Contents<ItemVariant> before) {}
}
