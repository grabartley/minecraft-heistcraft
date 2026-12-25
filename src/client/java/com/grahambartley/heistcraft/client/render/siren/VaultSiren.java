package com.grahambartley.heistcraft.client.render.siren;

import com.grahambartley.heistcraft.config.PlayerSettings;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.shared.config.client.api.ClientSettings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;

public final class VaultSiren {

  private static HeatBand band = HeatBand.QUIET;
  private static double strength;
  private static final SirenLightmapPass PASS = new SirenLightmapPass();

  private VaultSiren() {}

  public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(VaultSiren::tick);
    WorldRenderEvents.END.register(VaultSiren::afterWorld);
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> {
          band = HeatBand.QUIET;
          strength = 0.0;
        });
  }

  public static void receive(final HeatBand received) {
    band = received;
  }

  public static boolean lightsOn() {
    return ClientSettings.value(PlayerSettings.SIREN_LIGHTS);
  }

  public static double roomStrength(final double worldTicks) {
    return strength == 0.0 ? 0.0 : strength * SirenTiming.pulse(worldTicks);
  }

  public static double lightmapStrength(final double worldTicks) {
    return PASS.strength(worldTicks, VaultSiren::roomStrength);
  }

  private static void afterWorld(final WorldRenderContext context) {
    final MinecraftClient client = MinecraftClient.getInstance();
    PASS.afterWorld(
        strength > 0.0,
        () ->
            ((SirenLightmap) client.gameRenderer.getLightmapTextureManager())
                .heistCraft$redraw(context.tickCounter().getTickDelta(false)));
  }

  private static void tick(final MinecraftClient client) {
    if (client.isPaused()) {
      return;
    }
    strength = SirenStrength.next(strength, band.atLeast(HeatBand.ALARM) && lightsOn());
  }
}
