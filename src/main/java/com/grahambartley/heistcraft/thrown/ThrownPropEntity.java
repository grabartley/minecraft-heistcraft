package com.grahambartley.heistcraft.thrown;

import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class ThrownPropEntity extends ThrownItemEntity {

  private final ThrownSpin spin = new ThrownSpin();

  protected ThrownPropEntity(final EntityType<? extends ThrownPropEntity> type, final World world) {
    super(type, world);
  }

  protected ThrownPropEntity(
      final EntityType<? extends ThrownPropEntity> type,
      final LivingEntity thrower,
      final World world) {
    super(type, thrower, world);
  }

  public final ThrownSpin spin() {
    return spin;
  }

  public abstract boolean liesOnItsSide();

  public abstract Optional<Vec3d> stuckFacing();

  public double sunkIn() {
    return 0.0;
  }

  protected final void spinSinceLastTick(final boolean supported) {
    if (getWorld().isClient) {
      spin.advance(getPos().subtract(prevX, prevY, prevZ), supported);
    }
  }

  @Override
  public void onSpawnPacket(final EntitySpawnS2CPacket packet) {
    super.onSpawnPacket(packet);
    spin.aim(getVelocity());
  }
}
