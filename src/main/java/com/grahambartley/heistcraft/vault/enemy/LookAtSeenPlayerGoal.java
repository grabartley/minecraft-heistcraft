package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class LookAtSeenPlayerGoal extends LookAtEntityGoal {

  private static final float RANGE = 8.0f;

  public LookAtSeenPlayerGoal(final MobEntity mob) {
    super(mob, PlayerEntity.class, RANGE);
  }

  @Override
  public boolean canStart() {
    return super.canStart()
        && target instanceof ServerPlayerEntity player
        && HeistWatchers.sighting(mob, player).isPresent();
  }
}
