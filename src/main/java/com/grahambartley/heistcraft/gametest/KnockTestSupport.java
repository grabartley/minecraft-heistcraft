package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.KnockingConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.network.RangedSoundPayload;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class KnockTestSupport {

  public static final BlockPos DOOR = LockTestSupport.LOWER_HALF;
  public static final BlockPos BESIDE_THE_DOOR = DOOR.south();
  public static final BlockPos ACROSS_THE_ROOM = DOOR.south(3);

  private KnockTestSupport() {}

  public static void withKnocking(final UnaryOperator<KnockingConfig> change, final Runnable body) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    final HeistCraftConfig original = service.get();
    try {
      service.update(original.withKnocking(change.apply(original.knocking())));
      body.run();
    } finally {
      service.update(original);
    }
  }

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
