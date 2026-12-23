package com.grahambartley.heistcraft.thrown;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ProjectileDeflection;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class RangedPropEntity extends StickingPropEntity {

  private static final double BELOW_THE_EYES = 0.1;
  private static final double SPENT_SPEED = 0.2;
  private static final double SPENT_GRAVITY = 0.05;
  private static final String KEY_FROM_X = "from_x";
  private static final String KEY_FROM_Y = "from_y";
  private static final String KEY_FROM_Z = "from_z";
  private static final String KEY_SPENT = "spent";
  private static final TrackedData<Boolean> SPENT =
      DataTracker.registerData(RangedPropEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

  private Vec3d from = Vec3d.ZERO;

  protected RangedPropEntity(final EntityType<? extends RangedPropEntity> type, final World world) {
    super(type, world);
  }

  protected void leave(final LivingEntity thrower, final ItemStack one) {
    setOwner(thrower);
    setPosition(thrower.getX(), thrower.getEyeY() - BELOW_THE_EYES, thrower.getZ());
    setItem(one);
    from = getPos();
  }

  protected abstract double range();

  protected abstract void rest(ServerWorld world);

  protected double flightGravity() {
    return 0.0;
  }

  protected final Vec3d from() {
    return from;
  }

  public final boolean spent() {
    return getDataTracker().get(SPENT);
  }

  protected final void spend() {
    getDataTracker().set(SPENT, true);
    setVelocity(spentVelocity(getVelocity()));
    velocityDirty = true;
  }

  protected Vec3d spentVelocity(final Vec3d flying) {
    return flying.normalize().multiply(SPENT_SPEED);
  }

  public static double rangeLeft(final double range, final double flown) {
    return Math.max(0.0, range - flown);
  }

  static boolean stalled(final double flightGravity, final double speed) {
    return flightGravity == 0.0 && speed < SPENT_SPEED;
  }

  @Override
  public boolean liesOnItsSide() {
    return false;
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(SPENT, false);
  }

  @Override
  protected final double getGravity() {
    return spent() ? SPENT_GRAVITY : flightGravity();
  }

  @Override
  public void tick() {
    if (stuck() || getWorld().isClient && stuckFacing().isPresent()) {
      baseTick();
      setVelocity(Vec3d.ZERO);
      if (getWorld() instanceof ServerWorld world) {
        rest(world);
      }
      return;
    }
    final boolean lastFlight =
        !getWorld().isClient && !spent() && (hasStalled() || reachesItsRange());
    super.tick();
    if (lastFlight && !stuck() && !isRemoved()) {
      spend();
    }
    if (stuckFacing().isEmpty()) {
      spinSinceLastTick(false);
    }
  }

  private boolean hasStalled() {
    return stalled(flightGravity(), getVelocity().length());
  }

  private boolean reachesItsRange() {
    final double left = rangeLeft(range(), from.distanceTo(getPos()));
    final Vec3d step = getVelocity();
    if (step.length() < left) {
      return false;
    }
    setVelocity(step.normalize().multiply(left));
    return true;
  }

  @Override
  protected boolean canHit(final Entity entity) {
    return !spent() && super.canHit(entity);
  }

  @Override
  protected ProjectileDeflection hitOrDeflect(final HitResult hit) {
    onCollision(hit);
    return ProjectileDeflection.NONE;
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    nbt.putDouble(KEY_FROM_X, from.x);
    nbt.putDouble(KEY_FROM_Y, from.y);
    nbt.putDouble(KEY_FROM_Z, from.z);
    nbt.putBoolean(KEY_SPENT, spent());
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    from =
        new Vec3d(nbt.getDouble(KEY_FROM_X), nbt.getDouble(KEY_FROM_Y), nbt.getDouble(KEY_FROM_Z));
    getDataTracker().set(SPENT, nbt.getBoolean(KEY_SPENT));
  }
}
