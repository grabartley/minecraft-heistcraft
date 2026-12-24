package com.grahambartley.heistcraft.client.body;

import com.grahambartley.shared.guns.api.GunItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public final class HeldUse {

  private HeldUse() {}

  public static boolean now(final MinecraftClient client, final PlayerEntity player) {
    final boolean using =
        client.currentScreen == null && client.options.useKey.isPressed() && !holdsGun(player);
    return using || InteractHeld.now(client);
  }

  public static boolean holdsGun(final PlayerEntity player) {
    return player.getMainHandStack().getItem() instanceof GunItem;
  }
}
