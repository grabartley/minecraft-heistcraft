package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.sound.ExplosiveSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GrenadeEntity extends ThrownItemEntity implements ThrownProp {

  public static final double BOUNCE = 0.35;
  public static final double SKID = 0.6;
  public static final double REST_SPEED = 0.08;
  private static final double OFF_THE_FACE = 0.01;
  private static final double LOUD_BOUNCE = 0.15;
  private static final double SUPPORT_PROBE = 0.05;
  private static final String KEY_FUSE = "fuse";
  private static final String KEY_RESTING = "resting";

  private final ThrownSpin spin = new ThrownSpin();
  private int fuse;
  private boolean resting;

  public GrenadeEntity(final EntityType<? extends GrenadeEntity> type, final World world) {
    super(type, world);
  }

  public static GrenadeEntity thrown(
      final ServerWorld world, final LivingEntity thrower, final ItemStack one, final int fuse) {
    final GrenadeEntity grenade = new GrenadeEntity(Explosives.grenadeEntity(), world);
    grenade.setOwner(thrower);
    grenade.setPosition(thrower.getX(), thrower.getEyeY() - 0.1, thrower.getZ());
    grenade.setItem(one);
    grenade.fuse = fuse;
    return grenade;
  }

  @Override
  protected Item getDefaultItem() {
    return Explosives.grenade(Grenade.FRAG);
  }

  public Optional<Grenade> grenade() {
    return Explosives.grenadeOf(getStack().getItem());
  }

  @Override
  public void tick() {
    if (resting) {
      baseTick();
      if (!supported()) {
        resting = false;
      }
    } else {
      super.tick();
      if (resting) {
        setVelocity(Vec3d.ZERO);
      }
    }
    if (getWorld().isClient) {
      spin.advance(getPos().subtract(prevX, prevY, prevZ), supported());
    }
    if (getWorld() instanceof ServerWorld world && !isRemoved() && --fuse <= 0) {
      discard();
      grenade().ifPresent(kind -> GrenadeBursts.burst(kind, world, getPos(), this, getOwner()));
    }
  }

  @Override
  public void onSpawnPacket(final EntitySpawnS2CPacket packet) {
    super.onSpawnPacket(packet);
    spin.aim(getVelocity());
  }

  @Override
  public ThrownSpin spin() {
    return spin;
  }

  @Override
  public boolean liesOnItsSide() {
    return true;
  }

  @Override
  public Optional<Vec3d> stuckFacing() {
    return Optional.empty();
  }

  private boolean supported() {
    final BlockPos below = BlockPos.ofFloored(getPos().subtract(0.0, SUPPORT_PROBE, 0.0));
    return !getWorld().getBlockState(below).getCollisionShape(getWorld(), below).isEmpty();
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    final Direction side = hit.getSide();
    final Vec3d velocity = getVelocity();
    final Vec3d bounced = bounced(velocity, side);
    final Vec3d at = hit.getPos().add(Vec3d.of(side.getVector()).multiply(OFF_THE_FACE));
    setPosition(at.x, at.y, at.z);
    if (side == Direction.UP && bounced.length() < REST_SPEED) {
      setVelocity(Vec3d.ZERO);
      resting = true;
    } else {
      setVelocity(bounced);
    }
    if (!getWorld().isClient && velocity.length() > LOUD_BOUNCE) {
      SoundPlayer.shared()
          .at(
              getWorld(),
              getPos(),
              SoundCue.player(ExplosiveSoundEvents.GRENADE_BOUNCE, 0.8f, 1.0f));
    }
  }

  public static Vec3d bounced(final Vec3d velocity, final Direction side) {
    return switch (side.getAxis()) {
      case X -> new Vec3d(-velocity.x * BOUNCE, velocity.y * SKID, velocity.z * SKID);
      case Y -> new Vec3d(velocity.x * SKID, -velocity.y * BOUNCE, velocity.z * SKID);
      case Z -> new Vec3d(velocity.x * SKID, velocity.y * SKID, -velocity.z * BOUNCE);
    };
  }

  @Override
  protected void onEntityHit(final EntityHitResult hit) {
    setVelocity(getVelocity().multiply(-BOUNCE, BOUNCE, -BOUNCE));
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    nbt.putInt(KEY_FUSE, fuse);
    nbt.putBoolean(KEY_RESTING, resting);
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    fuse = nbt.getInt(KEY_FUSE);
    resting = nbt.getBoolean(KEY_RESTING);
  }
}
