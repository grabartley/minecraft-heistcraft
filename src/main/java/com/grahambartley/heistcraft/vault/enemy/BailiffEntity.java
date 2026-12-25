package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.gunsmith.EffectRounds;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.hearing.FaceShotGoal;
import com.grahambartley.heistcraft.sound.EnemySoundEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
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
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class BailiffEntity extends CountingOrderEntity {

  private static final EnemyStride STRIDE = EnemyStride.of(5.25f);
  private static final long SHIELD_DOWN_TICKS = 100L;
  private static final float TURN_PER_TICK = 2.5f;
  private static final TrackedData<Boolean> FACING_SHOT =
      DataTracker.registerData(BailiffEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

  private final TurnThenWalkControl turnThenWalk = new TurnThenWalkControl(this);
  private long shieldDownUntil;

  public BailiffEntity(final EntityType<? extends BailiffEntity> type, final World world) {
    super(type, world);
    experiencePoints = 15;
    moveControl = turnThenWalk;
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
    builder.add(FACING_SHOT, false);
  }

  @Override
  protected void initGoals() {
    super.initGoals();
    final BailiffPursuitGoal pursuit = new BailiffPursuitGoal(this);
    goalSelector.add(2, new FaceShotGoal(this, pursuit::huntsNobody, this::readyHimself));
    goalSelector.add(3, pursuit);
    goalSelector.add(4, searchGoal());
    goalSelector.add(5, new ShiftChangeGoal(this));
    targetSelector.add(1, new RevengeGoal(this));
    targetSelector.add(
        2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, false, false, this::chases));
  }

  @Override
  public boolean followsWhileAlerted(final ServerPlayerEntity player) {
    return challenges(player);
  }

  public boolean chases(final LivingEntity target) {
    return alertedTo(target) && challenges(target);
  }

  public boolean challenges(final LivingEntity target) {
    return !huntsSomeoneElse(target) && inHisVault(target);
  }

  private void readyHimself(final boolean ready) {
    dataTracker.set(FACING_SHOT, ready);
    setWindingUp(ready);
    setAttacking(ready);
  }

  public boolean inHisVault(final LivingEntity target) {
    return site().map(site -> site.contains(target.getBlockPos())).orElse(true);
  }

  @Override
  public void tick() {
    final float yaw = bodyYaw;
    final float head = headYaw;
    super.tick();
    if (isLying()) {
      return;
    }
    bodyYaw = MathHelper.stepUnwrappedAngleTowards(yaw, turnsTo(), TURN_PER_TICK);
    headYaw = MathHelper.stepUnwrappedAngleTowards(head, headYaw, TURN_PER_TICK);
    setYaw(bodyYaw);
  }

  private float turnsTo() {
    if (dataTracker.get(FACING_SHOT)) {
      return headYaw;
    }
    return turnThenWalk.isTurning() ? getYaw() : bodyYaw;
  }

  public boolean isShieldUp() {
    return !isLying() && getWorld().getTime() >= shieldDownUntil;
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
    if (from == null
        || !isShieldUp()
        || source.isIn(DamageTypeTags.BYPASSES_SHIELD)
        || EffectRounds.isRound(source.getSource(), Round.ARMOUR_PIERCING_RIFLE)) {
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

  @Override
  protected String enemyName() {
    return "bailiff";
  }

  @Override
  public EnemyStride stride() {
    return STRIDE;
  }
}
