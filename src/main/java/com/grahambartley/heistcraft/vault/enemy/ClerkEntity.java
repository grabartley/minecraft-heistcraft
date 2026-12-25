package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.sound.EnemySoundEvents;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.shared.awareness.api.Watcher;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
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
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;

public final class ClerkEntity extends CountingOrderEntity {

  private static final EnemyStride STRIDE = EnemyStride.of(3.25f);
  private static final TrackedData<Boolean> HIDING =
      DataTracker.registerData(ClerkEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
  private static final double NOTICES_WITHIN = 12.0;
  private static final float HIDES_FROM = 8.0f;
  private static final double HIDE_SPEED = 1.0;
  private static final double BOLT_SPEED = 1.3;
  private static final int DIVE_TICKS = 8;
  private static final int LOOKS_EVERY = 2;

  private final ClerkNerves nerves = new ClerkNerves();
  private int hidingFor;
  private boolean fromGunfire;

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
    goalSelector.add(2, new TakeCoverGoal(this));
    goalSelector.add(
        3,
        new FleeEntityGoal<>(
            this, PlayerEntity.class, HIDES_FROM, HIDE_SPEED, BOLT_SPEED, this::isFrightenedOf));
    goalSelector.add(4, searchGoal());
    goalSelector.add(5, new ShiftChangeGoal(this));
    goalSelector.add(9, new LookAroundGoal(this));
  }

  @Override
  public void witnessedCrime() {
    playSound(EnemySoundEvents.CLERK_CALL, 2.0f, 1.0f);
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
    if (age % LOOKS_EVERY == 0 && getWorld() instanceof ServerWorld world) {
      lookForPlayers(world);
    }
  }

  public void lookForPlayers(final ServerWorld world) {
    final Optional<VaultSite> site = site();
    boolean hides = false;
    for (final ServerPlayerEntity player :
        world.getPlayers(near -> isInRange(near, NOTICES_WITHIN))) {
      if (!VaultWards.isExempt(player)) {
        if (knowsOf(player)) {
          nerves.saw(player.getUuid(), world.getTime());
        }
        hides |=
            isFrightenedOf(player)
                && site.filter(vault -> vault.contains(player.getBlockPos())).isPresent();
      }
    }
    dataTracker.set(HIDING, hides || fromGunfire);
  }

  void takeCover(final boolean taken) {
    fromGunfire = taken;
    dataTracker.set(HIDING, taken);
  }

  private boolean knowsOf(final ServerPlayerEntity player) {
    return HeistWatchers.CHANNEL.value(Watcher.of(this), player) > 0.0
        || HeistWatchers.sighting(this, player).isPresent();
  }

  private boolean isFrightenedOf(final LivingEntity player) {
    return nerves.fears(player.getUuid(), getWorld().getTime());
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
  protected String enemyName() {
    return "clerk";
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
