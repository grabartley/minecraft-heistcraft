package com.grahambartley.moredoors.menu;

import com.grahambartley.moredoors.lock.PinFeel;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class LockpickingScreenHandler extends ScreenHandler {

  private final LockpickingScreenData data;

  private PinFeel feel = PinFeel.COLD;
  private float settle;
  private int pinsSet;

  public LockpickingScreenHandler(
      final int syncId, final PlayerInventory inventory, final LockpickingScreenData data) {
    super(ModScreenHandlers.LOCKPICKING, syncId);
    this.data = data;
  }

  public LockpickingScreenData data() {
    return data;
  }

  public PinFeel feel() {
    return feel;
  }

  public float settle() {
    return settle;
  }

  public int pinsSet() {
    return pinsSet;
  }

  public void reportFeel(
      final PinFeel reported, final float reportedSettle, final int reportedPins) {
    feel = reported == null ? PinFeel.COLD : reported;
    settle = Math.clamp(reportedSettle, 0.0f, 1.0f);
    pinsSet = Math.clamp((long) reportedPins, 0, data.pins());
  }

  @Override
  public void onClosed(final PlayerEntity player) {
    super.onClosed(player);
    if (player instanceof ServerPlayerEntity server) {
      PuzzlePicking.abandoned(server);
    }
  }

  @Override
  public ItemStack quickMove(final PlayerEntity player, final int slot) {
    return ItemStack.EMPTY;
  }

  @Override
  public boolean canUse(final PlayerEntity player) {
    return true;
  }
}
