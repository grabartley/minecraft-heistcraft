package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.sound.EnemySoundEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;

public final class BellringerEntity extends CountingOrderEntity {

  private static final EnemyStride STRIDE = new EnemyStride(5.7f, 9.0f);
  private static final TrackedData<Boolean> RUNNING =
      DataTracker.registerData(BellringerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
  private static final TrackedData<Boolean> RINGING =
      DataTracker.registerData(BellringerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

  public BellringerEntity(final EntityType<? extends BellringerEntity> type, final World world) {
    super(type, world);
    experiencePoints = 5;
  }

  public static DefaultAttributeContainer.Builder attributes() {
    return HostileEntity.createHostileAttributes()
        .add(EntityAttributes.GENERIC_MAX_HEALTH, 16.0)
        .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.4)
        .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 0.0)
        .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(RUNNING, false);
    builder.add(RINGING, false);
  }

  @Override
  protected void initGoals() {
    super.initGoals();
    goalSelector.add(3, new RingBellGoal(this));
    goalSelector.add(4, searchGoal());
    goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
    goalSelector.add(9, new LookAroundGoal(this));
  }

  public boolean isRunning() {
    return dataTracker.get(RUNNING);
  }

  public boolean isRinging() {
    return dataTracker.get(RINGING);
  }

  @Override
  protected boolean cuesAction() {
    return isRinging();
  }

  @Override
  protected boolean cuesRun() {
    return isRunning();
  }

  void setRinging(final boolean ringing) {
    dataTracker.set(RINGING, ringing);
  }

  void setRunning(final boolean running) {
    dataTracker.set(RUNNING, running);
    setSprinting(running);
  }

  @Override
  protected SoundEvent getAmbientSound() {
    return EnemySoundEvents.BELLRINGER_AMBIENT;
  }

  @Override
  protected SoundEvent getHurtSound(final DamageSource source) {
    return EnemySoundEvents.BELLRINGER_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return EnemySoundEvents.BELLRINGER_DEATH;
  }

  @Override
  protected String enemyName() {
    return "bellringer";
  }

  @Override
  public EnemyStride stride() {
    return STRIDE;
  }

  @Override
  public boolean followsWhileAlerted(final ServerPlayerEntity player) {
    return false;
  }
}
