package com.grahambartley.heistcraft.client.crew;

import com.grahambartley.heistcraft.awareness.HeistMasks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class MaskedNames {

  private MaskedNames() {}

  public static boolean shows(
      final LivingEntity entity, final boolean shown, final PlayerEntity viewer) {
    return shown && shows(entity, viewer);
  }

  static boolean shows(final LivingEntity entity, final PlayerEntity viewer) {
    if (!(entity instanceof PlayerEntity player)) {
      return true;
    }
    return !hides(HeistMasks.hides(player), player == viewer, CrewClient.isMate(player.getUuid()));
  }

  static boolean hides(final boolean masked, final boolean self, final boolean mate) {
    return masked && !self && !mate;
  }
}
