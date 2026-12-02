package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.lock.LockComponents;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;

public final class Lockpicks {

  private Lockpicks() {}

  public static boolean isLockpick(final ItemStack stack) {
    return stack != null && !stack.isEmpty() && stack.getItem() instanceof LockpickItem;
  }

  public static Optional<PickTier> ratingOf(final ItemStack stack) {
    return stack != null && stack.getItem() instanceof LockpickItem pick
        ? Optional.of(pick.rating())
        : Optional.empty();
  }

  public static boolean isRated(final ItemStack stack, final PickTier rating) {
    return ratingOf(stack).filter(rating::equals).isPresent();
  }

  public static boolean scrapes(final PlayerEntity player) {
    return player == null
        || !(heldPick(player).getItem() instanceof LockpickItem pick)
        || pick.scrapes();
  }

  public static int wearOf(final ItemStack stack) {
    return stack.getOrDefault(LockComponents.pickWear(), 0);
  }

  public static void setWear(final ItemStack stack, final int wear) {
    if (wear > 0) {
      stack.set(LockComponents.pickWear(), wear);
      stack.set(DataComponentTypes.MAX_STACK_SIZE, 1);
    } else {
      stack.remove(LockComponents.pickWear());
      stack.remove(DataComponentTypes.MAX_STACK_SIZE);
    }
  }

  public static PickCondition conditionOf(final ItemStack stack) {
    final int total = ((LockpickItem) stack.getItem()).durability();
    return new PickCondition(Math.max(total - wearOf(stack), 0), total);
  }

  public static boolean chip(final PlayerEntity player, final int wear) {
    if (!(player instanceof ServerPlayerEntity picker)
        || wear <= 0
        || picker.isInCreativeMode()
        || heldPick(picker).isEmpty()) {
      return false;
    }
    final ItemStack pick = heldPick(picker);
    final int worn = wearOf(pick) + wear;
    if (worn >= conditionOf(pick).total()) {
      snap(picker);
      return true;
    }
    if (pick.getCount() > 1) {
      final ItemStack used = pick.split(1);
      setWear(used, worn);
      picker.getInventory().offerOrDrop(used);
    } else {
      setWear(pick, worn);
    }
    picker.playerScreenHandler.sendContentUpdates();
    return false;
  }

  public static void snap(final PlayerEntity player) {
    if (!(player instanceof ServerPlayerEntity picker) || picker.isInCreativeMode()) {
      return;
    }
    final ItemStack pick = heldPick(picker);
    if (pick.isEmpty()) {
      return;
    }
    picker.incrementStat(Stats.BROKEN.getOrCreateStat(pick.getItem()));
    pick.decrement(1);
    picker.playerScreenHandler.sendContentUpdates();
  }

  public static int countFor(final PlayerEntity player, final LockMetal metal) {
    if (!PickTiers.isPickable(metal)) {
      return 0;
    }
    final PlayerInventory inventory = player.getInventory();
    int count = 0;
    for (int slot = 0; slot < inventory.size(); slot++) {
      if (isLockpick(inventory.getStack(slot))) {
        count += inventory.getStack(slot).getCount();
      }
    }
    return count;
  }

  public static boolean loadNext(final PlayerEntity player, final Item snapped) {
    if (isLockpick(player.getMainHandStack())) {
      return true;
    }
    final PlayerInventory inventory = player.getInventory();
    int chosen = -1;
    for (int slot = 0; slot < inventory.size(); slot++) {
      if (isLockpick(inventory.getStack(slot))
          && (chosen < 0 || inventory.getStack(slot).isOf(snapped))) {
        chosen = slot;
      }
    }
    if (chosen < 0) {
      return false;
    }
    inventory.setStack(inventory.selectedSlot, inventory.getStack(chosen));
    inventory.setStack(chosen, ItemStack.EMPTY);
    if (player instanceof ServerPlayerEntity server) {
      syncSlot(server, inventory.selectedSlot);
      syncSlot(server, chosen);
    }
    return true;
  }

  private static void syncSlot(final ServerPlayerEntity player, final int slot) {
    player.networkHandler.sendPacket(
        new ScreenHandlerSlotUpdateS2CPacket(
            ScreenHandlerSlotUpdateS2CPacket.UPDATE_PLAYER_INVENTORY_SYNC_ID,
            0,
            slot,
            player.getInventory().getStack(slot)));
  }

  public static ItemStack heldPick(final PlayerEntity player) {
    if (isLockpick(player.getMainHandStack())) {
      return player.getMainHandStack();
    }
    final PlayerInventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.size(); slot++) {
      if (isLockpick(inventory.getStack(slot))) {
        return inventory.getStack(slot);
      }
    }
    return ItemStack.EMPTY;
  }
}
