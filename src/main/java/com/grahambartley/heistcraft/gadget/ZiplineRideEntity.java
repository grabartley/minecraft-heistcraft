package com.grahambartley.heistcraft.gadget;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ZiplineRideEntity extends Entity {

  public static final double SPEED = 0.6;
  public static final double HANG = 1.9;
  private static final double LIFT_STEP = 0.3;

  private Vec3d from = Vec3d.ZERO;
  private Vec3d to = Vec3d.ZERO;
  private double gone;
  private UUID line;

  public ZiplineRideEntity(final EntityType<? extends ZiplineRideEntity> type, final World world) {
    super(type, world);
    noClip = true;
    setNoGravity(true);
  }

  static void start(
      final ServerWorld world, final PlayerEntity player, final HarpoonEntity harpoon) {
    final ZiplineRideEntity ride = new ZiplineRideEntity(Gadgets.ziplineRide(), world);
    ride.from = harpoon.ropePoint();
    ride.to = ride.from.add(harpoon.rope());
    ride.line = harpoon.getUuid();
    final Optional<Vec3d> hold = ride.hold(player, 0.0);
    ride.setPosition(hold.orElse(player.getPos()));
    if (world.spawnEntity(ride) && !player.startRiding(ride, true)) {
      ride.discard();
    }
  }

  static Vec3d along(final Vec3d from, final Vec3d to, final double gone) {
    final Vec3d way = to.subtract(from);
    return gone >= way.length() ? to : from.add(way.normalize().multiply(gone));
  }

  @Override
  public void tick() {
    super.tick();
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    if (!(getFirstPassenger() instanceof LivingEntity rider) || !lineHolds(world)) {
      end();
      return;
    }
    rider.onLanding();
    if (gone >= from.distanceTo(to)) {
      end();
      return;
    }
    final Optional<Vec3d> next = hold(rider, gone + SPEED);
    if (next.isEmpty()) {
      end();
      return;
    }
    gone += SPEED;
    setPosition(next.get());
  }

  private boolean lineHolds(final ServerWorld world) {
    return world.getEntity(line) instanceof HarpoonEntity harpoon && harpoon.strung();
  }

  private Optional<Vec3d> hold(final LivingEntity rider, final double distance) {
    final Vec3d rope = along(from, to, distance);
    for (double hang = HANG; hang >= 0.0; hang -= LIFT_STEP) {
      final Vec3d feet = rope.subtract(0.0, hang, 0.0);
      if (getWorld()
          .isSpaceEmpty(
              rider, rider.getDimensions(rider.getPose()).getBoxAt(feet).contract(1.0e-3))) {
        return Optional.of(feet);
      }
    }
    return Optional.empty();
  }

  private void end() {
    removeAllPassengers();
    discard();
  }

  @Override
  public Vec3d updatePassengerForDismount(final LivingEntity passenger) {
    return getPos();
  }

  @Override
  protected Vec3d getPassengerAttachmentPos(
      final Entity passenger, final EntityDimensions dimensions, final float scale) {
    return passenger.getVehicleAttachmentPos(this);
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {}

  @Override
  protected void readCustomDataFromNbt(final NbtCompound nbt) {}

  @Override
  protected void writeCustomDataToNbt(final NbtCompound nbt) {}
}
