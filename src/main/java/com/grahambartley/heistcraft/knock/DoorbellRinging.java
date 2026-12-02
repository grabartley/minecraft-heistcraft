package com.grahambartley.heistcraft.knock;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.DoorbellGetaways;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.heistcraft.config.DoorbellConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.SoundReach;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;

public final class DoorbellRinging {

  public static final String DISABLED_KEY = "heistcraft.doorbell.disabled";
  public static final float PITCH = 1.0f;

  private static final TickCooldowns<GlobalPos> RINGING = new TickCooldowns<>();

  private DoorbellRinging() {}

  public static void ring(final ServerWorld world, final BlockPos pos, final PlayerEntity presser) {
    final DoorbellConfig doorbells = ServerConfigHolder.current().knocking().doorbells();
    if (!doorbells.enabled()) {
      if (presser != null) {
        presser.sendMessage(Text.translatable(DISABLED_KEY), true);
      }
      return;
    }
    RINGING.start(
        GlobalPos.create(world.getRegistryKey(), pos), world.getTime(), doorbells.cooldownTicks());
    SoundPlayer.shared()
        .atBlock(
            world,
            pos,
            SoundCue.block(ModSounds.chime(), SoundReach.gainOf(doorbells.volume()), PITCH)
                .reaching(doorbells.radius()));
    ModCriteria.MILESTONE.trigger(presser, DoorMilestone.DOORBELL_RUNG);
    DoorbellGetaways.shared().rung(world, pos, presser);
  }

  public static long ticksUntilReady(final ServerWorld world, final BlockPos pos) {
    return RINGING.remaining(
        GlobalPos.create(world.getRegistryKey(), pos),
        world.getTime(),
        ServerConfigHolder.current().knocking().doorbells().cooldownTicks());
  }
}
