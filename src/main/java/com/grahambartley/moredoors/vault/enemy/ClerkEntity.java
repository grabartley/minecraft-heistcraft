package com.grahambartley.moredoors.vault.enemy;

import com.grahambartley.moredoors.sound.EnemySoundEvents;
import com.grahambartley.moredoors.vault.heat.HeatSource;
import com.grahambartley.moredoors.vault.heat.VaultHeat;
import com.grahambartley.moredoors.vault.seal.VaultWards;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public final class ClerkEntity extends CountingOrderEntity {

  private static final TrackedData<Boolean> HIDING =
      DataTracker.registerData(ClerkEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
  private static final double NOTICES_WITHIN = 12.0;
  private static final float HIDES_FROM = 8.0f;
  private static final double HIDE_SPEED = 1.0;
  private static final double BOLT_SPEED = 1.3;
  private static final int DIVE_TICKS = 8;

  private final ClerkPatience patience = new ClerkPatience();
  private int hidingFor;

  public ClerkEntity(final EntityType<? extends ClerkEntity> type, final World world) {
    super(type, world);
    experiencePoints = 3;
  }

  public static DefaultAttributeContainer.Builder attributes() {
    return HostileEntity.createHostileAttributes()
        .add(EntityAttributes.GENERIC_MAX_HEALTH, 12.0)
        .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
        .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 0.0)
        .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(HIDING, false);
  }

  @Override
  protected void initGoals() {
    super.initGoals();
    goalSelector.add(
        3,
        new FleeEntityGoal<>(
            this,
            PlayerEntity.class,
            HIDES_FROM,
            HIDE_SPEED,
            BOLT_SPEED,
            player -> !VaultWards.isExempt(player)));
    goalSelector.add(9, new LookAroundGoal(this));
  }

  @Override
  public boolean watchesForPlayers() {
    return false;
  }

  public boolean isHiding() {
    return dataTracker.get(HIDING);
  }

  @Override
  public void tick() {
    super.tick();
    hidingFor = isHiding() ? hidingFor + 1 : 0;
  }

  @Override
  protected boolean cuesWindUp() {
    return isHiding() && hidingFor < DIVE_TICKS;
  }

  @Override
  protected boolean cuesAction() {
    return isHiding() && hidingFor >= DIVE_TICKS;
  }

  @Override
  protected void mobTick() {
    super.mobTick();
    final boolean nearby = playerNearby();
    dataTracker.set(HIDING, nearby);
    if (patience.tick(nearby, hurtTime > 0)) {
      callForHelp();
    }
  }

  private boolean playerNearby() {
    final PlayerEntity player =
        getWorld().getClosestPlayer(getX(), getY(), getZ(), NOTICES_WITHIN, false);
    return player != null
        && !VaultWards.isExempt(player)
        && site().map(site -> site.contains(player.getBlockPos())).orElse(false);
  }

  private void callForHelp() {
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    playSound(EnemySoundEvents.CLERK_CALL, 2.0f, 1.0f);
    site()
        .ifPresent(
            site -> {
              VaultNoise.hear(world, site, getBlockPos());
              VaultHeat.raise(world, site, HeatSource.SEEN.heat());
            });
  }

  @Override
  protected SoundEvent getAmbientSound() {
    return EnemySoundEvents.CLERK_AMBIENT;
  }

  @Override
  protected SoundEvent getHurtSound(final DamageSource source) {
    return EnemySoundEvents.CLERK_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return EnemySoundEvents.CLERK_DEATH;
  }

  @Override
  protected void onClipStarted(final EnemyClip clip) {
    if (clip == EnemyClip.WINDUP || clip == EnemyClip.DEATH) {
      ClipBurst.of(this, Items.PAPER, 10, SoundEvents.ITEM_BOOK_PAGE_TURN);
    }
  }
}
