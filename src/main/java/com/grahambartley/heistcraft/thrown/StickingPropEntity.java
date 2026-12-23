package com.grahambartley.heistcraft.thrown;

import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public abstract class StickingPropEntity extends ThrownPropEntity {

  private static final double LIT_FROM = 0.1;
  private static final String KEY_BLOCK = "stuck_block";
  private static final String KEY_FACING_X = "facing_x";
  private static final String KEY_FACING_Y = "facing_y";
  private static final String KEY_FACING_Z = "facing_z";
  private static final TrackedData<Vector3f> FACING =
      DataTracker.registerData(StickingPropEntity.class, TrackedDataHandlerRegistry.VECTOR3F);

  @Nullable private BlockPos stuckBlock;
  private Vec3d facing = Vec3d.ZERO;

  protected StickingPropEntity(
      final EntityType<? extends StickingPropEntity> type, final World world) {
    super(type, world);
  }

  public final Optional<BlockPos> stuckBlock() {
    return Optional.ofNullable(stuckBlock);
  }

  public boolean stuck() {
    return stuckBlock != null;
  }

  protected final Vec3d facing() {
    return facing;
  }

  @Override
  public final Optional<Vec3d> stuckFacing() {
    final Vector3f tracked = getDataTracker().get(FACING);
    return tracked.lengthSquared() > 0.5f ? Optional.of(new Vec3d(tracked)) : Optional.empty();
  }

  @Override
  public Vec3d getClientCameraPosVec(final float tickDelta) {
    return stuckFacing()
        .map(outward -> getLerpedPos(tickDelta).add(outward.multiply(LIT_FROM)))
        .orElseGet(() -> super.getClientCameraPosVec(tickDelta));
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(FACING, new Vector3f());
  }

  protected final void stickTo(final BlockPos block, final Vec3d at, final Vec3d outward) {
    stuckBlock = block.toImmutable();
    settle(at, outward);
    show(outward);
  }

  protected final void settle(final Vec3d at, final Vec3d outward) {
    setPosition(at.x, at.y, at.z);
    facing = outward;
    setVelocity(Vec3d.ZERO);
    setNoGravity(true);
  }

  protected final void show(final Vec3d outward) {
    getDataTracker().set(FACING, outward.toVector3f());
  }

  protected final boolean blockGone(final ServerWorld world) {
    return stuckBlock != null
        && world.getBlockState(stuckBlock).getCollisionShape(world, stuckBlock).isEmpty();
  }

  protected void loosen() {
    stuckBlock = null;
    facing = Vec3d.ZERO;
    show(Vec3d.ZERO);
    setNoGravity(false);
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    if (stuckBlock != null) {
      nbt.put(KEY_BLOCK, NbtHelper.fromBlockPos(stuckBlock));
    }
    if (stuck()) {
      nbt.putDouble(KEY_FACING_X, facing.x);
      nbt.putDouble(KEY_FACING_Y, facing.y);
      nbt.putDouble(KEY_FACING_Z, facing.z);
    }
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    stuckBlock =
        nbt.contains(KEY_BLOCK, NbtElement.INT_ARRAY_TYPE)
            ? NbtHelper.toBlockPos(nbt, KEY_BLOCK).orElse(null)
            : null;
    facing =
        new Vec3d(
            nbt.getDouble(KEY_FACING_X), nbt.getDouble(KEY_FACING_Y), nbt.getDouble(KEY_FACING_Z));
    if (stuckBlock != null) {
      show(facing);
    }
    setNoGravity(stuckBlock != null);
  }
}
