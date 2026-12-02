package com.grahambartley.heistcraft.menu;

import com.grahambartley.heistcraft.lock.pick.PickFinish;
import com.grahambartley.heistcraft.lock.pick.PickPuzzle;
import com.grahambartley.heistcraft.lock.pick.PuzzlePicking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class LockpickingScreenHandler extends ScreenHandler {

  private final LockpickingScreenData data;

  private int turn;
  private float strain;
  private boolean stuck;
  private PickFinish finish = PickFinish.NONE;

  public LockpickingScreenHandler(
      final int syncId, final PlayerInventory inventory, final LockpickingScreenData data) {
    super(ModScreenHandlers.LOCKPICKING, syncId);
    this.data = data;
    this.strain = data.strain();
  }

  public LockpickingScreenData data() {
    return data;
  }

  public int turn() {
    return turn;
  }

  public float strain() {
    return strain;
  }

  public boolean isStuck() {
    return stuck;
  }

  public PickFinish finish() {
    return finish;
  }

  public void reportFeel(
      final int reportedTurn,
      final float reportedStrain,
      final boolean reportedStuck,
      final PickFinish reportedFinish) {
    turn = Math.clamp((long) reportedTurn, 0, PickPuzzle.OPEN_TURN);
    strain = Math.clamp(reportedStrain, 0.0f, 1.0f);
    stuck = reportedStuck;
    finish = reportedFinish == null ? PickFinish.NONE : reportedFinish;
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
