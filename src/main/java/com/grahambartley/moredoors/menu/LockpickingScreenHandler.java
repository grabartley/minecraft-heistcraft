package com.grahambartley.moredoors.menu;

import com.grahambartley.moredoors.lock.PinOutcome;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class LockpickingScreenHandler extends ScreenHandler {

  private final LockpickingScreenData data;

  private int pinsSet;
  private PinOutcome lastOutcome;

  public LockpickingScreenHandler(
      final int syncId, final PlayerInventory inventory, final LockpickingScreenData data) {
    super(ModScreenHandlers.LOCKPICKING, syncId);
    this.data = data;
  }

  public LockpickingScreenData data() {
    return data;
  }

  public int pinsSet() {
    return pinsSet;
  }

  public Optional<PinOutcome> lastOutcome() {
    return Optional.ofNullable(lastOutcome);
  }

  public void reportProgress(final int reportedPinsSet, final PinOutcome outcome) {
    pinsSet = Math.clamp((long) reportedPinsSet, 0, data.pins());
    lastOutcome = outcome;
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
