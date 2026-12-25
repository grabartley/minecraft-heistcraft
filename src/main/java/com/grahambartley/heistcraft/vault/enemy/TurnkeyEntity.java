package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.sound.EnemySoundEvents;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class TurnkeyEntity extends CountingOrderEntity {

  private static final EnemyStride STRIDE = EnemyStride.of(6.0f);
  private static final double CHASE_SPEED = 1.05;
  private static final int WIND_UP_TICKS = 12;

  public TurnkeyEntity(final EntityType<? extends TurnkeyEntity> type, final World world) {
    super(type, world);
    experiencePoints = 8;
  }

  public static DefaultAttributeContainer.Builder attributes() {
    return HostileEntity.createHostileAttributes()
        .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0)
        .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
        .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0)
        .add(EntityAttributes.GENERIC_ARMOR, 2.0)
        .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
  }

  @Override
  protected void initGoals() {
    super.initGoals();
    goalSelector.add(3, new WindUpMeleeGoal(this, CHASE_SPEED, WIND_UP_TICKS));
    final WalkToNoiseGoal walkToNoise = new WalkToNoiseGoal(this);
    goalSelector.add(4, new RunToShotGoal(this, walkToNoise));
    goalSelector.add(5, searchGoal());
    goalSelector.add(6, walkToNoise);
    goalSelector.add(7, new CheckOpenDoorGoal(this));
    goalSelector.add(8, new ShiftChangeGoal(this));
    goalSelector.add(9, new WalkRouteGoal(this));
    goalSelector.add(10, new LookAtSeenPlayerGoal(this));
    goalSelector.add(11, new LookAroundGoal(this));
    targetSelector.add(1, new RevengeGoal(this));
    targetSelector.add(
        2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, this::huntsOnSight));
  }

  @Override
  protected SoundEvent getAmbientSound() {
    return EnemySoundEvents.TURNKEY_AMBIENT;
  }

  @Override
  protected SoundEvent getHurtSound(final DamageSource source) {
    return EnemySoundEvents.TURNKEY_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return EnemySoundEvents.TURNKEY_DEATH;
  }

  @Override
  protected String enemyName() {
    return "turnkey";
  }

  @Override
  public List<BlockPos> patrolStops() {
    final List<BlockPos> route = site().map(PatrolRoute::of).orElse(List.of());
    return route.isEmpty() ? super.patrolStops() : route;
  }

  @Override
  protected BlockPos station() {
    return getBlockPos();
  }

  @Override
  public EnemyStride stride() {
    return STRIDE;
  }
}
