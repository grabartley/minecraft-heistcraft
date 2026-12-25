package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.crew.CrewRoles;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.door.DoorPowerSettling;
import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockUseEvents;
import com.grahambartley.heistcraft.sound.KitSoundEvents;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class ThermalDrilling {

  private static final float VOLUME = 2.0f;
  private static final float PITCH = 1.0f;
  private static final int REACH = 32;
  private static final int SPARKS = 24;
  private static final double SPARK_SPREAD = 0.3;

  private ThermalDrilling() {}

  public static void second(final ServerWorld world, final ThermalDrillBlockEntity drill) {
    final BlockPos pos = drill.getPos();
    final Optional<BlockPos> door =
        drill.door().filter(anchor -> SealedDoors.isSealed(world.getBlockState(anchor)));
    final Optional<DoorLock> lock =
        door.flatMap(anchor -> DoorLocks.store(world).get(anchor)).filter(DoorLock::locked);
    final Optional<VaultSite> site = door.flatMap(anchor -> VaultSites.of(world).activeAt(anchor));
    if (lock.isEmpty() || site.isEmpty()) {
      world.breakBlock(pos, true);
      return;
    }
    final VaultConfig config = ServerConfigHolder.current().vaults();
    final List<ServerPlayerEntity> guards = config.drillEnabled() ? guards(world, pos) : List.of();
    showRunning(world, pos, !guards.isEmpty());
    if (guards.isEmpty()) {
      return;
    }
    final int seconds = drill.seconds() + 1;
    drill.advanceTo(seconds);
    VaultHeat.raiseToBand(
        world, site.get(), HeatBand.ALARM, HeatSource.DRILL.by(drill.mountedBy()));
    if (DrillRules.isThrough(seconds, config.drillSeconds(), drill.timeShare())) {
      breakThrough(world, pos, door.get(), lock.get(), site.get(), guards);
      drill
          .mountedBy()
          .map(world::getPlayerByUuid)
          .ifPresent(player -> LockUseEvents.FORCED.invoker().onOpened(world, door.get(), player));
    } else if (DrillRules.makesNoise(seconds)) {
      VaultEvents.NOISE
          .invoker()
          .onNoise(world, site.get(), HeardNoise.noise(pos, world.getTime()));
      SoundPlayer.shared().atBlock(world, pos, cue(KitSoundEvents.DRILL_RUN));
    }
  }

  private static List<ServerPlayerEntity> guards(final ServerWorld world, final BlockPos pos) {
    final Vec3d centre = Vec3d.ofCenter(pos);
    return world
        .getPlayers(
            player ->
                player.isAlive()
                    && !VaultWards.isExempt(player)
                    && DrillRules.guards(player.squaredDistanceTo(centre), guardRadius(player)))
        .stream()
        .toList();
  }

  private static int guardRadius(final ServerPlayerEntity player) {
    return CrewRoles.perkApplies(player, Role.MUSCLE)
        ? DrillRules.MUSCLE_GUARD_RADIUS
        : DrillRules.GUARD_RADIUS;
  }

  private static void showRunning(
      final ServerWorld world, final BlockPos pos, final boolean running) {
    final BlockState state = world.getBlockState(pos);
    if (state.isOf(VaultKit.drillBlock()) && state.get(ThermalDrillBlock.RUNNING) != running) {
      world.setBlockState(pos, state.with(ThermalDrillBlock.RUNNING, running));
    }
  }

  private static void breakThrough(
      final ServerWorld world,
      final BlockPos pos,
      final BlockPos door,
      final DoorLock lock,
      final VaultSite site,
      final List<ServerPlayerEntity> guards) {
    HeistClocks.start(world, door, guards.stream().map(ServerPlayerEntity::getUuid).toList());
    DoorLocks.put(world, door, lock.toggled());
    DoorPowerSettling.settle(world, door);
    world.setBlockState(pos, Blocks.AIR.getDefaultState());
    world.spawnParticles(
        ParticleTypes.LAVA,
        pos.getX() + 0.5,
        pos.getY() + 0.5,
        pos.getZ() + 0.5,
        SPARKS,
        SPARK_SPREAD,
        SPARK_SPREAD,
        SPARK_SPREAD,
        0.0);
    SoundPlayer.shared().atBlock(world, pos, cue(KitSoundEvents.DRILL_THROUGH));
    SoundPlayer.shared().atBlock(world, door, SoundCue.block(ModSounds.unlock(), VOLUME, PITCH));
    for (final ServerPlayerEntity guard : guards) {
      VaultEvents.DOOR_DRILLED.invoker().onPlayerAtSite(world, site, guard);
    }
  }

  private static SoundCue cue(final SoundEvent sound) {
    return SoundCue.block(sound, VOLUME, PITCH).reaching(REACH);
  }
}
