package com.grahambartley.heistcraft;

import com.grahambartley.heistcraft.block.entity.ModBlockEntities;
import com.grahambartley.heistcraft.camouflage.CamouflageAppearance;
import com.grahambartley.heistcraft.client.body.BodyHandling;
import com.grahambartley.heistcraft.client.camouflage.CamouflageModels;
import com.grahambartley.heistcraft.client.camouflage.CamouflageTints;
import com.grahambartley.heistcraft.client.camouflage.ClientCamouflage;
import com.grahambartley.heistcraft.client.camouflage.ClientCamouflagePick;
import com.grahambartley.heistcraft.client.config.ClientStateManager;
import com.grahambartley.heistcraft.client.config.ClientStatePaths;
import com.grahambartley.heistcraft.client.config.SettingsHint;
import com.grahambartley.heistcraft.client.config.SyncedServerConfig;
import com.grahambartley.heistcraft.client.crew.CrewClient;
import com.grahambartley.heistcraft.client.downed.ReviveHold;
import com.grahambartley.heistcraft.client.glass.GlassCutView;
import com.grahambartley.heistcraft.client.gui.LockpickingScreen;
import com.grahambartley.heistcraft.client.gui.blueprint.BlueprintScreen;
import com.grahambartley.heistcraft.client.gui.downed.DownedHud;
import com.grahambartley.heistcraft.client.gui.gunsmith.GunsmithScreen;
import com.grahambartley.heistcraft.client.gui.heat.VaultHeatHud;
import com.grahambartley.heistcraft.client.gui.wanted.WantedHud;
import com.grahambartley.heistcraft.client.hook.GrapplingHookView;
import com.grahambartley.heistcraft.client.lock.ClientDoorLocks;
import com.grahambartley.heistcraft.client.lock.ClientLockUse;
import com.grahambartley.heistcraft.client.lock.ClientPicking;
import com.grahambartley.heistcraft.client.lock.DoorLockRenderer;
import com.grahambartley.heistcraft.client.lock.LootWeightTooltip;
import com.grahambartley.heistcraft.client.lock.StolenTooltip;
import com.grahambartley.heistcraft.client.lock.VaultHintTooltip;
import com.grahambartley.heistcraft.client.plan.MarkedGuards;
import com.grahambartley.heistcraft.client.pocket.PocketHold;
import com.grahambartley.heistcraft.client.registry.DoorRenderLayers;
import com.grahambartley.heistcraft.client.registry.DyedDoorTints;
import com.grahambartley.heistcraft.client.registry.VaultRenderLayers;
import com.grahambartley.heistcraft.client.render.AnimatedLeafRenderer;
import com.grahambartley.heistcraft.client.render.GateLeverRenderer;
import com.grahambartley.heistcraft.client.render.HatchRenderer;
import com.grahambartley.heistcraft.client.render.MechanismModels;
import com.grahambartley.heistcraft.client.render.SaloonDoorRenderer;
import com.grahambartley.heistcraft.client.render.SlidingDoorRenderer;
import com.grahambartley.heistcraft.client.render.ThermalDrillRenderer;
import com.grahambartley.heistcraft.client.render.WholeLeafModels;
import com.grahambartley.heistcraft.client.render.enemy.CountingOrderRenderers;
import com.grahambartley.heistcraft.client.render.explosive.ExplosiveRenderers;
import com.grahambartley.heistcraft.client.render.gadget.GadgetRenderers;
import com.grahambartley.heistcraft.client.render.gear.GearRenderers;
import com.grahambartley.heistcraft.client.render.siren.VaultLampRenderer;
import com.grahambartley.heistcraft.client.render.siren.VaultSiren;
import com.grahambartley.heistcraft.client.render.stealth.StealthRenderers;
import com.grahambartley.heistcraft.client.skill.SkillClient;
import com.grahambartley.heistcraft.gate.GateLevers;
import com.grahambartley.heistcraft.hatch.ModHatches;
import com.grahambartley.heistcraft.menu.ModScreenHandlers;
import com.grahambartley.heistcraft.network.ModNetworkingClient;
import com.grahambartley.heistcraft.plan.BlueprintViewer;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public class HeistCraftClient implements ClientModInitializer {

  private static final SyncedServerConfig serverConfig = new SyncedServerConfig();
  private static final ClientDoorLocks doorLocks = new ClientDoorLocks();
  private static final ClientPicking picking = new ClientPicking();
  private static final ClientCamouflage camouflage = new ClientCamouflage();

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
    LootWeightTooltip.register();
    DyedDoorTints.register(ModDoors.doors());
    CamouflageModels.register(ModDoors.doors());
    CamouflageTints.register(ModDoors.doors(), camouflage);
    CamouflageAppearance.useClientLooks(pos -> camouflage.at(pos).map(ClientCamouflage.Cell::look));
    MechanismModels.register();
    WholeLeafModels.register();
    CountingOrderRenderers.register();
    GearRenderers.register();
    ExplosiveRenderers.register();
    StealthRenderers.register();
    GadgetRenderers.register();
    DoorLockRenderer.register();
    BlockEntityRendererFactories.register(ModBlockEntities.slidingDoor(), SlidingDoorRenderer::new);
    BlockEntityRendererFactories.register(
        ModBlockEntities.dyedSlidingDoor(), SlidingDoorRenderer::new);
    BlockEntityRendererFactories.register(
        ModBlockEntities.automaticDoor(), SlidingDoorRenderer::new);
    BlockEntityRendererFactories.register(
        ModBlockEntities.animatedLeaf(), AnimatedLeafRenderer::new);
    BlockEntityRendererFactories.register(
        ModBlockEntities.dyedAnimatedLeaf(), AnimatedLeafRenderer::new);
    BlockEntityRendererFactories.register(ModBlockEntities.petDoor(), AnimatedLeafRenderer::new);
    BlockEntityRendererFactories.register(ModBlockEntities.saloonDoor(), SaloonDoorRenderer::new);
    BlockEntityRendererFactories.register(ModBlockEntities.hatch(), HatchRenderer::new);
    BlockEntityRendererFactories.register(VaultAlarmBlocks.lampEntity(), VaultLampRenderer::new);
    VaultSiren.register();
    CrewClient.register();
    SkillClient.register(() -> serverConfig.get().skills());
    BodyHandling.register();
    ReviveHold.register();
    PocketHold.register();
    GlassCutView.register();
    GrapplingHookView.register();
    MarkedGuards.register();
    BlueprintViewer.install(
        hand -> MinecraftClient.getInstance().setScreen(new BlueprintScreen(hand)));
    VaultHeatHud.register();
    WantedHud.register();
    DownedHud.register();
    BlockEntityRendererFactories.register(GateLevers.blockEntity(), GateLeverRenderer::new);
    BlockEntityRendererFactories.register(VaultKit.drillBlockEntity(), ThermalDrillRenderer::new);
    UseBlockCallback.EVENT.register(new ClientCamouflagePick(doorLocks, serverConfig::get));
    UseBlockCallback.EVENT.register(new ClientLockUse(doorLocks, serverConfig::get));
    HandledScreens.register(ModScreenHandlers.LOCKPICKING, LockpickingScreen::new);
    HandledScreens.register(ModScreenHandlers.GUNSMITH, GunsmithScreen::new);
  }
}
