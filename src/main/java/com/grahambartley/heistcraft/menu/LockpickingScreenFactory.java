package com.grahambartley.heistcraft.menu;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public record LockpickingScreenFactory(LockpickingScreenData data)
    implements ExtendedScreenHandlerFactory<LockpickingScreenData> {

  public static final String TITLE_KEY_PREFIX = "item.heistcraft.";

  @Override
  public LockpickingScreenData getScreenOpeningData(final ServerPlayerEntity player) {
    return data;
  }

  @Override
  public Text getDisplayName() {
    return Text.translatable(TITLE_KEY_PREFIX + data.metal().lockName());
  }

  @Override
  public ScreenHandler createMenu(
      final int syncId, final PlayerInventory inventory, final PlayerEntity player) {
    return new LockpickingScreenHandler(syncId, inventory, data);
  }
}
