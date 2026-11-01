package com.grahambartley.moredoors.vault.enemy;

import com.grahambartley.moredoors.sound.EnemySoundEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class TurnkeyEntity extends CountingOrderEntity {

  private static final double CHASE_SPEED = 1.05;
  private static final int WIND_UP_TICKS = 12;
  private static final float KEY_JINGLE_VOLUME = 0.25f;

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
    goalSelector.add(4, new WalkToNoiseGoal(this));
    goalSelector.add(5, new CheckOpenDoorGoal(this));
    goalSelector.add(6, new WalkRouteGoal(this));
    goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
    goalSelector.add(9, new LookAroundGoal(this));
    targetSelector.add(1, new RevengeGoal(this, RaiderEntity.class).setGroupRevenge());
    targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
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
  protected void onClipStarted(final EnemyClip clip) {
    if (clip == EnemyClip.DEATH) {
      ClipBurst.of(this, Items.TRIPWIRE_HOOK, 8, SoundEvents.BLOCK_CHAIN_FALL);
    }
  }

  @Override
  protected void playStepSound(final BlockPos pos, final BlockState state) {
    super.playStepSound(pos, state);
    playSound(SoundEvents.BLOCK_CHAIN_STEP, KEY_JINGLE_VOLUME, 1.4f);
  }
}
