package com.grahambartley.moredoors.client.render.siren;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.vault.heat.HeatBand;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;

public final class VaultSiren {

  private static HeatBand band = HeatBand.QUIET;
  private static double strength;

  private VaultSiren() {}

  public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(VaultSiren::tick);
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
    return MoreDoorsClient.clientState().get().sirenLights();
  }

  public static double roomStrength(final double worldTicks) {
    return strength == 0.0 ? 0.0 : strength * SirenTiming.pulse(worldTicks);
  }

  private static void tick(final MinecraftClient client) {
    if (client.isPaused()) {
      return;
    }
    strength = SirenStrength.next(strength, band.atLeast(HeatBand.ALARM) && lightsOn());
  }
}
