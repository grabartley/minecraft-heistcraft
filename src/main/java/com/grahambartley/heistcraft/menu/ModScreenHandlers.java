package com.grahambartley.heistcraft.menu;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithScreenHandler;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public final class ModScreenHandlers {

  public static final Identifier LOCKPICKING_ID = Identifier.of(HeistCraft.MOD_ID, "lockpicking");

  public static final ScreenHandlerType<LockpickingScreenHandler> LOCKPICKING =
      new ExtendedScreenHandlerType<>(LockpickingScreenHandler::new, LockpickingScreenData.CODEC);

  public static final Identifier GUNSMITH_ID = Identifier.of(HeistCraft.MOD_ID, "gunsmith_bench");

  public static final ScreenHandlerType<GunsmithScreenHandler> GUNSMITH =
      new ScreenHandlerType<>(GunsmithScreenHandler::new, FeatureFlags.VANILLA_FEATURES);

  private ModScreenHandlers() {}

  public static void register() {
    Registry.register(Registries.SCREEN_HANDLER, LOCKPICKING_ID, LOCKPICKING);
    Registry.register(Registries.SCREEN_HANDLER, GUNSMITH_ID, GUNSMITH);
  }
}
