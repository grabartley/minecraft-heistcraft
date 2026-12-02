package com.grahambartley.heistcraft.menu;

import com.grahambartley.heistcraft.HeistCraft;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public final class ModScreenHandlers {

  public static final Identifier LOCKPICKING_ID = Identifier.of(HeistCraft.MOD_ID, "lockpicking");

  public static final ScreenHandlerType<LockpickingScreenHandler> LOCKPICKING =
      new ExtendedScreenHandlerType<>(LockpickingScreenHandler::new, LockpickingScreenData.CODEC);

  private ModScreenHandlers() {}

  public static void register() {
    Registry.register(Registries.SCREEN_HANDLER, LOCKPICKING_ID, LOCKPICKING);
  }
}
