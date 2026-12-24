package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.mixin.DoubleInventoryAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ChestVisit {

  private final List<OwnedChest> owned;
  private final List<LootableContainerBlockEntity> chests;
  private final Takings<ItemVariant> takings = new Takings<>();

  private ChestVisit(final List<OwnedChest> owned) {
    this.owned = owned;
    this.chests = owned.stream().map(OwnedChest::chest).toList();
  }

  public static ChestVisit to(final ScreenHandler screen) {
    final Set<Inventory> behind = Collections.newSetFromMap(new IdentityHashMap<>());
    for (final Slot slot : screen.slots) {
      behind.add(slot.inventory);
    }
    final List<OwnedChest> owned = new ArrayList<>();
    behind.stream()
        .flatMap(ChestVisit::halves)
        .forEach(inventory -> OwnedChest.of(inventory).ifPresent(owned::add));
    return new ChestVisit(owned);
  }

  public void click(
      final ServerPlayerEntity player, final ScreenHandler screen, final Runnable click) {
    if (owned.isEmpty()) {
      click.run();
      return;
    }
    final Contents<ItemVariant> before = Contents.of(chests);
    click.run();
    takings.moved(before, Contents.of(chests));
    judge(player, Contents.of(screen.getCursorStack()));
  }

  public void leave(final ServerPlayerEntity player) {
    judge(player, Contents.none());
  }

  private void judge(final ServerPlayerEntity player, final Contents<ItemVariant> inHand) {
    if (takings.stoleMore(inHand)) {
      owned.getFirst().stolenBy(player);
    }
  }

  private static Stream<Inventory> halves(final Inventory inventory) {
    if (inventory instanceof DoubleInventory) {
      final DoubleInventoryAccessor pair = (DoubleInventoryAccessor) inventory;
      return Stream.of(pair.heistCraft$first(), pair.heistCraft$second());
    }
    return Stream.of(inventory);
  }
}
