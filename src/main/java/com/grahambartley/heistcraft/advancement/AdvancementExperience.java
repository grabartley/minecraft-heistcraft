package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.AdvancementConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.AdvancementFrame;
import net.minecraft.server.network.ServerPlayerEntity;

public final class AdvancementExperience {

  private AdvancementExperience() {}

  public static int amountFor(final AdvancementFrame frame, final AdvancementConfig config) {
    return switch (frame) {
      case GOAL -> config.goalXp();
      case CHALLENGE -> config.challengeXp();
      case TASK -> 0;
    };
  }

  public static void pay(final ServerPlayerEntity player, final AdvancementEntry earned) {
    if (!HeistCraft.MOD_ID.equals(earned.id().getNamespace())) {
      return;
    }
    earned
        .value()
        .display()
        .ifPresent(
            display ->
                player.addExperience(
                    amountFor(display.getFrame(), ServerConfigHolder.current().advancements())));
  }
}
