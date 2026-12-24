package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.sound.ExplosiveSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.thrown.StickingPropEntity;
import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import com.grahambartley.heistcraft.vault.kit.gear.GearTags;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.vehicle.VehicleEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class StickyBombEntity extends StickingPropEntity {

  public static final int HOST_GRACE_TICKS = 20;
  private static final String KEY_DETONATOR = "detonator";
  private static final String KEY_HOST = "host";
  private static final String KEY_OFFSET_X = "offset_x";
  private static final String KEY_OFFSET_Y = "offset_y";
  private static final String KEY_OFFSET_Z = "offset_z";

  @Nullable private UUID detonator;
  @Nullable private UUID host;
  private Vec3d offset = Vec3d.ZERO;
  private int hostMissing;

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

  public Optional<UUID> host() {
    return Optional.ofNullable(host);
  }

  @Override
  public boolean stuck() {
    return super.stuck() || host != null;
  }

  @Override
  public boolean liesOnItsSide() {
    return false;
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
  public void tick() {
    if (!stuck()) {
      super.tick();
      if (stuckFacing().isEmpty()) {
        spinSinceLastTick(false);
      }
      return;
    }
    baseTick();
    setVelocity(Vec3d.ZERO);
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    if (blockGone(world)) {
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
    show(facing().rotateY(turn));
  }

  static float turnOf(final Entity host) {
    return host instanceof LivingEntity living ? living.getBodyYaw() : host.getYaw();
  }

  @Override
  protected void loosen() {
    host = null;
    super.loosen();
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    if (stuck()) {
      return;
    }
    stickTo(hit.getBlockPos(), hit.getPos(), Vec3d.of(hit.getSide().getVector()));
    squelch();
  }

  @Override
  protected void onEntityHit(final EntityHitResult hit) {
    final Entity struck = hit.getEntity();
    if (stuck() || !(struck instanceof LivingEntity || struck instanceof VehicleEntity)) {
      return;
    }
    final Vec3d at =
        struck.getBoundingBox().raycast(getPos(), getPos().add(getVelocity())).orElse(getPos());
    host = struck.getUuid();
    final float turn = turnOf(struck) * MathHelper.RADIANS_PER_DEGREE;
    offset = at.subtract(struck.getPos()).rotateY(turn);
    final Vec3d normal = Vec3d.of(faceOf(struck.getBoundingBox(), at).getVector());
    settle(at, normal.rotateY(turn));
    show(normal);
    squelch();
  }

  private void squelch() {
    if (!getWorld().isClient) {
      SoundPlayer.shared()
          .at(
              getWorld(),
              getPos(),
              SoundCue.player(ExplosiveSoundEvents.STICKY_BOMB_STICK, 1.0f, 1.0f));
    }
  }

  public void fire(final ServerWorld world, final Entity firedBy) {
    fire(world, firedBy, state -> state.isIn(GearTags.WEAK_WALLS));
  }

  public void fire(
      final ServerWorld world, final Entity firedBy, final Predicate<BlockState> weak) {
    if (isRemoved()) {
      return;
    }
    discard();
    stuckBlock()
        .filter(block -> weak.test(world.getBlockState(block)))
        .ifPresent(block -> BreachingChargeEntity.openWall(world, block, weak));
    final Entity thrower = getOwner();
    Blasts.explode(
        world, this, thrower == null ? firedBy : thrower, getPos(), Blasts.STICKY_BOMB_POWER);
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    if (detonator != null) {
      nbt.putUuid(KEY_DETONATOR, detonator);
    }
    if (host != null) {
      nbt.putUuid(KEY_HOST, host);
      nbt.putDouble(KEY_OFFSET_X, offset.x);
      nbt.putDouble(KEY_OFFSET_Y, offset.y);
      nbt.putDouble(KEY_OFFSET_Z, offset.z);
    }
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    detonator = nbt.containsUuid(KEY_DETONATOR) ? nbt.getUuid(KEY_DETONATOR) : null;
    host = nbt.containsUuid(KEY_HOST) ? nbt.getUuid(KEY_HOST) : null;
    offset =
        new Vec3d(
            nbt.getDouble(KEY_OFFSET_X), nbt.getDouble(KEY_OFFSET_Y), nbt.getDouble(KEY_OFFSET_Z));
    setNoGravity(stuck());
  }
}
