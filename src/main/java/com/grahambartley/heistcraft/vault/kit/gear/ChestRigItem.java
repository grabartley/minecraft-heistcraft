package com.grahambartley.heistcraft.vault.kit.gear;

import java.util.Optional;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.tooltip.BundleTooltipData;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ClickType;
import net.minecraft.util.math.MathHelper;

public class ChestRigItem extends Item {

  public static final int STACKS = 8;
  public static final GearStore STORE =
      new GearStore(stack -> stack.isIn(GearTags.CHEST_RIG_HOLDS), STACKS, Integer.MAX_VALUE);
  private static final int BAR_COLOR = MathHelper.packRgb(0.55f, 0.45f, 0.3f);
  private static final int FULL_BAR = 13;

  public ChestRigItem(final Settings settings) {
    super(settings);
  }

  @Override
  public boolean onStackClicked(
      final ItemStack rig, final Slot slot, final ClickType click, final PlayerEntity player) {
    if (click != ClickType.RIGHT) {
      return false;
    }
    final ItemStack inSlot = slot.getStack();
    if (inSlot.isEmpty()) {
      STORE
          .takeFirst(rig)
          .ifPresent(
              taken -> {
                final ItemStack left = slot.insertStack(taken);
                if (!left.isEmpty()) {
                  STORE.put(rig, left);
                }
                player.playSound(SoundEvents.ITEM_BUNDLE_REMOVE_ONE, 0.8f, 1.0f);
              });
    } else if (STORE.room(rig, inSlot) > 0) {
      final ItemStack taken =
          slot.takeStackRange(inSlot.getCount(), STORE.room(rig, inSlot), player);
      STORE.put(rig, taken);
      player.playSound(SoundEvents.ITEM_BUNDLE_INSERT, 0.8f, 1.0f);
    }
    return true;
  }

  @Override
  public boolean onClicked(
      final ItemStack rig,
      final ItemStack cursor,
      final Slot slot,
      final ClickType click,
      final PlayerEntity player,
      final StackReference cursorReference) {
    if (click != ClickType.RIGHT || !slot.canTakePartial(player)) {
      return false;
    }
    if (cursor.isEmpty()) {
      STORE
          .takeFirst(rig)
          .ifPresent(
              taken -> {
                cursorReference.set(taken);
                player.playSound(SoundEvents.ITEM_BUNDLE_REMOVE_ONE, 0.8f, 1.0f);
              });
    } else if (STORE.put(rig, cursor) > 0) {
      player.playSound(SoundEvents.ITEM_BUNDLE_INSERT, 0.8f, 1.0f);
    }
    return true;
  }

  @Override
  public boolean isItemBarVisible(final ItemStack rig) {
    return !STORE.contents(rig).isEmpty();
  }

  @Override
  public int getItemBarStep(final ItemStack rig) {
    return Math.min(FULL_BAR, Math.round((float) FULL_BAR * STORE.contents(rig).size() / STACKS));
  }

  @Override
  public int getItemBarColor(final ItemStack rig) {
    return BAR_COLOR;
  }

  @Override
  public Optional<TooltipData> getTooltipData(final ItemStack rig) {
    final BundleContentsComponent contents =
        rig.getOrDefault(DataComponentTypes.BUNDLE_CONTENTS, BundleContentsComponent.DEFAULT);
    return contents.isEmpty() ? Optional.empty() : Optional.of(new BundleTooltipData(contents));
  }

  @Override
  public void onItemEntityDestroyed(final ItemEntity entity) {
    ItemUsage.spawnItemContents(entity, STORE.contents(entity.getStack()));
  }
}
