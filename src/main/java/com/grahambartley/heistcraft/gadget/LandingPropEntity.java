package com.grahambartley.heistcraft.gadget;

import com.grahambartley.heistcraft.thrown.RangedPropEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class LandingPropEntity extends RangedPropEntity {

  public static final int WORKS_FOR_TICKS = 600;
  private static final double OFF_THE_FACE = 0.1;
  private static final double ARC = 0.02;
  private static final String KEY_UNTIL = "until";

  private long until;

  protected LandingPropEntity(
      final EntityType<? extends LandingPropEntity> type, final World world) {
    super(type, world);
  }

  protected abstract void landed(ServerWorld world);

  protected abstract void work(ServerWorld world);

  public final boolean working() {
    return until > 0L && getWorld().getTime() < until;
  }

  protected final Vec3d spot() {
    return getPos().add(facing().multiply(OFF_THE_FACE));
  }

  protected final BlockPos spotBlock() {
    return BlockPos.ofFloored(spot());
  }

  @Override
  protected final double range() {
    return Double.POSITIVE_INFINITY;
  }

  @Override
  protected final double flightGravity() {
    return ARC;
  }

  @Override
  public void tick() {
    super.tick();
    if (getWorld() instanceof ServerWorld world && until > 0L && !isRemoved()) {
      if (working()) {
        work(world);
      } else {
        discard();
      }
    }
  }

  @Override
  protected final void rest(final ServerWorld world) {
    if (blockGone(world)) {
      loosen();
    }
  }

  @Override
  protected void onEntityHit(final EntityHitResult hit) {
    super.onEntityHit(hit);
    if (!getWorld().isClient) {
      spend();
    }
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    super.onBlockHit(hit);
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    stickTo(hit.getBlockPos(), hit.getPos(), Vec3d.of(hit.getSide().getVector()));
    if (until == 0L) {
      until = world.getTime() + WORKS_FOR_TICKS;
      landed(world);
    }
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    nbt.putLong(KEY_UNTIL, until);
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    until = nbt.getLong(KEY_UNTIL);
  }
}
