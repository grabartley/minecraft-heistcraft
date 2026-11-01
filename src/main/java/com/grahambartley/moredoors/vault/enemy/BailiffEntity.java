package com.grahambartley.moredoors.vault.enemy;

import com.grahambartley.moredoors.sound.EnemySoundEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class BailiffEntity extends CountingOrderEntity {

  private static final TrackedData<Boolean> WINDING_UP =
      DataTracker.registerData(BailiffEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
  private static final long SHIELD_DOWN_TICKS = 100L;
  private static final float TURN_PER_TICK = 5.0f;
  private static final float STEP_VOLUME = 1.4f;
  private static final float CLANK_VOLUME = 0.8f;
  private long shieldDownUntil;

  public BailiffEntity(final EntityType<? extends BailiffEntity> type, final World world) {
    super(type, world);
    experiencePoints = 15;
  }

  public static DefaultAttributeContainer.Builder attributes() {
    return HostileEntity.createHostileAttributes()
        .add(EntityAttributes.GENERIC_MAX_HEALTH, 44.0)
        .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
        .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0)
        .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1.5)
        .add(EntityAttributes.GENERIC_ARMOR, 14.0)
        .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 4.0)
        .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85)
        .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(WINDING_UP, false);
  }

  @Override
  protected void initGoals() {
    super.initGoals();
    goalSelector.add(3, new BailiffPursuitGoal(this));
    targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
  }

  public boolean isWindingUp() {
    return dataTracker.get(WINDING_UP);
  }

  void setWindingUp(final boolean windingUp) {
    dataTracker.set(WINDING_UP, windingUp);
  }

  @Override
  protected boolean cuesWindUp() {
    return isWindingUp();
  }

  @Override
  protected boolean cuesAction() {
    return handSwinging;
  }

  @Override
  public void tick() {
    final float yaw = prevBodyYaw;
    final float head = prevHeadYaw;
    super.tick();
    bodyYaw = MathHelper.stepUnwrappedAngleTowards(yaw, bodyYaw, TURN_PER_TICK);
    headYaw = MathHelper.stepUnwrappedAngleTowards(head, headYaw, TURN_PER_TICK);
    setYaw(bodyYaw);
  }

  @Override
  protected void playStepSound(final BlockPos pos, final BlockState state) {
    playSound(EnemySoundEvents.BAILIFF_STEP, STEP_VOLUME, 1.0f);
    playSound(EnemySoundEvents.BAILIFF_CLANK, CLANK_VOLUME, 1.0f);
  }

  public boolean isShieldUp() {
    return getWorld().getTime() >= shieldDownUntil;
  }

  @Override
  public boolean damage(final DamageSource source, final float amount) {
    if (blocks(source)) {
      playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.0f, 0.7f);
      if (source.getAttacker() instanceof LivingEntity attacker
          && attacker.getMainHandStack().getItem() instanceof AxeItem) {
        shieldDownUntil = getWorld().getTime() + SHIELD_DOWN_TICKS;
        playSound(SoundEvents.ITEM_SHIELD_BREAK, 1.0f, 0.7f);
      }
      return false;
    }
    return super.damage(source, amount);
  }

  private boolean blocks(final DamageSource source) {
    final Vec3d from = source.getPosition();
    if (from == null || !isShieldUp() || source.isIn(DamageTypeTags.BYPASSES_SHIELD)) {
      return false;
    }
    final Vec3d facing = facing();
    final Vec3d toward = from.subtract(getPos());
    return ShieldArc.covers(facing.x, facing.z, toward.x, toward.z);
  }

  public boolean bash(final Entity target) {
    swingHand(getActiveHand());
    return tryAttack(target);
  }

  @Override
  protected SoundEvent getAmbientSound() {
    return EnemySoundEvents.BAILIFF_AMBIENT;
  }

  @Override
  protected SoundEvent getHurtSound(final DamageSource source) {
    return EnemySoundEvents.BAILIFF_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return EnemySoundEvents.BAILIFF_DEATH;
  }
}
