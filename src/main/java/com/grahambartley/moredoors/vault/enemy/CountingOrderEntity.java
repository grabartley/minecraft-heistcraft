package com.grahambartley.moredoors.vault.enemy;

import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.mob.IllagerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class CountingOrderEntity extends IllagerEntity {

  private static final String KEY_SITE = "vault_site";
  private static final String KEY_POST = "vault_post";
  private static final int TICKS_PER_SECOND = 20;

  private boolean sited;
  private long siteKey;
  private BlockPos post;

  protected CountingOrderEntity(
      final EntityType<? extends CountingOrderEntity> type, final World world) {
    super(type, world);
    setPersistent();
    setCanPickUpLoot(false);
    if (getNavigation() instanceof MobNavigation navigation) {
      navigation.setCanPathThroughDoors(true);
      navigation.setCanEnterOpenDoors(true);
    }
  }

  @Override
  protected void initGoals() {
    super.initGoals();
    goalSelector.add(0, new SwimGoal(this));
    goalSelector.add(1, new StayInsideGoal(this));
    goalSelector.add(2, new net.minecraft.entity.ai.goal.LongDoorInteractGoal(this, true));
  }

  public final void stationAt(final VaultSite site, final BlockPos station) {
    sited = true;
    siteKey = site.key();
    post = station.toImmutable();
  }

  public final Optional<VaultSite> site() {
    if (!sited || !(getWorld() instanceof ServerWorld world)) {
      return Optional.empty();
    }
    return VaultSites.of(world).byKey(siteKey);
  }

  public final boolean isStationed() {
    return sited;
  }

  public final BlockPos post() {
    return post == null ? getBlockPos() : post;
  }

  public final boolean isInsideSite() {
    return site().map(site -> site.contains(getBlockPos())).orElse(true);
  }

  public boolean watchesForPlayers() {
    return true;
  }

  public final Vec3d facing() {
    return getRotationVector(0.0f, getHeadYaw());
  }

  @Override
  public boolean canTarget(final LivingEntity target) {
    return super.canTarget(target)
        && site().map(site -> site.contains(target.getBlockPos())).orElse(true);
  }

  @Override
  public boolean isInWalkTargetRange(final BlockPos pos) {
    return site().map(site -> site.contains(pos)).orElse(true) && super.isInWalkTargetRange(pos);
  }

  @Override
  protected void mobTick() {
    super.mobTick();
    if (sited && age % TICKS_PER_SECOND == 0 && standsDown()) {
      discard();
    }
  }

  private boolean standsDown() {
    return site().map(site -> site.run().retired()).orElse(true);
  }

  @Override
  public boolean canJoinRaid() {
    return false;
  }

  @Override
  public boolean canLead() {
    return false;
  }

  @Override
  public boolean canBeLeashed() {
    return false;
  }

  @Override
  public boolean canImmediatelyDespawn(final double distanceSquared) {
    return false;
  }

  @Override
  public boolean cannotDespawn() {
    return true;
  }

  @Override
  public void addBonusForWave(final ServerWorld world, final int wave, final boolean enchanted) {}

  @Override
  public SoundEvent getCelebratingSound() {
    return SoundEvents.ENTITY_VINDICATOR_CELEBRATE;
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    if (sited) {
      nbt.putLong(KEY_SITE, siteKey);
      nbt.put(KEY_POST, NbtHelper.fromBlockPos(post()));
    }
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    if (nbt.contains(KEY_SITE)) {
      sited = true;
      siteKey = nbt.getLong(KEY_SITE);
      post = NbtHelper.toBlockPos(nbt, KEY_POST).orElse(getBlockPos());
    }
  }
}
