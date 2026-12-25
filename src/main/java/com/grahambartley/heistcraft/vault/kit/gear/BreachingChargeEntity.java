package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class BreachingChargeEntity extends Entity {

  public static final int FUSE_TICKS = 80;
  public static final float POWER = 2.0f;
  private static final double OFF_THE_WALL = 0.5 + 1.0 / 32.0;
  private static final String KEY_FUSE = "fuse";
  private static final String KEY_FACING = "facing";
  private static final String KEY_WALL = "wall";
  private static final String KEY_PLACER = "placer";
  private static final TrackedData<Long> LIT_AT =
      DataTracker.registerData(BreachingChargeEntity.class, TrackedDataHandlerRegistry.LONG);
  private static final TrackedData<Direction> FACING =
      DataTracker.registerData(BreachingChargeEntity.class, TrackedDataHandlerRegistry.FACING);

  private BlockPos wall = BlockPos.ORIGIN;
  private UUID placer;

  public BreachingChargeEntity(
      final EntityType<? extends BreachingChargeEntity> type, final World world) {
    super(type, world);
  }

  public static BreachingChargeEntity placedOn(
      final World world, final BlockPos wall, final Direction face, final LivingEntity placer) {
    final BreachingChargeEntity charge =
        new BreachingChargeEntity(HeistGear.breachingChargeEntity(), world);
    final Vec3d at = Vec3d.ofCenter(wall).add(Vec3d.of(face.getVector()).multiply(OFF_THE_WALL));
    charge.setPosition(at.x, at.y - charge.getHeight() / 2.0, at.z);
    charge.wall = wall.toImmutable();
    charge.placer = placer == null ? null : placer.getUuid();
    charge.dataTracker.set(FACING, face);
    charge.dataTracker.set(LIT_AT, world.getTime());
    return charge;
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    builder.add(LIT_AT, 0L);
    builder.add(FACING, Direction.NORTH);
  }

  public int fuse() {
    return (int) Math.max(0L, FUSE_TICKS - (getWorld().getTime() - dataTracker.get(LIT_AT)));
  }

  public Optional<UUID> placer() {
    return Optional.ofNullable(placer);
  }

  public Direction facing() {
    return dataTracker.get(FACING);
  }

  @Override
  public void tick() {
    super.tick();
    if (getWorld().isClient) {
      return;
    }
    if (fuse() <= 0 && getWorld() instanceof ServerWorld world) {
      burst(world);
    }
  }

  private void burst(final ServerWorld world) {
    discard();
    final Entity placedBy = placer == null ? null : world.getEntity(placer);
    world.createExplosion(
        this,
        world.getDamageSources().explosion(this, placedBy),
        null,
        getX(),
        getBodyY(0.5),
        getZ(),
        POWER,
        false,
        World.ExplosionSourceType.NONE);
    VaultHeat.raiseToBandAt(world, wall, HeatBand.ALARM, HeatSource.BREACHING_CHARGE.by(placer()));
    openWall(world, wall, state -> state.isIn(GearTags.WEAK_WALLS), placedBy);
  }

  public static Set<BlockPos> openWall(
      final ServerWorld world,
      final BlockPos wall,
      final Predicate<BlockState> weak,
      @Nullable final Entity blownBy) {
    final Set<BlockPos> opened =
        WeakWallOpening.wall(wall, pos -> weak.test(world.getBlockState(pos)));
    opened.forEach(pos -> world.breakBlock(pos, false));
    if (!opened.isEmpty() && blownBy instanceof ServerPlayerEntity player) {
      VaultEvents.WALL_BLOWN_OPEN.invoker().onWallBlownOpen(world, wall, player);
    }
    return opened;
  }

  @Override
  protected void readCustomDataFromNbt(final NbtCompound nbt) {
    dataTracker.set(LIT_AT, getWorld().getTime() - (FUSE_TICKS - nbt.getInt(KEY_FUSE)));
    dataTracker.set(FACING, Direction.byId(nbt.getInt(KEY_FACING)));
    wall = BlockPos.fromLong(nbt.getLong(KEY_WALL));
    placer = nbt.containsUuid(KEY_PLACER) ? nbt.getUuid(KEY_PLACER) : null;
  }

  @Override
  protected void writeCustomDataToNbt(final NbtCompound nbt) {
    nbt.putInt(KEY_FUSE, fuse());
    nbt.putInt(KEY_FACING, facing().getId());
    nbt.putLong(KEY_WALL, wall.asLong());
    if (placer != null) {
      nbt.putUuid(KEY_PLACER, placer);
    }
  }
}
