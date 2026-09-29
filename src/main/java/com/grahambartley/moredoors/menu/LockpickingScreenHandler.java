package com.grahambartley.moredoors.menu;

import com.grahambartley.moredoors.lock.PinFeel;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class LockpickingScreenHandler extends ScreenHandler {

  private final LockpickingScreenData data;

  private PinFeel feel = PinFeel.SPRINGY;
  private int lift;
  private float closeness;
  private float strain;
  private int setMask;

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

  public int lift() {
    return lift;
  }

  public float closeness() {
    return closeness;
  }

  public float strain() {
    return strain;
  }

  public boolean isSet(final int pin) {
    return pin >= 0 && pin < data.pins() && (setMask & (1 << pin)) != 0;
  }

  public int pinsSet() {
    return Integer.bitCount(setMask);
  }

  public void reportFeel(
      final PinFeel reported,
      final int reportedLift,
      final float reportedCloseness,
      final float reportedStrain,
      final int reportedSetMask) {
    feel = reported == null ? PinFeel.SPRINGY : reported;
    lift = Math.clamp((long) reportedLift, 0, PuzzleDifficulty.LIFT_TOP);
    closeness = Math.clamp(reportedCloseness, 0.0f, 1.0f);
    strain = Math.clamp(reportedStrain, 0.0f, 1.0f);
    setMask = reportedSetMask & ((1 << data.pins()) - 1);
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
