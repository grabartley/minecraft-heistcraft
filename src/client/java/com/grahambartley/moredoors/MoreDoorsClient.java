package com.grahambartley.moredoors;

import com.grahambartley.moredoors.block.entity.ModBlockEntities;
import com.grahambartley.moredoors.camouflage.CamouflageAppearance;
import com.grahambartley.moredoors.client.camouflage.CamouflageModels;
import com.grahambartley.moredoors.client.camouflage.CamouflageTints;
import com.grahambartley.moredoors.client.camouflage.ClientCamouflage;
import com.grahambartley.moredoors.client.camouflage.ClientCamouflagePick;
import com.grahambartley.moredoors.client.config.ClientStateManager;
import com.grahambartley.moredoors.client.config.ClientStatePaths;
import com.grahambartley.moredoors.client.config.SettingsHint;
import com.grahambartley.moredoors.client.config.SyncedServerConfig;
import com.grahambartley.moredoors.client.gui.LockpickingScreen;
import com.grahambartley.moredoors.client.gui.heat.VaultHeatHud;
import com.grahambartley.moredoors.client.lock.ClientDoorLocks;
import com.grahambartley.moredoors.client.lock.ClientLockUse;
import com.grahambartley.moredoors.client.lock.ClientPicking;
import com.grahambartley.moredoors.client.lock.DoorLockRenderer;
import com.grahambartley.moredoors.client.lock.StolenTooltip;
import com.grahambartley.moredoors.client.lock.VaultHintTooltip;
import com.grahambartley.moredoors.client.registry.DoorRenderLayers;
import com.grahambartley.moredoors.client.registry.DyedDoorTints;
import com.grahambartley.moredoors.client.registry.VaultRenderLayers;
import com.grahambartley.moredoors.client.render.AnimatedLeafRenderer;
import com.grahambartley.moredoors.client.render.ClientDoorSwings;
import com.grahambartley.moredoors.client.render.DoorSwingRenderer;
import com.grahambartley.moredoors.client.render.DyedDoorModels;
import com.grahambartley.moredoors.client.render.GateLeverRenderer;
import com.grahambartley.moredoors.client.render.HatchRenderer;
import com.grahambartley.moredoors.client.render.MechanismModels;
import com.grahambartley.moredoors.client.render.SlidingDoorRenderer;
import com.grahambartley.moredoors.client.render.SwingHiddenModels;
import com.grahambartley.moredoors.client.render.ThermalDrillRenderer;
import com.grahambartley.moredoors.client.render.enemy.CountingOrderRenderers;
import com.grahambartley.moredoors.client.render.siren.VaultLampRenderer;
import com.grahambartley.moredoors.client.render.siren.VaultSiren;
import com.grahambartley.moredoors.gate.GateLevers;
import com.grahambartley.moredoors.hatch.ModHatches;
import com.grahambartley.moredoors.menu.ModScreenHandlers;
import com.grahambartley.moredoors.network.ModNetworkingClient;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.moredoors.vault.kit.VaultKit;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public class MoreDoorsClient implements ClientModInitializer {

  private static final SyncedServerConfig serverConfig = new SyncedServerConfig();
  private static final ClientDoorLocks doorLocks = new ClientDoorLocks();
  private static final ClientPicking picking = new ClientPicking();
  private static final ClientCamouflage camouflage = new ClientCamouflage();
  private static final ClientDoorSwings doorSwings = new ClientDoorSwings();

  private static ClientStateManager clientState;

  public static ClientStateManager clientState() {
    return clientState;
  }

  public static SyncedServerConfig serverConfig() {
    return serverConfig;
  }

  public static ClientDoorLocks doorLocks() {
    return doorLocks;
  }

  public static ClientCamouflage camouflage() {
    return camouflage;
  }

  public static ClientDoorSwings doorSwings() {
    return doorSwings;
  }

  public static ClientPicking picking() {
    return picking;
  }

  @Override
  public void onInitializeClient() {
    clientState = new ClientStateManager(ClientStatePaths.defaultPath());
    clientState.load();
    SettingsHint.register(clientState);
    ModNetworkingClient.register();
    DoorRenderLayers.register(ModDoors.doors());
    DoorRenderLayers.registerHatches(ModHatches.hatches());
    VaultRenderLayers.register();
    StolenTooltip.register();
    VaultHintTooltip.register();
    DyedDoorTints.register(ModDoors.doors());
    DyedDoorModels.register(ModDoors.doors());
    CamouflageModels.register(ModDoors.doors());
    CamouflageTints.register(ModDoors.doors(), camouflage);
    CamouflageAppearance.useClientLooks(pos -> camouflage.at(pos).map(ClientCamouflage.Cell::look));
    MechanismModels.register();
    SwingHiddenModels.register(ModDoors.doors(), doorSwings::hides);
    DoorSwingRenderer.register(doorSwings);
    CountingOrderRenderers.register();
    DoorLockRenderer.register();
    BlockEntityRendererFactories.register(ModBlockEntities.slidingDoor(), SlidingDoorRenderer::new);
    BlockEntityRendererFactories.register(
        ModBlockEntities.dyedSlidingDoor(), SlidingDoorRenderer::new);
    BlockEntityRendererFactories.register(
        ModBlockEntities.automaticDoor(), SlidingDoorRenderer::new);
    BlockEntityRendererFactories.register(
        ModBlockEntities.animatedLeaf(), AnimatedLeafRenderer::new);
    BlockEntityRendererFactories.register(ModBlockEntities.hatch(), HatchRenderer::new);
    BlockEntityRendererFactories.register(VaultAlarmBlocks.lampEntity(), VaultLampRenderer::new);
    VaultSiren.register();
    VaultHeatHud.register();
    BlockEntityRendererFactories.register(GateLevers.blockEntity(), GateLeverRenderer::new);
    BlockEntityRendererFactories.register(VaultKit.drillBlockEntity(), ThermalDrillRenderer::new);
    UseBlockCallback.EVENT.register(new ClientCamouflagePick(doorLocks, serverConfig::get));
    UseBlockCallback.EVENT.register(new ClientLockUse(doorLocks, serverConfig::get));
    HandledScreens.register(ModScreenHandlers.LOCKPICKING, LockpickingScreen::new);
  }
}
