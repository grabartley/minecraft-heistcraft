package com.grahambartley.heistcraft.alarm;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.heistcraft.config.AlarmConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.SoundReach;
import com.grahambartley.heistcraft.keyhole.KeyholeSignal;
import com.grahambartley.heistcraft.knock.DoorbellRinging;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.KeyAccess;
import com.grahambartley.heistcraft.lock.LockTamper;
import com.grahambartley.heistcraft.lock.LockTamperEvents;
import com.grahambartley.heistcraft.lock.pick.PickTargets;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.Optional;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class AlarmListener {

  public static final float PITCH = 1.0f;

  private AlarmListener() {}

  public static void register() {
    LockTamperEvents.TAMPERED.register(
        (world, anchor, tamper, player) -> onTampered(world, anchor, tamper));
  }

  static void onTampered(final ServerWorld world, final BlockPos anchor, final LockTamper tamper) {
    final AlarmConfig config = ServerConfigHolder.current().alarms();
    final Optional<DoorLock> lock = PickTargets.at(world, anchor);
    if (lock.isEmpty()
        || !AlarmDecision.rings(config, lock.get().alarmed(), tamper)
        || !AlarmCooldowns.tryRing(world, anchor, config.alarmCooldownTicks())) {
      return;
    }
    ring(world, anchor, lock.get(), config);
  }

  private static void ring(
      final ServerWorld world,
      final BlockPos anchor,
      final DoorLock lock,
      final AlarmConfig config) {
    SoundPlayer.shared()
        .atBlock(
            world,
            anchor,
            SoundCue.block(DoorSoundEvents.ALARM, SoundReach.gainOf(config.alarmVolume()), PITCH)
                .reaching(config.alarmRadius()));
    AlarmReach.doorbellsNear(world, anchor, config.alarmDoorbellRadius())
        .forEach(bell -> DoorbellRinging.ring(world, bell, null));
    AlarmReach.keyholesNear(world, anchor, lock.id(), config.alarmRadius())
        .forEach(keyhole -> KeyholeSignal.pulse(world, keyhole));
    creditListeners(world, anchor, lock, config.alarmRadius());
  }

  private static void creditListeners(
      final ServerWorld world, final BlockPos anchor, final DoorLock lock, final int radius) {
    final Vec3d source = Vec3d.ofCenter(anchor);
    for (final ServerPlayerEntity player : world.getPlayers()) {
      if (SoundPlayer.hears(player.getPos(), source, radius)
          && KeyAccess.hasAccess(player, lock.id())) {
        ModCriteria.MILESTONE.trigger(player, DoorMilestone.ALARM_HEARD_WITH_KEY);
      }
    }
  }
}
