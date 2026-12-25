package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.network.RangedSoundPayload;
import java.util.List;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class KnockTestSupport {

  public static final BlockPos DOOR = LockTestSupport.LOWER_HALF;
  public static final BlockPos BESIDE_THE_DOOR = DOOR.south();

  private KnockTestSupport() {}

  public static List<RangedSoundPayload> heardAt(
      final TestContext context, final ConnectedTestPlayer listener, final BlockPos relativePos) {
    final Vec3d source = Vec3d.ofCenter(context.getAbsolutePos(relativePos));
    return listener.receivedSounds().stream().filter(sound -> sound.pos().equals(source)).toList();
  }

  public static List<String> soundsHeardAt(
      final TestContext context, final ConnectedTestPlayer listener, final BlockPos relativePos) {
    return heardAt(context, listener, relativePos).stream()
        .map(sound -> sound.sound().toString())
        .toList();
  }

  public static ConnectedTestPlayer listener(final TestContext context, final BlockPos where) {
    final ConnectedTestPlayer listener =
        ConnectedTestPlayer.join(context).standingAt(context, where);
    listener.forgetReceived();
    return listener;
  }
}
