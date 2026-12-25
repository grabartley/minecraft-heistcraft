package com.grahambartley.heistcraft.gametest.skill;

import com.grahambartley.heistcraft.skill.HeistSkills;
import com.grahambartley.shared.skills.api.PlayerSkills;
import java.util.Optional;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;

final class TaughtSkills {

  private static final int ONE_TREE = 30;

  private TaughtSkills() {}

  static void teach(
      final TestContext context, final ServerPlayerEntity player, final String... skills) {
    PlayerSkills.givePoints(player, HeistSkills.POOL, ONE_TREE);
    learn(context, player, skills);
  }

  static void learn(
      final TestContext context, final ServerPlayerEntity player, final String... skills) {
    for (final String skill : skills) {
      context.assertEquals(
          PlayerSkills.learn(player, Identifier.of("heistcraft", skill)),
          Optional.empty(),
          "learning " + skill);
    }
  }
}
