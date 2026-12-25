package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.mixin.MobGoalsAccessor;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.stream.Stream;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTestException;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

final class GunfireScene {

  static final BlockPos SHOOTER = new BlockPos(1, 1, 2);
  static final BlockPos LISTENER = new BlockPos(7, 1, 2);
  static final double ACROSS_THE_PAD = 16.0;
  static final double A_FEW_BLOCKS = 4.0;
  private static final float FACING_AWAY = -90.0f;

  private GunfireScene() {}

  static ServerPlayerEntity robber(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, SHOOTER).player();
  }

  static MobEntity guardFacingAway(
      final TestContext context, final VaultTestRig rig, final BlockPos at) {
    final MobEntity guard = VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, at);
    guard.setAiDisabled(true);
    guard.setHeadYaw(FACING_AWAY);
    return guard;
  }

  static <M extends MobEntity> M mob(
      final TestContext context, final EntityType<M> type, final BlockPos at) {
    final M mob = context.spawnEntity(type, at);
    mob.setAiDisabled(true);
    return mob;
  }

  static MobEntity guardAbove(
      final TestContext context, final ServerPlayerEntity shooter, final double blocks) {
    final MobEntity guard = mob(context, VaultEnemies.TURNKEY, SHOOTER);
    guard.setNoGravity(true);
    final Vec3d at = shooter.getPos().add(0.0, blocks, 0.0);
    guard.refreshPositionAndAngles(at.x, at.y, at.z, 0.0f, 0.0f);
    return guard;
  }

  static Stream<Goal> goalsOf(final MobEntity mob) {
    return prioritised(mob).map(PrioritizedGoal::getGoal);
  }

  static PrioritizedGoal prioritised(final MobEntity mob, final Goal goal) {
    return prioritised(mob).filter(held -> held.getGoal() == goal).findFirst().orElseThrow();
  }

  private static Stream<PrioritizedGoal> prioritised(final MobEntity mob) {
    return ((MobGoalsAccessor) mob).getGoalSelector().getGoals().stream();
  }

  static <G extends Goal> G ownGoal(final MobEntity mob, final Class<G> kind) {
    return goalsOf(mob)
        .filter(kind::isInstance)
        .map(kind::cast)
        .findFirst()
        .orElseThrow(() -> new GameTestException(mob.getType() + " has no " + kind));
  }

  static boolean heardShot(final MobEntity mob) {
    return HeardNoises.gunshotWithin(mob, 1).isPresent();
  }

  static void fire(final ServerPlayerEntity shooter, final Firearm gun, final double heardAt) {
    fire(shooter, gun, ItemStack.EMPTY, heardAt);
  }

  static void fire(
      final ServerPlayerEntity shooter,
      final Firearm gun,
      final ItemStack round,
      final double heardAt) {
    fire(shooter, new ItemStack(Gunsmithing.gun(gun)), round, heardAt);
  }

  static void fire(final ServerPlayerEntity shooter, final ItemStack gun, final double heardAt) {
    fire(shooter, gun, ItemStack.EMPTY, heardAt);
  }

  private static void fire(
      final ServerPlayerEntity shooter,
      final ItemStack gun,
      final ItemStack round,
      final double heardAt) {
    shooter.setStackInHand(Hand.MAIN_HAND, gun);
    final GunStats stats =
        GunInfo.held(shooter, Hand.MAIN_HAND).orElseThrow().stats().with(GunStat.HEARD_AT, heardAt);
    GunEvents.FIRED
        .invoker()
        .fired(
            new GunEvents.Shot(shooter, Hand.MAIN_HAND, gun, round, null, heardAt, false, stats));
  }
}
