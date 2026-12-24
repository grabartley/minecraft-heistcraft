package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.shared.skills.api.LearnAttempt;
import com.grahambartley.shared.skills.api.PlayerSkills;
import com.grahambartley.shared.skills.api.PoolProgress;
import com.grahambartley.shared.skills.api.SkillData;
import com.grahambartley.shared.skills.api.SkillEvents;
import net.minecraft.server.network.ServerPlayerEntity;

public final class SkillAdvancements {

  private SkillAdvancements() {}

  static void register() {
    SkillEvents.SKILL_LEARNED.register(SkillAdvancements::onLearned);
  }

  private static void onLearned(final ServerPlayerEntity player, final LearnAttempt attempt) {
    if (attempt.pool() != HeistSkills.POOL) {
      return;
    }
    ModCriteria.MILESTONE.trigger(player, DoorMilestone.SKILL_LEARNED);
    final PoolProgress learned = PlayerSkills.progress(player, HeistSkills.POOL);
    if (TreeMastery.mastered(
        SkillData.of(player.getWorld()), attempt.branch().tree(), learned::rank)) {
      ModCriteria.MILESTONE.trigger(player, DoorMilestone.SKILL_TREE_MASTERED);
    }
  }
}
