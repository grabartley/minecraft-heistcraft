package com.grahambartley.heistcraft.vault.kit.gear;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GrappleHookEntity extends Entity {

  private static final TrackedData<Integer> CLIMBER =
      DataTracker.registerData(GrappleHookEntity.class, TrackedDataHandlerRegistry.INTEGER);
  private static final int NO_CLIMBER = -1;
  private static final int STUCK_TICKS = 3;
  private static final double STUCK_MOVE = 0.05;
  private static final double SNAP_TO_LEDGE = 1.5;

  private Vec3d ledge = Vec3d.ZERO;
  private int ticksLeft;
  private int stuckFor;
  private Vec3d lastClimberPos;

  public GrappleHookEntity(final EntityType<? extends GrappleHookEntity> type, final World world) {
    super(type, world);
  }

  public static GrappleHookEntity hook(
      final ServerPlayerEntity climber, final Vec3d hookAt, final Vec3d ledge) {
    final GrappleHookEntity hook =
        new GrappleHookEntity(HeistGear.grappleHookEntity(), climber.getWorld());
    hook.setPosition(hookAt);
    hook.ledge = ledge;
    hook.ticksLeft = GrapplePath.pullTicks(climber.getPos(), ledge);
    hook.dataTracker.set(CLIMBER, climber.getId());
    return hook;
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    builder.add(CLIMBER, NO_CLIMBER);
  }

  public Entity climber() {
    return getWorld().getEntityById(dataTracker.get(CLIMBER));
  }

  @Override
  public void tick() {
    super.tick();
    if (getWorld().isClient) {
      return;
    }
    if (!(climber() instanceof ServerPlayerEntity player) || !player.isAlive()) {
      discard();
      return;
    }
    pull(player);
  }

  private void pull(final ServerPlayerEntity player) {
    player.fallDistance = 0.0f;
    final Vec3d at = player.getPos();
    if (GrapplePath.arrived(at, ledge) || ticksLeft <= 0 || stuck(at)) {
      finish(player);
      return;
    }
    player.setVelocity(GrapplePath.step(at, ledge, ticksLeft));
    player.velocityModified = true;
    ticksLeft--;
    lastClimberPos = at;
  }

  private boolean stuck(final Vec3d at) {
    if (lastClimberPos != null && at.squaredDistanceTo(lastClimberPos) < STUCK_MOVE * STUCK_MOVE) {
      stuckFor++;
    } else {
      stuckFor = 0;
    }
    return stuckFor >= STUCK_TICKS;
  }

  private void finish(final ServerPlayerEntity player) {
    if (player.getPos().squaredDistanceTo(ledge) <= SNAP_TO_LEDGE * SNAP_TO_LEDGE
        && GrapplingHookItem.roomToStand(player, ledge)) {
      player.requestTeleport(ledge.x, ledge.y, ledge.z);
    }
    player.setVelocity(Vec3d.ZERO);
    player.velocityModified = true;
    player.fallDistance = 0.0f;
    discard();
  }

  @Override
  public boolean shouldSave() {
    return false;
  }

  @Override
  protected void readCustomDataFromNbt(final NbtCompound nbt) {}

  @Override
  protected void writeCustomDataToNbt(final NbtCompound nbt) {}
}
