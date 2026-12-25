package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.awareness.GuardSight;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.heistcraft.vault.body.BodyState;
import com.grahambartley.heistcraft.vault.body.HidingPlace;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatCause;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import com.grahambartley.shared.awareness.api.SightRange;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class GuardBody {

  private static final String KEY_STATE = "body_state";
  private static final String KEY_FOUND = "body_found";
  private static final String KEY_HURT_BY = "body_hurt_by";
  private static final int STANDING_ROOM_REACH = 2;

  private final CountingOrderEntity guard;
  private ServerPlayerEntity carrier;
  private boolean found;
  private UUID hurtBy;

  GuardBody(final CountingOrderEntity guard) {
    this.guard = guard;
  }

  public Optional<ServerPlayerEntity> carrier() {
    return Optional.ofNullable(carrier);
  }

  public boolean found() {
    return found;
  }

  public Optional<UUID> hurtBy() {
    return Optional.ofNullable(hurtBy);
  }

  public void hurtBy(final UUID player) {
    hurtBy = player;
  }

  public void pickUp(final ServerPlayerEntity player) {
    guard.stopRiding();
    carrier = player;
    guard.noClip = true;
    guard.setCarrierId(player.getId());
    follow();
  }

  public void putDown(final Vec3d at, final float yaw) {
    release();
    guard.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0f);
    guard.lieStill();
  }

  void release() {
    if (carrier == null) {
      return;
    }
    final ServerPlayerEntity player = carrier;
    carrier = null;
    guard.noClip = false;
    guard.setCarrierId(CountingOrderEntity.NOBODY);
    guard.setVelocity(Vec3d.ZERO);
    BodyCarrying.letGo(player);
  }

  void die() {
    guard.setBodyState(BodyState.DEAD);
  }

  public void settle(final ServerWorld world) {
    if (guard.isDead()) {
      return;
    }
    final BodyState before = guard.bodyState();
    final BodyState now = BodyState.alive(Stuns.isKnockedOut(guard), Stuns.isAsleep(guard));
    if (now != before) {
      guard.setBodyState(now);
      change(world, before, now);
    }
  }

  void tick(final ServerWorld world) {
    settle(world);
    if (!guard.isLying()) {
      return;
    }
    guard.lieStill();
    if (!found && (world.getTime() + guard.getId()) % AwarenessChannel.SCAN_INTERVAL_TICKS == 0) {
      lookForFinder(world);
    }
  }

  private void change(final ServerWorld world, final BodyState before, final BodyState now) {
    if (!before.lying()) {
      dropEverything();
    } else if (!now.lying()) {
      wake(world);
    }
  }

  private void dropEverything() {
    guard.goals().filter(PrioritizedGoal::isRunning).forEach(PrioritizedGoal::stop);
    guard.setYaw(guard.bodyYaw);
  }

  private void wake(final ServerWorld world) {
    release();
    found = false;
    guard.returnToDuty();
    findStandingRoom(world);
    final BlockPos at = guard.getBlockPos();
    final HeatCause woke = HeatSource.GUARD_WOKE.by(hurtBy());
    if (VaultSites.of(world).activeAt(at).isPresent()) {
      VaultHeat.raiseToBandAt(world, at, HeatBand.STIRRING, woke);
    } else {
      guard.site().ifPresent(site -> VaultHeat.raiseToBand(world, site, HeatBand.STIRRING, woke));
    }
  }

  private void findStandingRoom(final ServerWorld world) {
    if (world.isSpaceEmpty(guard)) {
      return;
    }
    final BlockPos feet = guard.getBlockPos();
    BlockPos.streamOutwards(feet, STANDING_ROOM_REACH, STANDING_ROOM_REACH, STANDING_ROOM_REACH)
        .map(Vec3d::ofBottomCenter)
        .filter(
            spot -> world.isSpaceEmpty(guard, guard.getDimensions(guard.getPose()).getBoxAt(spot)))
        .findFirst()
        .ifPresent(spot -> guard.refreshPositionAndAngles(spot, guard.getYaw(), 0.0f));
  }

  private void lookForFinder(final ServerWorld world) {
    final BlockPos cell = HidingPlace.cellOf(guard);
    if (VaultSites.of(world).activeAt(cell).isEmpty()
        || carrier == null && HidingPlace.hides(world, cell)) {
      return;
    }
    GuardSight.whoSees(world, guard.getBoundingBox().getCenter(), SightRange.FULL)
        .ifPresent(
            finder -> {
              found = true;
              finder.witnessedCrime();
              VaultHeat.add(world, cell, guard.bodyState().foundAs().by(hurtBy()));
            });
  }

  public void carryOn() {
    if (guard.isRemoved()
        || carrier.isRemoved()
        || !carrier.isAlive()
        || carrier.isSpectator()
        || carrier.getWorld() != guard.getWorld()) {
      release();
    } else {
      follow();
    }
  }

  private void follow() {
    guard.setVelocity(Vec3d.ZERO);
    guard.onLanding();
    guard.setPosition(carrier.getPos());
    guard.setYaw(carrier.bodyYaw);
    guard.lieStill();
  }

  void write(final NbtCompound nbt) {
    if (guard.isLying()) {
      nbt.putString(KEY_STATE, guard.bodyState().name());
      nbt.putBoolean(KEY_FOUND, found);
      hurtBy().ifPresent(player -> nbt.putUuid(KEY_HURT_BY, player));
    }
  }

  void read(final NbtCompound nbt) {
    found = nbt.getBoolean(KEY_FOUND);
    hurtBy = nbt.containsUuid(KEY_HURT_BY) ? nbt.getUuid(KEY_HURT_BY) : null;
    guard.setBodyState(BodyState.named(nbt.getString(KEY_STATE)));
  }
}
