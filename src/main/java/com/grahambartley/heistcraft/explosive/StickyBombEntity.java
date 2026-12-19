package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.sound.ExplosiveSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import com.grahambartley.heistcraft.vault.kit.gear.GearTags;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.entity.vehicle.VehicleEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class StickyBombEntity extends ThrownItemEntity implements ThrownProp {

  public static final int HOST_GRACE_TICKS = 20;
  private static final String KEY_DETONATOR = "detonator";
  private static final String KEY_BLOCK = "stuck_block";
  private static final String KEY_HOST = "host";
  private static final String KEY_OFFSET_X = "offset_x";
  private static final String KEY_OFFSET_Y = "offset_y";
  private static final String KEY_OFFSET_Z = "offset_z";
  private static final String KEY_FACING_X = "facing_x";
  private static final String KEY_FACING_Y = "facing_y";
  private static final String KEY_FACING_Z = "facing_z";
  private static final TrackedData<Vector3f> FACING =
      DataTracker.registerData(StickyBombEntity.class, TrackedDataHandlerRegistry.VECTOR3F);

  @Nullable private UUID detonator;
  @Nullable private BlockPos stuckBlock;
  @Nullable private UUID host;
  private Vec3d offset = Vec3d.ZERO;
  private Vec3d facing = Vec3d.ZERO;
  private int hostMissing;
  private final ThrownSpin spin = new ThrownSpin();

  public StickyBombEntity(final EntityType<? extends StickyBombEntity> type, final World world) {
    super(type, world);
  }

  public static StickyBombEntity thrown(
      final ServerWorld world, final LivingEntity thrower, final ItemStack one) {
    final StickyBombEntity bomb = new StickyBombEntity(Explosives.stickyBombEntity(), world);
    bomb.setOwner(thrower);
    bomb.setPosition(thrower.getX(), thrower.getEyeY() - 0.1, thrower.getZ());
    bomb.setItem(one);
    bomb.detonator = one.get(Explosives.linkedDetonator());
    return bomb;
  }

  @Override
  protected Item getDefaultItem() {
    return Explosives.stickyBomb();
  }

  public Optional<UUID> detonator() {
    return Optional.ofNullable(detonator);
  }

  public Optional<BlockPos> stuckBlock() {
    return Optional.ofNullable(stuckBlock);
  }

  public Optional<UUID> host() {
    return Optional.ofNullable(host);
  }

  public boolean stuck() {
    return stuckBlock != null || host != null;
  }

  @Override
  public ThrownSpin spin() {
    return spin;
  }

  @Override
  public boolean liesOnItsSide() {
    return false;
  }

  @Override
  public Optional<Vec3d> stuckFacing() {
    final Vector3f tracked = getDataTracker().get(FACING);
    return tracked.lengthSquared() > 0.5f ? Optional.of(new Vec3d(tracked)) : Optional.empty();
  }

  public static Direction faceOf(final Box box, final Vec3d at) {
    Direction nearest = Direction.UP;
    double gap = Double.MAX_VALUE;
    for (final Direction side : Direction.values()) {
      final double past =
          (side.getDirection() == Direction.AxisDirection.POSITIVE
              ? at.getComponentAlongAxis(side.getAxis()) - box.getMax(side.getAxis())
              : box.getMin(side.getAxis()) - at.getComponentAlongAxis(side.getAxis()));
      if (Math.abs(past) < gap) {
        gap = Math.abs(past);
        nearest = side;
      }
    }
    return nearest;
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(FACING, new Vector3f());
  }

  @Override
  public void onSpawnPacket(final EntitySpawnS2CPacket packet) {
    super.onSpawnPacket(packet);
    spin.aim(getVelocity());
  }

  @Override
  public void tick() {
    if (!stuck()) {
      super.tick();
      if (getWorld().isClient && stuckFacing().isEmpty()) {
        spin.advance(getPos().subtract(prevX, prevY, prevZ), false);
      }
      return;
    }
    baseTick();
    setVelocity(Vec3d.ZERO);
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    if (stuckBlock != null
        && world.getBlockState(stuckBlock).getCollisionShape(world, stuckBlock).isEmpty()) {
      loosen();
    } else if (host != null) {
      follow(world);
    }
  }

  private void follow(final ServerWorld world) {
    final Entity carrier = world.getEntity(host);
    if (carrier == null) {
      if (++hostMissing > HOST_GRACE_TICKS) {
        loosen();
      }
      return;
    }
    hostMissing = 0;
    if (carrier.isRemoved() || !carrier.isAlive()) {
      loosen();
      return;
    }
    final float turn = -turnOf(carrier) * MathHelper.RADIANS_PER_DEGREE;
    final Vec3d at = carrier.getPos().add(offset.rotateY(turn));
    setPosition(at.x, at.y, at.z);
    track(facing.rotateY(turn));
  }

  static float turnOf(final Entity host) {
    return host instanceof LivingEntity living ? living.getBodyYaw() : host.getYaw();
  }

  private void track(final Vec3d normal) {
    getDataTracker().set(FACING, normal.toVector3f());
  }

  private void loosen() {
    stuckBlock = null;
    host = null;
    facing = Vec3d.ZERO;
    track(Vec3d.ZERO);
    setNoGravity(false);
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    if (stuck()) {
      return;
    }
    stuckBlock = hit.getBlockPos().toImmutable();
    final Vec3d at = hit.getPos();
    setPosition(at.x, at.y, at.z);
    facing = Vec3d.of(hit.getSide().getVector());
    track(facing);
    stick();
  }

  @Override
  protected void onEntityHit(final EntityHitResult hit) {
    final Entity struck = hit.getEntity();
    if (stuck() || !(struck instanceof LivingEntity || struck instanceof VehicleEntity)) {
      return;
    }
    final Vec3d at =
        struck.getBoundingBox().raycast(getPos(), getPos().add(getVelocity())).orElse(getPos());
    setPosition(at.x, at.y, at.z);
    host = struck.getUuid();
    final float turn = turnOf(struck) * MathHelper.RADIANS_PER_DEGREE;
    offset = at.subtract(struck.getPos()).rotateY(turn);
    final Vec3d normal = Vec3d.of(faceOf(struck.getBoundingBox(), at).getVector());
    facing = normal.rotateY(turn);
    track(normal);
    stick();
  }

  private void stick() {
    setVelocity(Vec3d.ZERO);
    setNoGravity(true);
    if (!getWorld().isClient) {
      SoundPlayer.shared()
          .at(
              getWorld(),
              getPos(),
              SoundCue.player(ExplosiveSoundEvents.STICKY_BOMB_STICK, 1.0f, 1.0f));
    }
  }

  public void fire(final ServerWorld world) {
    fire(world, state -> state.isIn(GearTags.WEAK_WALLS));
  }

  public void fire(final ServerWorld world, final Predicate<BlockState> weak) {
    if (isRemoved()) {
      return;
    }
    discard();
    if (stuckBlock != null && weak.test(world.getBlockState(stuckBlock))) {
      BreachingChargeEntity.openWall(world, stuckBlock, weak);
    }
    Blasts.explode(world, this, getOwner(), getPos(), Blasts.STICKY_BOMB_POWER);
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    if (detonator != null) {
      nbt.putUuid(KEY_DETONATOR, detonator);
    }
    if (stuckBlock != null) {
      nbt.put(KEY_BLOCK, NbtHelper.fromBlockPos(stuckBlock));
    }
    if (host != null) {
      nbt.putUuid(KEY_HOST, host);
      nbt.putDouble(KEY_OFFSET_X, offset.x);
      nbt.putDouble(KEY_OFFSET_Y, offset.y);
      nbt.putDouble(KEY_OFFSET_Z, offset.z);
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
    detonator = nbt.containsUuid(KEY_DETONATOR) ? nbt.getUuid(KEY_DETONATOR) : null;
    stuckBlock =
        nbt.contains(KEY_BLOCK, NbtElement.INT_ARRAY_TYPE)
            ? NbtHelper.toBlockPos(nbt, KEY_BLOCK).orElse(null)
            : null;
    host = nbt.containsUuid(KEY_HOST) ? nbt.getUuid(KEY_HOST) : null;
    offset =
        new Vec3d(
            nbt.getDouble(KEY_OFFSET_X), nbt.getDouble(KEY_OFFSET_Y), nbt.getDouble(KEY_OFFSET_Z));
    facing =
        new Vec3d(
            nbt.getDouble(KEY_FACING_X), nbt.getDouble(KEY_FACING_Y), nbt.getDouble(KEY_FACING_Z));
    if (stuckBlock != null) {
      track(facing);
    }
    setNoGravity(stuck());
  }
}
