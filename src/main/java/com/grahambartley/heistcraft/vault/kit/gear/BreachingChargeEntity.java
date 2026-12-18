package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BreachingChargeEntity extends Entity {

  public static final int FUSE_TICKS = 80;
  public static final float POWER = 2.0f;
  private static final double OFF_THE_WALL = 0.5 + 1.0 / 32.0;
  private static final String KEY_FUSE = "fuse";
  private static final String KEY_FACING = "facing";
  private static final String KEY_WALL = "wall";
  private static final TrackedData<Integer> FUSE =
      DataTracker.registerData(BreachingChargeEntity.class, TrackedDataHandlerRegistry.INTEGER);
  private static final TrackedData<Direction> FACING =
      DataTracker.registerData(BreachingChargeEntity.class, TrackedDataHandlerRegistry.FACING);

  private BlockPos wall = BlockPos.ORIGIN;

  public BreachingChargeEntity(
      final EntityType<? extends BreachingChargeEntity> type, final World world) {
    super(type, world);
  }

  public static BreachingChargeEntity placedOn(
      final World world, final BlockPos wall, final Direction face) {
    final BreachingChargeEntity charge =
        new BreachingChargeEntity(HeistGear.breachingChargeEntity(), world);
    final Vec3d at = Vec3d.ofCenter(wall).add(Vec3d.of(face.getVector()).multiply(OFF_THE_WALL));
    charge.setPosition(at.x, at.y - charge.getHeight() / 2.0, at.z);
    charge.wall = wall.toImmutable();
    charge.dataTracker.set(FACING, face);
    return charge;
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    builder.add(FUSE, FUSE_TICKS);
    builder.add(FACING, Direction.NORTH);
  }

  public int fuse() {
    return dataTracker.get(FUSE);
  }

  public Direction facing() {
    return dataTracker.get(FACING);
  }

  public BlockPos wall() {
    return wall;
  }

  @Override
  public void tick() {
    super.tick();
    if (getWorld().isClient) {
      return;
    }
    final int left = fuse() - 1;
    dataTracker.set(FUSE, left);
    if (left <= 0 && getWorld() instanceof ServerWorld world) {
      burst(world);
    }
  }

  private void burst(final ServerWorld world) {
    discard();
    world.createExplosion(
        this, getX(), getBodyY(0.5), getZ(), POWER, World.ExplosionSourceType.NONE);
    final Set<BlockPos> opened =
        WeakWallOpening.wall(wall, pos -> world.getBlockState(pos).isIn(GearTags.WEAK_WALLS));
    opened.forEach(pos -> world.breakBlock(pos, false));
    VaultHeat.raiseToBandAt(world, getBlockPos(), HeatBand.ALARM, HeatSource.BREACHING_CHARGE);
  }

  @Override
  protected void readCustomDataFromNbt(final NbtCompound nbt) {
    dataTracker.set(FUSE, nbt.getInt(KEY_FUSE));
    dataTracker.set(FACING, Direction.byId(nbt.getInt(KEY_FACING)));
    wall = BlockPos.fromLong(nbt.getLong(KEY_WALL));
  }

  @Override
  protected void writeCustomDataToNbt(final NbtCompound nbt) {
    nbt.putInt(KEY_FUSE, fuse());
    nbt.putInt(KEY_FACING, facing().getId());
    nbt.putLong(KEY_WALL, wall.asLong());
  }
}
