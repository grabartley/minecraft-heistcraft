package com.grahambartley.heistcraft.client.body;

import com.grahambartley.heistcraft.network.PutBodyDownPayload;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class BodyHandling {

  private static final UsePress USE = new UsePress();
  private static boolean interactHeld;

  private BodyHandling() {}

  public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(BodyHandling::tick);
  }

  public static boolean takesUse(final MinecraftClient client) {
    final ClientPlayerEntity player = client.player;
    if (player == null) {
      return false;
    }
    final boolean carrying = BodyCarrying.isCarrying(player);
    USE.observe(carrying, client.options.useKey.isPressed());
    final boolean aimed = BodyCarrying.canPickUp(player, client.targetedEntity);
    if (!player.isSneaking() || !carrying && !aimed) {
      return false;
    }
    if (USE.spent()) {
      return true;
    }
    USE.spend();
    if (carrying) {
      putDown();
    }
    return carrying;
  }

  private static void tick(final MinecraftClient client) {
    final ClientPlayerEntity player = client.player;
    if (player == null) {
      return;
    }
    final boolean carrying = BodyCarrying.isCarrying(player);
    USE.observe(carrying, client.options.useKey.isPressed());
    final boolean held = InteractHeld.now(client);
    if (held && !interactHeld && carrying && player.isSneaking()) {
      putDown();
    }
    interactHeld = held;
  }

  private static void putDown() {
    ClientPlayNetworking.send(PutBodyDownPayload.INSTANCE);
  }
}
