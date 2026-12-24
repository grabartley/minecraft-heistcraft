package com.grahambartley.heistcraft.gametest.wanted;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.awareness.CrimeReports;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class WantedTestSupport {

  private WantedTestSupport() {}

  public static void sees(
      final LivingEntity witness, final ServerPlayerEntity player, final Crime crime) {
    CrimeReports.seen(
        player.getServerWorld(),
        witness,
        player,
        new CrimeLog.Witnessed(
            new CrimeLog.Act(crime, Optional.empty(), player.getServer().getTicks(), false), true));
  }
}
