package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.shared.skills.api.PlayerSkills;
import com.grahambartley.shared.skills.api.PointCurve;
import com.grahambartley.shared.skills.api.PoolProgress;
import java.util.stream.IntStream;
import net.minecraft.server.network.ServerPlayerEntity;

public final class SkillExperience {

  private SkillExperience() {}

  public static int pay(final ServerPlayerEntity player, final int amount) {
    return payRest(player, 0, amount);
  }

  static int payRest(final ServerPlayerEntity player, final int before, final int after) {
    final SkillConfig settings = SkillSwitch.server();
    final int due = settings.scaled(after) - settings.scaled(before);
    final PoolProgress held = PlayerSkills.progress(player, HeistSkills.POOL);
    PlayerSkills.addExperience(player, HeistSkills.POOL, due);
    return banked(HeistSkills.CURVE, held, PlayerSkills.progress(player, HeistSkills.POOL));
  }

  static int banked(final PointCurve curve, final PoolProgress before, final PoolProgress after) {
    final double turnedIntoPoints =
        IntStream.range(before.earned(), after.earned()).mapToDouble(curve::cost).sum();
    return (int) Math.round(turnedIntoPoints + after.experience() - before.experience());
  }
}
