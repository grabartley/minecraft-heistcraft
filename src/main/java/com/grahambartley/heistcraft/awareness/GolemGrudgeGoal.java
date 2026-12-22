package com.grahambartley.heistcraft.awareness;

import java.util.Comparator;
import java.util.Optional;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class GolemGrudgeGoal extends TrackTargetGoal {

  private final IronGolemEntity golem;

  public GolemGrudgeGoal(final IronGolemEntity golem) {
    super(golem, true);
    this.golem = golem;
  }

  @Override
  public boolean canStart() {
    final Optional<ServerPlayerEntity> wanted = wanted();
    wanted.ifPresent(player -> target = player);
    return wanted.isPresent();
  }

  @Override
  public void start() {
    golem.setTarget(target);
    super.start();
  }

  @Override
  public boolean shouldContinue() {
    return target instanceof ServerPlayerEntity player
        && GolemGrudges.against(player)
        && super.shouldContinue();
  }

  private Optional<ServerPlayerEntity> wanted() {
    if (golem.isPlayerCreated() || !(golem.getWorld() instanceof ServerWorld world)) {
      return Optional.empty();
    }
    return world.getPlayers().stream()
        .filter(player -> golem.isInRange(player, getFollowRange()))
        .filter(GolemGrudges::against)
        .filter(player -> HeistWatchers.alertedTo(golem, player))
        .filter(golem::canTarget)
        .min(Comparator.comparingDouble(golem::squaredDistanceTo));
  }
}
