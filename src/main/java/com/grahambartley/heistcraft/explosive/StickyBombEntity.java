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
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.entity.vehicle.VehicleEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class StickyBombEntity extends ThrownItemEntity {

  public static final int HOST_GRACE_TICKS = 20;
  private static final String KEY_DETONATOR = "detonator";
  private static final String KEY_BLOCK = "stuck_block";
  private static final String KEY_HOST = "host";
  private static final String KEY_OFFSET_X = "offset_x";
  private static final String KEY_OFFSET_Y = "offset_y";
  private static final String KEY_OFFSET_Z = "offset_z";

  @Nullable private UUID detonator;
  @Nullable private BlockPos stuckBlock;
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
  public void tick() {
    if (!stuck()) {
      super.tick();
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
    final Vec3d at =
        carrier.getPos().add(offset.rotateY(-carrier.getYaw() * MathHelper.RADIANS_PER_DEGREE));
    setPosition(at.x, at.y, at.z);
  }

  private void loosen() {
    stuckBlock = null;
    host = null;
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
    offset = at.subtract(struck.getPos()).rotateY(struck.getYaw() * MathHelper.RADIANS_PER_DEGREE);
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
    setNoGravity(stuck());
  }
}
